package com.batchp.domain.member.member.controller;

import com.batchp.domain.member.member.dto.TokenResponse;
import com.batchp.domain.member.member.service.MemberAuthService;
import com.batchp.global.resultData.ResultData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class ApiV1MemberAuthController {

    private final MemberAuthService memberAuthService;

    record MemberSignupRequest (
        @Email
        @NotBlank
        String email,
        @NotBlank
        String password,
        @NotBlank
        String address,
        @NotBlank
        String zipcode
    ) {}
    @PostMapping("/signup")
    public ResultData<Long> signup(@Valid @RequestBody MemberSignupRequest req) {
        Long memberId = memberAuthService.signup(
                req.email(),
                req.password(),
                req.address(),
                req.zipcode()
        );
        return new ResultData<>(
                "201-1",
                "%d번 회원이 생성되었습니다.".formatted(memberId),
                memberId
        );
    }
    record MemberLoginRequest (
            @Email
            @NotBlank
            String email,
            @NotBlank
            String password
    ) {}
    @PostMapping("/login")
    public ResultData<TokenResponse> login(@Valid @RequestBody MemberLoginRequest req) {
        TokenResponse tokenResponse = memberAuthService.login(req.email(), req.password());

        return new ResultData<>(
                "200-1",
                "로그인 완료",
                tokenResponse
        );
    }

    record MemberRefreshRequest (
            @NotBlank
            String refreshToken
    ) {}
    @PostMapping("/refresh")
    public ResultData<TokenResponse> refresh(@Valid @RequestBody MemberRefreshRequest req) {
        TokenResponse tokenResponse = memberAuthService.refresh(req.refreshToken());

        return new ResultData<>(
                "200-1",
                "갱신 완료",
                tokenResponse
        );
    }

    @PostMapping("/logout")
    public ResultData<Void> logout(@Valid @RequestBody MemberRefreshRequest req) {
        memberAuthService.logout(req.refreshToken());

        return new ResultData<>(
                "200-1",
                "로그아웃 완료"
        );
    }
}
