package com.jiangbyte.light.system.core.support;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 日期与字符串互转（对外统一 yyyy-MM-dd HH:mm:ss）。 */
public final class DateText {

  private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private DateText() {}

  /** LocalDateTime 转文案；null 返回空串。 */
  public static String format(LocalDateTime time) {
    return time == null ? "" : time.format(FMT);
  }

  /** 文案转 LocalDateTime；空白返回 null。 */
  public static LocalDateTime parse(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    return LocalDateTime.parse(raw.trim(), FMT);
  }
}
