package com.todayyu.persistence.info.entity;

import com.todayyu.domain.info.vo.TodayInfoSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(
        name = "today_info",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_today_info_display_date_info_id",
                columnNames = {"display_date", "info_id"}
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodayInfoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "display_date", nullable = false)
    private LocalDate displayDate;
    
    @Column(name = "info_id", nullable = false)
    private Long infoId;
    
    @Column(name = "source", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private TodayInfoSource source;
    
    @Column(name = "notified_at")
    private LocalDateTime notifiedAt;
    
    @Builder
    public TodayInfoJpaEntity(
            LocalDate displayDate,
            Long infoId,
            TodayInfoSource source,
            LocalDateTime notifiedAt
    ) {
        this.displayDate = displayDate;
        this.infoId = infoId;
        this.source = source;
        this.notifiedAt = notifiedAt;
    }
}
