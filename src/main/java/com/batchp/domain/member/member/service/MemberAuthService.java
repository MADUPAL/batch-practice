package com.batchp.domain.member.member.service;

import com.batchp.domain.member.member.dto.TokenResponse;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.member.token.entity.RefreshToken;
import com.batchp.domain.member.token.repository.RefreshTokenRepository;
import com.batchp.global.auth.JwtProvider;
import com.batchp.global.globalException.DuplicateResourceException;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberAuthService {
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Value("${jwt.refresh-days}")
    private long refreshDays;

    public Long signup(String email, String password, String address, String zipcode) {
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("이미 존재하는 이메일 입니다. email: " + email);
        }
        String hash = passwordEncoder.encode(password);
        Member member = Member.createUser(email, hash, address, zipcode);
        memberRepository.save(member);

        return member.getId();
    }

    public Long makeAdmin(String email, String password, String address, String zipcode) {
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("이미 존재하는 이메일 입니다. email: " + email);
        }
        String hash = passwordEncoder.encode(password);
        Member member = Member.createAdmin(email, hash, address, zipcode);
        memberRepository.save(member);

        return member.getId();
    }

    public TokenResponse login(String email, String password) {
        Member member = memberRepository.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("이메일 또는 비밀번호가 올바르지 않습니다.")
        );
        if(!passwordEncoder.matches(password, member.getPasswordHash())) {
            throw new ResourceNotFoundException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        //access, refresh토큰 발급
        String accessToken = jwtProvider.createAccessToken(member);
        String refreshToken = jwtProvider.createRefreshToken(member);

        LocalDateTime expiresAt = LocalDateTime.now().plusDays(refreshDays);
        //refresh토큰은 db에 저장
        refreshTokenRepository.save(RefreshToken.issue(member.getId(), refreshToken, expiresAt));

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        if (!jwtProvider.isType(refreshToken, "refresh")) {
            throw new IllegalArgumentException("refresh token이 아닙니다.");
        }
        RefreshToken saved = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new ResourceNotFoundException("유효하지 않은 refresh token입니다."));

        if(saved.isExpired()) {
            throw new IllegalArgumentException("refresh token이 만료되었습니다");
        }

        //새 access 발급
        Long memberId = jwtProvider.getMemberId(refreshToken);
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 사용자가 존재하지 않습니다.".formatted(memberId)));

        String newAccess = jwtProvider.createAccessToken(member);

        return new TokenResponse(newAccess, refreshToken);
    }

    public void logout(String refreshToken) {
        refreshTokenRepository.deleteByToken(refreshToken);
    }
}
