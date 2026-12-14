package com.todayyu.persistence.info.adapter;

import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.persistence.common.PersistenceAdapter;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.repository.TodayInfoJpaRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@PersistenceAdapter
@RequiredArgsConstructor
public class JpaTodayInfoAdapter implements ReadTodayInfoPort {
    private final TodayInfoJpaRepository todayInfoRepository;
    
    /**
     * 노출일의 오늘의 정보({@code TodayInfo})에 대한 요약 정보 목록을 조회하는 메서드
     *
     * <p> 연결된 정보가 존재하지 않는 오늘의 정보는 제외하며, 노출일의 오늘의 정보가 없으면 빈 목록을 반환한다. </p>
     *
     * @param displayDate 노출일
     * @return 지정한 순서로 정렬된 정보 요약 목록
     */
    @Override
    public List<InfoSummaryView> readInfoSummariesByDisplayDate(LocalDate displayDate) {
        return todayInfoRepository.findInfoSummariesByDisplayDate(displayDate).stream()
                .map(InfoSummaryViewProjection::toView)
                .toList();
    }
}
