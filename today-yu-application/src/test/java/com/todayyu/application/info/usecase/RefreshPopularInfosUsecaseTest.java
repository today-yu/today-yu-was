package com.todayyu.application.info.usecase;

import com.todayyu.application.info.dto.command.RefreshPopularInfosCommand;
import com.todayyu.application.info.port.read.ReadInfoPort;
import com.todayyu.application.info.port.save.SavePopularInfoPort;
import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class RefreshPopularInfosUsecaseTest {
    private static final LocalDate BASE_DATE = LocalDate.of(2026, 12, 14);
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 12, 7, 0, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2026, 12, 14, 0, 0);
    private static final RefreshPopularInfosCommand COMMAND = new RefreshPopularInfosCommand(BASE_DATE);

    @Mock
    private ReadInfoPort readInfoPort;

    @Mock
    private SavePopularInfoPort savePopularInfoPort;

    @InjectMocks
    private RefreshPopularInfosUsecase refreshPopularInfosUsecase;

    @Captor
    private ArgumentCaptor<List<PopularInfo>> popularInfosCaptor;

    @Test
    @DisplayName("기준 날짜 자정 이전 7일 동안을 집계 기간으로, 최대 4개의 정보를 조회한다")
    void refreshWithAggregationPeriod() {
        // given
        given(readInfoPort.readIdsOrderByHelpfulMarkCount(any(), any(), anyInt())).willReturn(List.of());

        // when
        refreshPopularInfosUsecase.refresh(COMMAND);

        // then
        then(readInfoPort).should().readIdsOrderByHelpfulMarkCount(FROM, TO, 4);
    }

    @Test
    @DisplayName("기존 인기 정보를 삭제한 뒤, 조회한 순서대로 1위부터 순위를 매겨 현재 시각으로 저장한다")
    void refresh() {
        // given
        List<InfoId> infoIds = List.of(new InfoId(3L), new InfoId(1L), new InfoId(4L), new InfoId(2L));
        given(readInfoPort.readIdsOrderByHelpfulMarkCount(FROM, TO, 4)).willReturn(infoIds);
        LocalDateTime before = LocalDateTime.now();

        // when
        refreshPopularInfosUsecase.refresh(COMMAND);

        // then
        LocalDateTime after = LocalDateTime.now();
        InOrder inOrder = inOrder(savePopularInfoPort);
        inOrder.verify(savePopularInfoPort).deleteAll();
        inOrder.verify(savePopularInfoPort).saveAll(popularInfosCaptor.capture());

        List<PopularInfo> saved = popularInfosCaptor.getValue();
        assertEquals(4, saved.size());
        for (int index = 0; index < saved.size(); index++) {
            PopularInfo popularInfo = saved.get(index);
            assertNull(popularInfo.getId());
            assertEquals(new PopularInfoRanking(index + 1), popularInfo.getRanking());
            assertEquals(infoIds.get(index), popularInfo.getInfoId());
            assertFalse(popularInfo.getCreatedAt().isBefore(before));
            assertFalse(popularInfo.getCreatedAt().isAfter(after));
        }
    }

    @Test
    @DisplayName("조회된 정보가 4개 미만이면 조회된 정보만 순위를 매겨 저장한다")
    void refreshWithLessThanLimit() {
        // given
        List<InfoId> infoIds = List.of(new InfoId(2L), new InfoId(1L));
        given(readInfoPort.readIdsOrderByHelpfulMarkCount(FROM, TO, 4)).willReturn(infoIds);

        // when
        refreshPopularInfosUsecase.refresh(COMMAND);

        // then
        then(savePopularInfoPort).should().saveAll(popularInfosCaptor.capture());
        List<PopularInfo> saved = popularInfosCaptor.getValue();
        assertEquals(2, saved.size());
        assertEquals(new PopularInfoRanking(1), saved.get(0).getRanking());
        assertEquals(new InfoId(2L), saved.get(0).getInfoId());
        assertEquals(new PopularInfoRanking(2), saved.get(1).getRanking());
        assertEquals(new InfoId(1L), saved.get(1).getInfoId());
    }

    @Test
    @DisplayName("조회된 정보가 없으면 기존 인기 정보만 삭제하고 저장하지 않는다")
    void refreshWithoutInfo() {
        // given
        given(readInfoPort.readIdsOrderByHelpfulMarkCount(FROM, TO, 4)).willReturn(List.of());

        // when
        refreshPopularInfosUsecase.refresh(COMMAND);

        // then
        then(savePopularInfoPort).should().deleteAll();
        then(savePopularInfoPort).should(never()).saveAll(anyList());
    }
}
