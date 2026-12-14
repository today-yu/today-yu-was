package com.todayyu.persistence.info.adapter;

import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadPopularInfoPort;
import com.todayyu.application.info.port.save.SavePopularInfoPort;
import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.persistence.common.PersistenceAdapter;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.entity.PopularInfoJpaEntity;
import com.todayyu.persistence.info.mapper.PopularInfoMapper;
import com.todayyu.persistence.info.repository.PopularInfoJpaRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@PersistenceAdapter
@RequiredArgsConstructor
public class JpaPopularInfoAdapter implements ReadPopularInfoPort, SavePopularInfoPort {
    private final PopularInfoJpaRepository popularInfoRepository;
    private final PopularInfoMapper popularInfoMapper;
    
    /**
     * 저장된 인기 정보의 정보 요약({@link InfoSummaryView}) 목록을 순위 오름차순으로 조회하는 메서드
     *
     * <p> 저장된 인기 정보가 없으면 빈 목록을 반환한다. </p>
     *
     * @return 순위 오름차순으로 정렬된 정보 요약 목록
     */
    @Override
    public List<InfoSummaryView> readInfoSummariesOrderByRanking() {
        return popularInfoRepository.findInfoSummariesOrderByRanking().stream()
                .map(InfoSummaryViewProjection::toView)
                .toList();
    }
    
    /**
     * 인기 정보 목록을 저장하는 메서드
     *
     * @param popularInfos 인기 정보 객체 목록
     * @return 저장 후 {@link PopularInfoId}가 부여된 인기 정보 객체 목록
     */
    @Override
    public List<PopularInfo> saveAll(List<PopularInfo> popularInfos) {
        List<PopularInfoJpaEntity> jpaEntities = popularInfos.stream()
                .map(popularInfoMapper::toJpaEntity)
                .toList();
        
        return popularInfoRepository.saveAll(jpaEntities).stream()
                .map(popularInfoMapper::toDomain)
                .toList();
    }
    
    /**
     * 저장된 인기 정보를 모두 삭제하는 메서드
     *
     * <p> 영속성 컨텍스트를 거치지 않고 단일 DELETE 쿼리로 삭제하며, 삭제할 인기 정보가 없으면 아무것도 하지 않는다. </p>
     */
    @Override
    public void deleteAll() {
        popularInfoRepository.deleteAllInBatch();
    }
}
