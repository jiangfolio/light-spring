package com.jiangbyte.light.system.core.support;

import com.jiangbyte.light.common.page.PageQuery;

/** 分页入参解析：page/page_size 数字字符串转 ResolvedPage。 */
public final class Pages {

  private Pages() {}

  /** 按契约解析页码与页大小（页大小上限 100）。 */
  public static PageQuery.ResolvedPage of(String page, String pageSize) {
    PageQuery query = new PageQuery();
    query.setPage(page);
    query.setPageSize(pageSize);
    return query.resolve();
  }
}
