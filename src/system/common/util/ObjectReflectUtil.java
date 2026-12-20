package system.common.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * 通用对象反射工具类（纯 JDK 反射）
 * 职责：对象转字符串、属性拷贝、字段判空
 */
@SuppressWarnings("unused")
public class ObjectReflectUtil {

    // 私有构造，禁止实例化
    private ObjectReflectUtil() {}

    /**
     * 方法1：反射遍历所有字段，拼接可读字符串
     * @param obj 任意对象
     * @return 序列化字符串；obj为null返回""
     */
    public static String objectToString(Object obj) {
        if (obj == null) {
            return "";
        }
        if (obj instanceof String || obj instanceof Number
                || obj instanceof Boolean || obj.getClass().isEnum()) {
            return obj.toString();
        }
        StringBuilder sb = new StringBuilder();
        sb.append(obj.getClass().getSimpleName()).append("{");
        try {
            Field[] fields = obj.getClass().getDeclaredFields();
            boolean first = true;
            for (Field field : fields) {
                // 跳过静态字段
                if (Modifier.isStatic(field.getModifiers())){
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(obj);
                if (!first) {
                    sb.append(", ");
                }
                first = false;
                sb.append(field.getName()).append("=")
                        .append(value == null ? "null" : value.toString());
            }
        } catch (Exception e) {
            // 反射失败安全降级为默认 toString
            return obj.toString();
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * 方法2：通用对象属性拷贝（同名同类型字段自动复制）
     */
    public static <T> T copyProperties(Object source, Class<T> targetCls) {
        if (source == null || targetCls == null){
            return null;
        }
        try {
            T target = targetCls.getDeclaredConstructor().newInstance();
            Field[] sourceFields = source.getClass().getDeclaredFields();
            Field[] targetFields = targetCls.getDeclaredFields();
            for (Field sf : sourceFields) {
                if (Modifier.isStatic(sf.getModifiers())){
                    continue;
                }
                sf.setAccessible(true);
                for (Field tf : targetFields) {
                    if (Modifier.isStatic(tf.getModifiers())){
                        continue;
                    }
                    if (sf.getName().equals(tf.getName())
                            && tf.getType().isAssignableFrom(sf.getType())) {
                        tf.setAccessible(true);
                        tf.set(target, sf.get(source));
                        break;
                    }
                }
            }
            return target;
        } catch (Exception e) {
            // 反射失败返回 null，不中断业务
            return null;
        }
    }

    /**
     * 方法3：判断对象所有常规字段是否全部为 null
     */
    public static boolean isAllFieldNull(Object obj) {
        if (obj == null) return true;
        try {
            Field[] fields = obj.getClass().getDeclaredFields();
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                if (field.get(obj) != null) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}