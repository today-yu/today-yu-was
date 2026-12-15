package com.todayyu.persistence.info.repository;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.todayyu.application.info.dto.InfoSortType;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.entity.QHelpfulMarkJpaEntity;
import com.todayyu.persistence.info.entity.QInfoJpaEntity;
import com.todayyu.persistence.info.entity.QTodayInfoJpaEntity;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class CustomInfoRepositoryImpl implements CustomInfoRepository {
    private final JPAQueryFactory jpaQueryFactory;
    
    private final QInfoJpaEntity info = QInfoJpaEntity.infoJpaEntity;
    private final QHelpfulMarkJpaEntity helpfulMark = QHelpfulMarkJpaEntity.helpfulMarkJpaEntity;
    private final QTodayInfoJpaEntity todayInfo = QTodayInfoJpaEntity.todayInfoJpaEntity;
    
    /**
     * 무작위 정렬에 사용하는 난수 표현식 (MySQL {@code RAND()})
     */
    private static final NumberExpression<Double> RANDOM = Expressions.numberTemplate(Double.class, "function('rand')");
    
    /**
     * 카테고리({@link InfoCategory})와 정렬 기준({@link InfoSortType})에 따라 커서 이후의 정보 목록을 조회하는 메서드
     *
     * <p> 정보 엔티티 전체가 아닌, 목록 조회에 필요한 컬럼만 {@link InfoSummaryViewProjection}으로 조회한다. </p>
     *
     * <ul>
     *     <li> 카테고리가 {@code null}이면 전체 카테고리를 조회한다. </li>
     *     <li> 커서 값({@code cursorUpdatedAt}, {@code cursorId})이 {@code null}이면 처음부터 조회한다. </li>
     * </ul>
     *
     * @param category        정보 카테고리
     * @param sortType        정렬 기준
     * @param cursorUpdatedAt 마지막으로 조회한 정보의 수정 일시
     * @param cursorId        마지막으로 조회한 정보의 ID
     * @param limit           최대 조회 개수
     * @return 정보 요약 Projection 목록
     */
    @Override
    public List<InfoSummaryViewProjection> findByCursor(
            InfoCategory category,
            InfoSortType sortType,
            LocalDateTime cursorUpdatedAt,
            Long cursorId,
            int limit
    ) {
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
                .from(info)
                .where(
                        categoryEq(category),
                        afterCursor(sortType, cursorUpdatedAt, cursorId)
                )
                .orderBy(orderBy(sortType))
                .limit(limit)
                .fetch();
    }
    
    /**
     * 기간 내 '도움이 되는 정보에요' 수가 많은 순으로 정보 ID 목록을 조회하는 메서드
     *
     * <p> 기간 내 '도움이 되는 정보에요'가 없는 정보도 0건으로 포함하기 위해 {@code helpful_mark}를 LEFT JOIN하고,
     *     기간 조건은 WHERE가 아닌 JOIN 조건에 둔다. 따라서 기간 내 반응이 있는 정보가 {@code limit}보다 적으면,
     *     나머지는 최근 갱신된 정보로 채워진다. </p>
     *
     * <p> 반응이 없는 정보는 JOIN된 '도움이 되는 정보에요' ID가 {@code null}이므로, {@code count(*)}가 아닌
     *     {@code count(helpfulMark.id)}로 집계해야 0건으로 계산된다. </p>
     *
     * <ul>
     *     <li> 정렬: 기간 내 '도움이 되는 정보에요' 수 내림차순, 수정 일시 내림차순, ID 내림차순 </li>
     *     <li> 기간: {@code [from, to)} </li>
     * </ul>
     *
     * @param from  집계 시작 시각 (포함)
     * @param to    집계 종료 시각 (미포함)
     * @param limit 최대 조회 개수
     * @return 정렬된 정보 ID 목록
     */
    @Override
    public List<Long> findIdsOrderByHelpfulMarkCount(LocalDateTime from, LocalDateTime to, int limit) {
        return jpaQueryFactory
                .select(info.id)
                .from(info)
                .leftJoin(helpfulMark)
                .on(
                        helpfulMark.infoId.eq(info.id),
                        helpfulMark.createdAt.goe(from),
                        helpfulMark.createdAt.lt(to)
                )
                .groupBy(info.id)
                .orderBy(helpfulMark.id.count().desc(), info.updatedAt.desc(), info.id.desc())
                .limit(limit)
                .fetch();
    }
    
    /**
     * 오늘의 정보로 가장 오래전에 선정된 카테고리를 조회하는 메서드
     *
     * <p> 정보가 1개 이상 있는 카테고리만 후보가 되도록 {@code info}를 기준으로 조회하고, 한 번도 선정되지 않은 카테고리도
     *     포함하기 위해 {@code today_info}를 LEFT JOIN한다. 대상 날짜 이전의 선정 이력만 반영하도록 날짜 조건은 WHERE가 아닌
     *     JOIN 조건에 둔다. (WHERE에 두면 선정 이력이 없는 카테고리가 제외된다) </p>
     *
     * <p> 선정 이력은 선정 방식(관리자 지정·자동 선정)과 관계없이 반영한다. </p>
     *
     * <ul>
     *     <li> 정렬: 마지막 선정일 오름차순(선정 이력이 없으면 가장 먼저), 같으면 무작위 </li>
     *     <li> 이력 범위: 노출일이 {@code targetDate} 이전인 오늘의 정보 </li>
     * </ul>
     *
     * @param targetDate 선정 대상 날짜
     * @return 가장 오래전에 선정된 카테고리, 정보가 하나도 없으면 빈 값
     */
    @Override
    public Optional<InfoCategory> findLeastRecentlySelectedCategory(LocalDate targetDate) {
        InfoCategory category = jpaQueryFactory
                .select(info.category)
                .from(info)
                .leftJoin(todayInfo)
                .on(
                        todayInfo.infoId.eq(info.id),
                        todayInfo.displayDate.lt(targetDate)
                )
                .groupBy(info.category)
                .orderBy(todayInfo.displayDate.max().asc().nullsFirst(), RANDOM.asc())
                .fetchFirst();
        
        return Optional.ofNullable(category);
    }
    
    /**
     * 카테고리 안에서 오늘의 정보로 가장 오래전에 선정된 정보의 ID를 조회하는 메서드
     *
     * <p> 한 번도 선정되지 않은 정보도 포함하기 위해 {@code today_info}를 LEFT JOIN하고, 대상 날짜 이전의 선정 이력만
     *     반영하도록 날짜 조건은 JOIN 조건에 둔다. 선정 이력은 선정 방식(관리자 지정·자동 선정)과 관계없이 반영한다. </p>
     *
     * <ul>
     *     <li> 정렬: 마지막 선정일 오름차순(선정 이력이 없으면 가장 먼저), 같으면 무작위 </li>
     *     <li> 이력 범위: 노출일이 {@code targetDate} 이전인 오늘의 정보 </li>
     * </ul>
     *
     * @param category   정보 카테고리
     * @param targetDate 선정 대상 날짜
     * @return 가장 오래전에 선정된 정보 ID, 카테고리에 정보가 없으면 빈 값
     */
    @Override
    public Optional<Long> findLeastRecentlySelectedId(InfoCategory category, LocalDate targetDate) {
        Long infoId = jpaQueryFactory
                .select(info.id)
                .from(info)
                .leftJoin(todayInfo)
                .on(
                        todayInfo.infoId.eq(info.id),
                        todayInfo.displayDate.lt(targetDate)
                )
                .where(info.category.eq(category))
                .groupBy(info.id)
                .orderBy(todayInfo.displayDate.max().asc().nullsFirst(), RANDOM.asc())
                .fetchFirst();
        
        return Optional.ofNullable(infoId);
    }
    
    /**
     * 카테고리 조건을 반환하는 메서드
     *
     * @param category 정보 카테고리
     * @return 카테고리 조건, 카테고리가 {@code null}이면 조건을 적용하지 않도록 {@code null}
     */
    private BooleanExpression categoryEq(InfoCategory category) {
        return (category == null) ? null : info.category.eq(category);
    }

    /**
     * 정렬 기준에 따라 커서 이후의 정보만 조회하도록 하는 커서 조건을 반환하는 메서드
     *
     * <p> {@code updatedAt}이 같은 정보가 여러 개일 수 있으므로, {@code (updatedAt, id)} 순으로 비교한다.
     *     정렬 조건({@link #orderBy})과 같은 기준·방향으로 비교해야 중복·누락 없이 다음 목록을 조회할 수 있다. </p>
     *
     * <ul>
     *     <li> {@code LATEST}: 커서보다 수정 일시가 이전이거나, 수정 일시가 같고 ID가 작은 정보 </li>
     *     <li> {@code OLDEST}: 커서보다 수정 일시가 이후이거나, 수정 일시가 같고 ID가 큰 정보 </li>
     * </ul>
     *
     * @param sortType        정렬 기준
     * @param cursorUpdatedAt 마지막으로 조회한 정보의 수정 일시
     * @param cursorId        마지막으로 조회한 정보의 ID
     * @return 커서 조건, 커서 값이 {@code null}이면 조건을 적용하지 않도록 {@code null}
     */
    private BooleanExpression afterCursor(InfoSortType sortType, LocalDateTime cursorUpdatedAt, Long cursorId) {
        if (cursorUpdatedAt == null || cursorId == null) {
            return null;
        }
        
        return switch (sortType) {
            case LATEST -> info.updatedAt.lt(cursorUpdatedAt)
                    .or(info.updatedAt.eq(cursorUpdatedAt).and(info.id.lt(cursorId)));
            case OLDEST -> info.updatedAt.gt(cursorUpdatedAt)
                    .or(info.updatedAt.eq(cursorUpdatedAt).and(info.id.gt(cursorId)));
        };
    }
    
    /**
     * 정렬 기준에 따른 정렬 조건을 반환하는 메서드
     *
     * <p> {@code updatedAt}이 같은 정보가 여러 개일 수 있으므로, 순서를 확정하기 위해 {@code id}를 보조 정렬 기준으로 사용한다. </p>
     *
     * <ul>
     *     <li> {@code LATEST}: 수정 일시 내림차순, ID 내림차순 </li>
     *     <li> {@code OLDEST}: 수정 일시 오름차순, ID 오름차순 </li>
     * </ul>
     *
     * @param sortType 정렬 기준
     * @return 정렬 조건 배열
     */
    private OrderSpecifier<?>[] orderBy(InfoSortType sortType) {
        return switch (sortType) {
            case LATEST -> new OrderSpecifier<?>[]{info.updatedAt.desc(), info.id.desc()};
            case OLDEST -> new OrderSpecifier<?>[]{info.updatedAt.asc(), info.id.asc()};
        };
    }
}
