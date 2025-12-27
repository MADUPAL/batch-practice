package com.batchp.domain.member.member.dto;

import com.batchp.domain.member.member.entity.Role;
import com.batchp.domain.member.member.entity.Member;

import java.time.LocalDateTime;

public record MemberSummaryDto(
        long id,
        String email,
        Role role,
        LocalDateTime createDate
) {
    public static MemberSummaryDto from(Member m) {
        return new MemberSummaryDto(m.getId(), m.getEmail(), m.getRole(), m.getCreateDate());
    }
}
