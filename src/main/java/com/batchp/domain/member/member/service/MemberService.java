package com.batchp.domain.member.member.service;

import com.batchp.domain.member.member.dto.MemberDetailDto;
import com.batchp.domain.member.member.dto.MemberSummaryDto;
import com.batchp.domain.member.member.entity.Role;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository memberRepository;

    public List<MemberSummaryDto> getMembers() {
        return memberRepository.findAll()
                .stream()
                .map(MemberSummaryDto::from)
                .toList();
    }

    public MemberDetailDto getMemberDetail(long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 회원이 없습니다.".formatted(memberId)));
        return MemberDetailDto.from(member);
    }


    public long countAdmin() {
        return memberRepository.countByRole(Role.ADMIN);
    }

    public long countUser() {
        return memberRepository.countByRole(Role.USER);
    }
}
