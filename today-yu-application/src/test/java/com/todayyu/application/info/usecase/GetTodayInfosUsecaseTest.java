package com.todayyu.application.info.usecase;

import com.todayyu.application.info.dto.query.GetTodayInfosQuery;
import com.todayyu.application.info.dto.result.InfoSummaryResult;
import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadHelpfulMarkPort;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.application.scrap.port.read.ReadScrapPort;
import com.todayyu.common.time.ServiceTimeZone;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.InfoTitle;
import com.todayyu.domain.member.vo.MemberId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class GetTodayInfosUsecaseTest {
    private static final MemberId MEMBER_ID = new MemberId(1L);
    private static final GetTodayInfosQuery QUERY = new GetTodayInfosQuery(MEMBER_ID);

    @Mock
    private ReadTodayInfoPort readTodayInfoPort;

    @Mock
    private ReadHelpfulMarkPort readHelpfulMarkPort;

    @Mock
    private ReadScrapPort readScrapPort;

    @InjectMocks
    private GetTodayInfosUsecase getTodayInfosUsecase;

    @Captor
    private ArgumentCaptor<LocalDate> displayDateCaptor;

    @Test
    @DisplayName("조회 시각의 서비스 시간대 기준 날짜를 노출일로 오늘의 정보를 조회한다")
    void getTodayInfosByServiceTimeZoneDate() {
        // given
        given(readTodayInfoPort.readInfoSummariesByDisplayDate(any())).willReturn(List.of());

        // when
        LocalDate before = LocalDate.now(ServiceTimeZone.ZONE_ID);
        getTodayInfosUsecase.getTodayInfos(QUERY);
        LocalDate after = LocalDate.now(ServiceTimeZone.ZONE_ID);

        // then
        // 조회 도중 자정이 지나도 실패하지 않도록, 호출 전후 날짜 사이에 있는지 검증한다.
        then(readTodayInfoPort).should().readInfoSummariesByDisplayDate(displayDateCaptor.capture());
        LocalDate displayDate = displayDateCaptor.getValue();
        assertFalse(displayDate.isBefore(before));
        assertFalse(displayDate.isAfter(after));
    }

    @Test
    @DisplayName("오늘의 정보를 지정한 순서대로 반환하며, 각 정보의 '도움이 되는 정보에요' 수와 회원의 스크랩 여부를 함께 반환한다")
    void getTodayInfos() {
        // given
        InfoSummaryView first = view(5L, LocalDateTime.of(2026, 12, 10, 9, 0));
        InfoSummaryView second = view(9L, LocalDateTime.of(2026, 12, 12, 9, 0));
        List<InfoId> infoIds = List.of(first.infoId(), second.infoId());
        given(readTodayInfoPort.readInfoSummariesByDisplayDate(any())).willReturn(List.of(first, second));
        given(readHelpfulMarkPort.countByInfoIds(infoIds))
                .willReturn(Map.of(first.infoId(), 10L, second.infoId(), 4L));
        given(readScrapPort.readScrappedInfoIds(MEMBER_ID, infoIds)).willReturn(Set.of(second.infoId()));

        // when
        List<InfoSummaryResult> result = getTodayInfosUsecase.getTodayInfos(QUERY);

        // then
        List<InfoSummaryResult> expected = List.of(
                InfoSummaryResult.of(first, 10L, false),
                InfoSummaryResult.of(second, 4L, true)
        );
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("'도움이 되는 정보에요' 집계 결과에 없는 정보는 '도움이 되는 정보에요' 수를 0으로 반환한다")
    void getTodayInfosWithoutHelpfulMark() {
        // given
        InfoSummaryView marked = view(5L, LocalDateTime.of(2026, 12, 10, 9, 0));
        InfoSummaryView notMarked = view(9L, LocalDateTime.of(2026, 12, 12, 9, 0));
        List<InfoId> infoIds = List.of(marked.infoId(), notMarked.infoId());
        given(readTodayInfoPort.readInfoSummariesByDisplayDate(any())).willReturn(List.of(marked, notMarked));
        given(readHelpfulMarkPort.countByInfoIds(infoIds)).willReturn(Map.of(marked.infoId(), 3L));
        given(readScrapPort.readScrappedInfoIds(MEMBER_ID, infoIds)).willReturn(Set.of());

        // when
        List<InfoSummaryResult> result = getTodayInfosUsecase.getTodayInfos(QUERY);

        // then
        assertEquals(3L, result.get(0).helpfulMarkCount());
        assertEquals(0L, result.get(1).helpfulMarkCount());
    }

    @Test
    @DisplayName("오늘의 정보가 없으면 빈 목록을 반환하고 '도움이 되는 정보에요' 수와 스크랩 여부를 조회하지 않는다")
    void getTodayInfosWithEmptyResult() {
        // given
        given(readTodayInfoPort.readInfoSummariesByDisplayDate(any())).willReturn(List.of());

        // when
        List<InfoSummaryResult> result = getTodayInfosUsecase.getTodayInfos(QUERY);

        // then
        assertTrue(result.isEmpty());
        then(readHelpfulMarkPort).shouldHaveNoInteractions();
        then(readScrapPort).shouldHaveNoInteractions();
    }

    private InfoSummaryView view(Long infoId, LocalDateTime updatedAt) {
        return InfoSummaryView.builder()
                .infoId(new InfoId(infoId))
                .category(InfoCategory.ACADEMIC)
                .title(new InfoTitle("정보 " + infoId))
                .updatedAt(updatedAt)
                .build();
    }
}
