package system.common.util;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自定义线程池工具类（纯 JDK）
 * 职责：全局统一线程池，执行异步日志与异步统计
 */
@SuppressWarnings("unused")
public class ThreadPoolUtil {

    private static final int CORE_POOL_SIZE = 4;
    private static final int MAX_POOL_SIZE = 8;
    private static final long KEEP_ALIVE_TIME = 60L;

    // 自定义线程工厂（给线程起名，方便调试）
    private static final ThreadFactory THREAD_FACTORY = new ThreadFactory() {
        private final AtomicInteger count = new AtomicInteger(1);
        @Override
        public Thread newThread(Runnable r) {
            return new Thread(r, "SystemPool-Thread-" + count.getAndIncrement());
        }
    };

    // 全局唯一线程池
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_TIME,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(100),
            THREAD_FACTORY,
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    private ThreadPoolUtil() {}

    /** 提交异步任务（无返回值） */
    public static void executeTask(Runnable task) {
        EXECUTOR.execute(task);
    }

    /** 提交异步任务（有返回值） */
    public static <T> Future<T> submitTask(Callable<T> task) {
        return EXECUTOR.submit(task);
    }

    /** 关闭线程池（可选，程序退出时用） */
    public static void shutdownPool() {
        if (!EXECUTOR.isShutdown()) {
            EXECUTOR.shutdown();
        }
    }
}