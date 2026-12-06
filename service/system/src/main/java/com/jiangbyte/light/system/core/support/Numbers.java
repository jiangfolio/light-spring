package com.jiangbyte.light.system.core.support;

import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;
import java.util.List;

/** 数字字符串入参解析：出入站一律数字字符串，站内转数值类型。 */
public final class Numbers {

  private Numbers() {}

  /** 解析 int；空白返回默认值。 */
  public static int toInt(String raw, String field, int def) {
    if (StrUtil.isBlank(raw)) {
      return def;
    }
    try {
      return Integer.parseInt(raw.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  /** 解析 long；空白返回默认值。 */
  public static long toLong(String raw, String field, long def) {
    if (StrUtil.isBlank(raw)) {
      return def;
    }
    try {
      return Long.parseLong(raw.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  /** 解析必填 long（空串即非法）。 */
  public static long requireLong(String raw, String field) {
    if (StrUtil.isBlank(raw)) {
      throw BizException.badRequest(field + " 不能为空");
    }
    try {
      return Long.parseLong(raw.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  /** 批量 ID 入参解析：去重、非法即拒、上限 cap（防超大请求）。 */
  public static List<Long> parseIds(List<String> raw, int cap) {
    if (raw == null || raw.isEmpty()) {
      return List.of();
    }
    return raw.stream().map(item -> requireLong(item, "ids")).distinct().limit(cap).toList();
  }
}
