package com.todayyu.apis.scheduler.config;

import com.todayyu.apis.scheduler.trace.SchedulerTraceIdTaskDecorator;
import org.springframework.boot.task.ThreadPoolTaskSchedulerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@Configuration
public class SchedulingConfig {

    /**
     * 스케줄러의 {@code TaskDecorator}를 {@link SchedulerTraceIdTaskDecorator}로 교체하는 Customizer
     *
     * <p> Spring Boot는 스케줄러 생성 시 {@code TaskDecorator} 빈을 먼저 설정한 뒤 Customizer를 적용한다. </p>
     *
     * <p> 따라서 {@code setTaskDecorator()}로 설정한 데코레이터가 기존 데코레이터를 대체하도록 설정한다. </p>
     */
    @Bean
    public ThreadPoolTaskSchedulerCustomizer schedulerTraceIdCustomizer() {
        return scheduler -> scheduler.setTaskDecorator(new SchedulerTraceIdTaskDecorator());
    }
}
