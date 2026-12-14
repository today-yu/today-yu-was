package com.todayyu.persistence.info.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.entity.QInfoJpaEntity;
import com.todayyu.persistence.info.entity.QTodayInfoJpaEntity;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class CustomTodayInfoRepositoryImpl implements CustomTodayInfoRepository {
    private final JPAQueryFactory jpaQueryFactory;
    
    private final QTodayInfoJpaEntity todayInfo = QTodayInfoJpaEntity.todayInfoJpaEntity;
    private final QInfoJpaEntity info = QInfoJpaEntity.infoJpaEntity;
    
    /**
     * 노출일의 오늘의 정보에 대한 정보 요약 목록을 지정한 순서(오늘의 정보 ID 오름차순)로 조회하는 메서드
     *
     * <p> 정보와 inner join하므로, 연결된 정보가 존재하지 않는 오늘의 정보는 조회 결과에서 제외된다. </p>
     *
     * @param displayDate 노출일
     * @return 지정한 순서로 정렬된 정보 요약 Projection 목록
     */
    @Override
    public List<InfoSummaryViewProjection> findInfoSummariesByDisplayDate(LocalDate displayDate) {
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
                .from(todayInfo)
                .join(info).on(info.id.eq(todayInfo.infoId))
                .where(todayInfo.displayDate.eq(displayDate))
                .orderBy(todayInfo.id.asc())
                .fetch();
    }
}
