package com.todayyu.application.info.usecase;

import com.todayyu.application.common.annotation.Usecase;
import com.todayyu.application.info.dto.command.RefreshPopularInfosCommand;
import com.todayyu.application.info.port.read.ReadInfoPort;
import com.todayyu.application.info.port.save.SavePopularInfoPort;
import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Usecase
@RequiredArgsConstructor
public class RefreshPopularInfosUsecase {
    private static final int AGGREGATION_DAYS = 7;
    private static final int POPULAR_INFO_LIMIT = 4;
    
    private final ReadInfoPort readInfoPort;
    private final SavePopularInfoPort savePopularInfoPort;
    
    /**
     * 최근 인기 정보를 집계해 기존 인기 정보를 교체하는 메서드
     *
     * <p> 집계 기간은 {@code [기준 날짜 - 7일 00:00, 기준 날짜 00:00)}이며, 다음 기준으로 상위 4개 정보를 선정한다. </p>
     *
     * <ul>
     *     <li> 기간 내 '도움이 되는 정보에요' 수 내림차순, 수가 같으면 최근 갱신된 정보 우선 </li>
     *     <li> 기간 내 반응이 있는 정보가 4개 미만이면 최근 갱신된 정보로 채우며, 전체 정보가 4개 미만이면 있는 만큼 선정 </li>
     * </ul>
     *
     * <p> 기존 인기 정보를 모두 삭제한 뒤 새 집계 결과를 저장하며, 하나의 트랜잭션에서 수행해
     *     저장에 실패하면 기존 인기 정보가 유지된다. </p>
     *
     * @param command 최근 인기 정보 집계 요청 DTO
     */
    @Transactional
    public void refresh(RefreshPopularInfosCommand command) {
        LocalDateTime to = command.baseDate().atStartOfDay();
        LocalDateTime from = to.minusDays(AGGREGATION_DAYS);
        
        List<InfoId> infoIds = readInfoPort.readIdsOrderByHelpfulMarkCount(from, to, POPULAR_INFO_LIMIT);
        
        savePopularInfoPort.deleteAll();
        
        if (infoIds.isEmpty()) {
            return;
        }
        
        savePopularInfoPort.saveAll(toPopularInfos(infoIds, LocalDateTime.now()));
    }
    
    /**
     * 인기 순으로 정렬된 정보 ID 목록을 인기 정보 목록으로 변환하는 메서드
     *
     * <p> 1위부터 순서대로 순위를 매겨 인기 정보 목록으로 변환한다. </p>
     *
     * @param infoIds 인기 순으로 정렬된 정보 ID 목록
     * @param createdAt 인기 정보 생성 시각
     * @return 인기 정보 목록
     */
    private List<PopularInfo> toPopularInfos(List<InfoId> infoIds, LocalDateTime createdAt) {
        List<PopularInfo> popularInfos = new ArrayList<>();
        int rank = 1;
        
        for (InfoId infoId : infoIds) {
            popularInfos.add(PopularInfo.withoutId(new PopularInfoRanking(rank++), infoId, createdAt));
        }
        
        return popularInfos;
    }
}
