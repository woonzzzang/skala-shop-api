# SKALA Point Shop

포인트 기반 온라인 쇼핑몰 Full Stack REST API 프로젝트입니다. Spring Boot backend와 Vue frontend를 분리해 구현했고, JWT HttpOnly Cookie 인증, 주문/취소 트랜잭션, AOP API 로그, Actuator health, Docker 실행을 포함합니다.

## 1. Project Overview

- 회원가입 시 초기 포인트 1,000,000 지급
- 로그인 후 `bff-access` JWT Cookie 발급
- 상품 조회/등록/수정/삭제
- 장바구니 담기와 포인트 결제
- 결제 후 주문 내역 조회와 주문 취소
- My Page에서 주문 상품과 잔여 포인트 확인

## 2. Tech Stack

- Backend: Java 17, Spring Boot 3.3.0, Gradle, JPA, H2, JJWT, AOP, Actuator
- Frontend: Vue 3, Vite, TypeScript, Vue Router, Axios
- Packaging: Docker multi-stage build

## 3. Architecture

```text
Vue Frontend
  -> Axios HTTP + HttpOnly Cookie
Spring Boot Controller
  -> Service
  -> Repository
  -> H2 Database
```

Cross-cutting features:

- JWT Cookie authentication
- AOP API logging
- Actuator health/metrics
- Docker runtime image

## 4. Directory Structure

```text
skala-point-shop/
├── backend/
│   ├── Dockerfile
│   ├── build.gradle
│   └── src/
├── frontend/
│   ├── package.json
│   └── src/
├── README.md
└── .gitignore
```

## 5. Backend Run

```bash
cd backend
./gradlew bootRun
```

Backend URL:

```text
http://localhost:8080
```

## 6. Frontend Run

```bash
cd frontend
npm install
npm run build
cp -R dist/. ../backend/src/main/resources/static/
cd ../backend
./gradlew bootRun
```

Frontend and Backend URL:

```text
http://localhost:8080
```

## 7. Docker Run

```bash
docker build -t skala-point-shop-api:1.0 ./backend
docker run --rm -p 8080:8080 \
  -e JWT_SECRET="local-docker-secret-key-local-docker-secret-key" \
  skala-point-shop-api:1.0
```

Health check:

```text
GET http://localhost:8080/actuator/health
```

## 8. API List

Product:

- `GET /api/products`
- `GET /api/products/list`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products`
- `DELETE /api/products/{id}`

Customer:

- `GET /api/customers`
- `GET /api/customers/list`
- `GET /api/customers/{customerId}`
- `GET /api/customers/name/{customerName}`
- `POST /api/customers`
- `POST /api/customers/login`
- `POST /api/customers/logout`
- `PUT /api/customers`
- `DELETE /api/customers/{customerId}`
- `POST /api/customers/order`
- `POST /api/customers/cancel`

Monitoring:

- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/metrics`

## 9. User Journey

1. `/signup`에서 회원가입
2. `/login`에서 로그인
3. `/products`에서 상품 조회 및 장바구니 담기
4. `/cart`에서 수량 확인 및 결제 이동
5. `/checkout`에서 보유 포인트로 결제
6. `/mypage`에서 주문 목록 확인 및 주문 취소
7. Header에서 프로필, 잔여 포인트, 장바구니 수량 확인

## 10. Test

```bash
cd backend
./gradlew clean test
./gradlew bootJar
```

```bash
cd frontend
npm install
npm run build
```

## 11. Differentiation Points

- Vue frontend로 실제 쇼핑몰형 사용자 흐름 구현
- JWT를 localStorage가 아닌 HttpOnly Cookie로 전달
- 주문/취소를 `@Transactional`로 처리해 포인트와 수량 일관성 보장
- AOP로 Controller 처리 시간과 성공/실패를 공통 로깅
- 로그인 상태별 Header, 프로필, 포인트, 장바구니, 결제 화면 제공
- Docker image로 backend 실행 가능
