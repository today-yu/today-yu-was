package com.todayyu.apis.user.info.controller;

import com.todayyu.apis.user.common.dto.CursorResponse;
import com.todayyu.apis.common.response.SuccessResponse;
import com.todayyu.apis.common.security.principal.CustomUserDetails;
import com.todayyu.apis.user.info.dto.request.GetInfosRequest;
import com.todayyu.apis.user.info.dto.response.InfoCursorResponse;
import com.todayyu.apis.user.info.dto.response.InfoDetailResponse;
import com.todayyu.apis.user.info.dto.response.InfoSummaryResponse;
import com.todayyu.application.common.dto.CursorResult;
import com.todayyu.application.info.dto.query.GetInfoDetailQuery;
import com.todayyu.application.info.dto.query.GetPopularInfosQuery;
import com.todayyu.application.info.dto.query.GetTodayInfosQuery;
import com.todayyu.application.info.dto.InfoCursor;
import com.todayyu.application.info.dto.result.InfoDetailResult;
import com.todayyu.application.info.dto.result.InfoSummaryResult;
import com.todayyu.application.info.usecase.GetInfoDetailUsecase;
import com.todayyu.application.info.usecase.GetInfosUsecase;
import com.todayyu.application.info.usecase.GetPopularInfosUsecase;
import com.todayyu.application.info.usecase.GetTodayInfosUsecase;
import com.todayyu.domain.info.vo.InfoId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/infos")
@RequiredArgsConstructor
public class InfoController {
    private final GetInfosUsecase getInfosUsecase;
    private final GetInfoDetailUsecase getInfoDetailUsecase;
    private final GetPopularInfosUsecase getPopularInfosUsecase;
    private final GetTodayInfosUsecase getTodayInfosUsecase;
    
    @GetMapping
    public ResponseEntity<?> getInfos(
            @Valid GetInfosRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CursorResult<InfoSummaryResult, InfoCursor> result
                = getInfosUsecase.getInfos(request.toQuery(userDetails.getMemberId()));
        
        return ResponseEntity.ok(
                SuccessResponse.from(
                        "정보 조회에 성공하였습니다.",
                        CursorResponse.of(result, InfoSummaryResponse::from, InfoCursorResponse::from)
                )
        );
    }
    
    @GetMapping("/popular")
    public ResponseEntity<?> getPopularInfos(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        GetPopularInfosQuery query = new GetPopularInfosQuery(userDetails.getMemberId());
        List<InfoSummaryResponse> response = getPopularInfosUsecase.getPopularInfos(query).stream()
                .map(InfoSummaryResponse::from)
                .toList();
        
        return ResponseEntity.ok(
                SuccessResponse.from("최근 인기 정보 조회에 성공하였습니다.", response)
        );
    }
    
    @GetMapping("/today")
    public ResponseEntity<?> getTodayInfos(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        GetTodayInfosQuery query = new GetTodayInfosQuery(userDetails.getMemberId());
        List<InfoSummaryResponse> response = getTodayInfosUsecase.getTodayInfos(query).stream()
                .map(InfoSummaryResponse::from)
                .toList();
        
        return ResponseEntity.ok(
                SuccessResponse.from("오늘의 정보 조회에 성공하였습니다.", response)
        );
    }
    
    @GetMapping("/{infoId}")
    public ResponseEntity<?> getInfoDetail(
            @PathVariable(name = "infoId") Long infoId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        GetInfoDetailQuery query = new GetInfoDetailQuery(new InfoId(infoId), userDetails.getMemberId());
        InfoDetailResult result = getInfoDetailUsecase.getInfoDetail(query);
        
        return ResponseEntity.ok(
                SuccessResponse.from("정보 상세 조회에 성공하였습니다.", InfoDetailResponse.from(result))
        );
    }
}
