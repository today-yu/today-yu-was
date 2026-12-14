package com.todayyu.domain.info.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PopularInfoRankingTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 4})
    @DisplayName("1 이상의 값으로 인기 정보 순위를 생성할 수 있다")
    void create(int value) {
        PopularInfoRanking ranking = new PopularInfoRanking(value);

        assertEquals(value, ranking.getValue());
    }

    @Test
    @DisplayName("빈 값으로 인기 정보 순위를 생성할 수 없다")
    void createWithNull() {
        assertThrows(IllegalArgumentException.class, () -> new PopularInfoRanking(null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("1 미만의 값으로 인기 정보 순위를 생성할 수 없다")
    void createWithLessThanOne(int value) {
        assertThrows(IllegalArgumentException.class, () -> new PopularInfoRanking(value));
    }
}
