package com.batchp.domain.member.member.controller;

import com.batchp.domain.member.member.dto.MemberDetailDto;
import com.batchp.domain.member.member.dto.MemberJoinResponse;
import com.batchp.domain.member.member.dto.MemberSummaryDto;
import com.batchp.domain.member.member.service.MemberOrderQueryService;
import com.batchp.domain.member.member.service.MemberService;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.global.resultData.ResultData;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/member")
@RequiredArgsConstructor
public class ApiV1MemberController {
    private final MemberService memberService;
    private final MemberOrderQueryService memberOrderQueryService;

    @GetMapping
    public List<MemberSummaryDto> getMembers() {
        return memberService.getMembers();
    }

    @GetMapping("/{memberId}")
    public MemberDetailDto getMember(@PathVariable long memberId) {
        return memberService.getMemberDetail(memberId);
    }

    @GetMapping("/{memberId}/orders")
    public List<OrderSummaryDto> getMemberOrders(@PathVariable long memberId) {
        return memberOrderQueryService.getOrderOfMember(memberId);
    }

    record MemberJoinReqBody(
            @Email
            @NotBlank
            String email,
            @NotBlank
            String address,
            @NotBlank
            String zipcode
    ) {}
    @PostMapping
    public ResultData<MemberJoinResponse> join(
            @RequestBody MemberJoinReqBody reqBody
    ) {
        MemberJoinResponse memberJoinResponse = memberService.joinUser(reqBody.email(), reqBody.address(), reqBody.zipcode());

        return new ResultData<>(
                "201-1",
                "%d번 회원이 생성되었습니다".formatted(memberJoinResponse.id()),
                memberJoinResponse
        );
    }
}
