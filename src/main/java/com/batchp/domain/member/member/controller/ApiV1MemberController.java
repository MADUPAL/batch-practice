package com.batchp.domain.member.member.controller;

import com.batchp.domain.member.member.dto.MemberDetailDto;
import com.batchp.domain.member.member.dto.MemberJoinResponse;
import com.batchp.domain.member.member.dto.MemberSummaryDto;
import com.batchp.domain.member.member.service.MemberOrderQueryService;
import com.batchp.domain.member.member.service.MemberService;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.global.resultData.ResultData;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class ApiV1MemberController {
    private final MemberService memberService;
    private final MemberOrderQueryService memberOrderQueryService;

    @GetMapping("/my/orders")
    public List<OrderSummaryDto> getMyOrders(HttpServletRequest httpServletRequest) {
        Long actorId = (Long) httpServletRequest.getAttribute("userid");
        return memberOrderQueryService.getOrderOfMember(actorId);
    }

}
