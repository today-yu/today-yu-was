package com.todayyu.persistence.info.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.entity.QInfoJpaEntity;
import com.todayyu.persistence.info.entity.QPopularInfoJpaEntity;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class CustomPopularInfoRepositoryImpl implements CustomPopularInfoRepository {
    private final JPAQueryFactory jpaQueryFactory;
    
    private final QPopularInfoJpaEntity popularInfo = QPopularInfoJpaEntity.popularInfoJpaEntity;
    private final QInfoJpaEntity info = QInfoJpaEntity.infoJpaEntity;
    
    /**
     * 저장된 인기 정보의 정보 요약 목록을 순위 오름차순으로 조회하는 메서드
     *
     * @return 순위 오름차순으로 정렬된 정보 요약 Projection 목록
     */
    @Override
    public List<InfoSummaryViewProjection> findInfoSummariesOrderByRanking() {
        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                InfoSummaryViewProjection.class,
                                info.id,
                                info.category,
                                info.title,
                                info.updatedAt
                        )
                )
                .from(popularInfo)
                .join(info).on(info.id.eq(popularInfo.infoId))
                .orderBy(popularInfo.ranking.asc())
                .fetch();
    }
}
