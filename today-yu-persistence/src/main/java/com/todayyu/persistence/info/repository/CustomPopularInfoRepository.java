package com.todayyu.persistence.info.repository;

import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;

import java.util.List;

public interface CustomPopularInfoRepository {
    List<InfoSummaryViewProjection> findInfoSummariesOrderByRanking();
}
