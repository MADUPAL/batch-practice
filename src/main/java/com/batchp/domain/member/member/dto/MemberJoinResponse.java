package com.batchp.domain.member.member.dto;

import com.batchp.domain.member.member.entity.Role;
import com.batchp.domain.member.member.entity.Member;

public record MemberJoinResponse(
        long id,
        String email,
        Role role
) {
    public static MemberJoinResponse from(Member m) {
        return new MemberJoinResponse(m.getId(), m.getEmail(), m.getRole());
    }
}