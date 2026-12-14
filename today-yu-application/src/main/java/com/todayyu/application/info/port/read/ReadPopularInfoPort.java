package com.todayyu.application.info.port.read;

import com.todayyu.application.info.port.dto.InfoSummaryView;

import java.util.List;

public interface ReadPopularInfoPort {
    List<InfoSummaryView> readInfoSummariesOrderByRanking();
}
