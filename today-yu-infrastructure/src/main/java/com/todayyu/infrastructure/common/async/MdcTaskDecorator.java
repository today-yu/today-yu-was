package com.todayyu.infrastructure.common.async;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

public class MdcTaskDecorator implements TaskDecorator {

    /**
     * 호출 쓰레드의 MDC를 작업 쓰레드에 설정하도록 작업을 감싸는 메서드
     *
     * <p> 작업을 실행하기 전, 작업 쓰레드의 기존 MDC 컨텍스트를 저장한다. 이후 호출 쓰레드의 MDC를 작업 쓰레드의 MDC로 설정한다. </p>
     *
     * <p> 작업이 끝나면 작업 쓰레드의 기존 MDC로 되돌려 쓰레드 풀 재사용 시에도 값이 남아있는 문제를 방지한다. </p>
     * <p> 작업이 호출 쓰레드에서 실행되는 경우(예: {@code CallerRunsPolicy}),
     *     호출 쓰레드의 MDC가 지워지지 않도록 {@code MDC.clear()}가 아닌 값을 복원하는 방식을 사용한다. </p>
     *
     * @param runnable 실행할 작업
     * @return MDC를 설정·복원하도록 감싼 작업
     */
    @Override
    public Runnable decorate(Runnable runnable) {
        Map<String, String> callerContext = MDC.getCopyOfContextMap();

        return () -> {
            Map<String, String> previousContext = MDC.getCopyOfContextMap();
            setContext(callerContext);

            try {
                runnable.run();
            } finally {
                setContext(previousContext);
            }
        };
    }
    
    /**
     * MDC에 컨텍스트를 설정하는 메서드
     *
     * <p> {@code context}가 존재하지 않으면, MDC를 비운다. </p>
     *
     * <p> {@code context}가 존재할 경우, 해당 컨텍스트를 MDC의 컨텍스트로 설정한다. </p>
     *
     * @param context 컨텍스트
     */
    private void setContext(Map<String, String> context) {
        if (context == null) {
            MDC.clear();
            return;
        }

        MDC.setContextMap(context);
    }
}
