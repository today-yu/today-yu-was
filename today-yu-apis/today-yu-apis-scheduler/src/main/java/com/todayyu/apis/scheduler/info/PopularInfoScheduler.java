package com.todayyu.apis.scheduler.info;

import com.todayyu.application.info.dto.command.RefreshPopularInfosCommand;
import com.todayyu.application.info.usecase.RefreshPopularInfosUsecase;
import com.todayyu.common.time.ServiceTimeZone;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PopularInfoScheduler {
    private final RefreshPopularInfosUsecase refreshPopularInfosUsecase;
    
    /**
     * 매일 자정에 최근 인기 정보를 집계하는 메서드
     *
     * <p> 최근 인기 정보를 집계하여 교체한다. </p>
     *
     * <p> 집계에 실패하면 예외가 스케줄러의 기본 에러 핸들러로 전달하여 로그를 출력한다. </p>
     */
    @Scheduled(cron = "0 0 0 * * *", zone = ServiceTimeZone.ID)
    public void refreshPopularInfos() {
        LocalDate baseDate = LocalDate.now(ServiceTimeZone.ZONE_ID);
        
        refreshPopularInfosUsecase.refresh(new RefreshPopularInfosCommand(baseDate));
        
        log.info("[Scheduler] 최근 인기 정보 집계를 완료하였습니다. (기준 날짜: {})", baseDate);
    }
}
