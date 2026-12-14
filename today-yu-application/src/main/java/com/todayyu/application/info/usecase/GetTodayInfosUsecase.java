package com.todayyu.application.info.usecase;

import com.todayyu.application.common.annotation.Usecase;
import com.todayyu.application.info.dto.query.GetTodayInfosQuery;
import com.todayyu.application.info.dto.result.InfoSummaryResult;
import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadHelpfulMarkPort;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.application.scrap.port.read.ReadScrapPort;
import com.todayyu.common.time.ServiceTimeZone;
import com.todayyu.domain.info.vo.InfoId;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Usecase
@RequiredArgsConstructor
public class GetTodayInfosUsecase {
    private final ReadTodayInfoPort readTodayInfoPort;
    private final ReadHelpfulMarkPort readHelpfulMarkPort;
    private final ReadScrapPort readScrapPort;
    
    /**
     * 오늘의 정보 목록 조회 메서드
     *
     * <p> 조회 시각의 기준 날짜를 노출일로 하는 오늘의 정보를 지정한 순서대로 조회한다.
     *     오늘의 정보가 없으면 빈 목록을 반환한다. </p>
     *
     * <p> 각 정보의 '도움이 되는 정보에요' 수와 회원의 스크랩 여부도 조회하여 반환한다. </p>
     *
     * @param query 오늘의 정보 목록 조회 요청 DTO
     * @return 지정한 순서대로 정렬된 오늘의 정보 목록
     */
    @Transactional(readOnly = true)
    public List<InfoSummaryResult> getTodayInfos(GetTodayInfosQuery query) {
        LocalDate today = LocalDate.now(ServiceTimeZone.ZONE_ID);
        List<InfoSummaryView> views = readTodayInfoPort.readInfoSummariesByDisplayDate(today);
        
        if (views.isEmpty()) {
            return List.of();
        }
        
        List<InfoId> infoIds = views.stream().map(InfoSummaryView::infoId).toList();
        Map<InfoId, Long> helpfulMarkCounts = readHelpfulMarkPort.countByInfoIds(infoIds);
        Set<InfoId> scrappedInfoIds = readScrapPort.readScrappedInfoIds(query.memberId(), infoIds);
        
        return views.stream()
                .map(view -> InfoSummaryResult.of(
                        view,
                        helpfulMarkCounts.getOrDefault(view.infoId(), 0L),
                        scrappedInfoIds.contains(view.infoId())
                ))
                .toList();
    }
}
