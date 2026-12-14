package service;

import common.annotation.OperationLog;
import common.exception.BusinessException;
import common.exception.PermissionDeniedException;
import common.result.Result;
import dao.DaoFactory;
import dao.ReserveRecordDao;
import dao.ResourceDao;
import entity.CampusResource;
import entity.ReserveRecord;
import entity.ResourceStatDTO;
import enums.ReserveStatus;
import enums.ResourceStatus;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预约记录服务类.
 */

@SuppressWarnings("unused")
public class ReserveRecordService {
  private static final ReserveRecordService INSTANCE = new ReserveRecordService();
  private final ReserveRecordDao reserveRecordDao;
  private final ResourceDao resourceDao;

  /**
   * 构造函数.
   */

  private ReserveRecordService() {
    this.reserveRecordDao = DaoFactory.getReserveRecordDao();
    this.resourceDao = DaoFactory.getResourceDao();
  }

  /**
   * 测试用的构造函数.
   *
   * @param reserveRecordDao 预约记录数据访问对象.
   * @param resourceDao      资源数据访问对象.
   */
  public ReserveRecordService(ReserveRecordDao reserveRecordDao,
                              ResourceDao resourceDao) {
    this.reserveRecordDao = reserveRecordDao;
    this.resourceDao = resourceDao;
  }

  /**
   * 获取服务实例.
   *
   * @return 服务实例.
   */
  public static ReserveRecordService getInstance() {
    return INSTANCE;
  }

  /**
   * 学生提交预约申请.
   *
   * @param applicantUsername 当前登录学生用户名.
   * @param resId             要预约的资源ID.
   * @param start             预约开始时间.
   * @param end               预约结束时间.
   * @param remark            预约备注.
   * @return 操作结果,包含预约记录.
   */
  @OperationLog("提交预约申请")
  public synchronized Result<ReserveRecord> submitApply(String applicantUsername,
                                           String resId,
                                           LocalDateTime start,
                                           LocalDateTime end,
                                           String remark) {
    List<CampusResource> resourceList = resourceDao.findAll();

    Optional<CampusResource> optRes = resourceList.stream()
        .filter(r -> r.getId().equals(resId))
        .findFirst();
    if (optRes.isEmpty()) {
      return Result.fail("预约资源不存在");
    }
    CampusResource resource = optRes.get();
    if (!ResourceStatus.AVAILABLE.equals(resource.getStatus())) {
      return Result.fail("该资源不可预约（占用/停用）");
    }
    if (start.isAfter(end)) {
      return Result.fail("预约开始时间不能晚于结束时间");
    }
    if (start.isBefore(LocalDateTime.now())) {
      return Result.fail("预约时间不能早于当前时间");
    }

    List<ReserveRecord> reserveList = reserveRecordDao.findAll();

    List<ReserveRecord> passReserveList = reserveList.stream()
        .filter(r -> resId.equals(r.getResourceId()))
        .filter(r -> ReserveStatus.PASS.equals(r.getStatus())
            || ReserveStatus.PENDING.equals(r.getStatus()))
        .toList();

    for (ReserveRecord passRec : passReserveList) {
      boolean conflict = !(end.isBefore(passRec.getReserveStartTime())
          || start.isAfter(passRec.getReserveEndTime()));
      if (conflict) {
        return Result.fail("预约时间段与已通过预约发生冲突，无法提交申请");
      }
    }
    // 构造预约记录，状态默认PENDING待审核
    String recordId = "RE" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    ReserveRecord record = new ReserveRecord(recordId, resId, applicantUsername,
        LocalDateTime.now(), start, end, ReserveStatus.PENDING, remark, null, null);
    reserveList.add(record);
    reserveRecordDao.saveAll(reserveList);
    return Result.success("预约申请提交成功，等待管理员审核", record);
  }

  /**
   * 学生查询我的预约.
   *
   * @param loginUsername 当前登录用户用户名.
   * @return 操作结果,包含预约记录列表.
   */

  public Result<List<ReserveRecord>> queryMyReserve(String loginUsername) {
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();
    List<ReserveRecord> myList = reserveList.stream()
        .filter(r -> loginUsername.equals(r.getApplicantUsername()))
        .toList();
    return Result.success("查询我的预约成功", myList);
  }

  /*
   * 学生：取消预约
   * 允许取消：PENDING待审核、PASS已通过；REJECT、CANCEL不可取消；只能取消自己的预约
   */

  /**
   * 学生取消预约.
   *
   * @param loginUsername 当前登录用户用户名.
   * @param recordId      预约记录ID.
   * @return 操作结果,包含预约记录列表.
   */
  @OperationLog("取消预约")
  public Result<Void> cancelReserve(String loginUsername,
                                    String recordId) {
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();

    Optional<ReserveRecord> optRec = reserveList.stream()
        .filter(r -> recordId.equals(r.getRecordId()))
        .findFirst();
    if (optRec.isEmpty()) {
      return Result.fail("预约记录不存在");
    }
    ReserveRecord rec = optRec.get();
    // 权限校验：不能取消别人的预约
    if (!rec.getApplicantUsername().equals(loginUsername)) {
      throw new PermissionDeniedException("无权取消他人预约记录");
    }
    ReserveStatus oldStatus = rec.getStatus();

    // 只有PENDING、PASS可以取消
    checkStatusTransition(oldStatus, ReserveStatus.CANCEL);
    rec.setStatus(ReserveStatus.CANCEL);

    // 如果原来状态是PASS已通过 -> 资源恢复AVAILABLE可预约
    if (ReserveStatus.PASS.equals(oldStatus)) {
      List<CampusResource> resourceList = resourceDao.findAll();
      Optional<CampusResource> optRes = resourceList.stream()
          .filter(r -> r.getId().equals(rec.getResourceId()))
          .findFirst();
      if (optRes.isPresent()) {
        optRes.get().setStatus(ResourceStatus.AVAILABLE);
        resourceDao.saveAll(resourceList);
      }
    }
    reserveRecordDao.saveAll(reserveList);
    return Result.success("预约取消成功");
  }

  // ==========管理员功能==========

  /**
   * 管理员查询全部预约记录.
   *
   * @param loginRole 当前登录用户角色.
   * @return 操作结果,包含预约记录列表.
   */

  public Result<List<ReserveRecord>> queryAllReserve(String loginRole) {
    if (!"admin".equals(loginRole)) {
      throw new PermissionDeniedException("权限不足，只有管理员可以查看全部预约");
    }
    return Result.success("查询全部预约记录成功", reserveRecordDao.findAll());
  }

  /**
   * 管理员审核通过预约.
   *
   * @param loginRole 当前登录用户角色.
   * @param recordId  预约记录ID.
   * @return 操作结果.
   */
  /* 仅PENDING待审核可以通过；审核通过资源置OCCUPIED占用
   */
  @OperationLog("审核通过预约")
  public synchronized Result<Void> auditPass(String loginRole, String recordId) {
    if (!"admin".equals(loginRole)) {
      throw new PermissionDeniedException("权限不足，只有管理员可以执行审核");
    }

    List<ReserveRecord> reserveList = reserveRecordDao.findAll();

    Optional<ReserveRecord> optRec = reserveList.stream()
        .filter(r -> recordId.equals(r.getRecordId()))
        .findFirst();
    if (optRec.isEmpty()) {
      return Result.fail("预约记录不存在");
    }
    ReserveRecord rec = optRec.get();

    // 状态机校验
    checkStatusTransition(rec.getStatus(), ReserveStatus.PASS);
    rec.setStatus(ReserveStatus.PASS);
    rec.setAuditTime(LocalDateTime.now());

    List<CampusResource> resourceList = resourceDao.findAll();

    rec.setStatus(ReserveStatus.PASS);
    Optional<CampusResource> optRes = resourceList.stream()
        .filter(r -> r.getId().equals(rec.getResourceId()))
        .findFirst();
    if (optRes.isPresent()) {
      optRes.get().setStatus(ResourceStatus.OCCUPIED);
      resourceDao.saveAll(resourceList);
    }
    reserveRecordDao.saveAll(reserveList);
    return Result.success("审核通过成功，资源已设置为占用");
  }

  /*
   * 管理员审核驳回预约
   * 仅PENDING待审核可以驳回；资源状态不变
   */

  /**
   * 管理员审核驳回预约.
   *
   * @param loginRole 当前登录用户角色.
   * @param recordId  预约记录ID.
   * @return 操作结果.
   */
  @OperationLog("审核驳回预约")
  public synchronized Result<Void> auditReject(String loginRole, String recordId, String rejectReason) {
    if (!"admin".equals(loginRole)) {
      throw new PermissionDeniedException("权限不足，只有管理员可以执行审核");
    }
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();

    Optional<ReserveRecord> optRec = reserveList.stream()
        .filter(r -> recordId.equals(r.getRecordId()))
        .findFirst();
    if (optRec.isEmpty()) {
      return Result.fail("预约记录不存在");
    }
    ReserveRecord rec = optRec.get();
    // 状态机校验
    checkStatusTransition(rec.getStatus(), ReserveStatus.REJECT);
    rec.setStatus(ReserveStatus.REJECT);
    rec.setAuditTime(LocalDateTime.now()); // 审核时间
    rec.setRejectReason(rejectReason); // 驳回原因

    reserveRecordDao.saveAll(reserveList);
    return Result.success("预约已驳回");
  }

  /**
   * 状态机校验：只允许任务11规定的状态流转.
   *
   * @param oldStatus 当前状态.
   * @param newStatus 目标状态.
   */

  private void checkStatusTransition(ReserveStatus oldStatus, ReserveStatus newStatus) {
    boolean allow = switch (oldStatus) {
      case PENDING -> newStatus == ReserveStatus.PASS
          || newStatus == ReserveStatus.REJECT
          || newStatus == ReserveStatus.CANCEL;
      case PASS -> newStatus == ReserveStatus.CANCEL;
      case REJECT, CANCEL -> false;
    };
    if (!allow) {
      throw new BusinessException("预约当前为【" + oldStatus + "】状态，不允许执行该操作");
    }
  }

  /**
   * 管理员：查询全部待审核(PENDING)预约.
   *
   * @param loginRole 当前登录用户角色.
   * @return 操作结果,包含预约记录列表.
   */

  public Result<List<ReserveRecord>> queryPendingReserve(String loginRole) {
    if (!"admin".equals(loginRole)) {
      throw new PermissionDeniedException("权限不足");
    }
    List<ReserveRecord> all = reserveRecordDao.findAll();
    List<ReserveRecord> pending = all.stream()
        .filter(r -> ReserveStatus.PENDING.equals(r.getStatus()))
        .toList();
    return Result.success("查询待审核预约成功", pending);
  }

  /*任务14新增的方法*/
  /**
   * 按资源分组统计预约数据.
   *
   * @return 统计结果.
   */
  public Result<List<ResourceStatDTO>> statByResource() {
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();
    List<CampusResource> resourceList = resourceDao.findAll();
    Map<String, List<ReserveRecord>> groupByResourceId = reserveList.stream()
        .collect(Collectors.groupingBy(ReserveRecord::getResourceId));

    List<ResourceStatDTO> statList = groupByResourceId.entrySet().stream()
        .map(entry -> {
          String rid = entry.getKey();
          List<ReserveRecord> records = entry.getValue();
          long total = records.size();
          long pass = records.stream()
              .filter(r -> ReserveStatus.PASS.equals(r.getStatus())).count();
          long reject = records.stream()
              .filter(r -> ReserveStatus.REJECT.equals(r.getStatus())).count();
          long cancel = records.stream()
              .filter(r -> ReserveStatus.CANCEL.equals(r.getStatus())).count();
          double rate = total == 0 ? 0 : (double) pass / total;
          // 查找资源名称
          Optional<CampusResource> optRes = resourceList.stream()
              .filter(r -> r.getId().equals(rid))
              .findFirst();
          String resName = optRes.map(CampusResource::getName)
              .orElse("资源已删除");

          return new ResourceStatDTO(rid, resName, total, pass, reject, cancel, rate);
        })
        .sorted(Comparator.comparingDouble(ResourceStatDTO::getPassRate).reversed())
        .collect(Collectors.toList());
    return Result.success(statList);
  }

  /**
   * 热度排行TOP N：按通过次数降序.
   *
   * @param num 排行数量.
   * @return 排行结果.
   */
  public Result<List<ResourceStatDTO>> statHotResourceTopN(int num) {
    if (num <= 0) {
      return Result.fail("排行数量必须大于0");
    }
    return statByResource().getData().stream()
        .sorted(Comparator.comparingLong(ResourceStatDTO::getPassCount).reversed())
        .limit(num)
        .collect(Collectors.collectingAndThen(Collectors.toList(), Result::success));
  }

  /**
   * 按用户分组统计个人预约.
   *
   * @return 统计结果.
   */
  public Result<Map<String, long[]>> statByUser() {
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();
    Map<String, long[]> userStat = reserveList.stream()
        .collect(Collectors.groupingBy(
            ReserveRecord::getApplicantUsername,
            Collectors.collectingAndThen(Collectors.toList(), list -> {
              long total = list.size();
              long pass = list.stream()
                  .filter(r -> ReserveStatus.PASS.equals(r.getStatus())).count();
              long reject = list.stream()
                  .filter(r -> ReserveStatus.REJECT.equals(r.getStatus())).count();
              return new long[] {total, pass, reject};
            })
        ));
    return Result.success(userStat);
  }

  /**
   * 全局转态汇总.
   *
   * @return 全局状态汇总结果.
   */
  public Result<Map<ReserveStatus, Long>> statGlobalStatus() {
    List<ReserveRecord> reserveList = reserveRecordDao.findAll();
    Map<ReserveStatus, Long> global = reserveList.stream()
        .collect(Collectors.groupingBy(ReserveRecord::getStatus, Collectors.counting()));
    return Result.success(global);
  }

}




