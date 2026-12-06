package com.jiangbyte.light.common.storage;

import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** 上传文件类型校验（对齐 gozero storage.ValidateUploadFileType）。 */
public final class FileTypeValidator {

  private static final Set<String> DENIED_CONTENT_TYPES =
      Set.of(
          "text/html",
          "application/xhtml+xml",
          "application/javascript",
          "text/javascript",
          "application/x-javascript",
          "image/svg+xml");

  private static final Set<String> DENIED_EXTS =
      Set.of("html", "htm", "shtml", "xhtml", "js", "mjs", "cjs", "svg", "svgz");

  private FileTypeValidator() {}

  /** 校验原始文件名与 Content-Type。 */
  public static void validateUpload(String originalName, String contentType, String allowedCfg) {
    // 1. Content-Type 必填且非危险 MIME
    String ct = StrUtil.blankToDefault(contentType, "").trim().toLowerCase(Locale.ROOT);
    int semi = ct.indexOf(';');
    if (semi >= 0) {
      ct = ct.substring(0, semi).trim();
    }
    if (StrUtil.isBlank(ct)) {
      throw BizException.badRequest("缺少 Content-Type");
    }
    if (DENIED_CONTENT_TYPES.contains(ct)) {
      throw BizException.badRequest("不允许的文件 Content-Type");
    }
    // 2. 扩展名：危险一律拒绝；其余走白名单（* 仍拦危险扩展名）
    String ext = extOfFilename(originalName);
    if (StrUtil.isBlank(ext)) {
      throw BizException.badRequest("文件缺少扩展名");
    }
    if (DENIED_EXTS.contains(ext)) {
      throw BizException.badRequest("不允许上传该文件类型");
    }
    ParsedAllow allow = parseAllowed(allowedCfg);
    if (!allow.allowAll && !allow.set.contains(ext)) {
      throw BizException.badRequest("不允许上传该文件类型");
    }
  }

  /** 取清洗后的扩展名（小写、无点）。 */
  public static String extOfFilename(String name) {
    String base = StrUtil.blankToDefault(name, "").trim();
    int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
    if (slash >= 0) {
      base = base.substring(slash + 1);
    }
    int dot = base.lastIndexOf('.');
    if (dot < 0 || dot == base.length() - 1) {
      return "";
    }
    return normalizeExt(base.substring(dot + 1));
  }

  private static ParsedAllow parseAllowed(String raw) {
    String text = StrUtil.blankToDefault(raw, StorageKeys.DEFAULT_ALLOWED_EXTENSIONS).trim();
    if (StrUtil.isBlank(text)) {
      text = StorageKeys.DEFAULT_ALLOWED_EXTENSIONS;
    }
    Set<String> set = new HashSet<>();
    for (String part : text.split("[,;\\s]+")) {
      String ext = normalizeExt(part);
      if (ext.isEmpty()) {
        continue;
      }
      if ("*".equals(ext)) {
        return new ParsedAllow(true, Set.of());
      }
      set.add(ext);
    }
    if (set.isEmpty()) {
      set =
          Arrays.stream(StorageKeys.DEFAULT_ALLOWED_EXTENSIONS.split(","))
              .map(FileTypeValidator::normalizeExt)
              .filter(StrUtil::isNotBlank)
              .collect(Collectors.toSet());
    }
    return new ParsedAllow(false, set);
  }

  private static String normalizeExt(String s) {
    String ext = StrUtil.blankToDefault(s, "").trim().toLowerCase(Locale.ROOT);
    if (ext.startsWith(".")) {
      ext = ext.substring(1);
    }
    return ext;
  }

  private record ParsedAllow(boolean allowAll, Set<String> set) {}
}
