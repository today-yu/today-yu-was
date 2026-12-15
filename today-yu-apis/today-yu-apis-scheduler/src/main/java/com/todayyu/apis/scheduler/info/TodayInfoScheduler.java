package com.todayyu.apis.scheduler.info;

import com.todayyu.application.info.dto.command.AutoSelectTodayInfoCommand;
import com.todayyu.application.info.usecase.AutoSelectTodayInfoUsecase;
import com.todayyu.common.time.ServiceTimeZone;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class TodayInfoScheduler {
    private final AutoSelectTodayInfoUsecase autoSelectTodayInfoUsecase;
    
    /**
     * 매일 22시에 다음 날짜의 '오늘의 정보'를 자동 선정하는 메서드
     *
     * <p> 메인 노출(0시) 전에 다음 날짜의 '오늘의 정보'를 확정하기 위해, 실행 시점의 서비스 시간대 기준 다음 날짜를
     *     대상 날짜로 자동 선정을 요청한다. 대상 날짜에 이미 '오늘의 정보'가 있는지 등 선정 여부의 판단은 유즈케이스가 수행한다. </p>
     *
     * <p> 선정에 실패하면 예외가 스케줄러의 기본 에러 핸들러로 전달하여 로그를 출력한다. </p>
     */
    @Scheduled(cron = "0 0 22 * * *", zone = ServiceTimeZone.ID)
    public void autoSelectTodayInfo() {
        LocalDate targetDate = LocalDate.now(ServiceTimeZone.ZONE_ID).plusDays(1);
        
        autoSelectTodayInfoUsecase.select(new AutoSelectTodayInfoCommand(targetDate));
    }
}
