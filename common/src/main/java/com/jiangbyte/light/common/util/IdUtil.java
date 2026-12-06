package com.jiangbyte.light.common.util;

import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;

/** ID 字符串与 Long 互转。 */
public final class IdUtil {

  private IdUtil() {}

  public static long requireLong(String id, String field) {
    if (StrUtil.isBlank(id)) {
      throw BizException.badRequest(field + " 不能为空");
    }
    try {
      long value = Long.parseLong(id.trim());
      if (value < 0) {
        throw BizException.badRequest(field + " 无效");
      }
      return value;
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  public static String toStr(Long id) {
    return id == null ? null : String.valueOf(id);
  }

  /** 解析必填整型（入参为数字字符串），非法直接拒绝。 */
  public static int requireInt(String value, String field) {
    if (StrUtil.isBlank(value)) {
      throw BizException.badRequest(field + " 不能为空");
    }
    try {
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  /** 解析可选整型：空值回落默认值，非空但非法直接拒绝。 */
  public static int optionalInt(String value, String field, int defaultValue) {
    if (StrUtil.isBlank(value)) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }
}
