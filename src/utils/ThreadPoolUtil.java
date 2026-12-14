package utils;

import java.util.concurrent.*;

/**
 * 任务17：自定义线程池工具类.
 */
public class ThreadPoolUtil {

  // 核心线程数：2，最大线程数：4
  // 队列容量：100，非核心线程空闲存活时间：10秒
  private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
      2,
      4,
      10L,
      TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(100),
      new ThreadFactory() {
        private int count = 1;
        @Override
        public Thread newThread(Runnable r) {
          return new Thread(r, "Async-Worker-" + (count++));
        }
      },
      // 拒绝策略：由调用线程执行（防止任务丢失）
      new ThreadPoolExecutor.CallerRunsPolicy()
  );

  private ThreadPoolUtil() {
  }

  /**
   * 提交异步任务（无返回值）
   */
  public static void execute(Runnable task) {
    EXECUTOR.execute(task);
  }

  /**
   * 提交异步任务（有返回值）
   */
  public static <T> Future<T> submit(Callable<T> task) {
    return EXECUTOR.submit(task);
  }
}