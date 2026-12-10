package com.todayyu.apis.common.trace;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraceIdFilterTest {
    private final TraceIdFilter filter = new TraceIdFilter();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    @DisplayName("요청 처리 중에는 MDC에 32자리 16진수 traceId가 저장된다")
    void putTraceIdDuringRequest() throws Exception {
        // given
        AtomicReference<String> traceIdInChain = new AtomicReference<>();
        FilterChain filterChain = (request, response) -> traceIdInChain.set(MDC.get(TraceIdFilter.TRACE_ID_KEY));

        // when
        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), filterChain);

        // then
        assertNotNull(traceIdInChain.get());
        assertTrue(traceIdInChain.get().matches("[0-9a-f]{32}"));
    }

    @Test
    @DisplayName("요청 처리가 끝나면 MDC에서 traceId가 제거된다")
    void removeTraceIdAfterRequest() throws Exception {
        // when
        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), (request, response) -> { });

        // then
        assertNull(MDC.get(TraceIdFilter.TRACE_ID_KEY));
    }

    @Test
    @DisplayName("요청 처리 중 예외가 발생해도 MDC에서 traceId가 제거된다")
    void removeTraceIdWhenExceptionThrown() {
        // given
        FilterChain filterChain = (request, response) -> {
            throw new IllegalStateException("요청 처리 실패");
        };

        // when
        assertThrows(IllegalStateException.class,
                () -> filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), filterChain));

        // then
        assertNull(MDC.get(TraceIdFilter.TRACE_ID_KEY));
    }

    @Test
    @DisplayName("요청마다 서로 다른 traceId를 생성한다")
    void generateDifferentTraceIdPerRequest() throws Exception {
        // given
        List<String> traceIds = new ArrayList<>();
        FilterChain filterChain = (request, response) -> traceIds.add(MDC.get(TraceIdFilter.TRACE_ID_KEY));

        // when
        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), filterChain);
        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), filterChain);

        // then
        assertEquals(2, traceIds.size());
        assertNotEquals(traceIds.get(0), traceIds.get(1));
    }
}
