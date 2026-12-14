package com.todayyu.application.info.dto.query;

import com.todayyu.domain.member.vo.MemberId;

public record GetPopularInfosQuery(
        MemberId memberId
) {
    public GetPopularInfosQuery {
        if (memberId == null) {
            throw new IllegalArgumentException("회원 ID는 비어있을 수 없습니다.");
        }
    }
}
