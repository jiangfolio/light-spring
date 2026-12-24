package io.github.jiangbyte.light.common.core.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/**
 * 安全 IN / 分批工具：空集合不发查询，超过上限按批切开。列表查询走应用层分批合并；分页等必须单条 SQL 时用 OR 拼接多段 IN。
 */
public final class SafeIn {

    /**
     * IN 查询单批上限。
     */
    public static final int SIZE = 1000;

    private SafeIn() {
    }

    /**
     * 去重并去掉 null，保持首次出现顺序。
     */
    public static <T> List<T> distinct(Collection<T> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<T> set = new LinkedHashSet<>();
        for (T value : values) {
            if (value != null) {
                set.add(value);
            }
        }
        return new ArrayList<>(set);
    }

    /**
     * 按 {@link #SIZE} 切分；空输入返回空列表。拷贝分片，避免 subList 视图被后续改动。
     */
    public static <T> List<List<T>> chunks(Collection<T> values) {
        return chunks(values, SIZE);
    }

    /**
     * 按指定大小切分；size 非法时回落到 {@link #SIZE}。
     */
    public static <T> List<List<T>> chunks(Collection<T> values, int size) {
        // 1. 空集合直接返回，后续不得发 IN ()
        List<T> list = distinct(values);
        if (list.isEmpty()) {
            return List.of();
        }
        int batch = size <= 0 ? SIZE : size;
        // 2. 按批拷贝，边界无重叠无遗漏
        List<List<T>> out = new ArrayList<>((list.size() + batch - 1) / batch);
        for (int i = 0; i < list.size(); i += batch) {
            out.add(new ArrayList<>(list.subList(i, Math.min(i + batch, list.size()))));
        }
        return out;
    }

    /**
     * 分批查询后合并；空集合不回调。
     */
    public static <E, R> List<R> query(Collection<E> values, Function<List<E>, List<R>> loader) {
        // 1. 空 ID 直接空结果
        List<List<E>> parts = chunks(values);
        if (parts.isEmpty() || loader == null) {
            return new ArrayList<>();
        }
        // 2. 逐批查询并合并，保留各批命中行
        List<R> result = new ArrayList<>();
        for (List<E> chunk : parts) {
            List<R> rows = loader.apply(chunk);
            if (rows != null && !rows.isEmpty()) {
                result.addAll(rows);
            }
        }
        return result;
    }

    /**
     * 分批执行写操作；空集合直接返回。
     */
    public static <E> void forEach(Collection<E> values, Consumer<List<E>> consumer) {
        if (consumer == null) {
            return;
        }
        for (List<E> chunk : chunks(values)) {
            consumer.accept(chunk);
        }
    }

    /**
     * 分批计数后求和；空集合返回 0。
     */
    public static <E> long count(Collection<E> values, ToLongFunction<List<E>> counter) {
        if (counter == null) {
            return 0L;
        }
        long total = 0L;
        for (List<E> chunk : chunks(values)) {
            total += counter.applyAsLong(chunk);
        }
        return total;
    }

    /**
     * 给 wrapper 追加 IN。空集合写成恒假；单批直接 IN；超过上限拆成多段 IN 再用 OR 拼回同一条 SQL。
     */
    public static <T, V> void apply(
            LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Collection<V> values) {
        // 1. 入参不完整则不改条件
        if (wrapper == null || column == null) {
            return;
        }
        // 2. 去重后按上限切分
        List<List<V>> parts = chunks(values);
        if (parts.isEmpty()) {
            wrapper.apply("1 = 0");
            return;
        }
        // 3. 单批直接 IN
        if (parts.size() == 1) {
            wrapper.in(column, parts.get(0));
            return;
        }
        // 4. 多批用括号包住 OR IN，避免冲掉外层 AND
        wrapper.and(
                nested -> {
                    for (int i = 0; i < parts.size(); i++) {
                        if (i > 0) {
                            nested.or();
                        }
                        nested.in(column, parts.get(i));
                    }
                });
    }

    /**
     * 给 wrapper 追加 NOT IN。空集合不加条件；超过上限拆成多段 NOT IN 并用 AND 拼回（排除并集等价于各段都排除）。
     */
    public static <T, V> void applyNotIn(
            LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Collection<V> values) {
        // 1. 入参不完整或空集合则不加条件，避免发出 NOT IN ()
        if (wrapper == null || column == null) {
            return;
        }
        List<List<V>> parts = chunks(values);
        if (parts.isEmpty()) {
            return;
        }
        // 2. 单批直接 NOT IN
        if (parts.size() == 1) {
            wrapper.notIn(column, parts.get(0));
            return;
        }
        // 3. 多批 AND 拼接各段 NOT IN，避免冲掉外层条件
        wrapper.and(
                nested -> {
                    for (List<V> part : parts) {
                        nested.notIn(column, part);
                    }
                });
    }
}
