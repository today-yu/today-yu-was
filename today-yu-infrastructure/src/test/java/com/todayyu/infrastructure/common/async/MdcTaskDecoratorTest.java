package com.todayyu.infrastructure.common.async;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MdcTaskDecoratorTest {
    private static final String KEY = "traceId";
    private static final String CALLER_TRACE_ID = "caller-trace-id";

    private final MdcTaskDecorator decorator = new MdcTaskDecorator();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    @DisplayName("작업 쓰레드에서 호출 쓰레드의 MDC 값을 읽을 수 있다")
    void propagateCallerContext() throws Exception {
        // given
        ExecutorService executor = Executors.newSingleThreadExecutor();
        AtomicReference<String> traceIdInTask = new AtomicReference<>();
        MDC.put(KEY, CALLER_TRACE_ID);

        try {
            // when
            Runnable decorated = decorator.decorate(() -> traceIdInTask.set(MDC.get(KEY)));
            executor.submit(decorated).get(1, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        // then
        assertEquals(CALLER_TRACE_ID, traceIdInTask.get());
    }

    @Test
    @DisplayName("작업이 끝나면 작업 쓰레드의 MDC가 정리된다")
    void clearContextAfterTask() throws Exception {
        // given
        ExecutorService executor = Executors.newSingleThreadExecutor();
        AtomicReference<Map<String, String>> contextAfterTask = new AtomicReference<>();
        MDC.put(KEY, CALLER_TRACE_ID);

        try {
            // when
            executor.submit(decorator.decorate(() -> { })).get(1, TimeUnit.SECONDS);
            executor.submit(() -> contextAfterTask.set(MDC.getCopyOfContextMap())).get(1, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        // then
        Map<String, String> context = contextAfterTask.get();
        assertTrue(context == null || context.isEmpty());
    }

    @Test
    @DisplayName("호출 쓰레드에 MDC 값이 없으면 작업 쓰레드에 남아 있던 MDC 값을 사용하지 않는다")
    void notUseStaleContextWhenCallerHasNoContext() throws Exception {
        // given
        ExecutorService executor = Executors.newSingleThreadExecutor();
        AtomicReference<String> traceIdInTask = new AtomicReference<>();

        try {
            executor.submit(() -> MDC.put(KEY, "stale-trace-id")).get(1, TimeUnit.SECONDS);

            // when
            Runnable decorated = decorator.decorate(() -> traceIdInTask.set(MDC.get(KEY)));
            executor.submit(decorated).get(1, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        // then
        assertNull(traceIdInTask.get());
    }

    @Test
    @DisplayName("호출 쓰레드에서 작업이 실행되어도 작업이 끝난 뒤 호출 쓰레드의 MDC가 유지된다")
    void keepCallerContextWhenRunOnCallerThread() {
        // given
        MDC.put(KEY, CALLER_TRACE_ID);
        Runnable decorated = decorator.decorate(() -> MDC.put(KEY, "changed-in-task"));

        // when
        decorated.run();

        // then
        assertEquals(CALLER_TRACE_ID, MDC.get(KEY));
    }
}
