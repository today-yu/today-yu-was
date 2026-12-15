package com.todayyu.application.info.usecase;

import com.todayyu.application.info.dto.command.AutoSelectTodayInfoCommand;
import com.todayyu.application.info.port.read.ReadInfoPort;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.application.info.port.save.SaveTodayInfoPort;
import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class AutoSelectTodayInfoUsecaseTest {
    private static final LocalDate TARGET_DATE = LocalDate.of(2026, 12, 16);
    private static final AutoSelectTodayInfoCommand COMMAND = new AutoSelectTodayInfoCommand(TARGET_DATE);
    private static final InfoCategory CATEGORY = InfoCategory.CAREER;
    private static final InfoId INFO_ID = new InfoId(7L);

    @Mock
    private ReadTodayInfoPort readTodayInfoPort;

    @Mock
    private ReadInfoPort readInfoPort;

    @Mock
    private SaveTodayInfoPort saveTodayInfoPort;

    @InjectMocks
    private AutoSelectTodayInfoUsecase autoSelectTodayInfoUsecase;

    @Captor
    private ArgumentCaptor<TodayInfo> todayInfoCaptor;

    @Test
    @DisplayName("대상 날짜에 오늘의 정보가 없으면, 선정한 카테고리 안에서 선정한 정보를 대상 날짜의 자동 선정 오늘의 정보로 저장한다")
    void select() {
        // given
        given(readTodayInfoPort.existsByDisplayDate(TARGET_DATE)).willReturn(false);
        given(readInfoPort.readLeastRecentlySelectedCategory(TARGET_DATE)).willReturn(Optional.of(CATEGORY));
        given(readInfoPort.readLeastRecentlySelectedId(CATEGORY, TARGET_DATE)).willReturn(Optional.of(INFO_ID));

        // when
        autoSelectTodayInfoUsecase.select(COMMAND);

        // then
        then(saveTodayInfoPort).should().save(todayInfoCaptor.capture());
        TodayInfo saved = todayInfoCaptor.getValue();
        assertNull(saved.getId());
        assertEquals(TARGET_DATE, saved.getDisplayDate());
        assertEquals(INFO_ID, saved.getInfoId());
        assertEquals(TodayInfoSource.AUTO, saved.getSource());
        assertNull(saved.getNotifiedAt());
    }

    @Test
    @DisplayName("대상 날짜에 오늘의 정보가 이미 있으면, 선정하지 않고 저장하지 않는다")
    void selectWhenTodayInfoAlreadyExists() {
        // given
        given(readTodayInfoPort.existsByDisplayDate(TARGET_DATE)).willReturn(true);

        // when
        autoSelectTodayInfoUsecase.select(COMMAND);

        // then
        then(readInfoPort).shouldHaveNoInteractions();
        then(saveTodayInfoPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("선정할 카테고리가 없으면, 정보를 조회하지 않고 저장하지 않는다")
    void selectWithoutCategory() {
        // given
        given(readTodayInfoPort.existsByDisplayDate(TARGET_DATE)).willReturn(false);
        given(readInfoPort.readLeastRecentlySelectedCategory(TARGET_DATE)).willReturn(Optional.empty());

        // when
        autoSelectTodayInfoUsecase.select(COMMAND);

        // then
        then(readInfoPort).should(never()).readLeastRecentlySelectedId(any(), any());
        then(saveTodayInfoPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("선정한 카테고리 안에 선정할 정보가 없으면, 저장하지 않는다")
    void selectWithoutInfo() {
        // given
        given(readTodayInfoPort.existsByDisplayDate(TARGET_DATE)).willReturn(false);
        given(readInfoPort.readLeastRecentlySelectedCategory(TARGET_DATE)).willReturn(Optional.of(CATEGORY));
        given(readInfoPort.readLeastRecentlySelectedId(CATEGORY, TARGET_DATE)).willReturn(Optional.empty());

        // when
        autoSelectTodayInfoUsecase.select(COMMAND);

        // then
        then(saveTodayInfoPort).shouldHaveNoInteractions();
    }
}
