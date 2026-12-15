package com.todayyu.persistence.info.adapter;

import com.todayyu.application.info.dto.InfoCursor;
import com.todayyu.application.info.dto.InfoSortType;
import com.todayyu.application.info.port.dto.InfoSummaryView;
import com.todayyu.application.info.port.read.ReadInfoPort;
import com.todayyu.domain.info.entity.Info;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.persistence.common.PersistenceAdapter;
import com.todayyu.persistence.info.dto.InfoSummaryViewProjection;
import com.todayyu.persistence.info.mapper.InfoMapper;
import com.todayyu.persistence.info.repository.InfoJpaRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@PersistenceAdapter
@RequiredArgsConstructor
public class JpaInfoAdapter implements ReadInfoPort {
    private final InfoJpaRepository infoRepository;
    private final InfoMapper infoMapper;

    /**
     * 정보 ID({@link InfoId})를 통해 정보({@link Info})를 조회해 반환하는 메서드
     *
     * @param id 정보 ID 객체
     * @return 정보 객체
     */
    @Override
    public Optional<Info> readById(InfoId id) {
        return infoRepository.findById(id.getValue())
                .map(infoMapper::toDomain);
    }

    /**
     * 카테고리({@link InfoCategory})와 정렬 기준({@link InfoSortType})에 따라 커서({@link InfoCursor}) 이후의 정보 목록을 조회하는 메서드
     *
     * <p> 카테고리가 {@code null}이면 전체 카테고리를 조회하고, 커서가 {@code null}이면 처음부터 조회한다. </p>
     *
     * @param category 정보 카테고리
     * @param sortType 정렬 기준
     * @param cursor   마지막으로 조회한 정보의 커서
     * @param limit    최대 조회 개수
     * @return 정보 요약 목록
     */
    @Override
    public List<InfoSummaryView> readByCursor(
            InfoCategory category,
            InfoSortType sortType,
            InfoCursor cursor,
            int limit
    ) {
        LocalDateTime cursorUpdatedAt = (cursor == null) ? null : cursor.updatedAt();
        Long cursorId = (cursor == null) ? null : cursor.infoId().getValue();
        
        List<InfoSummaryViewProjection> projections = infoRepository
                .findByCursor(category, sortType, cursorUpdatedAt, cursorId, limit);
        
        return projections.stream()
                .map(InfoSummaryViewProjection::toView)
                .toList();
    }
    
    /**
     * 정보 ID({@link InfoId})를 통해 정보의 존재 여부를 반환하는 메서드
     *
     * @param id 정보 ID 객체
     * @return 정보 존재 여부
     */
    @Override
    public boolean existsById(InfoId id) {
        return infoRepository.existsById(id.getValue());
    }
    
    /**
     * 기간({@code [from, to)}) 내 '도움이 되는 정보에요' 수가 많은 순으로 정보 ID({@link InfoId}) 목록을 조회하는 메서드
     *
     * <p> 수가 같으면 최근 갱신된 정보가 먼저 오며, 기간 내 반응이 있는 정보가 {@code limit}보다 적으면 나머지는 최근 갱신된 정보로 채운다. </p>
     *
     * @param from  집계 시작 시각 (포함)
     * @param to    집계 종료 시각 (미포함)
     * @param limit 최대 조회 개수
     * @return 정렬된 정보 ID 객체 목록
     */
    @Override
    public List<InfoId> readIdsOrderByHelpfulMarkCount(LocalDateTime from, LocalDateTime to, int limit) {
        return infoRepository.findIdsOrderByHelpfulMarkCount(from, to, limit).stream()
                .map(InfoId::new)
                .toList();
    }
    
    /**
     * 대상 날짜 이전의 오늘의 정보 선정 이력을 기준으로, 가장 오래전에 선정된 카테고리({@link InfoCategory})를 조회하는 메서드
     *
     * <p> 정보가 있는 카테고리 중 한 번도 선정되지 않은 카테고리가 먼저 오며, 마지막 선정일이 같으면 무작위로 선택한다.
     *     선정 이력은 선정 방식(관리자 지정·자동 선정)과 관계없이 반영한다. </p>
     *
     * @param targetDate 선정 대상 날짜
     * @return 가장 오래전에 선정된 카테고리, 정보가 하나도 없으면 빈 값
     */
    @Override
    public Optional<InfoCategory> readLeastRecentlySelectedCategory(LocalDate targetDate) {
        return infoRepository.findLeastRecentlySelectedCategory(targetDate);
    }

    /**
     * 대상 날짜 이전의 오늘의 정보 선정 이력을 기준으로, 카테고리({@link InfoCategory}) 안에서 가장 오래전에 선정된 정보 ID({@link InfoId})를 조회하는 메서드
     *
     * <p> 한 번도 선정되지 않은 정보가 먼저 오며, 마지막 선정일이 같으면 무작위로 선택한다.
     *     선정 이력은 선정 방식(관리자 지정·자동 선정)과 관계없이 반영한다. </p>
     *
     * @param category   정보 카테고리
     * @param targetDate 선정 대상 날짜
     * @return 가장 오래전에 선정된 정보 ID 객체, 카테고리에 정보가 없으면 빈 값
     */
    @Override
    public Optional<InfoId> readLeastRecentlySelectedId(InfoCategory category, LocalDate targetDate) {
        return infoRepository.findLeastRecentlySelectedId(category, targetDate)
                .map(InfoId::new);
    }
}
