package com.todayyu.domain.info.entity;

import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.PopularInfoId;
import com.todayyu.domain.info.vo.PopularInfoRanking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PopularInfoTest {

    private static final PopularInfoId POPULAR_INFO_ID = new PopularInfoId(1L);
    private static final PopularInfoRanking RANKING = new PopularInfoRanking(1);
    private static final InfoId INFO_ID = new InfoId(1L);
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 14, 0, 0);

    @Test
    @DisplayName("아이디가 없는 신규 인기 정보를 생성할 수 있다")
    void createWithoutId() {
        // when
        PopularInfo popularInfo = PopularInfo.withoutId(RANKING, INFO_ID, CREATED_AT);

        // then
        assertNull(popularInfo.getId());
        assertEquals(RANKING, popularInfo.getRanking());
        assertEquals(INFO_ID, popularInfo.getInfoId());
        assertEquals(CREATED_AT, popularInfo.getCreatedAt());
    }

    @Test
    @DisplayName("순위 없이 신규 인기 정보를 생성할 수 없다")
    void createWithoutIdWithoutRanking() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withoutId(null, INFO_ID, CREATED_AT));
    }

    @Test
    @DisplayName("정보 아이디 없이 신규 인기 정보를 생성할 수 없다")
    void createWithoutIdWithoutInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withoutId(RANKING, null, CREATED_AT));
    }

    @Test
    @DisplayName("생성 시각 없이 신규 인기 정보를 생성할 수 없다")
    void createWithoutIdWithoutCreatedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withoutId(RANKING, INFO_ID, null));
    }

    @Test
    @DisplayName("저장된 정보로 아이디를 가진 인기 정보를 생성할 수 있다")
    void createWithId() {
        // when
        PopularInfo popularInfo = PopularInfo.withId(POPULAR_INFO_ID, RANKING, INFO_ID, CREATED_AT);

        // then
        assertEquals(POPULAR_INFO_ID, popularInfo.getId());
        assertEquals(RANKING, popularInfo.getRanking());
        assertEquals(INFO_ID, popularInfo.getInfoId());
        assertEquals(CREATED_AT, popularInfo.getCreatedAt());
    }

    @Test
    @DisplayName("아이디 없이 저장된 인기 정보를 생성할 수 없다")
    void createWithIdWithoutPopularInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withId(null, RANKING, INFO_ID, CREATED_AT));
    }

    @Test
    @DisplayName("순위 없이 저장된 인기 정보를 생성할 수 없다")
    void createWithIdWithoutRanking() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withId(POPULAR_INFO_ID, null, INFO_ID, CREATED_AT));
    }

    @Test
    @DisplayName("정보 아이디 없이 저장된 인기 정보를 생성할 수 없다")
    void createWithIdWithoutInfoId() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withId(POPULAR_INFO_ID, RANKING, null, CREATED_AT));
    }

    @Test
    @DisplayName("생성 시각 없이 저장된 인기 정보를 생성할 수 없다")
    void createWithIdWithoutCreatedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> PopularInfo.withId(POPULAR_INFO_ID, RANKING, INFO_ID, null));
    }

    @Test
    @DisplayName("아이디가 같은 인기 정보는 순위와 정보가 달라도 같은 인기 정보이다")
    void equalsById() {
        PopularInfo popularInfo = PopularInfo.withId(POPULAR_INFO_ID, RANKING, INFO_ID, CREATED_AT);
        PopularInfo other = PopularInfo.withId(POPULAR_INFO_ID, new PopularInfoRanking(2), new InfoId(2L), CREATED_AT);

        assertEquals(popularInfo, other);
        assertEquals(popularInfo.hashCode(), other.hashCode());
    }

    @Test
    @DisplayName("아이디가 다른 인기 정보는 순위와 정보가 같아도 다른 인기 정보이다")
    void notEqualsById() {
        PopularInfo popularInfo = PopularInfo.withId(POPULAR_INFO_ID, RANKING, INFO_ID, CREATED_AT);
        PopularInfo other = PopularInfo.withId(new PopularInfoId(2L), RANKING, INFO_ID, CREATED_AT);

        assertNotEquals(popularInfo, other);
    }
}
