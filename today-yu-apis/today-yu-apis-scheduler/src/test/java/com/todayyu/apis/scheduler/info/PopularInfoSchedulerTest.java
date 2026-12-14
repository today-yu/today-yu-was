package com.todayyu.apis.scheduler.info;

import com.todayyu.application.info.dto.command.RefreshPopularInfosCommand;
import com.todayyu.application.info.usecase.RefreshPopularInfosUsecase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class PopularInfoSchedulerTest {
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Mock
    private RefreshPopularInfosUsecase refreshPopularInfosUsecase;

    @InjectMocks
    private PopularInfoScheduler popularInfoScheduler;

    @Captor
    private ArgumentCaptor<RefreshPopularInfosCommand> commandCaptor;

    @Test
    @DisplayName("실행 시점의 서울 기준 날짜를 집계 기준 날짜로 최근 인기 정보 집계를 요청한다")
    void refreshPopularInfos() {
        // given
        LocalDate before = LocalDate.now(SEOUL);

        // when
        popularInfoScheduler.refreshPopularInfos();

        // then
        LocalDate after = LocalDate.now(SEOUL);
        then(refreshPopularInfosUsecase).should().refresh(commandCaptor.capture());
        LocalDate baseDate = commandCaptor.getValue().baseDate();
        assertFalse(baseDate.isBefore(before));
        assertFalse(baseDate.isAfter(after));
    }

    @Test
    @DisplayName("매일 자정(Asia/Seoul)에 실행되도록 예약된다")
    void scheduledAtMidnightInSeoul() throws NoSuchMethodException {
        // when
        Scheduled scheduled = PopularInfoScheduler.class
                .getMethod("refreshPopularInfos")
                .getAnnotation(Scheduled.class);

        // then
        assertNotNull(scheduled);
        assertEquals("0 0 0 * * *", scheduled.cron());
        assertEquals("Asia/Seoul", scheduled.zone());
    }
}
