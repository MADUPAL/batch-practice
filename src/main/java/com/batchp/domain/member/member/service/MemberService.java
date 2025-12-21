package com.batchp.domain.member.member.service;

import com.batchp.domain.member.member.dto.MemberDetailDto;
import com.batchp.domain.member.member.dto.MemberJoinResponse;
import com.batchp.domain.member.member.dto.MemberSummaryDto;
import com.batchp.domain.member.member.entity.Grade;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.global.globalException.DuplicateResourceException;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    @Transactional
    public MemberJoinResponse joinUser(String email, String address, String zipcode) {
        Optional<Member> byEmail = memberRepository.findByEmail(email);
        if(byEmail.isPresent()) {
            throw new DuplicateResourceException("이미 존재하는 회원입니다.");
        }
        Member member = Member.createUser(email, address, zipcode);
        Member saved = memberRepository.save(member);

        return MemberJoinResponse.from(saved);
    }

    @Transactional
    public MemberJoinResponse joinAdmin(String email, String address, String zipcode) {
        Optional<Member> byEmail = memberRepository.findByEmail(email);
        if(byEmail.isPresent()) {
            throw new DuplicateResourceException("이미 존재하는 회원입니다.");
        }
        Member member = Member.createAdmin(email, address, zipcode);
        Member saved = memberRepository.save(member);

        return MemberJoinResponse.from(saved);
    }

    public long countAdmin() {
        return memberRepository.countByGrade(Grade.ADMIN);
    }
}
