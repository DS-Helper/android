# DS Helper 🤝
**달성군 무료 방문 봉사 서비스 | Volunteer Home-Visit Service App**

달성군 주민에게 무료 방문 봉사, 일상 서비스를 연결하는 Android 앱.

---

## Screenshots

| 홈 | 도움 요청 | 소통 | 소통 상세 | 마이페이지 |
|:---:|:---:|:---:|:---:|:---:|
| ![Home](screenshots/home.jpg) | ![Help](screenshots/help.jpg) | ![Community](screenshots/community.jpg) | ![Detail](screenshots/detail.jpg) | ![MyPage](screenshots/mypage.jpg) |

---

## Features

- **소셜 로그인** — 카카오 · 네이버 · 구글 3종 소셜 로그인 지원
- **도움 요청 예약** — 커스텀 달력으로 날짜 선택, 실시간 예약된 시간 조회, 시작/종료 시간 범위 선택
- **활동 게시판** — 봉사 활동 공지 및 게시글 목록 · 상세 조회
- **소통 커뮤니티** — 게시글 작성 · 댓글 · 대댓글 · 좋아요 · 스크랩
- **도움 요청 내역** — 예약 현황 조회 및 예약 취소
- **고객 문의** — 문의 등록 · 내역 조회 · 답변 확인
- **알림** — FCM 푸시 알림 수신, 인앱 알림 목록 · 읽음 처리
- **마이페이지** — 프로필 이미지 · 정보 수정, 스크랩 목록, 회원 탈퇴

---

## Architecture

```
app/src/main/java/com/dshelper/app/
├── data/
│   ├── api/                    # Retrofit API 인터페이스 · DTO
│   │   ├── AuthApi.kt
│   │   ├── CommunityApi.kt     # PublicCommunityApi / AuthCommunityApi 분리
│   │   ├── InquiryApi.kt
│   │   ├── NotificationApi.kt
│   │   ├── PostApi.kt
│   │   ├── ReservationApi.kt
│   │   ├── UserApi.kt
│   │   └── TokenAuthenticator.kt
│   ├── local/                  # DataStore (JWT 토큰 저장)
│   └── repository/             # Repository 구현체
├── domain/
│   ├── model/                  # 도메인 모델
│   ├── repository/             # Repository 인터페이스
│   └── usecase/                # 비즈니스 로직
├── presentation/
│   ├── base/                   # MviViewModel · MviEvent · MviState · MviEffect
│   ├── analytics/              # Firebase Analytics · Crashlytics
│   ├── auth/                   # 소셜 로그인
│   ├── home/                   # 홈 · 알림
│   ├── post/                   # 활동 게시판
│   ├── help/                   # 도움 요청 예약
│   ├── community/              # 소통 커뮤니티
│   ├── address/                # 카카오 주소 검색 WebView
│   └── mypage/                 # 마이페이지 · 도움 내역 · 고객 문의
├── di/                         # Hilt 모듈
└── navigation/                 # Navigation Compose
```

---

## Tech Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture + MVI |
| DI | Hilt |
| Network | Retrofit2, OkHttp3, Gson |
| Local | DataStore |
| Image | Coil |
| Auth | Kakao SDK, Naver SDK, Google Credential Manager |
| Navigation | Navigation Compose |
| Async | Coroutines, Flow |
| Analytics | Firebase Analytics |
| Crash Reporting | Firebase Crashlytics |
| Push | Firebase Cloud Messaging (FCM) |

---

## Key Technical Decisions

**MVI 아키텍처**
- `MviViewModel` · `MviEvent` · `MviState` · `MviEffect` 베이스 클래스 직접 설계
- `StateFlow` 기반 단방향 데이터 흐름으로 UI 상태 일관성 확보
- `Channel` 기반 `UiEffect`로 네비게이션 · 스낵바 등 일회성 이벤트 처리 분리

**이중 OkHttpClient 구조**
- `public` / `auth` 두 개의 OkHttpClient 분리 제공
- auth 클라이언트는 매 요청에 JWT Access Token 자동 첨부
- `TokenAuthenticator`가 401 응답 시 Refresh Token으로 자동 토큰 갱신 후 원래 요청 재시도

**도움 요청 예약 시스템**
- 커스텀 달력 구현 (일요일만 활성화, 과거 날짜 비활성화)
- 날짜 선택 시 이미 예약된 시간대 실시간 API 조회하여 UI 비활성화
- 시작/종료 시간 범위 선택 (최대 3시간 제한)
- 카카오 주소 검색 WebView와 Activity Result API 연동

**커뮤니티 댓글 시스템**
- 부모 댓글 조회 후 각 댓글의 대댓글을 병렬 조회하여 계층 구조 구성
- API 응답의 `writerId` 필드로 현재 사용자 댓글 판별 (`isMyComment`)
- 좋아요 · 스크랩 낙관적 업데이트 후 실제 카운트 동기화

**이중 등록 방지**
- `isSubmitting` 상태를 코루틴 launch 이전에 동기적으로 `true`로 설정
- 204 No Content 응답은 `Response<Unit>`으로 처리하여 파싱 오류 방지

---

## Team

| 역할       | 인원 |
|----------|---|
| Frontend | 1명 |
| Android  | 1명 |
| Backend  | 1명 |
| Design   | 1명 |
