# SKALA Point Shop

포인트로 상품을 구매하는 캐릭터 굿즈 쇼핑몰 프로젝트입니다.

Spring Boot REST API 명세를 기반으로 백엔드를 구현하고, Vue 3 프론트엔드를 붙여 회원가입부터 로그인, 상품 탐색, 장바구니, 포인트 결제, 주문 내역, 주문 취소까지 실제 쇼핑몰에 가까운 흐름으로 확장했습니다.

## 주요 기능

- 회원가입 시 기본 포인트 `1,000,000 P` 지급
- 가입 시 기본 프로필 이미지 5종 중 랜덤 배정
- JWT 기반 로그인, HttpOnly Cookie 인증
- 로그인 상태에 따른 헤더 메뉴 분기
  - 비로그인: 로그인, 회원가입
  - 로그인: 마이페이지, 장바구니, 로그아웃, 프로필 이미지, 잔여 포인트
- 상품 카테고리 필터
  - 전체, 치이카와, 하치와레, 우사기, 모몽가, 기타
- 카테고리별 상품 10개씩 총 50개 seed data 제공
- WebP/JPG 상품 이미지 연동
- 전체 상품 페이지 히어로 영역
  - 오늘의 신상: 전체 상품 중 랜덤 노출
  - 하치와레 추천 상품: 하치와레 상품 중 랜덤 노출
- 장바구니 담기, 수량 변경, 삭제
- 포인트 결제 화면
- 주문 단위 `PurchaseOrder`와 주문 상품 `OrderItem` 분리
- 마이페이지 주문 내역 조회, 주문 취소, 포인트 환불
- AOP 기반 API 공통 로그
- Actuator health/metrics 확인
- 주문/취소 로직 트랜잭션 처리와 동시성 테스트

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| Backend | Java 17, Spring Boot 3.3.0, Gradle, Spring Web, Spring Data JPA |
| Database | H2 In-Memory Database |
| Auth | JJWT, HttpOnly Cookie, BCrypt PasswordEncoder |
| Observability | Spring AOP, Spring Boot Actuator |
| Frontend | Vue 3, Vite, TypeScript, Vue Router, Axios |
| Styling | CSS |
| Packaging | Docker multi-stage build |

## 프로젝트 구조

```text
SpringPractice/
├── backend/
│   ├── src/main/java/com/sk/skala/pointshop/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── data/dto/
│   │   ├── data/table/
│   │   ├── exception/
│   │   ├── tools/
│   │   └── aop/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── data.sql
│   │   └── static/images/
│   ├── src/test/java/com/sk/skala/pointshop/
│   └── Dockerfile
├── frontend/
│   ├── public/images/
│   └── src/
│       ├── api/
│       ├── components/
│       ├── router/
│       └── views/
├── SKALA_SpringBoot_Assignment_Spec.md
└── README.md
```

## 로컬 실행 방법

### 사전 준비

- Java 17 이상
- Node.js 18 이상
- npm
- Git
- Gradle은 별도 설치하지 않아도 됩니다. `backend/gradlew` Gradle Wrapper로 실행합니다.

### 1. 저장소 clone

```bash
git clone https://github.com/woonzzzang/skala-shop-api.git
cd skala-shop-api
```

이 저장소는 프론트엔드 빌드 결과물(`frontend/dist`, `backend/src/main/resources/static/assets`)을 Git에 포함하지 않습니다. 따라서 처음 실행할 때는 프론트엔드를 먼저 빌드한 뒤, 결과물을 Spring Boot 정적 리소스 폴더로 복사해야 합니다.

### 2. 프론트엔드 의존성 설치 및 빌드

```bash
cd frontend
npm install
npm run build
```

### 3. 빌드 결과를 백엔드 정적 리소스로 복사

```bash
cp -R dist/. ../backend/src/main/resources/static/
```

### 4. 백엔드 실행

```bash
cd ../backend
./gradlew bootRun
```

실행 URL:

```text
http://localhost:8080
```

정상 실행되면 터미널에 다음과 유사한 로그가 출력됩니다.

```text
Tomcat started on port 8080
Started PointShopApplication
```

이미 8080 포트를 사용하는 프로세스가 있으면 `Port 8080 was already in use` 오류가 발생합니다. 이 경우 기존 서버를 종료한 뒤 다시 실행합니다.

## 테스트

```bash
cd backend
./gradlew test
```

검증 범위:

- 회원가입, 로그인, 비밀번호 암호화
- 상품 CRUD와 카테고리 필터
- 주문 생성과 포인트 차감
- 주문 취소와 포인트 환불
- 중복 주문 처리
- 동일 회원 동시 주문 시 포인트 초과 차감 방지
- 기본 프로필 이미지 랜덤 배정

## 데이터베이스 구조

현재 개발 환경은 H2 In-Memory DB를 사용합니다. 애플리케이션 시작 시 `data.sql`로 상품 데이터 50개를 로딩합니다.

```mermaid
erDiagram
    CUSTOMER ||--o{ PURCHASE_ORDER : places
    PURCHASE_ORDER ||--o{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : included_in

    CUSTOMER {
        string customer_id PK
        string customer_name
        string customer_password
        double customer_point
        string profile_image_url
    }

    PRODUCT {
        long id PK
        string product_name UK
        double product_price
        string product_image_url
        string product_category
    }

    PURCHASE_ORDER {
        long id PK
        string order_number UK
        string customer_id FK
        datetime ordered_at
        double total_amount
        string status
    }

    ORDER_ITEM {
        long id PK
        long order_id FK
        long product_id FK
        int quantity
    }
```

## API 명세 요약

공통 응답 형식:

```json
{
  "success": true,
  "code": "OK",
  "message": "success",
  "body": {}
}
```

### Product API

| Method | URI | 설명 |
| --- | --- | --- |
| GET | `/api/products?offset=0&count=10` | 상품 목록 조회 |
| GET | `/api/products?category=치이카와&count=100` | 카테고리별 상품 조회 |
| GET | `/api/products/{id}` | 상품 단건 조회 |
| POST | `/api/products` | 상품 등록 |
| PUT | `/api/products` | 상품 수정 |
| DELETE | `/api/products/{id}` | 상품 삭제 |

### Customer/Auth API

| Method | URI | 설명 |
| --- | --- | --- |
| POST | `/api/customers` | 회원가입 |
| POST | `/api/customers/login` | 로그인, JWT Cookie 발급 |
| POST | `/api/customers/logout` | 로그아웃, JWT Cookie 만료 |
| GET | `/api/customers/{customerId}` | 내 정보, 주문 내역 조회 |
| GET | `/api/customers` | 회원 목록 조회 |
| PUT | `/api/customers` | 회원 정보 수정 |
| DELETE | `/api/customers/{customerId}` | 회원 삭제 |

### Order API

| Method | URI | 설명 |
| --- | --- | --- |
| POST | `/api/customers/orders` | 장바구니 상품 묶음 결제 |
| POST | `/api/customers/orders/{orderId}/cancel` | 주문 단위 취소 |
| POST | `/api/customers/order` | 단일 상품 주문, 기존 명세 호환 |
| POST | `/api/customers/cancel` | 단일 상품 취소, 기존 명세 호환 |

### Monitoring API

| Method | URI | 설명 |
| --- | --- | --- |
| GET | `/actuator/health` | 애플리케이션 health 확인 |
| GET | `/actuator/info` | 애플리케이션 info 확인 |
| GET | `/actuator/metrics` | metrics 확인 |

## 사용자 흐름

1. 회원가입 화면에서 아이디, 이름, 비밀번호를 입력한다.
2. 서버는 비밀번호를 BCrypt로 암호화하고, 기본 포인트와 랜덤 프로필 이미지를 저장한다.
3. 로그인 시 JWT를 생성해 HttpOnly Cookie로 내려준다.
4. 상품 목록에서 카테고리를 선택하거나 전체 상품을 탐색한다.
5. 상품을 장바구니에 담고 수량을 조정한다.
6. 결제 화면에서 보유 포인트와 결제 후 잔액을 확인한다.
7. 포인트로 결제하면 주문이 생성되고 포인트가 차감된다.
8. 마이페이지에서 주문 내역과 상품 이미지를 확인한다.
9. 주문 취소 시 주문 상태가 `CANCELED`로 변경되고 포인트가 환불된다.

## 차별화 포인트

### 1. 명세 기반 REST API를 실제 쇼핑몰 흐름으로 확장

기본 상품/회원/주문 API에서 끝내지 않고, 프론트엔드 화면과 연결해 사용자가 실제 쇼핑몰처럼 탐색하고 결제할 수 있는 흐름을 구현했습니다.

### 2. 장바구니와 포인트 결제

결제 시스템 연동 대신 보유 포인트를 사용한 결제 흐름을 구성했습니다. 장바구니에 여러 상품을 담고, 결제 화면에서 총 결제 포인트와 결제 후 잔액을 확인할 수 있습니다.

### 3. 주문 도메인 분리

기존 `OrderItem`만으로 주문을 표현하지 않고, `PurchaseOrder`를 별도 엔티티로 분리했습니다. 이를 통해 주문 번호, 주문 일시, 총 결제 금액, 주문 상태를 관리하고 마이페이지에서 주문 단위로 보여줄 수 있습니다.

### 4. 동시성 고려

동일 회원이 동시에 주문하더라도 포인트가 초과 차감되지 않도록 서비스 로직을 트랜잭션으로 처리하고, 동시 주문 테스트를 작성했습니다.

### 5. JWT HttpOnly Cookie 인증

토큰을 localStorage에 저장하지 않고 HttpOnly Cookie로 전달해 브라우저 JavaScript에서 직접 접근하지 못하게 했습니다.

### 6. AOP 기반 공통 로그

Controller 계층의 API 요청 처리 시간과 성공/실패 상태를 AOP로 공통 로깅합니다. 비즈니스 로직과 로그 관심사를 분리했습니다.

### 7. 사용자 경험 개선

로그인 상태에 따라 헤더 UI가 바뀌고, 프로필 이미지와 잔여 포인트가 표시됩니다. 상품 이미지, 랜덤 히어로, 카테고리 필터, 마이페이지 주문 내역 등 실제 쇼핑몰에 가까운 화면을 구성했습니다.

## 보안 및 운영 참고

이 프로젝트는 과제와 로컬 시연 목적의 개발 설정을 기본으로 합니다. 공개 배포 시에는 아래 항목을 운영 설정으로 분리해야 합니다.

- H2 Console 비활성화
- `JWT_SECRET`을 충분히 긴 랜덤 환경변수로 설정
- HTTPS 환경에서 JWT Cookie `secure=true` 적용
- Actuator endpoint 공개 범위 축소
- 운영 DB는 PostgreSQL/MySQL 등 외부 DB 사용
- `ddl-auto=create-drop` 대신 운영용 schema migration 전략 사용
- CORS 허용 origin을 실제 프론트 도메인으로 제한

## Docker 실행

```bash
cd backend
docker build -t skala-point-shop:1.0 .
docker run --rm -p 8080:8080 \
  -e JWT_SECRET="replace-with-long-random-secret-value" \
  skala-point-shop:1.0
```

## Git Ignore 정책

다음 파일은 저장소에 포함하지 않습니다.

- Gradle build/cache: `backend/build/`, `backend/.gradle/`
- Node dependency/build output: `frontend/node_modules/`, `frontend/dist/`
- Spring static에 복사된 프론트 번들: `backend/src/main/resources/static/assets/`, `backend/src/main/resources/static/index.html`
- 로컬 환경 파일: `.env`, `.env.*`
- 강의 PDF, OS/IDE 파일, 로그 파일

상품 이미지와 기본 프로필 이미지는 애플리케이션 실행 데이터와 연결되므로 저장소에 포함합니다.
