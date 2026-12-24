package io.github.jiangbyte.light.common.core.util.concurrent;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 线程复用入口：内置 common/io 共享池，并支持按参数创建/注册自定义池（纯代码配置，不读 yaml）。
 */
public final class ThreadPools {

    private static final RejectedExecutionHandler CALLER_RUNS =
            new ThreadPoolExecutor.CallerRunsPolicy();

    private static final Map<String, ExecutorService> REGISTRY = new ConcurrentHashMap<>();

    private static final ExecutorService COMMON =
            createAndRegister(
                    "light-common",
                    Math.max(2, Runtime.getRuntime().availableProcessors()),
                    Math.max(4, Runtime.getRuntime().availableProcessors() * 2),
                    1024,
                    60L);

    private static final ExecutorService IO =
            createAndRegister(
                    "light-io",
                    Math.max(8, Runtime.getRuntime().availableProcessors() * 2),
                    Math.max(32, Runtime.getRuntime().availableProcessors() * 4),
                    2048,
                    60L);

    static {
        Runtime.getRuntime()
                .addShutdownHook(new Thread(ThreadPools::shutdownAll, "light-thread-shutdown"));
    }

    private ThreadPools() {
    }

    /**
     * CPU 密集 / 短任务共享池。
     */
    public static ExecutorService common() {
        return COMMON;
    }

    /**
     * 阻塞 IO / 远程调用共享池。
     */
    public static ExecutorService io() {
        return IO;
    }

    /**
     * 按名称取已注册池；不存在返回 null。
     */
    public static ExecutorService get(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return REGISTRY.get(name);
    }

    /**
     * 创建有界线程池并注册；同名已存在则抛错。
     *
     * @param name          池名（亦作线程名前缀）
     * @param coreSize      核心线程数
     * @param maxSize       最大线程数
     * @param queueCapacity 有界队列容量
     */
    public static ExecutorService create(String name, int coreSize, int maxSize, int queueCapacity) {
        return create(name, coreSize, maxSize, queueCapacity, 60L);
    }

    /**
     * 创建有界线程池并注册（可指定 keepAlive 秒）。
     */
    public static ExecutorService create(
            String name, int coreSize, int maxSize, int queueCapacity, long keepAliveSeconds) {
        Objects.requireNonNull(name, "name");
        if (REGISTRY.containsKey(name)) {
            throw new IllegalStateException("线程池已存在: " + name);
        }
        return createAndRegister(name, coreSize, maxSize, queueCapacity, keepAliveSeconds);
    }

    /**
     * 注册外部 ExecutorService；同名已存在则抛错。
     */
    public static void register(String name, ExecutorService executor) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(executor, "executor");
        ExecutorService prev = REGISTRY.putIfAbsent(name, executor);
        if (prev != null) {
            throw new IllegalStateException("线程池已存在: " + name);
        }
    }

    public static void execute(Runnable task) {
        COMMON.execute(task);
    }

    public static void executeIo(Runnable task) {
        IO.execute(task);
    }

    public static <T> Future<T> submit(Callable<T> task) {
        return COMMON.submit(task);
    }

    public static <T> Future<T> submitIo(Callable<T> task) {
        return IO.submit(task);
    }

    public static <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, COMMON);
    }

    public static <T> CompletableFuture<T> supplyAsyncIo(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, IO);
    }

    public static CompletableFuture<Void> runAsync(Runnable runnable) {
        return CompletableFuture.runAsync(runnable, COMMON);
    }

    public static CompletableFuture<Void> runAsyncIo(Runnable runnable) {
        return CompletableFuture.runAsync(runnable, IO);
    }

    /**
     * 优雅关闭全部已注册池（JVM shutdown hook 会调用）。
     */
    public static void shutdownAll() {
        for (Map.Entry<String, ExecutorService> e : REGISTRY.entrySet()) {
            shutdownQuietly(e.getValue());
        }
    }

    private static ExecutorService createAndRegister(
            String name, int coreSize, int maxSize, int queueCapacity, long keepAliveSeconds) {
        // 1. 校验参数：禁止无界队列 / 非法尺寸
        if (coreSize <= 0 || maxSize < coreSize || queueCapacity <= 0 || keepAliveSeconds < 0) {
            throw new IllegalArgumentException(
                    "非法线程池参数: name="
                            + name
                            + ", core="
                            + coreSize
                            + ", max="
                            + maxSize
                            + ", queue="
                            + queueCapacity
                            + ", keepAlive="
                            + keepAliveSeconds);
        }
        // 2. 有界队列 + CallerRunsPolicy 背压
        ThreadPoolExecutor pool =
                new ThreadPoolExecutor(
                        coreSize,
                        maxSize,
                        keepAliveSeconds,
                        TimeUnit.SECONDS,
                        new ArrayBlockingQueue<>(queueCapacity),
                        new NamedThreadFactory(name),
                        CALLER_RUNS);
        pool.allowCoreThreadTimeOut(true);
        // 3. 注册到全局表，便于按名复用与统一关闭
        REGISTRY.put(name, pool);
        return pool;
    }

    private static void shutdownQuietly(ExecutorService executor) {
        if (executor == null || executor.isShutdown()) {
            return;
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
