package com.batchp.domain.member.member.repository;

import com.batchp.domain.member.member.entity.Role;
import com.batchp.domain.member.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);
    int countByRole(Role role);
    boolean existsByEmail(String email);
}
