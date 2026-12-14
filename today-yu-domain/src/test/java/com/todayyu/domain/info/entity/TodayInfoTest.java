package com.todayyu.domain.info.entity;

import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoId;
import com.todayyu.domain.info.vo.TodayInfoSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TodayInfoTest {

    private static final TodayInfoId TODAY_INFO_ID = new TodayInfoId(1L);
    private static final LocalDate DISPLAY_DATE = LocalDate.of(2026, 12, 15);
    private static final InfoId INFO_ID = new InfoId(1L);
    private static final TodayInfoSource SOURCE = TodayInfoSource.MANUAL;
    private static final LocalDateTime NOTIFIED_AT = LocalDateTime.of(2026, 12, 15, 9, 0);

    @Test
    @DisplayName("아이디가 없는 신규 오늘의 정보를 알림 발송 시각 없이 생성할 수 있다")
    void createWithoutId() {
        // when
        TodayInfo todayInfo = TodayInfo.withoutId(DISPLAY_DATE, INFO_ID, SOURCE);

        // then
        assertNull(todayInfo.getId());
        assertEquals(DISPLAY_DATE, todayInfo.getDisplayDate());
        assertEquals(INFO_ID, todayInfo.getInfoId());
        assertEquals(SOURCE, todayInfo.getSource());
        assertNull(todayInfo.getNotifiedAt());
    }

    @Test
    @DisplayName("노출일 없이 신규 오늘의 정보를 생성할 수 없다")
    void createWithoutIdWithoutDisplayDate() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withoutId(null, INFO_ID, SOURCE));
    }

    @Test
    @DisplayName("정보 아이디 없이 신규 오늘의 정보를 생성할 수 없다")
    void createWithoutIdWithoutInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withoutId(DISPLAY_DATE, null, SOURCE));
    }

    @Test
    @DisplayName("선정 방식 없이 신규 오늘의 정보를 생성할 수 없다")
    void createWithoutIdWithoutSource() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withoutId(DISPLAY_DATE, INFO_ID, null));
    }

    @Test
    @DisplayName("저장된 정보로 아이디를 가진 오늘의 정보를 생성할 수 있다")
    void createWithId() {
        // when
        TodayInfo todayInfo = TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, INFO_ID, SOURCE, NOTIFIED_AT);

        // then
        assertEquals(TODAY_INFO_ID, todayInfo.getId());
        assertEquals(DISPLAY_DATE, todayInfo.getDisplayDate());
        assertEquals(INFO_ID, todayInfo.getInfoId());
        assertEquals(SOURCE, todayInfo.getSource());
        assertEquals(NOTIFIED_AT, todayInfo.getNotifiedAt());
    }

    @Test
    @DisplayName("알림을 발송하기 전이면 알림 발송 시각 없이 저장된 오늘의 정보를 생성할 수 있다")
    void createWithIdWithoutNotifiedAt() {
        // when
        TodayInfo todayInfo = TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, INFO_ID, SOURCE, null);

        // then
        assertNull(todayInfo.getNotifiedAt());
    }

    @Test
    @DisplayName("아이디 없이 저장된 오늘의 정보를 생성할 수 없다")
    void createWithIdWithoutTodayInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withId(null, DISPLAY_DATE, INFO_ID, SOURCE, NOTIFIED_AT));
    }

    @Test
    @DisplayName("노출일 없이 저장된 오늘의 정보를 생성할 수 없다")
    void createWithIdWithoutDisplayDate() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withId(TODAY_INFO_ID, null, INFO_ID, SOURCE, NOTIFIED_AT));
    }

    @Test
    @DisplayName("정보 아이디 없이 저장된 오늘의 정보를 생성할 수 없다")
    void createWithIdWithoutInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, null, SOURCE, NOTIFIED_AT));
    }

    @Test
    @DisplayName("선정 방식 없이 저장된 오늘의 정보를 생성할 수 없다")
    void createWithIdWithoutSource() {
        assertThrows(IllegalArgumentException.class,
                () -> TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, INFO_ID, null, NOTIFIED_AT));
    }

    @Test
    @DisplayName("아이디가 같은 오늘의 정보는 노출일과 정보가 달라도 같은 오늘의 정보이다")
    void equalsById() {
        TodayInfo todayInfo = TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, INFO_ID, SOURCE, NOTIFIED_AT);
        TodayInfo other = TodayInfo.withId(
                TODAY_INFO_ID, DISPLAY_DATE.plusDays(1), new InfoId(2L), TodayInfoSource.AUTO, null);

        assertEquals(todayInfo, other);
        assertEquals(todayInfo.hashCode(), other.hashCode());
    }

    @Test
    @DisplayName("아이디가 다른 오늘의 정보는 노출일과 정보가 같아도 다른 오늘의 정보이다")
    void notEqualsById() {
        TodayInfo todayInfo = TodayInfo.withId(TODAY_INFO_ID, DISPLAY_DATE, INFO_ID, SOURCE, NOTIFIED_AT);
        TodayInfo other = TodayInfo.withId(new TodayInfoId(2L), DISPLAY_DATE, INFO_ID, SOURCE, NOTIFIED_AT);

        assertNotEquals(todayInfo, other);
    }
}
