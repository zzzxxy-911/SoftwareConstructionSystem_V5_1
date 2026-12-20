package system.dao;

import system.common.util.ThreadPoolUtil;
import system.entity.OperationLogRecord;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OperationLogDao {
    private static final OperationLogDao INSTANCE = new OperationLogDao();
    private OperationLogDao() {}
    public static OperationLogDao getInstance() {
        return INSTANCE;
    }

    private static final String FILE_PATH = "operation_log.txt";
    private final List<OperationLogRecord> memoryList = new ArrayList<>();

    public synchronized void loadLogs() {
        memoryList.clear();
        File f = new File(FILE_PATH);
        if (!f.exists()){
            return;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] d = line.split(",", -1);
                if (d.length >= 8) {
                    memoryList.add(new OperationLogRecord(
                            d[0], d[1], LocalDateTime.parse(d[2]), d[3], d[4], d[5], d[6], d[7]
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("加载日志失败：" + e.getMessage());
        }
    }

    /**
     * V5.0 改造：内存同步添加，文件写入异步执行
     */
    public void appendLog(OperationLogRecord record) {
        synchronized (memoryList) {
            memoryList.add(record);
        }
        // 异步写文件，不阻塞主流程
        ThreadPoolUtil.executeTask(() -> {
            synchronized (OperationLogDao.class) {
                try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
                    w.write(record.getLogId() + "," + record.getUsername() + ","
                            + record.getOperateTime() + "," + record.getMethodFullName() + ","
                            + record.getOperationDesc() + "," + record.getParams() + ","
                            + record.getResultInfo() + "," + record.getExceptionMsg());
                    w.newLine();
                } catch (IOException e) {
                    System.out.println("异步写入日志失败：" + e.getMessage());
                }
            }
        });
    }

    public List<OperationLogRecord> getMemoryLogs() {
        synchronized (memoryList) {
            return new ArrayList<>(memoryList);
        }
    }
}