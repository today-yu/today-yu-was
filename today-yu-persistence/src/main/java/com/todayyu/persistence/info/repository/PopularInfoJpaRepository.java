package com.todayyu.persistence.info.repository;

import com.todayyu.persistence.info.entity.PopularInfoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PopularInfoJpaRepository extends JpaRepository<PopularInfoJpaEntity, Long>, CustomPopularInfoRepository {
}
