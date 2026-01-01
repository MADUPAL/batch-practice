package com.batchp.domain.member.member.controller;

import com.batchp.domain.member.member.dto.MemberDetailDto;
import com.batchp.domain.member.member.dto.MemberSummaryDto;
import com.batchp.domain.member.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/members")
@RequiredArgsConstructor
public class ApiV1AdminMemberController {
    private final MemberService memberService;

    @GetMapping
    public List<MemberSummaryDto> getMembers() {
        return memberService.getMembers();
    }

    @GetMapping("/{memberId}")
    public MemberDetailDto getMember(@PathVariable long memberId) {
        return memberService.getMemberDetail(memberId);
    }

}
