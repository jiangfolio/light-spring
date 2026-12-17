package io.github.jiangbyte.light.common.page;

import io.github.jiangbyte.light.common.exception.BizException;
import lombok.Data;

/**
 * 分页入参（站内数值；JSON/query 数字字符串由框架绑定）。
 */
@Data
public class PageParam {

    private Long page = 1L;
    private Long pageSize = 20L;

    /**
     * 页大小上限
     */
    private static final long MAX_PAGE_SIZE = 100;

    /**
     * 深分页上限（对齐 gozero paging.MaxPage）
     */
    private static final long MAX_PAGE = 10000;

    /**
     * 按契约解析页码与页大小（页大小上限 100）。
     */
    public static ResolvedPage of(Long page, Long pageSize) {
        PageParam query = new PageParam();
        query.setPage(page);
        query.setPageSize(pageSize);
        return query.resolve();
    }

    /**
     * 解析并校验页码、页大小（页大小上限 100）。
     */
    public ResolvedPage resolve() {
        // 1. 解析页码
        long pageNo = requirePositive(page, "page");
        if (pageNo < 1) {
            throw BizException.badRequest("page 无效");
        }
        // 深分页上限，禁止大 page 拖垮数据库
        if (pageNo > MAX_PAGE) {
            throw BizException.badRequest("页码超出上限");
        }
        // 2. 解析页大小并限制上限
        long size = requirePositive(pageSize, "page_size");
        if (size < 1) {
            throw BizException.badRequest("page_size 无效");
        }
        if (size > MAX_PAGE_SIZE) {
            throw BizException.badRequest("page_size 不能超过 " + MAX_PAGE_SIZE);
        }
        return new ResolvedPage(pageNo, size);
    }

    private long requirePositive(Long raw, String field) {
        if (raw == null) {
            throw BizException.badRequest(field + " 无效");
        }
        return raw;
    }

    public record ResolvedPage(long page, long pageSize) {
        public long offset() {
            return (page - 1) * pageSize;
        }
    }
}
