package com.todayyu.application.info.port.read;

import com.todayyu.application.info.port.dto.InfoSummaryView;

import java.time.LocalDate;
import java.util.List;

public interface ReadTodayInfoPort {
    List<InfoSummaryView> readInfoSummariesByDisplayDate(LocalDate displayDate);
    boolean existsByDisplayDate(LocalDate displayDate);
}
