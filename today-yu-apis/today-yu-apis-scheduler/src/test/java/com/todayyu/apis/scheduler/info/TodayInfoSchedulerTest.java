package com.todayyu.apis.scheduler.info;

import com.todayyu.application.info.dto.command.AutoSelectTodayInfoCommand;
import com.todayyu.application.info.usecase.AutoSelectTodayInfoUsecase;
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
class TodayInfoSchedulerTest {
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Mock
    private AutoSelectTodayInfoUsecase autoSelectTodayInfoUsecase;

    @InjectMocks
    private TodayInfoScheduler todayInfoScheduler;

    @Captor
    private ArgumentCaptor<AutoSelectTodayInfoCommand> commandCaptor;

    @Test
    @DisplayName("실행 시점의 서울 기준 다음 날짜를 대상 날짜로 오늘의 정보 자동 선정을 요청한다")
    void autoSelectTodayInfo() {
        // given
        LocalDate before = LocalDate.now(SEOUL);

        // when
        todayInfoScheduler.autoSelectTodayInfo();

        // then
        // 실행 도중 자정이 지나도 실패하지 않도록, 호출 전후 날짜의 다음 날짜 사이에 있는지 검증한다.
        LocalDate after = LocalDate.now(SEOUL);
        then(autoSelectTodayInfoUsecase).should().select(commandCaptor.capture());
        LocalDate targetDate = commandCaptor.getValue().targetDate();
        assertFalse(targetDate.isBefore(before.plusDays(1)));
        assertFalse(targetDate.isAfter(after.plusDays(1)));
    }

    @Test
    @DisplayName("매일 22시(Asia/Seoul)에 실행되도록 예약된다")
    void scheduledAt22InSeoul() throws NoSuchMethodException {
        // when
        Scheduled scheduled = TodayInfoScheduler.class
                .getMethod("autoSelectTodayInfo")
                .getAnnotation(Scheduled.class);

        // then
        assertNotNull(scheduled);
        assertEquals("0 0 22 * * *", scheduled.cron());
        assertEquals("Asia/Seoul", scheduled.zone());
    }
}
