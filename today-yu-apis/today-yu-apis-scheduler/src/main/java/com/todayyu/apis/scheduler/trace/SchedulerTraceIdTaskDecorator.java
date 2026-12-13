package com.todayyu.apis.scheduler.trace;

import com.todayyu.common.trace.TraceId;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

public class SchedulerTraceIdTaskDecorator implements TaskDecorator {

    /**
     * 작업 실행 시 새로운 Trace Id를 MDC에 설정하도록 작업을 감싸는 메서드
     *
     * <p> Trace Id는 {@code decorate()} 호출 시점이 아닌, 감싼 작업이 실행되는 시점에 생성한다.
     *     cron 작업은 실행마다 다시 제출되므로 실행마다 서로 다른 Trace Id가 부여된다. </p>
     *
     * <p> 호출 쓰레드의 MDC는 복사하지 않는다.
     *     cron 작업은 현재 실행 안에서 다음 실행을 제출하므로, 복사 시 이전 실행의 Trace Id가 다음 실행에 전달될 수 있다. </p>
     *
     * <p> 작업이 끝나면 {@code MDC.clear()}가 아닌 작업 쓰레드의 기존 MDC로 복원하여,
     *     쓰레드 재사용 시 이전 실행의 Trace Id가 남는 문제를 방지한다. </p>
     *
     * @param runnable 실행할 작업
     * @return Trace Id를 설정·복원하도록 감싼 작업
     */
    @Override
    public Runnable decorate(Runnable runnable) {
        return () -> {
            Map<String, String> previousContext = MDC.getCopyOfContextMap();
            MDC.put(TraceId.MDC_KEY, TraceId.generate());

            try {
                runnable.run();
            } finally {
                restoreContext(previousContext);
            }
        };
    }

    /**
     * MDC를 작업 실행 전의 컨텍스트로 복원하는 메서드
     *
     * <p> 실행 전 컨텍스트가 존재하지 않으면, MDC를 비운다. </p>
     *
     * @param context 작업 실행 전의 컨텍스트
     */
    private void restoreContext(Map<String, String> context) {
        if (context == null) {
            MDC.clear();
            return;
        }

        MDC.setContextMap(context);
    }
}
