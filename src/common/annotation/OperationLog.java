package common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要自动记录操作日志的业务方法.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
  /**
   * 返回方法的操作描述.
   *
   * @return 方法的操作描述.
   */
  // 操作描述，例如："新增校园资源"、"提交预约申请"、"审核预约通过"
  String value();
}
// @Target(ElementType.METHOD)：仅标注在方法上
// @Retention(RetentionPolicy.RUNTIME)：运行时保留，支持反射读取注解信息
