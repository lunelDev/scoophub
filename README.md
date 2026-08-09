# 🥤 ScoopHub

**단백질·건강기능식품 제품 정보 & 검수 플랫폼**
기업이 제품을 등록하면 관리자가 승인/거절하고, 소비자가 영양성분을 비교·검색·리뷰하는 3주체(B2B2C) 서비스입니다.

> 판매(커머스)가 아니라, **신뢰할 수 있는 영양정보와 리뷰 큐레이션**에 초점을 둔 정보 플랫폼입니다.

---

## ✨ 핵심 기능

| 주체 | 기능 |
|------|------|
| 👤 소비자 (USER) | 제품 탐색 · 맛/평점/가격 필터 · 영양정보 비교 · 리뷰 |
| 🏢 기업 (COMPANY) | 제품 등록 요청 · 승인 상태/반려 사유 확인 · 자사 제품 관리 |
| 🛠 관리자 (ADMIN) | 등록 제품 검수(승인/거절) · 제품 관리 |

**검수 파이프라인:** 제품 등록 → `PENDING` → 관리자 승인 → `APPROVED`(소비자 노출) / `REJECTED`(반려 사유)

---

## 🧱 아키텍처

```
┌────────────┐      REST / JWT      ┌────────────────┐     JPA/Flyway    ┌────────────┐
│  React SPA │  ───────────────▶   │  Spring Boot   │  ──────────────▶ │ PostgreSQL │
│ (Vite/5173)│  ◀───────────────   │  API (8080)    │  ◀────────────── │            │
└────────────┘   httpOnly cookie    └────────────────┘                   └────────────┘
                (refresh rotation)
```

- **인증:** JWT Access Token(15분) + Refresh Token(14일, SHA-256 해시 저장, 회전/폐기)
- **인가:** Spring Security 경로 기반 RBAC (`/api/admin/**`, `/api/company/**`)
- **에러:** `@RestControllerAdvice` 공통 `ErrorResponse` 응답
- **스키마:** Flyway 마이그레이션(`V1`, `V2`), `ddl-auto: validate`

### 기술 스택
| 영역 | 스택 |
|------|------|
| Backend | Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, JJWT, SpringDoc(OpenAPI) |
| Frontend | React 19, React Router 7, Vite, Bootstrap 5, Context API |
| DB / Infra | PostgreSQL 16, Flyway, Docker Compose |

---

## 🚀 실행 방법

### 1) 백엔드 + DB (Docker)
```bash
docker compose up --build
# 백엔드: http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
```

### 2) 프론트엔드
```bash
cd client
cp .env.example .env          # VITE_API_BASE_URL=http://localhost:8080/api
npm install
npm run dev                    # http://localhost:5173
```

### DB만 띄우고 백엔드는 로컬 실행하려면
```bash
docker compose up db
cd backend && ./gradlew bootRun
```

---

## 📚 API 요약

| Method | Path | 권한 | 설명 |
|--------|------|------|------|
| POST | `/api/auth/signup` | 공개 | 회원가입 |
| POST | `/api/auth/login` | 공개 | 로그인(Access 발급 + Refresh 쿠키) |
| POST | `/api/auth/refresh` | 쿠키 | Access 재발급 + Refresh 회전 |
| POST | `/api/auth/logout` | 쿠키 | Refresh 폐기 |
| GET | `/api/me` | 인증 | 내 정보 |
| GET | `/api/products` | 공개 | 승인된 제품 목록 |
| GET | `/api/products/{id}` | 공개 | 승인된 제품 단건 |
| GET | `/api/company/products` | COMPANY | 내가 등록한 제품 |
| POST | `/api/company/products` | COMPANY | 제품 등록 요청(PENDING) |
| GET | `/api/admin/products` | ADMIN | 전체 제품 |
| PATCH | `/api/admin/products/{id}/approve` | ADMIN | 승인 |
| PATCH | `/api/admin/products/{id}/reject` | ADMIN | 거절(선택 사유) |

전체 스펙은 실행 후 **Swagger UI**(`/swagger-ui.html`)에서 확인할 수 있습니다.

---

## 🔐 환경 변수 (운영)

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 로컬 Postgres | 데이터베이스 접속 |
| `JWT_SECRET` | dev 기본값 | **운영 필수 교체** (최소 32바이트) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | 허용 오리진(쉼표 구분) |

---

## 🗺 로드맵 / 알려진 제약

- [ ] 리뷰(댓글) API — `comments` 테이블·프론트 화면 연동 예정
- [ ] 회사/관리자 가입 플로우 — 현재 `signup`은 `USER`만 생성(테스트 시 DB에서 role 승격 필요)
- [ ] 제품 상세 페이지 API 연동(현재 일부 목업 데이터)
- [ ] 별점/평점 시스템
- [ ] 테스트 커버리지 확대 및 CI(GitHub Actions)

> 관리자/회사 계정 테스트: `update users set role='ADMIN' where email='you@example.com';`
