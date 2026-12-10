package com.todayyu.apis.common.trace;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {
    public static final String TRACE_ID_KEY = "traceId";

    /**
     * Trace Id를 MDC에 저장한 뒤 다음 필터를 호출하는 메서드
     *
     * <p> 요청 처리가 끝나면 쓰레드 재사용으로 이전 요청의 Trace Id가 남지 않도록 MDC에서 제거한다. </p>
     *
     * @param request HTTP 요청
     * @param response HTTP 응답
     * @param filterChain 필터 체인
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        MDC.put(TRACE_ID_KEY, generateTraceId());

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TRACE_ID_KEY);
        }
    }

    /**
     * Trace Id를 생성하는 메서드
     *
     * <p> UUID 값을 사용하며, 사용 및 식별 편의성을 위하여 하이픈({@code -})은 제거한다.</p>
     *
     * @return Trace Id
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
