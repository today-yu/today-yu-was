package com.todayyu.persistence.info.repository;

import com.todayyu.persistence.info.entity.TodayInfoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface TodayInfoJpaRepository extends JpaRepository<TodayInfoJpaEntity, Long>, CustomTodayInfoRepository {
    boolean existsByDisplayDate(LocalDate displayDate);
}
