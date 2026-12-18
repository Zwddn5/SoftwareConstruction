package utils;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

/**
 * 通用对象反射工具类.
 */
public final class ObjectReflectUtil {

  /**
   * 私有构造.
   */
  private ObjectReflectUtil() {
  }

  /**
   * 对象转字符串，反射读取字段，空对象正常处理.
   *
   * @param obj 目标对象，可为 null.
   * @return 可读字符串，obj 为 null 时返回 "".
   */
  public static String objectToString(Object obj) {
    if (obj == null) {
      return "";
    }
    try {
      return doToString(obj);
    } catch (Exception e) {
      // 安全降级：反射失败不中断业务流程
      return String.valueOf(obj);
    }
  }

  /**
   * 对象转字符串，反射读取字段，空对象正常处理.
   *
   * @param obj 目标对象，可为 null.
   * @return 可读字符串，obj 为 null 时返回 "".
   * @throws Exception 反射失败时抛出.
   */
  private static String doToString(Object obj) throws Exception {
    if (obj == null) {
      return "null";
    }
    if (isSimpleValue(obj)) {
      return String.valueOf(obj);
    }
    // 处理数组（例如 LogAspect 传入的 Object[] args）
    if (obj.getClass().isArray()) {
      int len = Array.getLength(obj);
      StringBuilder sb = new StringBuilder("[");
      for (int i = 0; i < len; i++) {
        if (i > 0) {
          sb.append(", ");
        }
        sb.append(objectToString(Array.get(obj, i)));
      }
      return sb.append(']').toString();
    }
    // 处理 Collection（例如 List<CampusResource>）
    if (obj instanceof Collection) {
      StringBuilder sb = new StringBuilder("[");
      boolean first = true;
      for (Object item : (Collection<?>) obj) {
        if (!first) {
          sb.append(", ");
        }
        first = false;
        sb.append(objectToString(item));
      }
      return sb.append(']').toString();
    }
    // 处理 Map（例如统计报表的 Map）
    if (obj instanceof Map) {
      StringBuilder sb = new StringBuilder("{");
      boolean first = true;
      for (Map.Entry<?, ?> entry : ((Map<?, ?>) obj).entrySet()) {
        if (!first) {
          sb.append(", ");
        }
        first = false;
        sb.append(objectToString(entry.getKey()))
            .append('=')
            .append(objectToString(entry.getValue()));
      }
      return sb.append('}').toString();
    }

    // 处理普通实体类
    StringBuilder sb = new StringBuilder(obj.getClass().getSimpleName()).append('{');
    boolean first = true;
    for (Field field : obj.getClass().getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers())) {
        continue;
      }
      Method getter = findGetter(obj.getClass(), field);
      if (getter == null) {
        continue;
      }
      Object value = getter.invoke(obj);
      if (!first) {
        sb.append(", ");
      }
      first = false;
      sb.append(field.getName()).append('=');
      // bug修复:敏感字段脱敏：password 等一律输出掩码，防止随日志外泄
      if (isSensitiveField(field.getName())) {
        sb.append(value == null ? "null" : "******");
      } else if (value == null) {
        sb.append("null");
      } else if (isSimpleValue(value)) {
        sb.append(value);
      } else {
        sb.append(objectToString(value));
      }
    }
    return sb.append('}').toString();
  }

  /**
   * 属性拷贝：source 的 getter → target 的同名同类型 setter.
   * 同名同类型字段自动拷贝，类型不匹配自动跳过不报错.
   *
   * @param source    源对象.
   * @param targetCls 目标类.
   * @param <T>       目标类型.
   * @return 目标实例；source/targetCls 为空或无法实例化时返回 null.
   */
  public static <T> T copyProperties(Object source, Class<T> targetCls) {
    if (source == null || targetCls == null) {
      return null;
    }
    T target;
    try {
      java.lang.reflect.Constructor<T> constructor = targetCls.getDeclaredConstructor();
      constructor.setAccessible(true);
      target = constructor.newInstance();
    } catch (Exception e) {
      return null;
    }
    for (Field srcField : source.getClass().getDeclaredFields()) {
      if (Modifier.isStatic(srcField.getModifiers())) {
        continue;
      }
      Method getter = findGetter(source.getClass(), srcField);
      if (getter == null) {
        continue;
      }
      Field dstField;
      try {
        dstField = targetCls.getDeclaredField(srcField.getName());
      } catch (NoSuchFieldException e) {
        continue;
      }
      if (!dstField.getType().isAssignableFrom(srcField.getType())) {
        continue;
      }
      String cap = Character.toUpperCase(dstField.getName().charAt(0)) + dstField.getName().substring(1);
      Method setter;
      try {
        setter = targetCls.getMethod("set" + cap, dstField.getType());
        setter.setAccessible(true); // 强制允许访问
      } catch (NoSuchMethodException e) {
        continue;
      }

      try {
        setter.invoke(target, getter.invoke(source));
      } catch (Exception ignore) {
        // 赋值失败仅跳过
      }
    }
    return target;
  }

  /**
   * 判断对象所有成员字段是否全部为 null.
   *
   * @param obj 目标对象.
   * @return obj 为 null 或无任何非空字段时返回 true.
   */
  public static boolean isAllFieldNull(Object obj) {
    if (obj == null) {
      return true;
    }
    for (Field field : obj.getClass().getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers())) {
        continue;
      }
      Object value;
      try {
        Method getter = findGetter(obj.getClass(), field);
        if (getter != null) {
          value = getter.invoke(obj);
        } else {
          field.setAccessible(true);
          value = field.get(obj);
        }
      } catch (Exception ignore) {
        continue;
      }
      if (value != null) {
        return false;
      }
    }
    return true;
  }

  /**
   * [修复P1] 判断字段是否敏感，需要脱敏.
   *
   * @param fieldName 字段名.
   * @return 命中敏感词返回 true.
   */
  private static boolean isSensitiveField(String fieldName) {
    if (fieldName == null) {
      return false;
    }
    String lower = fieldName.toLowerCase();
    return lower.contains("password") || lower.contains("pwd") || lower.contains("secret");
  }

  /** 直接 toString 即可的简单类型：String、数字、布尔、枚举、Date、LocalDateTime 等. */
  private static boolean isSimpleValue(Object obj) {
    return obj instanceof CharSequence
        || obj instanceof Number
        || obj instanceof Boolean
        || obj instanceof Enum
        || obj instanceof java.util.Date
        || obj instanceof java.time.temporal.TemporalAccessor;
  }

  /**
   * 按字段名查找 getter：优先 getXxx，boolean 字段兼容 isXxx.
   * Result.success（boolean）的 getter 是 isSuccess()，这里必须兼容.
   */
  private static Method findGetter(Class<?> clazz, Field field) {
    String cap = Character.toUpperCase(field.getName().charAt(0)) + field.getName().substring(1);
    try {
      Method getter = clazz.getMethod("get" + cap);
      getter.setAccessible(true); // 强制允许访问
      return getter;
    } catch (NoSuchMethodException ignore) {}

    if (field.getType() == boolean.class || field.getType() == Boolean.class) {
      try {
        Method getter = clazz.getMethod("is" + cap);
        getter.setAccessible(true); // 强制允许访问
        return getter;
      } catch (NoSuchMethodException ignore) {}
    }
    return null;
  }
}