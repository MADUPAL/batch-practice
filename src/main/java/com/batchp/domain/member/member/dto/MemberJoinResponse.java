package com.batchp.domain.member.member.dto;

import com.batchp.domain.member.member.entity.Grade;
import com.batchp.domain.member.member.entity.Member;

public record MemberJoinResponse(
        long id,
        String email,
        Grade grade
) {
    public static MemberJoinResponse from(Member m) {
        return new MemberJoinResponse(m.getId(), m.getEmail(), m.getGrade());
    }
}