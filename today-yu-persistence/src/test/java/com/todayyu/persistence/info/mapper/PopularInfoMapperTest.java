package com.todayyu.persistence.info.mapper;

import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import com.todayyu.persistence.info.entity.PopularInfoJpaEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PopularInfoMapperTest {
    private static final Long POPULAR_INFO_ID = 1L;
    private static final Integer RANKING = 1;
    private static final Long INFO_ID = 100L;
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 14, 0, 0);

    private final PopularInfoMapper mapper = new PopularInfoMapper();

    @Test
    @DisplayName("신규 인기 정보를 아이디가 없는 JPA 엔티티로 변환한다")
    void toJpaEntity() {
        // given
        PopularInfo popularInfo = PopularInfo.withoutId(new PopularInfoRanking(RANKING), new InfoId(INFO_ID), CREATED_AT);

        // when
        PopularInfoJpaEntity jpaEntity = mapper.toJpaEntity(popularInfo);

        // then
        assertNull(jpaEntity.getId());
        assertEquals(RANKING, jpaEntity.getRanking());
        assertEquals(INFO_ID, jpaEntity.getInfoId());
        assertEquals(CREATED_AT, jpaEntity.getCreatedAt());
    }

    @Test
    @DisplayName("인기 정보 JPA 엔티티를 아이디를 가진 인기 정보로 변환한다")
    void toDomain() {
        // given
        PopularInfoJpaEntity jpaEntity = PopularInfoJpaEntity.builder()
                .ranking(RANKING)
                .infoId(INFO_ID)
                .createdAt(CREATED_AT)
                .build();
        ReflectionTestUtils.setField(jpaEntity, "id", POPULAR_INFO_ID);

        // when
        PopularInfo popularInfo = mapper.toDomain(jpaEntity);

        // then
        assertEquals(new PopularInfoId(POPULAR_INFO_ID), popularInfo.getId());
        assertEquals(new PopularInfoRanking(RANKING), popularInfo.getRanking());
        assertEquals(new InfoId(INFO_ID), popularInfo.getInfoId());
        assertEquals(CREATED_AT, popularInfo.getCreatedAt());
    }
}
