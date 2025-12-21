package com.batchp.domain.member.member.dto;

import com.batchp.domain.member.member.entity.Grade;
import com.batchp.domain.member.member.entity.Member;

import java.time.LocalDateTime;

public record MemberDetailDto(
        long id,
        String email,
        String address,
        String zipcode,
        Grade grade,
        LocalDateTime createDate,
        LocalDateTime modifyDate
) {
    public static MemberDetailDto from(Member m) {
        return new MemberDetailDto(
                m.getId(),
                m.getEmail(),
                m.getAddress(),
                m.getZipcode(),
                m.getGrade(),
                m.getCreateDate(),
                m.getModifyDate()
        );
    }
}
