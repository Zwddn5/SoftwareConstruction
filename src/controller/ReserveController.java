package controller;

import common.aspect.LogAspect;
import common.exception.BusinessException;
import common.result.Result;
import entity.ReserveRecord;
import entity.ResourceStatDTO;
import enums.ReserveStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import service.ReserveRecordService;
import utils.ThreadPoolUtil;

/**
 * 预约控制器，作为视图层与预约服务层之间的桥梁.
 * 负责预约相关请求的参数校验、时间字符串格式转换与结果包装.
 * 时间冲突、状态机等业务规则由 ReserveRecordService完成.
 */
@SuppressWarnings({"unchecked", "unused"})
public class ReserveController {

  /** 预约时间格式. */
  private static final DateTimeFormatter FORMATTER
      = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /** 预约记录服务单例. */
  private final ReserveRecordService reserveRecordService;
  private final LogAspect logAspect;
  /**
   * 构造方法，通过单例方法获取预约服务实例.
   */

  public ReserveController() {
    this.reserveRecordService = ReserveRecordService.getInstance();
    this.logAspect = LogAspect.getInstance();
  }

  /**
   * 提交资源预约申请，在此处完成时间字符串的解析与格式校验.
   *
   * @param username 申请人用户名.
   * @param resId    预约的资源ID.
   * @param startStr 预约开始时间字符串，格式 yyyy-MM-dd HH:mm:ss.
   * @param endStr   预约结束时间字符串，格式 yyyy-MM-dd HH:mm:ss.
   * @param remark   预约备注.
   * @return 预约申请结果.
   */
  public Result<ReserveRecord> submitApply(String username, String resId,
                                           String startStr, String endStr,
                                           String remark) {
    if (resId == null || resId.isBlank()) {
      return Result.fail("资源ID不能为空");
    }
    LocalDateTime start;
    LocalDateTime end;
    try {
      start = LocalDateTime.parse(startStr, FORMATTER);
      end = LocalDateTime.parse(endStr, FORMATTER);
    } catch (DateTimeParseException | NullPointerException e) {
      return Result.fail("时间格式错误，请按 yyyy-MM-dd HH:mm:ss 输入");
    }
    try {
      Object obj = logAspect.invoke(
          reserveRecordService,
          "submitApply",
          new Class<?>[] {String.class, String.class,
              LocalDateTime.class, LocalDateTime.class, String.class},
          new Object[] {username, resId, start, end, remark},
          username
      );
      return (Result<ReserveRecord>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 查询当前用户的预约记录.
   *
   * @param username 当前登录用户名.
   * @return 预约记录列表结果.
   */
  public Result<List<ReserveRecord>> queryMyReserve(String username) {
    try {
      return reserveRecordService.queryMyReserve(username);
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 取消当前用户的预约.
   *
   * @param username 当前登录用户名.
   * @param recordId 预约记录ID.
   * @return 取消结果.
   */
  public Result<Void> cancelReserve(String username, String recordId) {
    if (recordId == null || recordId.isBlank()) {
      return Result.fail("预约记录ID不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          reserveRecordService,
          "cancelReserve",
          new Class<?>[] {String.class, String.class},
          new Object[] {username, recordId},
          username
      );
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 管理员查询全部预约记录.
   *
   * @param role 当前登录用户角色.
   * @return 全部预约记录列表结果.
   */
  public Result<List<ReserveRecord>> queryAllReserve(String role) {
    try {
      return reserveRecordService.queryAllReserve(role);
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 审核通过预约申请.
   *
   * @param role     当前登录用户角色.
   * @param recordId 待审核的预约记录ID.
   * @return 审核结果.
   */
  public Result<Void> auditPass(String role, String recordId) {
    if (recordId == null || recordId.isBlank()) {
      return Result.fail("预约记录ID不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          reserveRecordService,
          "auditPass",
          new Class<?>[] {String.class, String.class},
          new Object[] {role, recordId},
          role
      );
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 驳回预约申请.
   *
   * @param role     当前登录用户角色.
   * @param recordId 待驳回的预约记录ID.
   * @param rejectReason 驳回原因.
   * @return 审核结果.
   */
  public Result<Void> auditReject(String role, String recordId, String rejectReason) {
    if (recordId == null || recordId.isBlank()) {
      return Result.fail("预约记录ID不能为空");
    }
    try {
      Object obj = logAspect.invoke(
          reserveRecordService,
          "auditReject",
          new Class<?>[] {String.class, String.class, String.class},
          new Object[] {role, recordId, rejectReason},
          role
      );
      return (Result<Void>) obj;
    } catch (Exception e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 查询待审核的预约记录.
   *
   * @param role 当前登录用户角色.
   * @return 待审核预约记录列表结果.
   */
  public Result<List<ReserveRecord>> queryPendingReserve(String role) {
    try {
      return reserveRecordService.queryPendingReserve(role);
    } catch (BusinessException e) {
      return Result.fail(e.getMessage());
    }
  }

  /**
   * 查询资源预约统计信息.
   *
   * @return 资源预约统计信息列表结果.
   */
  public Result<List<ResourceStatDTO>> getResourceStat() {
    return reserveRecordService.statByResource();
  }

  /**
   * 查询热门资源预约统计信息.
   *
   * @param topN 热门资源数量.
   * @return 热门资源预约统计信息列表结果.
   */
  public Result<List<ResourceStatDTO>> getHotResource(int topN) {
    return reserveRecordService.statHotResourceTopN(topN);
  }

  /**
   * 查询用户预约统计信息.
   *
   * @return 用户预约统计信息列表结果.
   */
  public Result<Map<String, long[]>> getUserStat() {
    return reserveRecordService.statByUser();
  }

  /**
   * 查询全局预约状态统计信息.
   *
   * @return 全局预约状态统计信息列表结果.
   */
  public Result<Map<ReserveStatus, Long>> getGlobalStatusStat() {
    return reserveRecordService.statGlobalStatus();
  }

  /**
   * 任务17：异步查询资源统计
   */
  public Future<Result<List<ResourceStatDTO>>> getResourceStatAsync() {
    return ThreadPoolUtil.submit(() -> {
      // 模拟耗时统计
      try {
        Thread.sleep(2000);
      } catch (InterruptedException e) {
        System.out.println("线程中断");
      }
      return reserveRecordService.statByResource();
    });
  }
}
