package system;

import system.common.Result;
import system.entity.CampusResource;
import system.service.ReserveRecordService;
import system.service.ResourceService;
import system.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;

/**
 * V5.0 并发预约测试类
 * 模拟 10 个用户同时预约同一资源，验证 synchronized 锁是否防止超卖/冲突
 */
public class ConcurrentTest {

    public static void main(String[] args) throws Exception {
        UserService userService = UserService.getInstance();
        ResourceService resourceService = ResourceService.getInstance();
        ReserveRecordService reserveService = ReserveRecordService.getInstance();

        // 1. 先注册 10 个测试学生账号（已存在则忽略）
        for (int i = 0; i < 10; i++) {
            try {
                userService.executeRegister("testUser" + i, "123456", "student");
            } catch (Exception ignored) {}
        }

        // 2. 新增一个测试资源，获取其 ID
        Result<Void> addRes = resourceService.addResource("并发测试资源",
                "教室", "测试楼", "测试用");
        List<CampusResource> resources = resourceService.displayAllResources().getData();
        String resourceId = resources.get(resources.size() - 1).getId();
        System.out.println("测试资源ID：" + resourceId + " | 新增结果：" + addRes.getMsg());

        // 3. 10 个线程同时预约同一个时间段
        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).
                withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);

        for (int i = 0; i < threadCount; i++) {
            final String username = "testUser" + i;
            pool.submit(() -> {
                try {
                    startLatch.await(); // 所有线程同时起跑
                    Result<Void> result = reserveService.submitReserve(
                            resourceId, username, start, end, "并发测试");
                    System.out.println(username + " 预约结果 -> " + result.getMsg());
                } catch (Exception e) {
                    System.out.println(username + " 异常 -> " + e.getMessage());
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // 发令枪
        endLatch.await();
        pool.shutdown();

        System.out.println("并发测试完成。");
    }
}