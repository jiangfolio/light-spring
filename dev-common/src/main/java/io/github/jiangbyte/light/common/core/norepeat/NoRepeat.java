package io.github.jiangbyte.light.common.core.norepeat;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 写接口防重复提交：窗口内相同主体 + 路径 + 参数视为重复。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoRepeat {

    /**
     * 窗口秒数，默认 5 秒。
     */
    int interval() default 5;
}
