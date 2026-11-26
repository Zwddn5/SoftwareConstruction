package service;

import dao.MockReserveRecordDao;
import dao.MockResourceDao;
import entity.CampusResource;
import entity.ReserveRecord;
import entity.ReserveStatus;
import entity.ResourceStatus;
import org.junit.jupiter.api.Test;
import result.Result;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReserveRecordServiceTest {

  @Test
  void submitApply_TimeConflict_ShouldFail() {
    // 1. 构造Mock Dao（内存集合，不读写文件）
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    // 向Mock资源库存入可用资源 R001
    CampusResource resource = new CampusResource();
    resource.setId("R001");
    resource.setStatus(ResourceStatus.AVAILABLE);
    mockResourceDao.saveAll(List.of(resource));

    // 预先存入【PASS已通过】预约，只有PASS才会触发冲突校验！！
    ReserveRecord oldRecord = new ReserveRecord();
    oldRecord.setRecordId("RE000001");
    oldRecord.setResourceId("R001");
    oldRecord.setApplicantUsername("stu01");
    oldRecord.setStatus(ReserveStatus.PASS);
    oldRecord.setReserveStartTime(LocalDateTime.of(2026,11,27,8,0));
    oldRecord.setReserveEndTime(LocalDateTime.of(2026,11,27,9,0));
    mockRecordDao.saveAll(List.of(oldRecord));

    // 2. 外部注入Mock，创建service
    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);

    // 3. stu02提交重叠时间段预约 8:30‑9:30，预期返回失败Result
    LocalDateTime newStart = LocalDateTime.of(2026,11,27,8,30);
    LocalDateTime newEnd = LocalDateTime.of(2026,11,27,9,30);
    Result<ReserveRecord> result = service.submitApply("stu02", "R001", newStart, newEnd, "冲突场景测试");

    // ✅ 不是抛异常！判断返回结果isSuccess为false
    assertFalse(result.isSuccess());
    assertTrue(result.getMsg().contains("预约时间段与已通过预约发生冲突"));
  }

  @Test
  void submitApply_Success() {
    MockReserveRecordDao mockRecordDao = new MockReserveRecordDao();
    MockResourceDao mockResourceDao = new MockResourceDao();

    // 存入可用资源R002
    CampusResource resource = new CampusResource();
    resource.setId("R002");
    resource.setStatus(ResourceStatus.AVAILABLE);
    mockResourceDao.saveAll(List.of(resource));

    ReserveRecordService service = new ReserveRecordService(mockRecordDao, mockResourceDao);

    LocalDateTime start = LocalDateTime.of(2027,1,10,10,0);
    LocalDateTime end = LocalDateTime.of(2027,1,10,11,0);
    Result<ReserveRecord> result = service.submitApply("stu02", "R002", start, end, "正常预约测试");

    assertTrue(result.isSuccess());
    assertNotNull(result.getData());
    assertEquals(ReserveStatus.PENDING, result.getData().getStatus());
  }
}
