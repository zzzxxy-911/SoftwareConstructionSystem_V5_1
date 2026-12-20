package system.common;

import system.common.annotation.OperationLog;
import system.common.util.ObjectReflectUtil;
import system.dao.DaoFactory;
import system.dao.OperationLogDao;
import system.entity.OperationLogRecord;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 日志切面类（V4.3 使用 ObjectReflectUtil 完成参数/结果序列化）
 */
public class LogAspect {

    @SuppressWarnings("unchecked")
    public static <T> Result<T> invoke(Object target, String methodName, String currentUser, Object... args) {
        OperationLogDao logDao = DaoFactory.getOperationLogDao();
        Result<T> result = null;
        String exceptionMsg = "";
        OperationLog annotation = null;

        try {
            Method method = findMethod(target.getClass(), methodName, args);
            if (method == null){
                throw new RuntimeException("找不到方法：" + methodName);
            }

            annotation = method.getAnnotation(OperationLog.class);
            if (annotation == null) {
                return (Result<T>) method.invoke(target, args);
            }

            result = (Result<T>) method.invoke(target, args);
        } catch (Throwable e) {
            Throwable real = e.getCause() != null ? e.getCause() : e;
            exceptionMsg = real.getMessage() == null ? real.toString() : real.getMessage();
            result = Result.fail(exceptionMsg);
        } finally {
            if (annotation != null) {
                String logId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String methodFullName = target.getClass().getName() + "." + methodName;

                // V4.3 核心改造：使用反射工具序列化参数数组
                StringBuilder paramsSb = new StringBuilder("[");
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) {
                        paramsSb.append(", ");
                    }
                    paramsSb.append(ObjectReflectUtil.objectToString(args[i]));
                }
                paramsSb.append("]");
                String paramsStr = paramsSb.toString();

                // V4.3 核心改造：反射序列化 Result
                String resultInfo = result == null ? ""
                        : ObjectReflectUtil.objectToString(result);

                OperationLogRecord record = new OperationLogRecord(
                        logId, currentUser == null ? "未登录" : currentUser, LocalDateTime.now(),
                        methodFullName, annotation.value(), paramsStr, resultInfo, exceptionMsg
                );
                logDao.appendLog(record);
            }
        }
        return result;
    }

    private static Method findMethod(Class<?> clazz, String methodName, Object[] args) {
        for (Method m : clazz.getMethods()) {
            if (!m.getName().equals(methodName)) {
                continue;
            }
            Class<?>[] paramTypes = m.getParameterTypes();
            if (paramTypes.length != args.length) {
                continue;
            }
            boolean match = true;
            for (int i = 0; i < paramTypes.length; i++) {
                if (args[i] != null && !paramTypes[i].isAssignableFrom(args[i].getClass())) {
                    if (!(args[i] instanceof Number && (paramTypes[i] == int.class
                            || paramTypes[i] == long.class || paramTypes[i] == double.class))) {
                        match = false; break;
                    }
                }
            }
            if (match) {
                return m;
            }
        }
        return null;
    }
}