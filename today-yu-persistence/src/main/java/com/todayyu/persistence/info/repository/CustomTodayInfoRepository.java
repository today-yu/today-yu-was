package com.todayyu.persistence.info.repository;

import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;

import java.time.LocalDate;
import java.util.List;

public interface CustomTodayInfoRepository {
    List<InfoSummaryViewProjection> findInfoSummariesByDisplayDate(LocalDate displayDate);
}
