package com.todayyu.application.info.port.read;

import com.todayyu.application.info.dto.InfoCursor;
import com.todayyu.application.info.dto.InfoSortType;
import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.domain.info.entity.Info;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReadInfoPort {
    Optional<Info> readById(InfoId id);
    List<InfoSummaryView> readByCursor(InfoCategory category, InfoSortType sortType, InfoCursor cursor, int limit);
    boolean existsById(InfoId id);
    List<InfoId> readIdsOrderByHelpfulMarkCount(LocalDateTime from, LocalDateTime to, int limit);
    Optional<InfoCategory> readLeastRecentlySelectedCategory(LocalDate targetDate);
    Optional<InfoId> readLeastRecentlySelectedId(InfoCategory category, LocalDate targetDate);
}
