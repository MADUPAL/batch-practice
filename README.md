## JWT를 이용한 로그인
**사용한 라이브러리**
```gradle
// 비밀번호 해시
implementation("org.springframework.security:spring-security-crypto")

// JWT
implementation("io.jsonwebtoken:jjwt-api:0.12.5")
runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.5")
runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.5")
```

구현은 spring security없이 진행했고 OncePerRequestFilter를 상속한 JwtAuthFilter를 필터로 사용했습니다.

과정은 다음과 같습니다.

```text
요청 들어옴
 ↓
OncePerRequestFilter 체크
 ↓
shouldNotFilter?
 ├─ yes → 바로 controller
 └─ no
     ↓
Authorization 헤더 확인
 ↓
JWT 검증
 ↓
request.setAttribute("userId", userId)
 ↓
Controller
```
JWT토큰은 accessToken과 refreshToken 두가지를 사용했습니다.

전체적인 흐름은 다음과 같습니다.
```text
회원가입은 이메일, 비밀번호 받아서 db에 저장(비밀번호는 해시해서 저장)

로그인할때는 이메일, 비밀번호 체크하고, 유효하면 access, refresh토큰 발급해서 클라이언트에게 주고, db에는 refresh저장

권한이 필요한 api요청시에 access 토큰으로 접근, 만료되면 (api/auth/refresh)해서 새로 access발급받음

API 요청 (access token 포함)
서버 401 응답 (만료)
클라이언트가 감지
refresh API 호출
새 access token 저장
원래 요청 다시 시도
로그아웃할때 서버로refresh토큰을 보내고 서버는 db에서 refresh토큰 삭제
이렇게하면 access토큰을 갱신할 수 없기 때문에 사실상 로그아웃
```
## 스케줄러
14시에 PAID상태의 주문을 처리하는 스케줄러

30분이 지나도록 결제하지 않은 주문(PENDING상태)의 주문을 모아서 처리하는 스케줄러

총 2가지가 있습니다.

## 토스 결제
Payment entity에 결제 기록 저장
Order와 Payment는 1:N 관계

- - -
<img width="1400" height="799" alt="image" src="https://github.com/user-attachments/assets/28f13396-de5c-4143-aff4-4ce2411fcb5a" />
<img width="1031" height="742" alt="image" src="https://github.com/user-attachments/assets/346e700e-9bcb-489c-8eed-26e2d8e3c9bd" />
