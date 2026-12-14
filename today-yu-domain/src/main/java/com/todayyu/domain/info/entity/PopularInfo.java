package com.todayyu.domain.info.entity;

import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class PopularInfo {
    private PopularInfoId id;
    private PopularInfoRanking ranking;
    private InfoId infoId;
    private LocalDateTime createdAt;
    
    private PopularInfo(PopularInfoId id, PopularInfoRanking ranking, InfoId infoId, LocalDateTime createdAt) {
        this.id = id;
        this.ranking = ranking;
        this.infoId = infoId;
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PopularInfo that)) return false;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    
    public static PopularInfo withoutId(PopularInfoRanking ranking, InfoId infoId, LocalDateTime createdAt) {
        validateRequiredFields(ranking, infoId, createdAt);
        return new PopularInfo(null, ranking, infoId, createdAt);
    }
    
    public static PopularInfo withId(PopularInfoId id, PopularInfoRanking ranking, InfoId infoId, LocalDateTime createdAt) {
        if (id == null) {
            throw new IllegalArgumentException("인기 정보 ID는 비어있을 수 없습니다.");
        }
        
        validateRequiredFields(ranking, infoId, createdAt);
        return new PopularInfo(id, ranking, infoId, createdAt);
    }
    
    /**
     * 인기 정보 생성 시 필수 입력 필드가 유효한지 검사하는 정적 메서드
     *
     * @param ranking 순위
     * @param infoId 정보 ID
     * @param createdAt 생성 시각
     * @throws IllegalArgumentException 필수 입력 필드가 누락된 경우
     * <ul>
     *     <li> {@code ranking}이 비어있는 경우 </li>
     *     <li> {@code infoId}가 비어있는 경우 </li>
     *     <li> {@code createdAt}이 비어있는 경우 </li>
     * </ul>
     */
    private static void validateRequiredFields(PopularInfoRanking ranking, InfoId infoId, LocalDateTime createdAt) {
        if (ranking == null) {
            throw new IllegalArgumentException("인기 정보 순위는 비어있을 수 없습니다.");
        }
        
        if (infoId == null) {
            throw new IllegalArgumentException("정보 ID는 비어있을 수 없습니다.");
        }
        
        if (createdAt == null) {
            throw new IllegalArgumentException("생성 시각은 비어있을 수 없습니다.");
        }
    }
}
