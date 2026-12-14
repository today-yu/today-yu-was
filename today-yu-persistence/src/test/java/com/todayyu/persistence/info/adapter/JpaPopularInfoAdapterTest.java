package com.todayyu.persistence.info.adapter;

import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import com.todayyu.persistence.info.entity.PopularInfoJpaEntity;
import com.todayyu.persistence.info.mapper.PopularInfoMapper;
import com.todayyu.persistence.info.repository.PopularInfoJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class JpaPopularInfoAdapterTest {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 14, 0, 0);

    @Mock
    private PopularInfoJpaRepository popularInfoRepository;

    @Mock
    private PopularInfoMapper popularInfoMapper;

    @InjectMocks
    private JpaPopularInfoAdapter popularInfoAdapter;

    @Test
    @DisplayName("인기 정보 목록을 JPA 엔티티로 변환해 저장하고, ID가 부여된 인기 정보 목록을 순서대로 반환한다")
    void saveAll() {
        // given
        // 신규 인기 정보는 ID가 없어 equals로 구분되지 않으므로, 매퍼 스텁은 참조(same)로 구분한다.
        PopularInfo first = PopularInfo.withoutId(new PopularInfoRanking(1), new InfoId(10L), CREATED_AT);
        PopularInfo second = PopularInfo.withoutId(new PopularInfoRanking(2), new InfoId(20L), CREATED_AT);
        PopularInfoJpaEntity firstJpaEntity = jpaEntity(null, 1, 10L);
        PopularInfoJpaEntity secondJpaEntity = jpaEntity(null, 2, 20L);
        PopularInfoJpaEntity savedFirstJpaEntity = jpaEntity(1L, 1, 10L);
        PopularInfoJpaEntity savedSecondJpaEntity = jpaEntity(2L, 2, 20L);
        PopularInfo savedFirst = PopularInfo.withId(
                new PopularInfoId(1L), new PopularInfoRanking(1), new InfoId(10L), CREATED_AT);
        PopularInfo savedSecond = PopularInfo.withId(
                new PopularInfoId(2L), new PopularInfoRanking(2), new InfoId(20L), CREATED_AT);

        given(popularInfoMapper.toJpaEntity(same(first))).willReturn(firstJpaEntity);
        given(popularInfoMapper.toJpaEntity(same(second))).willReturn(secondJpaEntity);
        given(popularInfoRepository.saveAll(List.of(firstJpaEntity, secondJpaEntity)))
                .willReturn(List.of(savedFirstJpaEntity, savedSecondJpaEntity));
        given(popularInfoMapper.toDomain(savedFirstJpaEntity)).willReturn(savedFirst);
        given(popularInfoMapper.toDomain(savedSecondJpaEntity)).willReturn(savedSecond);

        // when
        List<PopularInfo> result = popularInfoAdapter.saveAll(List.of(first, second));

        // then
        assertEquals(List.of(savedFirst, savedSecond), result);
        then(popularInfoRepository).should().saveAll(List.of(firstJpaEntity, secondJpaEntity));
    }

    @Test
    @DisplayName("저장된 인기 정보를 단일 DELETE 쿼리로 모두 삭제한다")
    void deleteAll() {
        // when
        popularInfoAdapter.deleteAll();

        // then
        then(popularInfoRepository).should().deleteAllInBatch();
        then(popularInfoMapper).shouldHaveNoInteractions();
    }

    private PopularInfoJpaEntity jpaEntity(Long popularInfoId, Integer ranking, Long infoId) {
        PopularInfoJpaEntity jpaEntity = PopularInfoJpaEntity.builder()
                .ranking(ranking)
                .infoId(infoId)
                .createdAt(CREATED_AT)
                .build();
        ReflectionTestUtils.setField(jpaEntity, "id", popularInfoId);
        return jpaEntity;
    }
}
