package com.todayyu.domain.info.entity;

import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoId;
import com.todayyu.domain.info.vo.TodayInfoSource;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class TodayInfo {
    private TodayInfoId id;
    private LocalDate displayDate;
    private InfoId infoId;
    private TodayInfoSource source;
    private LocalDateTime notifiedAt;
    
    private TodayInfo(
            TodayInfoId id,
            LocalDate displayDate,
            InfoId infoId,
            TodayInfoSource source,
            LocalDateTime notifiedAt
    ) {
        this.id = id;
        this.displayDate = displayDate;
        this.infoId = infoId;
        this.source = source;
        this.notifiedAt = notifiedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TodayInfo that)) return false;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    
    /**
     * 신규 오늘의 정보를 생성하는 정적 팩토리 메서드
     *
     * <p> 신규 오늘의 정보는 알림을 발송하기 전이므로 알림 발송 시각이 비어있다. </p>
     */
    public static TodayInfo withoutId(LocalDate displayDate, InfoId infoId, TodayInfoSource source) {
        validateRequiredFields(displayDate, infoId, source);
        return new TodayInfo(null, displayDate, infoId, source, null);
    }
    
    /**
     * 저장된 오늘의 정보를 생성하는 정적 팩토리 메서드
     *
     * <p> 알림을 발송하기 전이라면 {@code notifiedAt}은 비어있을 수 있다. </p>
     */
    public static TodayInfo withId(
            TodayInfoId id,
            LocalDate displayDate,
            InfoId infoId,
            TodayInfoSource source,
            LocalDateTime notifiedAt
    ) {
        if (id == null) {
            throw new IllegalArgumentException("오늘의 정보 ID는 비어있을 수 없습니다.");
        }
        
        validateRequiredFields(displayDate, infoId, source);
        return new TodayInfo(id, displayDate, infoId, source, notifiedAt);
    }
    
    /**
     * 오늘의 정보 생성 시 필수 입력 필드가 유효한지 검사하는 정적 메서드
     *
     * @param displayDate 노출일
     * @param infoId 정보 ID
     * @param source 선정 방식
     * @throws IllegalArgumentException 필수 입력 필드가 누락된 경우
     * <ul>
     *     <li> {@code displayDate}가 비어있는 경우 </li>
     *     <li> {@code infoId}가 비어있는 경우 </li>
     *     <li> {@code source}가 비어있는 경우 </li>
     * </ul>
     */
    private static void validateRequiredFields(LocalDate displayDate, InfoId infoId, TodayInfoSource source) {
        if (displayDate == null) {
            throw new IllegalArgumentException("노출일은 비어있을 수 없습니다.");
        }
        
        if (infoId == null) {
            throw new IllegalArgumentException("정보 ID는 비어있을 수 없습니다.");
        }
        
        if (source == null) {
            throw new IllegalArgumentException("선정 방식은 비어있을 수 없습니다.");
        }
    }
}
