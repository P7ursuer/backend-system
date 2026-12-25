package com.backend.backend_system.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在 Controller 类或方法上，非 GET 请求自动记录。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OperLog {

    /** 模块标题，方法上未指定时取类上的配置 */
    String title() default "";

    /** 业务类型，为空时按请求方式推断（新增/修改/删除） */
    String businessType() default "";
}
