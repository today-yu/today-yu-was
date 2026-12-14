package com.todayyu.application.info.usecase;

import com.todayyu.application.common.annotation.Usecase;
import com.todayyu.application.info.dto.query.GetPopularInfosQuery;
import com.todayyu.application.info.dto.result.InfoSummaryResult;
import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadHelpfulMarkPort;
import com.todayyu.application.info.port.read.ReadPopularInfoPort;
import com.todayyu.application.scrap.port.read.ReadScrapPort;
import com.todayyu.domain.info.vo.InfoId;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Usecase
@RequiredArgsConstructor
public class GetPopularInfosUsecase {
    private final ReadPopularInfoPort readPopularInfoPort;
    private final ReadHelpfulMarkPort readHelpfulMarkPort;
    private final ReadScrapPort readScrapPort;
    
    /**
     * 최근 인기 정보 목록 조회 메서드
     *
     * <p> 매일 자정에 집계·저장된 인기 정보를 순위 오름차순으로 조회한다. 저장된 인기 정보는 최대 4개이며,
     *     저장된 인기 정보가 없으면 빈 목록을 반환한다. </p>
     *
     * <p> 회원의 각 정보에 대한 스크랩 여부도 조회하여 반환한다. </p>
     *
     * @param query 최근 인기 정보 목록 조회 요청 DTO
     * @return 순위 순으로 정렬된 최근 인기 정보 목록
     */
    @Transactional(readOnly = true)
    public List<InfoSummaryResult> getPopularInfos(GetPopularInfosQuery query) {
        List<InfoSummaryView> views = readPopularInfoPort.readInfoSummariesOrderByRanking();
        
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
