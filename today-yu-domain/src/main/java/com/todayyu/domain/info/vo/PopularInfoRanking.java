package com.todayyu.domain.info.vo;

import lombok.Getter;

import java.util.Objects;

@Getter
public class PopularInfoRanking {
    private final Integer value;
    
    public PopularInfoRanking(Integer value) {
        if (value == null) {
            throw new IllegalArgumentException("인기 정보 순위는 비어있을 수 없습니다.");
        }
        
        if (value < 1) {
            throw new IllegalArgumentException("인기 정보 순위는 1 이상이어야 합니다.");
        }
        
        this.value = value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PopularInfoRanking that)) return false;
        return Objects.equals(value, that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
