package com.batchp.domain.member.member.controller;

import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.member.token.repository.RefreshTokenRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class Api1V1MemberAuthControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    MemberRepository memberRepository;

    @Autowired(required = false)
    RefreshTokenRepository refreshTokenRepository;

    private final String email = "user1@test.com";
    private final String password = "pw1234!";

    @Test
    @DisplayName("success [POST] /api/v1/auth/signup -- [signup] response: memberId")
    public void t1_signup_success() throws Exception {
        //given
        String body = """
                {
                    "email": "%s",
                    "password": "%s",
                    "address": "서울",
                    "zipcode": "12345"
                }
                """.formatted(email, password);
        //when
        ResultActions resultActions = mvc.perform(
                post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
        ).andDo(print());

        Member member = memberRepository.findByEmail(email).get();
        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1MemberAuthController.class))
                .andExpect(handler().methodName("signup"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultCode").value("201-1"))
                .andExpect(jsonPath("$.msg").value("%d번 회원이 생성되었습니다.".formatted(member.getId())))
                .andExpect(jsonPath("$.data").value(member.getId()));


        assertThat(memberRepository.findByEmail(email)).isPresent();
    }

    @Test
    @DisplayName("success [POST] /api/v1/auth/login -- [login] response: tokenResponse")
    public void t2_login_success() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s",
                                  "address": "서울",
                                  "zipcode": "12345"
                                }
                                """.formatted(email, password))
        ).andExpect(status().isCreated());
        //when
        ResultActions resultActions = mvc.perform(
                post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(email, password))
        ).andDo(print());

        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1MemberAuthController.class))
                .andExpect(handler().methodName("login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("로그인 완료"))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.data.accessToken").isString())
                .andExpect(jsonPath("$.data.refreshToken").isString());

        if (refreshTokenRepository != null) {
            assertThat(refreshTokenRepository.count()).isGreaterThan(0);
        }
    }

    @Test
    @DisplayName("success [POST] /api/v1/auth/refresh -- [refresh] response: tokenResponse")
    public void t3_refresh_success() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s",
                                  "address": "서울",
                                  "zipcode": "12345"
                                }
                                """.formatted(email, password))
        ).andExpect(status().isCreated());

        String loginResponse = mvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "%s",
                                          "password": "%s"
                                        }
                                        """.formatted(email, password))
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        //when
        //응답 json refreshToken 가져오기
        JsonNode root = objectMapper.readTree(loginResponse);
        String refreshToken = root.path("data").path("refreshToken").asString();
        assertThat(refreshToken).isNotBlank();

        ResultActions resultActions = mvc.perform(
                post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "refreshToken": "%s" }
                                """.formatted(refreshToken))
        ).andDo(print());
        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1MemberAuthController.class))
                .andExpect(handler().methodName("refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("갱신 완료"))
                .andExpect(jsonPath("$.data.accessToken").isString())
                .andExpect(jsonPath("$.data.refreshToken").isString());
    }

    @Test
    @DisplayName("success [POST] /api/v1/auth/logout -- [logout]")
    public void t4_logout_success() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s",
                                  "address": "서울",
                                  "zipcode": "12345"
                                }
                                """.formatted(email, password))
        ).andExpect(status().isCreated());

        String loginResponse = mvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "%s",
                                          "password": "%s"
                                        }
                                        """.formatted(email, password))
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String refreshToken = objectMapper.readTree(loginResponse).path("data").path("refreshToken").asText();
        assertThat(refreshToken).isNotBlank();
        //when
        ResultActions resultActions = mvc.perform(
                post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "refreshToken": "%s" }
                                """.formatted(refreshToken))
        ).andDo(print());
        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1MemberAuthController.class))
                .andExpect(handler().methodName("logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("로그아웃 완료"))
                .andExpect(jsonPath("$.data").doesNotExist());

        if (refreshTokenRepository != null) {
            // 보수적으로: 적어도 유효 토큰이 줄었다 정도
            assertThat(refreshTokenRepository.count()).isEqualTo(0);
        }
    }
    
    @Test
    @DisplayName("fail [POST] /api/v1/auth/signup -- [signup]")
    public void t5_signup_validation_fail() throws Exception {
        //given
        String body = """
                {
                  "email": "not-an-email",
                  "password": "",
                  "address": "서울",
                  "zipcode": "12345"
                }
                """;

        //when
        ResultActions resultActions = mvc.perform(
                        post("/api/v1/auth/signup")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                ).andDo(print());

        //then
        resultActions
                .andExpect(status().isBadRequest());
    }
}
