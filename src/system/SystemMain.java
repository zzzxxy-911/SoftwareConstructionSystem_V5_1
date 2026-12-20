package system;

import system.common.util.ThreadPoolUtil;
import system.view.MainView;
import java.util.Scanner;

/**
 * V5.1 启动类（注册关闭钩子）
 */
public class SystemMain {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("正在关闭线程池，等待异步任务完成...");
            ThreadPoolUtil.shutdown();
        }));

        Scanner scanner = new Scanner(System.in);
        MainView.getInstance().startView(scanner);
        scanner.close();
    }
}