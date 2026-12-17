package io.github.jiangbyte.light.infrastructure.security.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 显式声明接口审计。类上声明模块，方法上声明类别、查询属性和摘要。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface AuditLog {

    String module() default "";

    String name() default "";

    boolean query() default false;

    boolean enabled() default true;

    /** 流式响应或需要真实结果数量时由接口显式提交，切面不重复记录。 */
    boolean manual() default false;

    Category category() default Category.OPERATION;

    String summary() default "";

    String failSummary() default "";

    enum Category {
        OPERATION,
        LOGIN,
        LOGOUT
    }
}
