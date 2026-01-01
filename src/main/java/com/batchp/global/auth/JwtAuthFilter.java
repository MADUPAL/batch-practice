package com.batchp.global.auth;

import com.batchp.domain.member.member.entity.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/auth"); // auth는 패스
    }

    /**
     * Authorization 헤더의 access JWT를 검증하고
     * 해당 요청이 누구의 요청인지(userId)를
     * request에 표시만 해두는 역할
     * (Authorization bearer를 분석해서 access토큰이맞는 경우에 request에 userid를 설정해주는 코드)
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest req,
            HttpServletResponse res,
            FilterChain chain
    ) throws ServletException, IOException {

        String path = req.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        // 1. Authorization header읽기
        String auth = req.getHeader("Authorization");

        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);

            try {
                // 2. access token인지 확인
                if (!jwtProvider.isType(token, "access")) {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                // 3. token parsing
                Long userId = jwtProvider.getMemberId(token);
                String role = jwtProvider.getRole(token);

                // 4. request에 사용자정보 저장
                req.setAttribute("userId", userId);
                req.setAttribute("role", role);
            } catch (Exception e) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        // 5. 관리자 경로 권한 체크
        if (path.startsWith("/api/v1/admin")) {
            String role = (String) req.getAttribute("role");

            // 로그인 안 됨: 401
            if (role == null) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // 로그인은 됐지만 관리자 아님: 403
            if (!Role.ADMIN.name().equals(role)) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.setContentType("application/json");
                res.getWriter().write("""
                                        {
                                          "resultCode": "403-1",
                                          "msg": "관리자만 접근 가능합니다"
                                        }
                                        """);
                return;
            }
        }

        chain.doFilter(req, res);
    }
}