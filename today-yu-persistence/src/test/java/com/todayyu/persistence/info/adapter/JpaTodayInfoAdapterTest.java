package com.todayyu.persistence.info.adapter;

import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.InfoTitle;
import com.todayyu.domain.info.vo.TodayInfoSource;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.entity.TodayInfoJpaEntity;
import com.todayyu.persistence.info.mapper.TodayInfoMapper;
import com.todayyu.persistence.info.repository.TodayInfoJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class JpaTodayInfoAdapterTest {
    private static final LocalDate DISPLAY_DATE = LocalDate.of(2026, 12, 15);

    @Mock
    private TodayInfoJpaRepository todayInfoRepository;

    @Mock
    private TodayInfoMapper todayInfoMapper;

    @InjectMocks
    private JpaTodayInfoAdapter todayInfoAdapter;

    @Test
    @DisplayName("노출일의 오늘의 정보에 대한 정보 요약 Projection을 조회 순서(지정한 순서)대로 정보 요약으로 변환해 반환한다")
    void readInfoSummariesByDisplayDate() {
        // given
        LocalDateTime firstUpdatedAt = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime secondUpdatedAt = LocalDateTime.of(2026, 12, 12, 9, 0);
        given(todayInfoRepository.findInfoSummariesByDisplayDate(DISPLAY_DATE)).willReturn(List.of(
                new InfoSummaryViewProjection(10L, InfoCategory.ACADEMIC, "수강신청 일정", firstUpdatedAt),
                new InfoSummaryViewProjection(20L, InfoCategory.SCHOLARSHIP, "장학금 신청 안내", secondUpdatedAt)
        ));

        // when
        List<InfoSummaryView> result = todayInfoAdapter.readInfoSummariesByDisplayDate(DISPLAY_DATE);

        // then
        List<InfoSummaryView> expected = List.of(
                new InfoSummaryView(new InfoId(10L), InfoCategory.ACADEMIC, new InfoTitle("수강신청 일정"), firstUpdatedAt),
                new InfoSummaryView(new InfoId(20L), InfoCategory.SCHOLARSHIP, new InfoTitle("장학금 신청 안내"), secondUpdatedAt)
        );
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("노출일의 오늘의 정보가 없으면 빈 목록을 반환한다")
    void readInfoSummariesByDisplayDateWithEmptyResult() {
        // given
        given(todayInfoRepository.findInfoSummariesByDisplayDate(DISPLAY_DATE)).willReturn(List.of());

        // when
        List<InfoSummaryView> result = todayInfoAdapter.readInfoSummariesByDisplayDate(DISPLAY_DATE);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("노출일의 오늘의 정보가 있으면 true를 반환한다")
    void existsByDisplayDate() {
        // given
        given(todayInfoRepository.existsByDisplayDate(DISPLAY_DATE)).willReturn(true);

        // when
        boolean result = todayInfoAdapter.existsByDisplayDate(DISPLAY_DATE);

        // then
        assertTrue(result);
    }

    @Test
    @DisplayName("노출일의 오늘의 정보가 없으면 false를 반환한다")
    void existsByDisplayDateWithoutTodayInfo() {
        // given
        given(todayInfoRepository.existsByDisplayDate(DISPLAY_DATE)).willReturn(false);

        // when
        boolean result = todayInfoAdapter.existsByDisplayDate(DISPLAY_DATE);

        // then
        assertFalse(result);
    }

    @Test
    @DisplayName("오늘의 정보를 JPA 엔티티로 변환해 저장한다")
    void save() {
        // given
        // 신규 오늘의 정보는 ID가 없어 equals로 구분되지 않으므로, 매퍼 스텁은 참조(same)로 구분한다.
        TodayInfo todayInfo = TodayInfo.withoutId(DISPLAY_DATE, new InfoId(10L), TodayInfoSource.AUTO);
        TodayInfoJpaEntity jpaEntity = TodayInfoJpaEntity.builder()
                .displayDate(DISPLAY_DATE)
                .infoId(10L)
                .source(TodayInfoSource.AUTO)
                .build();
        given(todayInfoMapper.toJpaEntity(same(todayInfo))).willReturn(jpaEntity);

        // when
        todayInfoAdapter.save(todayInfo);

        // then
        then(todayInfoRepository).should().save(same(jpaEntity));
    }
}
