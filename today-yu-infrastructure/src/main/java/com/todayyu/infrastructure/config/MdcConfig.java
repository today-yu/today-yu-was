package com.todayyu.infrastructure.config;

import com.todayyu.infrastructure.common.async.MdcTaskDecorator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;

@Configuration
public class MdcConfig {

    /**
     * 비동기({@code @Async}) 작업 호출 쓰레드의 MDC를 전파하는 {@link TaskDecorator}
     *
     * <p> Spring Boot가 자동 구성하는 {@code @Async} 실행기({@code applicationTaskExecutor})에 적용된다. </p>
     */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return new MdcTaskDecorator();
    }
}
