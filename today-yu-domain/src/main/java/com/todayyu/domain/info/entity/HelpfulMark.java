package com.todayyu.domain.info.entity;

import com.todayyu.domain.info.vo.HelpfulMarkId;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.member.vo.MemberId;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class HelpfulMark {
    private HelpfulMarkId id;
    private InfoId infoId;
    private MemberId memberId;
    private LocalDateTime createdAt;
    
    private HelpfulMark(HelpfulMarkId id, InfoId infoId, MemberId memberId, LocalDateTime createdAt) {
        this.id = id;
        this.infoId = infoId;
        this.memberId = memberId;
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HelpfulMark that)) return false;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    
    public static HelpfulMark withoutId(InfoId infoId, MemberId memberId, LocalDateTime createdAt) {
        validateRequiredFields(infoId, memberId, createdAt);
        return new HelpfulMark(null, infoId, memberId, createdAt);
    }
    
    public static HelpfulMark withId(HelpfulMarkId id, InfoId infoId, MemberId memberId, LocalDateTime createdAt) {
        if (id == null) {
            throw new IllegalArgumentException("'도움이 되는 정보에요' ID는 비어있을 수 없습니다.");
        }
        
        validateRequiredFields(infoId, memberId, createdAt);
        return new HelpfulMark(id, infoId, memberId, createdAt);
    }
    
    /**
     * '도움이 되는 정보에요' 생성 시 필수 입력 필드가 유효한지 검사하는 정적 메서드
     *
     * @param infoId 정보 ID
     * @param memberId 회원 ID
     * @param createdAt 생성 시각
     * @throws IllegalArgumentException 필수 입력 필드가 누락된 경우
     * <ul>
     *     <li> {@code infoId}가 비어있는 경우 </li>
     *     <li> {@code memberId}가 비어있는 경우 </li>
     *     <li> {@code createdAt}이 비어있는 경우 </li>
     * </ul>
     */
    private static void validateRequiredFields(InfoId infoId, MemberId memberId, LocalDateTime createdAt) {
        if (infoId == null) {
            throw new IllegalArgumentException("정보 ID는 비어있을 수 없습니다.");
        }
        
        if (memberId == null) {
            throw new IllegalArgumentException("회원 ID는 비어있을 수 없습니다.");
        }
        
        if (createdAt == null) {
            throw new IllegalArgumentException("생성 시각은 비어있을 수 없습니다.");
        }
    }
}
