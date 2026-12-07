package io.github.jiangbyte.light.common.page;

import io.github.jiangbyte.light.common.exception.BizException;
import lombok.Data;

/** 分页入参（数字字符串，与契约一致）。 */
@Data
public class PageQuery {

  private String page = "1";
  private String pageSize = "20";

  /** 按契约解析页码与页大小（页大小上限 100）。 */
  public static ResolvedPage of(String page, String pageSize) {
    PageQuery query = new PageQuery();
    query.setPage(page);
    query.setPageSize(pageSize);
    return query.resolve();
  }

  /** 解析并校验页码、页大小（页大小上限 100）。 */
  public ResolvedPage resolve() {
    // 1. 解析页码
    long pageNo = parsePositive(page, "page");
    if (pageNo < 1) {
      throw BizException.badRequest("page 无效");
    }
    // 2. 解析页大小并限制上限
    long size = parsePositive(pageSize, "page_size");
    if (size < 1) {
      throw BizException.badRequest("page_size 无效");
    }
    if (size > 100) {
      throw BizException.badRequest("page_size 不能超过 100");
    }
    return new ResolvedPage(pageNo, size);
  }

  private long parsePositive(String raw, String field) {
    if (raw == null || raw.isBlank()) {
      throw BizException.badRequest(field + " 无效");
    }
    try {
      return Long.parseLong(raw.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  public record ResolvedPage(long page, long pageSize) {
    public long offset() {
      return (page - 1) * pageSize;
    }
  }
}
