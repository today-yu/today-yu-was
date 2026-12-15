package com.todayyu.persistence.info.adapter;

import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.application.info.port.save.SaveTodayInfoPort;
import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.persistence.common.PersistenceAdapter;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.mapper.TodayInfoMapper;
import com.todayyu.persistence.info.repository.TodayInfoJpaRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@PersistenceAdapter
@RequiredArgsConstructor
public class JpaTodayInfoAdapter implements ReadTodayInfoPort, SaveTodayInfoPort {
    private final TodayInfoJpaRepository todayInfoRepository;
    private final TodayInfoMapper todayInfoMapper;
    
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
    
    /**
     * 특정 날짜의 오늘의 정보({@code TodayInfo}) 존재 여부를 확인하는 메서드
     *
     * <p> 선정 방식(관리자 지정·자동 선정)과 관계없이, 노출일의 오늘의 정보가 하나라도 있으면 존재하는 것으로 판단한다. </p>
     *
     * @param displayDate 노출일
     * @return 노출일의 오늘의 정보 존재 여부
     */
    @Override
    public boolean existsByDisplayDate(LocalDate displayDate) {
        return todayInfoRepository.existsByDisplayDate(displayDate);
    }
    
    /**
     * 오늘의 정보({@link TodayInfo})를 저장하는 메서드
     *
     * @param todayInfo 오늘의 정보 객체
     */
    @Override
    public void save(TodayInfo todayInfo) {
        todayInfoRepository.save(todayInfoMapper.toJpaEntity(todayInfo));
    }
}
