package io.github.jiangbyte.light.infrastructure.mybatis.pagination;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.function.Function;

/**
 * 只转换当前页记录，原 Page 的总数、页码、大小和查询配置保持不变。
 */
public final class PageRecords {

    private PageRecords() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <S, R> Page<R> map(
            Page<S> source, Function<? super S, ? extends R> mapper) {
        return (Page<R>) (Page) source.convert(mapper);
    }
}
