package com.todayyu.persistence.info.mapper;

import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoId;
import com.todayyu.persistence.common.Mapper;
import com.todayyu.persistence.info.entity.TodayInfoJpaEntity;

@Mapper
public class TodayInfoMapper {

    /**
     * {@link TodayInfo}를 {@link TodayInfoJpaEntity}로 변환하는 메서드
     *
     * @param domainEntity {@link TodayInfo} 객체
     * @return {@link TodayInfoJpaEntity} 객체
     */
    public TodayInfoJpaEntity toJpaEntity(TodayInfo domainEntity) {
        return TodayInfoJpaEntity.builder()
                .displayDate(domainEntity.getDisplayDate())
                .infoId(domainEntity.getInfoId().getValue())
                .source(domainEntity.getSource())
                .notifiedAt(domainEntity.getNotifiedAt())
                .build();
    }

    /**
     * {@link TodayInfoJpaEntity}를 {@link TodayInfo}로 변환하는 메서드
     *
     * @param jpaEntity {@link TodayInfoJpaEntity} 객체
     * @return {@link TodayInfo} 객체
     */
    public TodayInfo toDomain(TodayInfoJpaEntity jpaEntity) {
        return TodayInfo.withId(
                new TodayInfoId(jpaEntity.getId()),
                jpaEntity.getDisplayDate(),
                new InfoId(jpaEntity.getInfoId()),
                jpaEntity.getSource(),
                jpaEntity.getNotifiedAt()
        );
    }
}
