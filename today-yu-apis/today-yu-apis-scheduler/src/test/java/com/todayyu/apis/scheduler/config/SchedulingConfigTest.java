package com.todayyu.apis.scheduler.config;

import com.todayyu.common.trace.TraceId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.boot.task.ThreadPoolTaskSchedulerBuilder;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulingConfigTest {
    private static final String CALLER_TRACE_ID = "caller-trace-id";

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    @DisplayName("Spring Boot가 설정한 TaskDecorator 빈 대신 스케줄러 전용 데코레이터가 적용된다")
    void replaceTaskDecoratorOfScheduler() throws Exception {
        // given: Spring Boot 자동 구성처럼 TaskDecorator 빈(호출 쓰레드 MDC 복사)을 먼저 설정한 뒤 Customizer를 적용
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskSchedulerBuilder()
                .taskDecorator(copyCallerContextDecorator())
                .customizers(new SchedulingConfig().schedulerTraceIdCustomizer())
                .build();
        scheduler.initialize();

        CompletableFuture<String> traceIdInTask = new CompletableFuture<>();
        MDC.put(TraceId.MDC_KEY, CALLER_TRACE_ID);

        try {
            // when
            scheduler.schedule(() -> traceIdInTask.complete(MDC.get(TraceId.MDC_KEY)), Instant.now());

            // then
            String traceId = traceIdInTask.get(1, TimeUnit.SECONDS);
            assertNotNull(traceId);
            assertNotEquals(CALLER_TRACE_ID, traceId);
            assertTrue(traceId.matches("[0-9a-f]{32}"));
        } finally {
            scheduler.shutdown();
        }
    }

    /**
     * 호출 쓰레드의 MDC를 작업 쓰레드에 복사하는 데코레이터 ({@code MdcTaskDecorator}와 같은 역할)
     */
    private TaskDecorator copyCallerContextDecorator() {
        return runnable -> {
            Map<String, String> callerContext = MDC.getCopyOfContextMap();

            return () -> {
                MDC.setContextMap(callerContext);

                try {
                    runnable.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }
}
