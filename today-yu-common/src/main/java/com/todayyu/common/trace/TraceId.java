package com.todayyu.common.trace;

import java.util.UUID;

public final class TraceId {
    public static final String MDC_KEY = "traceId";

    private TraceId() { }

    /**
     * Trace Id를 생성하는 메서드
     *
     * <p> UUID 값을 사용하며, 사용 및 식별 편의성을 위하여 하이픈({@code -})은 제거한다.</p>
     *
     * @return Trace Id
     */
    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
