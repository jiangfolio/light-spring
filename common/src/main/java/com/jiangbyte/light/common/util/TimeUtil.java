package com.jiangbyte.light.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 出站时间格式化：统一 yyyy-MM-dd HH:mm:ss，空值返回空串。 */
public final class TimeUtil {

  public static final DateTimeFormatter STD = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private TimeUtil() {}

  /** 格式化出站时间；null 安全。 */
  public static String format(LocalDateTime time) {
    return time == null ? "" : STD.format(time);
  }
}
