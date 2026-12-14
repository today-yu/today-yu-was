package com.todayyu.persistence.info.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "popular_info")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PopularInfoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ranking", nullable = false)
    private Integer ranking;
    
    @Column(name = "info_id", nullable = false)
    private Long infoId;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Builder
    public PopularInfoJpaEntity(Integer ranking, Long infoId, LocalDateTime createdAt) {
        this.ranking = ranking;
        this.infoId = infoId;
        this.createdAt = createdAt;
    }
}
