import common.result.Result;
import dao.DaoFactory;
import dao.FileReserveRecordDao;
import entity.CampusResource;
import entity.ReserveRecord;
import enums.ResourceStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.ReserveRecordService;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConcurrencyTest {

  private ReserveRecordService service;
  private FileReserveRecordDao recordDao;

  @BeforeEach
  public void setUp() throws Exception {
    service = ReserveRecordService.getInstance();

    Field recordDaoField = ReserveRecordService.class.getDeclaredField("reserveRecordDao");
    recordDaoField.setAccessible(true);
    recordDao = (FileReserveRecordDao) recordDaoField.get(service);

    recordDao.findAll().clear();

    // 准备一个可用的资源
    DaoFactory.getResourceDao().findAll().clear();
    DaoFactory.getResourceDao().findAll().add(
        new CampusResource("R99", "测试高并发资源", "教室", ResourceStatus.AVAILABLE, "位置", "")
    );
  }

  @Test
  public void testConcurrentSubmit() throws InterruptedException {
    int threadCount = 20;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(1); // 发令枪
    CountDownLatch endGate = new CountDownLatch(threadCount); // 等待所有线程结束

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    LocalDateTime start = LocalDateTime.now().plusDays(1);
    LocalDateTime end = start.plusHours(2);

    for (int i = 0; i < threadCount; i++) {
      final int threadId = i;
      executor.execute(() -> {
        try {
          latch.await(); // 所有线程在这里等待，直到发令枪响
          // 同时去抢同一个时间段
          Result<ReserveRecord> res = service.submitApply("user_" + threadId, "R99", start, end, "并发测试");
          if (res.isSuccess()) {
            successCount.incrementAndGet();
          } else {
            failCount.incrementAndGet();
          }
        } catch (Exception e) {
          e.printStackTrace();
        } finally {
          endGate.countDown();
        }
      });
    }

    latch.countDown(); // 发令枪响，20个线程同时发起请求
    endGate.await();   // 等待所有线程执行完毕

    System.out.println("成功数量: " + successCount.get());
    System.out.println("失败数量: " + failCount.get());

    // 核心断言：在加锁的情况下，同一个时间段绝对只能有 1 个人预约成功！
    assertEquals(1, successCount.get(), "并发预约只能有1人成功");
    assertEquals(19, failCount.get(), "其余19人必须失败");

    executor.shutdown();
  }
}