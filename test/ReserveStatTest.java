import common.result.Result;
import dao.DaoFactory;
import dao.ReserveRecordDao;
import dao.ResourceDao;
import entity.CampusResource;
import entity.ReserveRecord;
import entity.ResourceStatDTO;
import enums.ReserveStatus;
import enums.ResourceStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.ReserveRecordService;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 统计报表模块单元测试.
 */
public class ReserveStatTest {

  private ReserveRecordService service;
  private ReserveRecordDao recordDao;
  private ResourceDao resourceDao;

  @BeforeEach
  public void setUp() throws Exception {
    service = ReserveRecordService.getInstance();

    // 1. 通过反射，拿到 ReserveRecordService 内部持有的 dao 实例
    Field recordDaoField = ReserveRecordService.class.getDeclaredField("reserveRecordDao");
    recordDaoField.setAccessible(true);
    recordDao = (ReserveRecordDao) recordDaoField.get(service);

    // 2. 获取 ResourceDao 单例
    resourceDao = DaoFactory.getResourceDao();

    // 3. 清空内存中的数据 (不调 saveAll，所以不会覆盖真实的 txt 文件)
    recordDao.findAll().clear();
    resourceDao.findAll().clear();

    // ================= 准备假数据 =================
    // 准备2个资源
    CampusResource r1 = new CampusResource("R01", "一号教室", "教室", ResourceStatus.AVAILABLE, "1楼", "");
    CampusResource r2 = new CampusResource("R02", "二号教室", "教室", ResourceStatus.AVAILABLE, "2楼", "");
    resourceDao.findAll().add(r1);
    resourceDao.findAll().add(r2);

    LocalDateTime now = LocalDateTime.now();
    // 准备5条预约记录：
    // R01: 1通过, 1驳回, 1取消 (通过率 1/3 ≈ 0.333)
    // R02: 2通过 (通过率 2/2 = 1.0)
    // userA: 总共3条, 2通过
    // userB: 总共2条, 0通过, 1驳回
    recordDao.findAll().add(new ReserveRecord("1", "R01", "userA", now, now, now, ReserveStatus.PASS, "", null, null));
    recordDao.findAll().add(new ReserveRecord("2", "R01", "userB", now, now, now, ReserveStatus.REJECT, "", null, null));
    recordDao.findAll().add(new ReserveRecord("3", "R01", "userA", now, now, now, ReserveStatus.CANCEL, "", null, null));

    recordDao.findAll().add(new ReserveRecord("4", "R02", "userA", now, now, now, ReserveStatus.PASS, "", null, null));
    recordDao.findAll().add(new ReserveRecord("5", "R02", "userB", now, now, now, ReserveStatus.PASS, "", null, null));
  }

  @AfterEach
  public void tearDown() {
    // 测试完毕后清理内存假数据，防止影响其他测试
    recordDao.findAll().clear();
    resourceDao.findAll().clear();
  }

  /**
   * 测试 1：按资源分组统计 (statByResource)
   */
  @Test
  public void testStatByResource() {
    Result<List<ResourceStatDTO>> result = service.statByResource();
    assertTrue(result.isSuccess());

    List<ResourceStatDTO> list = result.getData();
    assertEquals(2, list.size(), "应该有2个资源的统计数据");

    // 因为代码里是按通过率降序排的，R02(100%) 应该排在第一位
    ResourceStatDTO top1 = list.get(0);
    assertEquals("R02", top1.getResourceId());
    assertEquals(2, top1.getTotalApplyCount());
    assertEquals(2, top1.getPassCount());
    assertEquals(1.0, top1.getPassRate(), 0.01, "R02 通过率应为 1.0");

    // R01 排在第二位
    ResourceStatDTO top2 = list.get(1);
    assertEquals("R01", top2.getResourceId());
    assertEquals(3, top2.getTotalApplyCount());
    assertEquals(1, top2.getPassCount());
    assertEquals(1.0 / 3.0, top2.getPassRate(), 0.01, "R01 通过率应为 0.333");
  }

  /**
   * 测试 2：热门资源 Top N 排行 (statHotResourceTopN)
   */
  @Test
  public void testStatHotResourceTopN() {
    // 获取前 1 名 (按通过次数排序，R02 通过2次，R01 通过1次)
    Result<List<ResourceStatDTO>> result = service.statHotResourceTopN(1);
    assertTrue(result.isSuccess());

    List<ResourceStatDTO> list = result.getData();
    assertEquals(1, list.size(), "限制Top1只能返回1条数据");
    assertEquals("R02", list.get(0).getResourceId(), "R02 应该排在热门第一");
    assertEquals(2, list.get(0).getPassCount());

    // 校验非法参数
    Result<List<ResourceStatDTO>> failResult = service.statHotResourceTopN(0);
    assertFalse(failResult.isSuccess(), "TopN 参数<=0 应该返回失败");
  }

  /**
   * 测试 3：按用户统计 (statByUser)
   */
  @Test
  public void testStatByUser() {
    Result<Map<String, long[]>> result = service.statByUser();
    assertTrue(result.isSuccess());

    Map<String, long[]> map = result.getData();
    assertEquals(2, map.size(), "应该有2个用户的统计数据");

    // userA: 总共3条，2条PASS
    long[] userA = map.get("userA");
    assertNotNull(userA);
    assertEquals(3, userA[0], "userA 总预约数错误");
    assertEquals(2, userA[1], "userA 通过数错误");

    // userB: 总共2条，0条PASS
    long[] userB = map.get("userB");
    assertNotNull(userB);
    assertEquals(2, userB[0], "userB 总预约数错误");
    assertEquals(1, userB[1], "userB 通过数错误");
  }

  /**
   * 测试 4：全局状态汇总 (statGlobalStatus)
   */
  @Test
  public void testStatGlobalStatus() {
    Result<Map<ReserveStatus, Long>> result = service.statGlobalStatus();
    assertTrue(result.isSuccess());

    Map<ReserveStatus, Long> map = result.getData();
    // 假数据中：PASS 3条，REJECT 1条，CANCEL 1条，没有PENDING
    assertEquals(3L, map.get(ReserveStatus.PASS));
    assertEquals(1L, map.get(ReserveStatus.REJECT));
    assertEquals(1L, map.get(ReserveStatus.CANCEL));
    assertFalse(map.containsKey(ReserveStatus.PENDING), "假数据中不应有 PENDING 记录");
  }
}