package com.todayyu.persistence.info.mapper;

import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoId;
import com.todayyu.domain.info.vo.TodayInfoSource;
import com.todayyu.persistence.info.entity.TodayInfoJpaEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TodayInfoMapperTest {
    private static final Long TODAY_INFO_ID = 1L;
    private static final LocalDate DISPLAY_DATE = LocalDate.of(2026, 12, 16);
    private static final Long INFO_ID = 100L;
    private static final LocalDateTime NOTIFIED_AT = LocalDateTime.of(2026, 12, 16, 9, 0);

    private final TodayInfoMapper mapper = new TodayInfoMapper();

    @Test
    @DisplayName("신규 오늘의 정보를 아이디와 알림 발송 시각이 없는 JPA 엔티티로 변환한다")
    void toJpaEntity() {
        // given
        TodayInfo todayInfo = TodayInfo.withoutId(DISPLAY_DATE, new InfoId(INFO_ID), TodayInfoSource.AUTO);

        // when
        TodayInfoJpaEntity jpaEntity = mapper.toJpaEntity(todayInfo);

        // then
        assertNull(jpaEntity.getId());
        assertEquals(DISPLAY_DATE, jpaEntity.getDisplayDate());
        assertEquals(INFO_ID, jpaEntity.getInfoId());
        assertEquals(TodayInfoSource.AUTO, jpaEntity.getSource());
        assertNull(jpaEntity.getNotifiedAt());
    }

    @Test
    @DisplayName("오늘의 정보 JPA 엔티티를 아이디를 가진 오늘의 정보로 변환한다")
    void toDomain() {
        // given
        TodayInfoJpaEntity jpaEntity = TodayInfoJpaEntity.builder()
                .displayDate(DISPLAY_DATE)
                .infoId(INFO_ID)
                .source(TodayInfoSource.MANUAL)
                .notifiedAt(NOTIFIED_AT)
                .build();
        ReflectionTestUtils.setField(jpaEntity, "id", TODAY_INFO_ID);

        // when
        TodayInfo todayInfo = mapper.toDomain(jpaEntity);

        // then
        assertEquals(new TodayInfoId(TODAY_INFO_ID), todayInfo.getId());
        assertEquals(DISPLAY_DATE, todayInfo.getDisplayDate());
        assertEquals(new InfoId(INFO_ID), todayInfo.getInfoId());
        assertEquals(TodayInfoSource.MANUAL, todayInfo.getSource());
        assertEquals(NOTIFIED_AT, todayInfo.getNotifiedAt());
    }
}
