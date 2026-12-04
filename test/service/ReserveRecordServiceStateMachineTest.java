package service;

import dao.MockReserveRecordDao;
import dao.MockResourceDao;
import entity.CampusResource;
import entity.ReserveRecord;
import enums.ReserveStatus;
import enums.ResourceStatus;
import common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import common.result.Result;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReserveRecordServiceStateMachineTest {

  /**
   * 测试1：PENDING → PASS 审核通过
   * 预期：状态变为PASS，填充auditTime；资源变为OCCUPIED占用
   */
  @Test
  void auditPass_FromPending_ShouldSuccessAndOccupyResource() {
    //准备mock
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    //预置资源 R001 AVAILABLE
    CampusResource res = new CampusResource();
    res.setId("R001");
    res.setStatus(ResourceStatus.AVAILABLE);
    mockResourceDao.saveAll(List.of(res));

    //预置待审核预约 PENDING
    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE001");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.PENDING);
    rec.setReserveStartTime(LocalDateTime.of(2026,12,10,8,0));
    rec.setReserveEndTime(LocalDateTime.of(2026,12,10,9,0));
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);

    Result<Void> result = service.auditPass("admin","RE001");

    assertTrue(result.isSuccess());

    //取出内存数据校验
    List<ReserveRecord> recordList = mockRecordDao.findAll();
    ReserveRecord after = recordList.get(0);
    assertEquals(ReserveStatus.PASS, after.getStatus());
    assertNotNull(after.getAuditTime()); //审核时间被赋值

    List<CampusResource> resourceList = mockResourceDao.findAll();
    CampusResource afterRes = resourceList.get(0);
    assertEquals(ResourceStatus.OCCUPIED, afterRes.getStatus()); //资源变为占用
  }

  /**
   * 测试2：PENDING → REJECT 审核驳回
   * 预期：状态REJECT；保存auditTime、rejectReason；资源状态不变
   */
  @Test
  void auditReject_FromPending_ShouldSaveRejectReason() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    CampusResource res = new CampusResource();
    res.setId("R001");
    res.setStatus(ResourceStatus.AVAILABLE);
    mockResourceDao.saveAll(List.of(res));

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE002");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.PENDING);
    rec.setReserveStartTime(LocalDateTime.of(2026,12,10,8,0));
    rec.setReserveEndTime(LocalDateTime.of(2026,12,10,9,0));
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);
    String reason = "时间冲突，场地被占用";
    Result<Void> result = service.auditReject("admin","RE002", reason);

    assertTrue(result.isSuccess());

    ReserveRecord after = mockRecordDao.findAll().get(0);
    assertEquals(ReserveStatus.REJECT, after.getStatus());
    assertNotNull(after.getAuditTime());
    assertEquals(reason, after.getRejectReason());

    //驳回，资源保持AVAILABLE
    CampusResource resource = mockResourceDao.findAll().get(0);
    assertEquals(ResourceStatus.AVAILABLE, resource.getStatus());
  }

  /**
   * 测试3：PASS状态的预约，再调用审核通过；非法流转，抛业务异常
   * 场景：已经通过的预约不能再次审核通过
   */
  @Test
  void auditPass_FromPass_ShouldThrowBusinessException() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE003");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.PASS); //已经通过
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);

    BusinessException ex = assertThrows(BusinessException.class, ()-> service.auditPass("admin","RE003"));
    assertTrue(ex.getMessage().contains("不允许执行该操作"));
  }

  /**
   * 测试4：PENDING → CANCEL 学生取消待审核预约，允许
   */
  @Test
  void cancelReserve_FromPending_ShouldCancelOk() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE004");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.PENDING);
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);
    Result<Void> res = service.cancelReserve("stu01","RE004");
    assertTrue(res.isSuccess());

    ReserveRecord after = mockRecordDao.findAll().get(0);
    assertEquals(ReserveStatus.CANCEL, after.getStatus());
  }

  /**
   * 测试5：PASS → CANCEL，取消已通过预约，资源释放 AVAILABLE
   */
  @Test
  void cancelReserve_FromPass_ReleaseResource() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    CampusResource res = new CampusResource();
    res.setId("R001");
    res.setStatus(ResourceStatus.OCCUPIED);
    mockResourceDao.saveAll(List.of(res));

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE005");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.PASS);
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);
    Result<Void> result = service.cancelReserve("stu01","RE005");
    assertTrue(result.isSuccess());

    ReserveRecord afterRec = mockRecordDao.findAll().get(0);
    assertEquals(ReserveStatus.CANCEL, afterRec.getStatus());

    //资源恢复可预约
    CampusResource afterRes = mockResourceDao.findAll().get(0);
    assertEquals(ResourceStatus.AVAILABLE, afterRes.getStatus());
  }

  /**
   * 测试6：REJECT状态不能取消预约；非法流转抛异常
   */
  @Test
  void cancelReserve_FromReject_ThrowException() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE006");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01");
    rec.setStatus(ReserveStatus.REJECT);
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);
    BusinessException ex = assertThrows(BusinessException.class, ()-> service.cancelReserve("stu01","RE006"));
    assertTrue(ex.getMessage().contains("不允许执行该操作"));
  }

  /**
   * 测试7：管理员查询待审核预约，只返回PENDING记录
   */
  @Test
  void queryPendingReserve_OnlyReturnPending() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    ReserveRecord r1 = new ReserveRecord();
    r1.setRecordId("RE007‑1");
    r1.setStatus(ReserveStatus.PENDING);

    ReserveRecord r2 = new ReserveRecord();
    r2.setRecordId("RE007‑2");
    r2.setStatus(ReserveStatus.PASS);

    ReserveRecord r3 = new ReserveRecord();
    r3.setRecordId("RE007‑3");
    r3.setStatus(ReserveStatus.REJECT);

    mockRecordDao.saveAll(List.of(r1,r2,r3));
    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);

    Result<List<ReserveRecord>> result = service.queryPendingReserve("admin");
    assertTrue(result.isSuccess());
    List<ReserveRecord> pendingList = result.getData();
    assertEquals(1, pendingList.size());
    assertEquals("RE007‑1", pendingList.get(0).getRecordId());
  }

  /**
   * 测试8：学生不能取消别人的预约，权限异常
   */
  @Test
  void cancelReserve_OtherUser_ThrowPermission() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    ReserveRecord rec = new ReserveRecord();
    rec.setRecordId("RE008");
    rec.setResourceId("R001");
    rec.setApplicantUsername("stu01"); //申请人stu01
    rec.setStatus(ReserveStatus.PENDING);
    mockRecordDao.saveAll(List.of(rec));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);
    // stu02去取消stu01的预约
    BusinessException ex = assertThrows(BusinessException.class, ()-> service.cancelReserve("stu02","RE008"));
    assertTrue(ex.getMessage().contains("无权取消他人预约"));
  }
}
