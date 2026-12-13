package com.todayyu.apis.scheduler.trace;

import com.todayyu.common.trace.TraceId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulerTraceIdTaskDecoratorTest {
    private static final String CALLER_TRACE_ID = "caller-trace-id";

    private final SchedulerTraceIdTaskDecorator decorator = new SchedulerTraceIdTaskDecorator();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    @DisplayName("작업 실행 중에는 MDC에 32자리 16진수 traceId가 저장된다")
    void putTraceIdDuringTask() {
        // given
        AtomicReference<String> traceIdInTask = new AtomicReference<>();
        Runnable decorated = decorator.decorate(() -> traceIdInTask.set(MDC.get(TraceId.MDC_KEY)));

        // when
        decorated.run();

        // then
        assertNotNull(traceIdInTask.get());
        assertTrue(traceIdInTask.get().matches("[0-9a-f]{32}"));
    }

    @Test
    @DisplayName("같은 작업을 여러 번 실행하면 실행마다 서로 다른 traceId를 생성한다")
    void generateDifferentTraceIdPerExecution() {
        // given
        List<String> traceIds = new ArrayList<>();
        Runnable decorated = decorator.decorate(() -> traceIds.add(MDC.get(TraceId.MDC_KEY)));

        // when
        decorated.run();
        decorated.run();

        // then
        assertEquals(2, traceIds.size());
        assertNotEquals(traceIds.get(0), traceIds.get(1));
    }

    @Test
    @DisplayName("작업을 제출한 쓰레드의 traceId를 복사하지 않고 새로운 traceId를 사용한다")
    void notCopyCallerTraceId() throws Exception {
        // given
        ExecutorService executor = Executors.newSingleThreadExecutor();
        AtomicReference<String> traceIdInTask = new AtomicReference<>();
        MDC.put(TraceId.MDC_KEY, CALLER_TRACE_ID);

        try {
            // when
            Runnable decorated = decorator.decorate(() -> traceIdInTask.set(MDC.get(TraceId.MDC_KEY)));
            executor.submit(decorated).get(1, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        // then
        assertNotNull(traceIdInTask.get());
        assertNotEquals(CALLER_TRACE_ID, traceIdInTask.get());
    }

    @Test
    @DisplayName("작업이 끝나면 작업 쓰레드의 MDC가 정리된다")
    void clearContextAfterTask() throws Exception {
        // given
        ExecutorService executor = Executors.newSingleThreadExecutor();
        AtomicReference<Map<String, String>> contextAfterTask = new AtomicReference<>();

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
    @DisplayName("작업 중 예외가 발생해도 작업 쓰레드의 기존 MDC로 복원된다")
    void restoreContextWhenExceptionThrown() {
        // given
        MDC.put(TraceId.MDC_KEY, CALLER_TRACE_ID);
        Runnable decorated = decorator.decorate(() -> {
            throw new IllegalStateException("작업 실패");
        });

        // when
        assertThrows(IllegalStateException.class, decorated::run);

        // then
        assertEquals(CALLER_TRACE_ID, MDC.get(TraceId.MDC_KEY));
    }
}
