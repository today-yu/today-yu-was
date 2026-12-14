package com.todayyu.persistence.info.mapper;

import com.todayyu.domain.info.entity.PopularInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import com.todayyu.persistence.common.Mapper;
import com.todayyu.persistence.info.entity.PopularInfoJpaEntity;

@Mapper
public class PopularInfoMapper {
    /**
     * {@link PopularInfo}를 {@link PopularInfoJpaEntity}로 변환하는 메서드
     *
     * @param domainEntity {@link PopularInfo} 객체
     * @return {@link PopularInfoJpaEntity} 객체
     */
    public PopularInfoJpaEntity toJpaEntity(PopularInfo domainEntity) {
        return PopularInfoJpaEntity.builder()
                .ranking(domainEntity.getRanking().getValue())
                .infoId(domainEntity.getInfoId().getValue())
                .createdAt(domainEntity.getCreatedAt())
                .build();
    }
    
    /**
     * {@link PopularInfoJpaEntity}를 {@link PopularInfo}로 변환하는 메서드
     *
     * @param jpaEntity {@link PopularInfoJpaEntity} 객체
     * @return {@link PopularInfo} 객체
     */
    public PopularInfo toDomain(PopularInfoJpaEntity jpaEntity) {
        return PopularInfo.withId(
                new PopularInfoId(jpaEntity.getId()),
                new PopularInfoRanking(jpaEntity.getRanking()),
                new InfoId(jpaEntity.getInfoId()),
                jpaEntity.getCreatedAt()
        );
    }
}
