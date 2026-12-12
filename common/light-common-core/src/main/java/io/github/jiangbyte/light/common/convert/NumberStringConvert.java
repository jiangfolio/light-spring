package io.github.jiangbyte.light.common.convert;

import org.springframework.stereotype.Component;

/**
 * 出站数字 → 数字字符串（API 边界约定）；供 MapStruct {@code uses} 与业务手写复用。
 */
@Component
public class NumberStringConvert {

    /**
     * Long → 数字字符串；null 保持 null（避免 String.valueOf 产出 "null"）。
     */
    public String asString(Long value) {
        return value == null ? null : Long.toString(value);
    }

    /**
     * Integer → 数字字符串；null 保持 null。
     */
    public String asString(Integer value) {
        return value == null ? null : Integer.toString(value);
    }

    /**
     * int 基本类型 → 数字字符串。
     */
    public String asString(int value) {
        return Integer.toString(value);
    }

    /**
     * long 基本类型 → 数字字符串。
     */
    public String asString(long value) {
        return Long.toString(value);
    }
}
