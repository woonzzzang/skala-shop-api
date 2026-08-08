# SKALA Spring Boot 과제 구현 명세서
## SKALA Point Shop - Full Stack REST API Project

> **문서 목적**  
> 이 문서는 첨부 교재의 `스칼라 온라인 쇼핑몰 API` 실습 내용을 실제 제출 가능한 프로젝트로 구현하기 위한 **개발 명세서이자 Codex 실행 지침서**이다.  
> 백엔드 입문자가 교재 흐름을 최대한 그대로 따라가면서도, 제출물에서 차별화 포인트를 보여줄 수 있도록 **Frontend + JWT + AOP + Actuator + Docker**까지 포함한다.
>
> **교재 페이지 표기 기준**  
> 아래의 `p.527` 같은 표기는 첨부 PDF 안에 인쇄된 교재 페이지 번호를 의미한다.  
> 첨부 파일 범위는 p.527~560이다.
>
> **중요**  
> - `[교재 필수]` : 첨부 PDF에 직접 근거가 있는 구현
> - `[과제 요구]` : 과제 제출 안내에 의해 필요한 내용
> - `[확장]` : 교재에 상세 구현은 없지만 사용자 요청에 따라 추가하는 내용
> - `[차별화]` : 제출 PDF에서 차별화 포인트로 강조할 내용

---

# 1. 최종 프로젝트 방향

## 1.1 프로젝트명

**SKALA Point Shop**

- 포인트 기반 온라인 쇼핑몰 Full Stack 서비스
- 회원가입 시 초기 포인트 지급
- 로그인 후 JWT 인증
- 상품 조회
- 포인트를 사용한 상품 주문
- 주문한 상품 조회
- 주문 취소 및 포인트 환급
- 상품 CRUD REST API
- Frontend 화면 제공
- AOP 기반 API 로그
- Actuator 기반 애플리케이션 상태 확인
- Docker 기반 백엔드 실행

> **교재 근거:** p.527에서 서비스 목표를 `상품·고객·주문을 관리하는 REST API`, 계층형 구조를 `Controller-Service-Repository`, 기술 스택을 `Spring Boot · JPA/H2 · JWT · Gradle`로 제시한다.  
> **교재 근거:** p.528에서 회원가입 → 로그인 → 상품조회 → 주문 → 주문확인 → 주문취소의 전체 사용자 여정을 제시한다.

---

## 1.2 왜 자유주제 대신 쇼핑몰을 선택하는가

이번 과제에서는 **교재의 쇼핑몰 주제를 그대로 사용한다.**

이유:

1. 백엔드 핵심 학습 목표인 Entity / Repository / Service / Controller를 모두 자연스럽게 구현할 수 있다.
2. JPA 연관관계, DTO, 트랜잭션, 예외처리, JWT를 전부 교재 흐름대로 적용할 수 있다.
3. 처음부터 자유주제로 도메인을 새로 설계하면서 발생하는 불필요한 시행착오를 줄일 수 있다.
4. 대신 **Frontend, AOP, Actuator, Docker, UI 완성도**를 추가하여 결과물의 완성도와 차별화를 확보한다.

즉,

> **도메인은 교재와 유사하게 유지하고, 구현 완성도와 기술 요소에서 차별화한다.**

---

# 2. 과제 제출 요구사항

## 2.1 최종 제출물

[과제 요구]

최종 제출 압축 파일:

```text
<고유번호>_<이름>.zip
```

압축 파일 내부 권장 구조:

```text
<고유번호>_<이름>.zip
├── <고유번호>_<이름>.pdf
└── <고유번호>_<이름>_project.zip
```

프로젝트 코드 ZIP에는 다음을 포함한다.

```text
skala-point-shop/
├── backend/
├── frontend/
├── README.md
└── .gitignore
```

다음은 포함하지 않는다.

```text
backend/build/
frontend/node_modules/
frontend/dist/
.idea/
.DS_Store
```

---

## 2.2 제출 PDF에 반드시 포함할 내용

[과제 요구]

1. 프로젝트 개요
2. 개발 내용
3. 아키텍처
4. 주요 기능
5. 주요 API
6. 화면 캡처
7. 차별화 포인트
8. 실행 및 테스트 결과
9. JWT 동작 확인
10. AOP 로그 확인
11. Actuator 상태 확인
12. Docker 실행 확인

제출 PDF의 구체적인 구성은 이 문서의 **16. 제출 PDF 구성안**을 따른다.

---

# 3. 교재 기반 핵심 요구사항 요약

| 구현 영역 | 구현 내용 | 근거 |
|---|---|---|
| 서비스 구조 | Controller → Service → Repository → DB | p.527, p.531, p.557~558 |
| 핵심 도메인 | Product, Customer, OrderItem | p.527, p.539~541 |
| 회원가입 | ID/PW 가입 + 초기 포인트 지급 | p.528, p.551 |
| 로그인 | 성공 시 JWT 발급 | p.528, p.530, p.551 |
| 상품 | 목록/상세/등록/수정/삭제 | p.536, p.548~549, p.553~554 |
| 주문 | 포인트 차감 + 수량 누적 | p.529, p.552 |
| 주문 취소 | 수량 차감/삭제 + 포인트 환급 | p.529, p.552 |
| 트랜잭션 | 주문/취소에 `@Transactional` | p.529, p.552 |
| 입력 검증 | 잘못된 파라미터 예외 | p.529, p.549, p.551 |
| 전역 예외 처리 | DATA_NOT_FOUND 등 | p.529, p.557~558 |
| JPA | JpaRepository 및 쿼리 메서드 | p.544~547 |
| DTO | OrderItemDto, OrderListDto 등 | p.542~543, p.557 |
| JWT | Cookie 기반 고객 식별 | p.529~531, p.557~558 |
| Frontend 연동 | Frontend가 API로 Backend 데이터를 조회 | p.533 |
| AOP | API 로그용 AOP 패키지 및 의존성 | p.534, p.538 |
| Actuator | 운영/모니터링 Endpoint | p.538, p.557 |
| Docker | jar → image → container | p.559 |
| API 검증 | Postman으로 전체 요청/응답 테스트 | p.560 |

---

# 4. 교재 표기상 충돌/오타와 이 명세서의 결정

Codex는 교재 내용을 기계적으로 복사하지 말고 아래 결정을 따른다.

## 4.1 상품/고객 목록 URI

교재 p.536 API 목록:

```text
GET /api/products
GET /api/customers
```

교재 p.553, p.555 Controller 예시:

```text
GET /api/products/list
GET /api/customers/list
```

### 구현 결정

둘 다 동작하도록 한다.

```text
GET /api/products
GET /api/products/list

GET /api/customers
GET /api/customers/list
```

Spring에서는 한 메서드에 복수 path를 지정해도 된다.

```java
@GetMapping({"", "/list"})
```

Frontend에서는 REST 형태가 더 자연스러운 다음 URI를 사용한다.

```text
GET /api/products
GET /api/customers
```

---

## 4.2 고객 ID 조회와 고객 이름 조회 충돌

p.536에는 아래 두 API가 동시에 적혀 있다.

```text
GET /api/customers/{customerId}
GET /api/customers/{customerName}
```

동일한 URL 패턴이므로 Spring에서는 그대로 동시에 구분할 수 없다.

### 구현 결정

핵심 요구인 ID 조회만 아래처럼 구현한다.

```text
GET /api/customers/{customerId}
```

교재 p.536에는 ID 및 Name 기반 고객 조회 API가 모두 제시되어 있으므로 두 기능을 구현한다.  

단, `/api/customers/{customerId}`와 `/api/customers/{customerName}`는 Spring MVC에서 동일한 URI 패턴으로 충돌하므로 `/api/customers/{customerId}`와 `/api/customers/name/{customerName}`로 구분한다.  

또한 p.540의 Customer Entity에는 customerName이 누락되어 있으므로 프로젝트에서는 회원가입 및 이름 조회 기능을 위해 customerName 필드를 확장 추가한다.   

---

## 4.3 ProductService 슬라이드 오타

p.548은 `[ProductService.java]` 설명 중 클래스명이 `CustomerService`로 표기되어 있다.

### 구현 결정

실제 클래스명은 반드시 다음을 사용한다.

```java
public class ProductService
```

---

## 4.4 OrderItem Repository 이름

p.546에는 `CustomerProductRepository`라는 이름이 사용되지만, p.550과 p.557에서는 `OrderItemRepository`라는 이름을 사용한다.

### 구현 결정

Entity 이름과 일치하는 아래 이름으로 통일한다.

```text
OrderItemRepository
```

---

# 5. 최종 기술 스택

## 5.1 Backend

[교재 필수]

```text
Java 17
Spring Boot 3.3.0
Gradle
Spring Web
Spring Data JPA
H2 Database
Lombok
JJWT 0.11.5
Spring AOP
Spring Boot Actuator
JUnit / Spring Boot Test
```

[확장]

```text
Spring Validation
spring-security-crypto
```

`spring-security-crypto`는 전체 Spring Security 인증 필터 체인을 추가하기 위한 것이 아니라 **비밀번호 BCrypt 해시**를 위해서만 사용한다.

> **교재 근거:** p.537에서 Spring Boot 3.3.0과 Java 17을 사용하며, p.538에서 JPA, AOP, Actuator, Web, Lombok, H2, JJWT, Test 의존성을 제시한다.

---

## 5.2 Frontend

[확장][차별화]

```text
Vue 3
Vite
TypeScript
Vue Router
Axios
```

Frontend는 별도의 복잡한 상태관리 라이브러리 없이 구현한다.

필요하면 간단한 로그인 사용자 정보만 `localStorage`에 저장한다.

JWT 자체는 브라우저 JavaScript에서 직접 저장하지 않는다.

---

## 5.3 Database

[교재 필수]

```text
H2 In-Memory Database
```

개발 편의를 위해 H2 Console을 허용한다.

```text
/h2-console
```

> **교재 근거:** p.527, p.538, p.559에서 H2를 개발/실습용 DB로 사용한다.

---

# 6. 전체 프로젝트 구조

[교재 필수 + 확장]

```text
skala-point-shop/
├── backend/
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew
│   ├── gradlew.bat
│   ├── gradle/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/
│       ├── main/
│       │   ├── java/com/sk/skala/pointshop/
│       │   │   ├── PointShopApplication.java
│       │   │   ├── aop/
│       │   │   │   └── ApiLoggingAspect.java
│       │   │   ├── config/
│       │   │   │   ├── CorsConfig.java
│       │   │   │   └── PasswordConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── ProductController.java
│       │   │   │   └── CustomerController.java
│       │   │   ├── data/
│       │   │   │   ├── table/
│       │   │   │   │   ├── Product.java
│       │   │   │   │   ├── Customer.java
│       │   │   │   │   └── OrderItem.java
│       │   │   │   └── dto/
│       │   │   │       ├── CustomerSession.java
│       │   │   │       ├── OrderRequest.java
│       │   │   │       ├── OrderItemDto.java
│       │   │   │       ├── OrderListDto.java
│       │   │   │       └── LoginResultDto.java
│       │   │   ├── repository/
│       │   │   │   ├── ProductRepository.java
│       │   │   │   ├── CustomerRepository.java
│       │   │   │   └── OrderItemRepository.java
│       │   │   ├── service/
│       │   │   │   ├── ProductService.java
│       │   │   │   └── CustomerService.java
│       │   │   ├── common/
│       │   │   │   ├── Response.java
│       │   │   │   ├── PagedList.java
│       │   │   │   └── SessionHandler.java
│       │   │   ├── exception/
│       │   │   │   ├── ErrorCode.java
│       │   │   │   ├── ResponseException.java
│       │   │   │   ├── ParameterException.java
│       │   │   │   └── GlobalExceptionHandler.java
│       │   │   └── tools/
│       │   │       ├── JwtUtil.java
│       │   │       └── StringUtil.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── data.sql
│       └── test/
│           └── java/com/sk/skala/pointshop/
│
├── frontend/
│   ├── package.json
│   ├── vite.config.ts
│   ├── .env.example
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── router/
│       │   └── index.ts
│       ├── api/
│       │   └── client.ts
│       ├── views/
│       │   ├── LoginView.vue
│       │   ├── SignupView.vue
│       │   ├── ProductListView.vue
│       │   └── MyPageView.vue
│       └── components/
│           ├── AppHeader.vue
│           ├── ProductCard.vue
│           ├── OrderItemRow.vue
│           └── BackendStatus.vue
│
├── README.md
└── .gitignore
```

> **교재 근거:** p.534는 `aop/config/controller/data/exception/repository/service/tools` 패키지를 제시하고, p.557은 `controller/service/repository/data/table/data/dto/common/exception/tools`까지 포함한 전체 구조를 제시한다.  
> 위 구조는 해당 패키지 구성을 유지하면서 Frontend만 루트에 추가한 것이다.

---

# 7. Backend 상세 명세

# 7.1 Entity

## 7.1.1 Product

[교재 필수]

```text
Product
- id: Long
- productName: String
- productPrice: Double
```

JPA:

```text
@Entity
@Table(name = "product")
id = @Id + @GeneratedValue
```

검증:

```text
productName != null && !blank
productPrice != null && productPrice > 0
```

> **교재 근거:** p.539.

---

## 7.1.2 Customer

[교재 필수]

```text
Customer
- customerId: String
- customerPassword: String
- customerPoint: Double
```

JPA:

```text
@Entity
@Table(name = "customer")
customerId = @Id
```

회원가입 시 초기 포인트:

```text
1,000,000
```

교재 p.530의 예시에서 15,000원 상품 2개 주문 후 잔여 포인트가 970,000이므로 초기 포인트 1,000,000을 기본값으로 사용한다.

[확장]

DB에는 비밀번호 평문을 저장하지 않고 BCrypt hash를 저장한다.

API Response에서는 `customerPassword`를 절대 반환하지 않는다.

> **교재 근거:** p.540, p.551.

---

## 7.1.3 OrderItem

[교재 필수]

```text
OrderItem
- id: Long
- customer: Customer
- product: Product
- quantity: Integer
```

관계:

```text
OrderItem N : 1 Customer
OrderItem N : 1 Product
```

JPA:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "customer_id")

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "product_id")
```

동일 고객 + 동일 상품은 하나의 OrderItem으로 관리한다.

권장 DB 제약:

```text
UNIQUE(customer_id, product_id)
```

> **교재 근거:** p.541에서 OrderItem을 Customer와 Product를 연결하는 중간 Entity로 설명하며 두 관계 모두 `@ManyToOne(fetch = LAZY)`를 사용한다.

---

# 7.2 DTO

## 7.2.1 CustomerSession

로그인 요청 DTO.

```json
{
  "customerId": "skala01",
  "customerPassword": "pw1234"
}
```

> **교재 근거:** p.551, p.556.

---

## 7.2.2 OrderRequest

```text
productId: Long
quantity: Integer
```

예:

```json
{
  "productId": 1,
  "quantity": 2
}
```

검증:

```text
productId != null
quantity != null
quantity > 0
```

> **교재 근거:** p.530, p.552, p.556.

---

## 7.2.3 OrderItemDto

[교재 필수]

```text
productId: Long
productName: String
productPrice: Double
quantity: Integer
```

> **교재 근거:** p.542.

---

## 7.2.4 OrderListDto

[교재 필수]

```text
customerId: String
customerPoint: Double
products: List<OrderItemDto>
```

예:

```json
{
  "customerId": "skala01",
  "customerPoint": 970000,
  "products": [
    {
      "productId": 1,
      "productName": "무선마우스",
      "productPrice": 15000,
      "quantity": 2
    }
  ]
}
```

> **교재 근거:** p.543.

---

# 7.3 Repository

## 7.3.1 ProductRepository

```java
public interface ProductRepository extends JpaRepository<Product, Long>
```

추가 메서드:

```java
Optional<Product> findByProductName(String productName);
```

용도:

- 상품 이름 중복 확인

> **교재 근거:** p.544.

---

## 7.3.2 CustomerRepository

```java
public interface CustomerRepository extends JpaRepository<Customer, String>
```

필수 사용자 정의 메서드 없음.

> **교재 근거:** p.545.

---

## 7.3.3 OrderItemRepository

```java
public interface OrderItemRepository extends JpaRepository<OrderItem, Long>
```

필수 메서드:

```java
List<OrderItem> findByCustomer_CustomerId(String customerId);

Optional<OrderItem> findByCustomerAndProduct(
    Customer customer,
    Product product
);
```

> **교재 근거:** p.546.  
> p.547의 JPA Query Method Naming 규칙과 Property Traversal 방식도 그대로 활용한다.

---

# 7.4 공통 Response

[교재 기반]

모든 API는 가급적 공통 Response 포맷을 사용한다.

성공 예:

```json
{
  "success": true,
  "code": "OK",
  "message": "success",
  "body": {}
}
```

실패 예:

```json
{
  "success": false,
  "code": "DATA_NOT_FOUND",
  "message": "Product not found",
  "body": null
}
```

`Response<T>` 형태의 Generic class 사용을 권장한다.

페이징 응답:

```json
{
  "items": [],
  "offset": 0,
  "count": 10,
  "totalElements": 30,
  "totalPages": 3
}
```

> **교재 근거:** p.548~556에서 Service와 Controller가 `Response`와 `PagedList`를 이용해 결과를 반환하고, p.557~558에서 공통 객체로 `Response`, `PagedList`를 명시한다.

---

# 7.5 예외 처리

[교재 필수]

필수 Error Code:

```text
DATA_NOT_FOUND
DATA_DUPLICATED
NOT_AUTHENTICATED
INSUFFICIENT_FUNDS
INSUFFICIENT_QUANTITY
INVALID_PARAMETER
```

HTTP Status 권장 매핑:

| Error | HTTP |
|---|---:|
| INVALID_PARAMETER | 400 |
| NOT_AUTHENTICATED | 401 |
| DATA_NOT_FOUND | 404 |
| DATA_DUPLICATED | 409 |
| INSUFFICIENT_FUNDS | 409 |
| INSUFFICIENT_QUANTITY | 409 |
| UNKNOWN_ERROR | 500 |

필수 클래스:

```text
ErrorCode
ResponseException
ParameterException
GlobalExceptionHandler
```

`@RestControllerAdvice`를 이용하여 예외 Response를 통일한다.

> **교재 근거:** p.529에서 ParameterException, DATA_NOT_FOUND, 전역 예외 처리를 요구하고, p.557~558에서 예외 패키지 구성 요소를 제시한다.

---

# 7.6 ProductService

> **교재 근거:** p.548~549.

## 목록 조회

```text
getAllProducts(offset, count)
```

처리:

1. `PageRequest` 생성
2. `productRepository.findAll(pageable)`
3. `PagedList` 변환
4. `Response` 반환

---

## 상세 조회

```text
getProductById(id)
```

없는 경우:

```text
DATA_NOT_FOUND
```

---

## 상품 등록

```text
createProduct(product)
```

처리:

1. 상품명 검증
2. 가격 검증
3. 같은 이름 존재 여부 확인
4. 중복 시 `DATA_DUPLICATED`
5. 저장
6. Response 반환

---

## 상품 수정

```text
updateProduct(product)
```

처리:

1. id 검증
2. 상품 존재 여부 확인
3. 이름/가격 검증
4. 저장

---

## 상품 삭제

교재는 Request Body 기반 삭제를 예시로 든다.

본 프로젝트에서는 다음 REST 경로를 기본으로 한다.

```text
DELETE /api/products/{id}
```

교재 호환을 위해 아래 API도 선택적으로 함께 제공할 수 있다.

```text
DELETE /api/products
Body: { "id": 1 }
```

---

# 7.7 CustomerService

> **교재 근거:** p.550~552.

## 회원가입

```text
createCustomer(...)
```

처리:

1. ID/PW 빈 값 검증
2. ID 중복 확인
3. 비밀번호 BCrypt hash
4. 초기 포인트 1,000,000 부여
5. 저장
6. 비밀번호를 제외한 사용자 정보 반환

---

## 로그인

```text
loginCustomer(...)
```

처리:

1. 입력값 검증
2. customerId 조회
3. BCrypt password 검증
4. 실패 시 `NOT_AUTHENTICATED`
5. JWT 생성
6. `bff-access` Cookie 저장
7. 비밀번호 제외 고객 정보 반환

---

## 고객 상세 + 주문 목록

```text
getCustomerById(customerId)
```

처리:

1. Customer 조회
2. OrderItem 목록 조회
3. Stream으로 OrderItemDto 변환
4. OrderListDto 반환

읽기 전용 트랜잭션 권장:

```java
@Transactional(readOnly = true)
```

---

# 7.8 주문 비즈니스 로직

> **교재 핵심 근거:** p.529, p.531, p.552.

## 상품 주문

```java
@Transactional
placeOrder(OrderRequest order)
```

순서:

```text
1. JWT Cookie에서 현재 로그인 customerId 추출
2. Customer 조회
3. Product 조회
4. quantity > 0 검증
5. 주문 금액 계산
6. customerPoint >= orderAmount 확인
7. 부족하면 INSUFFICIENT_FUNDS
8. 고객 포인트 차감
9. 동일 Customer + Product OrderItem 조회
10. 기존 주문이 있으면 quantity 누적
11. 없으면 OrderItem 신규 생성
12. 저장
13. 변경된 잔여 포인트 반환
```

주문 금액:

```text
orderAmount = productPrice * quantity
```

동일 상품 재주문:

```text
기존 quantity = 2
추가 주문 quantity = 3
최종 quantity = 5
```

---

## 주문 취소

```java
@Transactional
cancelOrder(OrderRequest order)
```

순서:

```text
1. JWT에서 customerId 확인
2. Customer 조회
3. Product 조회
4. 해당 OrderItem 조회
5. 보유 수량 < 취소 수량이면 INSUFFICIENT_QUANTITY
6. quantity 감소
7. 남은 quantity == 0이면 OrderItem 삭제
8. 취소 금액만큼 customerPoint 환급
9. 변경된 잔여 포인트 반환
```

취소 금액:

```text
refund = productPrice * quantity
```

---

## 트랜잭션 이유

주문에서는 아래 작업이 하나의 단위로 성공해야 한다.

```text
포인트 차감
+
주문 수량 변경
```

취소에서도 아래가 하나의 단위로 성공해야 한다.

```text
주문 수량 감소/삭제
+
포인트 환급
```

중간에 오류가 발생하면 둘 다 rollback 되어야 한다.

> **교재 근거:** p.529는 포인트/수량 일관성을 위해 주문·취소에 `@Transactional`을 적용하도록 명시하며, p.531의 시퀀스 다이어그램도 이 처리 순서를 보여준다.

---

# 8. JWT 인증 명세

[교재 필수 + 일부 보안 확장]

> **교재 근거:** p.528~531은 로그인 성공 시 JWT를 발급하고 `bff-access` Cookie를 통해 이후 요청에서 사용하며, 주문/취소는 JWT로 로그인 고객을 식별하도록 한다.

## 8.1 JWT Cookie 이름

```text
bff-access
```

---

## 8.2 로그인 성공

Response Header:

```text
Set-Cookie: bff-access=<JWT>; Path=/; HttpOnly; SameSite=Lax
```

로컬 개발 환경에서는 HTTPS가 아니므로 `Secure=false` 사용 가능.

실서비스 profile을 따로 만들 경우:

```text
Secure=true
```

---

## 8.3 JWT Payload

최소 정보:

```json
{
  "sub": "skala01",
  "iat": 0,
  "exp": 0
}
```

`sub`에 customerId 저장.

민감정보, 비밀번호, 포인트 등은 토큰 안에 넣지 않는다.

---

## 8.4 JWT 적용 API

로그인 불필요:

```text
POST /api/customers
POST /api/customers/login
GET  /api/products
GET  /api/products/{id}
GET  /actuator/health
```

로그인 필요:

```text
POST /api/customers/order
POST /api/customers/cancel
GET  /api/customers/{customerId}
```

상품 등록/수정/삭제는 과제용 REST API 테스트를 위해 별도 관리자 인증 없이 유지해도 된다.

---

## 8.5 로그아웃

[확장]

Frontend의 정상적인 로그아웃 처리를 위해 추가한다.

```text
POST /api/customers/logout
```

동작:

```text
bff-access Cookie를 Max-Age=0으로 만료
```

이 API는 교재 필수 범위는 아니지만 HttpOnly Cookie를 사용하는 Frontend를 위해 추가한다.

---

# 9. Controller/API 명세

> **교재 근거:** p.536 전체 API 목록, p.553~556 Controller 구현.

## 9.1 Product API

| Method | URI | 설명 | 인증 |
|---|---|---|---|
| GET | `/api/products` | 상품 목록, 페이징 | X |
| GET | `/api/products/list` | 목록 alias | X |
| GET | `/api/products/{id}` | 상품 상세 | X |
| POST | `/api/products` | 상품 등록 | X |
| PUT | `/api/products` | 상품 수정 | X |
| DELETE | `/api/products/{id}` | 상품 삭제 | X |

목록 query:

```text
?offset=0&count=10
```

---

## 9.2 Customer API

| Method | URI | 설명 | 인증 |
|---|---|---|---|
| GET | `/api/customers` | 고객 목록 | X |
| GET | `/api/customers/list` | 고객 목록 alias | X |
| GET | `/api/customers/{customerId}` | 고객 + 주문상품 조회 | O |
| POST | `/api/customers` | 회원가입 | X |
| POST | `/api/customers/login` | 로그인/JWT 발급 | X |
| POST | `/api/customers/logout` | 로그아웃 | O |
| PUT | `/api/customers` | 고객 포인트 수정 등 | X |
| DELETE | `/api/customers/{customerId}` | 고객 삭제 | X |
| POST | `/api/customers/order` | 주문 | O |
| POST | `/api/customers/cancel` | 주문 취소 | O |

---

# 10. AOP 구현

[확장][차별화]

교재 p.534는 `aop` 패키지를 **API 로그용 AOP 클래스**로 제시하고, p.538에서 `spring-boot-starter-aop` 의존성을 명시한다.

따라서 이번 프로젝트에서는 실제 AOP 기능까지 구현한다.

## 10.1 클래스

```text
ApiLoggingAspect.java
```

## 10.2 대상

모든 `@RestController`.

권장 Pointcut:

```java
within(@org.springframework.web.bind.annotation.RestController *)
```

## 10.3 로그 내용

각 요청마다 아래 내용을 기록한다.

```text
HTTP Method
Request URI
Controller.Method
처리 시간(ms)
성공/실패 여부
```

예:

```text
[API] POST /api/customers/order
      CustomerController.placeOrder
      elapsed=42ms
      status=SUCCESS
```

예외:

```text
[API] POST /api/customers/order
      elapsed=5ms
      status=FAIL
      exception=INSUFFICIENT_FUNDS
```

## 10.4 보안 규칙

다음 값은 절대 로그에 출력하지 않는다.

```text
customerPassword
JWT 전체 문자열
Cookie 전체 값
Authorization 값
```

---

# 11. Actuator 구현

[확장][차별화]

> **교재 근거:** p.538은 Actuator를 운영 및 모니터링 Endpoint로 설명하고, p.557은 `application.yml`에 Actuator 설정이 포함된다고 설명한다.

Gradle:

```text
spring-boot-starter-actuator
```

공개 endpoint:

```text
/actuator/health
/actuator/info
/actuator/metrics
```

`application.yml` 예:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

기본 확인:

```http
GET /actuator/health
```

정상:

```json
{
  "status": "UP"
}
```

---

# 12. Frontend 구현 명세

[확장][차별화]

> **교재 근거:** p.533은 Frontend가 화면을 렌더링하기 위해 필요한 정보를 Backend API로부터 얻는 구조를 설명한다.  
> 교재에는 Frontend Framework 구현 상세는 없으므로 Vue 부분은 이번 프로젝트 확장 설계이다.

## 12.1 화면 목록

### `/signup`

회원가입 화면.

필드:

```text
아이디
비밀번호
비밀번호 확인
```

동작:

```text
POST /api/customers
```

성공 후 로그인 화면으로 이동.

---

### `/login`

필드:

```text
아이디
비밀번호
```

동작:

```text
POST /api/customers/login
```

Axios:

```text
withCredentials: true
```

로그인 성공 시:

- 고객 ID를 localStorage에 저장
- `/products` 이동

JWT 문자열은 localStorage에 저장하지 않는다.

---

### `/products`

주요 기능:

```text
상품 목록 조회
상품명
가격
주문 수량 input
주문 버튼
현재 로그인 사용자 표시
My Page 이동
Logout
```

API:

```text
GET /api/products
POST /api/customers/order
```

주문 성공 후:

```text
"주문이 완료되었습니다. 남은 포인트: 970,000"
```

같은 방식의 메시지 표시.

---

### `/mypage`

API:

```text
GET /api/customers/{customerId}
```

화면 표시:

```text
고객 ID
현재 포인트
주문 상품 목록
각 상품 가격
보유 수량
취소 수량 input
취소 버튼
```

취소:

```text
POST /api/customers/cancel
```

취소 성공 시 화면 재조회.

---

## 12.2 Backend 상태 표시

[차별화]

Header 또는 Footer 우측에 작은 상태 Badge 추가.

```text
Backend ● UP
```

API:

```text
GET /actuator/health
```

실패 시:

```text
Backend ● DOWN
```

이 기능은 Frontend + Actuator 연동을 한 화면에서 보여주기 때문에 제출 PDF의 차별화 포인트로 사용하기 좋다.

---

## 12.3 Axios 설정

`src/api/client.ts`

```text
baseURL = VITE_API_BASE_URL
withCredentials = true
```

`.env.example`

```text
VITE_API_BASE_URL=http://localhost:8080
```

---

## 12.4 CORS

Backend에서 아래 Origin 허용.

```text
http://localhost:5173
```

필수:

```text
allowCredentials = true
```

JWT를 Cookie로 전달하기 때문에 wildcard `*` origin과 credentials를 함께 사용하지 않는다.

---

# 13. 초기 데이터

[교재 기반]

p.532의 예시 상품과 유사하게 `data.sql`에 초기 상품을 삽입한다.

```sql
INSERT INTO product(product_name, product_price)
VALUES ('무선마우스', 15000);

INSERT INTO product(product_name, product_price)
VALUES ('블루투스키보드', 29000);

INSERT INTO product(product_name, product_price)
VALUES ('USB허브', 39000);
```

필요하면 아래 상품을 추가하여 UI를 조금 더 풍부하게 만든다.

```text
웹캠
노트북 거치대
USB-C 충전기
기계식 키보드
```

단, 너무 많은 기능/도메인을 추가하지 않는다.

---

# 14. application.yml 기본 설정

예시:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:pointshop
    driver-class-name: org.h2.Driver
    username: sa
    password:

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

  defer-datasource-initialization: true

  sql:
    init:
      mode: always

app:
  customer:
    initial-point: 1000000

jwt:
  secret: ${JWT_SECRET:dev-only-jwt-secret-key-must-be-long-enough-123456}
  expiration-ms: 3600000
  cookie-name: bff-access

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

`JWT_SECRET`는 운영용으로 저장소에 실제 비밀값을 커밋하지 않는다.

---

# 15. Docker 구현

[확장][차별화]

> **교재 근거:** p.559는 `gradle build → jar → docker build → image → docker run -p 8080:8080` 흐름을 제시한다.

## 15.1 목표

Backend를 아래 명령으로 실행할 수 있어야 한다.

```bash
docker build -t skala-point-shop-api:1.0 ./backend

docker run --rm \
  -p 8080:8080 \
  -e JWT_SECRET="local-docker-secret-key-local-docker-secret-key" \
  skala-point-shop-api:1.0
```

이후:

```text
http://localhost:8080/actuator/health
```

가 `UP`이어야 한다.

---

## 15.2 Dockerfile

Multi-stage build 권장.

```text
1단계: JDK image
- Gradle Wrapper로 bootJar 생성

2단계: JRE image
- 생성된 jar만 복사
- port 8080 expose
- java -jar 실행
```

Base image 예:

```text
eclipse-temurin:17-jdk
eclipse-temurin:17-jre
```

---

# 16. 테스트 시나리오

> **교재 근거:** p.528의 User Journey, p.530의 End-to-End 예시, p.560의 Postman 전체 API 검증.

Codex는 기능 구현 후 아래 순서가 실제로 전부 성공하는지 검증해야 한다.

## Scenario A - 정상 흐름

### 1. 회원가입

```http
POST /api/customers
```

```json
{
  "customerId": "skala01",
  "customerPassword": "pw1234"
}
```

확인:

```text
customerPoint = 1000000
```

---

### 2. 로그인

```http
POST /api/customers/login
```

확인:

```text
HTTP 200
Set-Cookie: bff-access=...
```

---

### 3. 상품 목록

```http
GET /api/products
```

확인:

```text
무선마우스 15000
```

---

### 4. 상품 2개 주문

```http
POST /api/customers/order
Cookie: bff-access=...
```

```json
{
  "productId": 1,
  "quantity": 2
}
```

기대:

```text
1,000,000 - (15,000 * 2)
= 970,000
```

---

### 5. 주문 목록 확인

```http
GET /api/customers/skala01
```

기대:

```text
customerPoint = 970000
무선마우스 quantity = 2
```

---

### 6. 1개 취소

```http
POST /api/customers/cancel
```

```json
{
  "productId": 1,
  "quantity": 1
}
```

기대:

```text
customerPoint = 985000
quantity = 1
```

---

### 7. 나머지 1개 취소

기대:

```text
customerPoint = 1000000
해당 OrderItem 삭제
```

---

# 16.1 예외 테스트

## 중복 회원가입

같은 ID로 두 번 가입.

기대:

```text
409 DATA_DUPLICATED
```

---

## 존재하지 않는 상품

```text
GET /api/products/999999
```

기대:

```text
404 DATA_NOT_FOUND
```

---

## 포인트 부족

고가 주문으로 포인트보다 큰 금액 주문.

기대:

```text
409 INSUFFICIENT_FUNDS
```

포인트와 OrderItem 모두 변경되지 않아야 한다.

---

## 과다 취소

현재 2개 보유 중 3개 취소.

기대:

```text
409 INSUFFICIENT_QUANTITY
```

포인트/수량 모두 기존 상태 유지.

---

## JWT 없이 주문

기대:

```text
401 NOT_AUTHENTICATED
```

---

# 17. 자동화 테스트 최소 기준

Backend:

```bash
./gradlew clean test
```

최소 테스트:

```text
ProductService
- 존재하지 않는 상품 조회 실패
- 중복 상품명 생성 실패

CustomerService
- 회원가입 성공
- 중복 회원가입 실패
- 주문 성공 시 포인트 차감
- 동일 상품 재주문 시 quantity 누적
- 포인트 부족 시 rollback
- 주문 취소 시 포인트 환급
- 과다 취소 실패
```

통합 테스트를 작성할 시간이 부족하더라도 핵심 비즈니스 로직인 `placeOrder`, `cancelOrder`는 반드시 테스트한다.

Frontend:

```bash
npm run build
```

빌드가 오류 없이 완료되어야 한다.

---

# 18. Codex 구현 순서

Codex는 아래 순서를 반드시 따른다.

## Phase 0. 프로젝트 생성

Backend와 Frontend 모두 스켈레톤 없이 새로 만든다.

Backend:

```text
Spring Boot + Gradle
```

Frontend:

```text
Vue 3 + Vite + TypeScript
```

완료 조건:

```text
./gradlew bootRun
npm run dev
```

둘 다 정상 실행.

---

## Phase 1. Backend 기본 구조

먼저 생성:

```text
Entity
Repository
DTO
Common Response
Exception
```

구현 순서:

```text
Product
Customer
OrderItem
→ Repository
→ DTO
→ Response/Error
```

> **교재 근거:** p.560의 핵심 요약은 `Entity → Repository → Service → Controller` 구현 순서를 제시한다.

---

## Phase 2. Product 기능

구현:

```text
상품 목록
상세
등록
수정
삭제
페이징
```

테스트 후 다음 단계로 이동.

---

## Phase 3. Customer 기본 기능

구현:

```text
회원가입
고객 조회
로그인
```

이 시점에 BCrypt 및 JWT까지 적용.

---

## Phase 4. 주문/취소

구현:

```text
placeOrder
cancelOrder
@Transactional
```

이 단계 완료 전 Frontend 기능 구현으로 넘어가지 않는다.

---

## Phase 5. AOP + Actuator

AOP API 로그와 Actuator health를 적용한다.

확인:

```text
GET /actuator/health
```

---

## Phase 6. Frontend

순서:

```text
Signup
→ Login
→ Product List
→ Order
→ My Page
→ Cancel
→ Logout
→ Backend Status Badge
```

---

## Phase 7. Docker

Backend Docker image 빌드.

확인:

```text
docker run -p 8080:8080 ...
GET /actuator/health
```

---

## Phase 8. 최종 검증

아래 전부 성공해야 완료로 간주한다.

```text
./gradlew clean test
./gradlew bootJar

npm install
npm run build

docker build ...
docker run ...
```

그리고 정상 User Journey를 한 번 처음부터 끝까지 수행한다.

---

# 19. 구현 우선순위

## P0 - 반드시 성공해야 하는 핵심

```text
Spring Boot 실행
JPA/H2
Product CRUD
Customer 회원가입/로그인
JWT
주문
취소
@Transactional
예외처리
Frontend 기본 User Journey
```

## P1 - 제출 차별화

```text
AOP API Logging
Actuator
Docker
Backend status UI
Frontend 화면 완성도
```

## P2 - 시간이 남을 때만

```text
고객 이름 검색
추가 UI animation
docker-compose
Frontend Docker/Nginx
Swagger/OpenAPI
```

**P0/P1이 완성되지 않은 상태에서 P2를 먼저 구현하지 않는다.**

---

# 20. 차별화 포인트

제출 PDF에서 아래 네 가지를 명확히 강조한다.

## 20.1 Full Stack 구현

교재는 Backend REST API 중심이지만 실제 사용자 흐름을 Vue Frontend까지 연결했다.

```text
회원가입
→ 로그인
→ 상품 선택
→ 주문
→ My Page
→ 취소
```

---

## 20.2 JWT Cookie 인증

로그인 성공 후 JWT를 `HttpOnly Cookie`로 발급하고 주문/취소 API에서 로그인 사용자를 식별한다.

교재 p.529~531의 JWT 흐름을 실제 화면과 연결한 구현이다.

---

## 20.3 AOP 기반 API 관찰성

REST Controller 전체의 처리 시간과 성공/실패를 AOP로 공통 로깅한다.

비즈니스 로직에 반복 로그 코드를 넣지 않는다.

---

## 20.4 Actuator + Docker

애플리케이션의 Health를 Actuator로 확인하고 Docker Image로 패키징한다.

Frontend에도 실제 `/actuator/health` 응답을 이용한 상태 Badge를 표시한다.

```text
Backend ● UP
```

즉, 단순 CRUD를 넘어 다음 흐름을 보여준다.

```text
Development
→ Monitoring
→ Packaging
→ Runtime
```

---

# 21. 제출 PDF 구성안

최종 PDF는 약 10~15페이지 정도면 충분하다.

## 1페이지 - 표지

```text
SKALA Point Shop
Spring Boot REST API Project

고유번호
이름
```

---

## 2페이지 - 프로젝트 개요

포함:

```text
프로젝트 목적
기술 스택
주요 기능
```

교재 기반 설명:

```text
Controller-Service-Repository 계층형 REST API
Product / Customer / OrderItem
```

---

## 3페이지 - 전체 아키텍처

도식:

```text
Vue Frontend
      ↓ HTTP / Cookie
Spring Boot Controller
      ↓
Service
      ↓
Repository
      ↓
H2
```

옆에:

```text
AOP
Actuator
JWT
Docker
```

---

## 4페이지 - Entity 및 JPA 설계

ERD 또는 간단 관계도:

```text
Customer 1 ─── N OrderItem N ─── 1 Product
```

설명:

```text
OrderItem이 Customer와 Product 사이의 매핑 Entity
```

---

## 5페이지 - API 구현

Product / Customer 주요 API 표.

Postman 상품 목록 Screenshot 포함.

---

## 6페이지 - 회원가입 및 로그인

화면:

```text
Signup UI
Login UI
```

추가 Screenshot:

```text
Set-Cookie: bff-access
```

---

## 7페이지 - 상품 주문

Screenshot:

```text
상품 목록 화면
수량 입력
주문 성공
```

설명:

```text
@Transactional
포인트 검증/차감
OrderItem quantity 누적
```

---

## 8페이지 - My Page / 주문 취소

Screenshot:

```text
현재 포인트
주문 상품
취소
```

설명:

```text
수량 감소
0이면 삭제
포인트 환급
```

---

## 9페이지 - 예외 처리

Screenshot 또는 Postman:

```text
INSUFFICIENT_FUNDS
INSUFFICIENT_QUANTITY
DATA_NOT_FOUND
```

---

## 10페이지 - 차별화 1: AOP

Terminal Screenshot:

```text
[API] POST /api/customers/order ...
elapsed=...
```

설명:

```text
횡단 관심사를 AOP로 분리
```

---

## 11페이지 - 차별화 2: Actuator

Screenshot:

```text
/actuator/health
{"status":"UP"}
```

그리고 Frontend:

```text
Backend ● UP
```

---

## 12페이지 - 차별화 3: Docker

Screenshot:

```text
docker build
docker run
```

또는 Docker Desktop container 화면.

설명:

```text
Gradle build → jar → Docker image → container
```

---

## 13페이지 - 테스트 및 결과

표:

```text
회원가입 PASS
로그인 PASS
상품조회 PASS
주문 PASS
취소 PASS
포인트 부족 PASS
과다취소 PASS
JWT 미인증 PASS
```

---

## 14페이지 - 교재 기반 구현과 확장점

예:

| 구분 | 교재 | 프로젝트 |
|---|---|---|
| Backend REST API | O | O |
| JPA/H2 | O | O |
| JWT | O | O |
| AOP | 구조/의존성 제시 | 실제 API Logging |
| Actuator | 의존성/설정 제시 | Health UI 연동 |
| Docker | 배포 흐름 제시 | 실제 Image/Container |
| Frontend | API 관계 설명 | Vue UI 구현 |

---

# 22. 화면 캡처 체크리스트

PDF 작성 전에 아래 Screenshot을 확보한다.

- [ ] Frontend 회원가입 화면
- [ ] Frontend 로그인 화면
- [ ] 상품 목록 화면
- [ ] 주문 성공 화면
- [ ] My Page / 포인트 및 주문 목록
- [ ] 주문 취소 후 포인트 환급
- [ ] JWT `Set-Cookie` 확인
- [ ] Postman 상품 API
- [ ] `INSUFFICIENT_FUNDS` 예외
- [ ] `INSUFFICIENT_QUANTITY` 예외
- [ ] AOP API 로그 Terminal
- [ ] `/actuator/health` = UP
- [ ] Frontend Backend Status = UP
- [ ] Docker build 성공
- [ ] Docker container 실행
- [ ] `./gradlew test` 성공

---

# 23. README.md에 포함할 내용

프로젝트 코드 최상위 README에는 다음을 작성한다.

```text
1. Project Overview
2. Tech Stack
3. Architecture
4. Directory Structure
5. Backend Run
6. Frontend Run
7. Docker Run
8. API List
9. User Journey
10. Test
11. Differentiation Points
```

실행 명령:

```bash
# Backend
cd backend
./gradlew bootRun

# Frontend
cd frontend
npm install
npm run dev

# Backend Test
cd backend
./gradlew clean test

# Frontend Build
cd frontend
npm run build

# Docker
docker build -t skala-point-shop-api:1.0 ./backend
docker run --rm -p 8080:8080 \
  -e JWT_SECRET="local-docker-secret-key-local-docker-secret-key" \
  skala-point-shop-api:1.0
```

---

# 24. Codex에 전달할 최종 실행 지침

아래 내용은 Codex가 특히 중요하게 따라야 한다.

## 절대 조건

1. 기존 스켈레톤 코드를 전제로 하지 않는다.
2. 프로젝트를 처음부터 생성한다.
3. Backend는 Spring Boot 3.3.0 + Java 17 + Gradle 기반으로 한다.
4. 핵심 구조는 반드시 `Controller → Service → Repository → DB`로 한다.
5. Entity는 Product / Customer / OrderItem 3개를 핵심으로 한다.
6. OrderItem은 Customer와 Product를 연결하는 JPA Entity로 한다.
7. 주문과 취소에는 반드시 `@Transactional`을 적용한다.
8. JWT는 `bff-access` HttpOnly Cookie로 전달한다.
9. 주문/취소에서 고객 ID를 Request Body로 받지 말고 JWT에서 식별한다.
10. 모든 Error는 GlobalExceptionHandler를 통해 같은 JSON 형태로 반환한다.
11. AOP에서 비밀번호/JWT Cookie 값을 로그로 남기지 않는다.
12. Frontend HTTP 요청은 `withCredentials=true`로 설정한다.
13. Backend CORS는 `localhost:5173`과 credential을 허용한다.
14. Docker image에서 Backend가 실제로 실행되어야 한다.
15. 구현 후 모든 테스트 명령이 성공할 때까지 수정한다.
16. 핵심 기능이 완성되기 전에 Swagger, 복잡한 관리자 권한, 외부 DB, Redis, MSA 등을 추가하지 않는다.

---

## 구현 완료 판정

아래가 모두 참이어야 프로젝트 완료다.

```text
[ ] Backend bootRun 성공
[ ] H2 초기 데이터 생성
[ ] Product CRUD 성공
[ ] 회원가입 성공
[ ] 로그인 후 JWT Cookie 발급
[ ] 상품 주문 성공
[ ] 포인트 차감
[ ] 같은 상품 재주문 quantity 누적
[ ] 주문 취소
[ ] 포인트 환급
[ ] quantity 0이면 OrderItem 삭제
[ ] JWT 없을 때 주문 실패
[ ] 포인트 부족 시 rollback
[ ] 과다 취소 시 rollback
[ ] GlobalExceptionHandler 동작
[ ] AOP 로그 출력
[ ] Actuator health UP
[ ] Vue Frontend User Journey 성공
[ ] Frontend Backend Status UP
[ ] Backend 테스트 통과
[ ] Frontend build 통과
[ ] Docker build 성공
[ ] Docker run 성공
```

---

# 25. 교재 페이지별 구현 근거 매핑

## p.527 - 프로젝트 전체 개요

사용 내용:

```text
온라인 쇼핑몰 Backend REST API
Controller-Service-Repository
Product / Customer / OrderItem
Spring Boot / JPA / H2 / JWT / Gradle
CRUD / 인증 / 주문 / 취소
```

본 명세 반영:

```text
1, 3, 5, 6, 7, 9장
```

---

## p.528 - User Journey

사용 내용:

```text
회원가입
로그인
상품 조회
주문
주문 확인
주문 취소
```

본 명세 반영:

```text
7, 9, 12, 16장
```

---

## p.529 - 비즈니스 규칙 / 예외 / 트랜잭션

사용 내용:

```text
포인트 부족
재주문 수량 누적
취소 수량 차감
JWT 로그인
ParameterException
DATA_NOT_FOUND
@Transactional
```

본 명세 반영:

```text
7.5, 7.8, 8, 16장
```

---

## p.530 - End-to-End API 예시

사용 내용:

```text
초기 1,000,000 포인트
JWT Cookie
주문 후 970,000
취소 후 985,000
```

본 명세 반영:

```text
7.1.2, 8, 16장
```

---

## p.531 - 주문 시퀀스 다이어그램

사용 내용:

```text
Client
→ Controller
→ Service
→ Repository
→ H2
JWT customerId
포인트 차감
OrderItem save
```

본 명세 반영:

```text
7.8장
```

---

## p.532 - Console User Flow Review

사용 내용:

```text
상품 목록
주문
취소
고객 정보
```

본 명세 반영:

```text
Frontend 화면 User Flow로 변환
```

---

## p.533 - Frontend UI / Backend API 관계

사용 내용:

```text
Frontend가 API를 통해 Backend 데이터 조회
Backend가 DB CRUD
```

본 명세 반영:

```text
12장
```

---

## p.534~535 - Package / Gradle 구조

사용 내용:

```text
aop
config
controller
data
exception
repository
service
tools
build.gradle
Gradle Wrapper
src/main/java
src/main/resources
src/test/java
```

본 명세 반영:

```text
5, 6장
```

---

## p.536 - 전체 API 목록

본 명세 반영:

```text
9장
```

단, 교재 내 URI 충돌은 4장에서 명시적으로 정리했다.

---

## p.537~538 - Spring Boot / Dependency

사용 내용:

```text
Spring Boot 3.3.0
Java 17
JPA
AOP
Actuator
Web
Lombok
Test
H2
JJWT 0.11.5
```

본 명세 반영:

```text
5장
```

---

## p.539~541 - Entity

사용 내용:

```text
Product
Customer
OrderItem
@ManyToOne(fetch = LAZY)
```

본 명세 반영:

```text
7.1장
```

---

## p.542~543 - DTO

사용 내용:

```text
OrderItemDto
OrderListDto
```

본 명세 반영:

```text
7.2장
```

---

## p.544~547 - Repository / Query Method

사용 내용:

```text
JpaRepository
findByProductName
findByCustomer_CustomerId
findByCustomerAndProduct
Property Traversal
```

본 명세 반영:

```text
7.3장
```

---

## p.548~552 - Service

사용 내용:

```text
상품 CRUD
고객 생성/로그인/조회
주문
취소
@Transactional
```

본 명세 반영:

```text
7.6~7.8장
```

---

## p.553~556 - Controller

사용 내용:

```text
ProductController
CustomerController
REST Mapping
```

본 명세 반영:

```text
9장
```

---

## p.557~558 - 전체 구조 / 횡단 관심사

사용 내용:

```text
Controller → Service → Repository → DB
common
exception
SessionHandler(JWT)
```

본 명세 반영:

```text
6~11장
```

---

## p.559 - Docker

사용 내용:

```text
gradle build
→ jar
→ docker build
→ image
→ docker run
→ port 8080
```

본 명세 반영:

```text
15장
```

---

## p.560 - 핵심 요약

사용 내용:

```text
Entity → Repository → Service → Controller
Frontend ↔ Backend
JPA Entity/DTO
@Transactional
Repository Query Method
Postman Test
```

본 명세 반영:

```text
전체 구현 순서 및 완료 기준
```

---

# 26. 최종 개발 목표 한 문장

> **교재의 Spring Boot 쇼핑몰 REST API 실습을 정확히 구현하고, Vue Frontend, JWT Cookie 인증, AOP API Logging, Actuator Health Monitoring, Docker 실행까지 연결하여 하나의 완성된 Full Stack 과제로 제출한다.**

---

# 27. 가장 중요한 구현 원칙

이 프로젝트의 목적은 기능을 많이 추가하는 것이 아니다.

가장 중요한 것은 다음 흐름을 직접 구현하고 이해할 수 있는 상태로 완성하는 것이다.

```text
HTTP Request
   ↓
Controller
   ↓
Service
   ↓
@Transactional
   ↓
Repository
   ↓
JPA / H2
   ↓
Response
```

그리고 로그인 이후에는:

```text
Browser
   ↓
JWT Cookie
   ↓
Spring Boot
   ↓
현재 Customer 식별
   ↓
주문/취소 Business Logic
```

마지막으로 제출 결과에서는:

```text
Backend Core
+
Frontend UI
+
JWT
+
AOP
+
Actuator
+
Docker
```

가 한 프로젝트 안에서 실제로 동작하는 모습을 보여준다.
