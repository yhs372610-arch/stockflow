# StockFlow

**창고 상품의 입고·출고를 기록하고, 요청이 겹치거나 두 번 와도 재고와 이력이 어긋나지 않게 하는 재고 관리 웹 서비스입니다.**

개인 프로젝트 · 2026.11.24 ~ 2026.11.27 제작, 2026.12.31 검증과 보완

> 처음 4일 동안 상품·회원·게시판 CRUD를 만들었습니다. 입출고와 재고 이력, 아래의 문제 해결과 테스트는 12월 31일에 보완한 내용입니다. 원본은 [첫 커밋](https://github.com/yhs372610-arch/stockflow/commit/076be64)에 그대로 있고, DB 비밀번호만 지웠습니다.

## 핵심 결과

| 확인한 것 | 결과 |
|---|---|
| 같은 위험 검증 테스트 16개를 수정 전후 코드에 실행 | 통과 **0개 → 16개** |
| 재고 50개인 상품에 1개씩 100건을 동시에 출고 | **50건 성공, 50건 거절**, 남은 재고 0개 |
| 같은 출고 요청 20개를 동시에 전송 | **1번만 반영**, 20건 모두 같은 결과 응답 |
| 입고·출고·상품 수정 60건을 동시에 실행 | 재고와 이력 합계 **일치** |

모두 로컬 MySQL 8.0에서 자동 테스트로 확인했습니다. 처리 속도를 잰 부하 테스트는 아닙니다.

## 대표 화면

입고 10개, 출고 5개, 재고보다 많은 출고를 차례로 처리하는 모습입니다.

![입고와 출고를 처리하고 재고 부족으로 거절되는 과정](docs/images/stock-movement.gif)

| 재고 목록 | 상품 상세와 이력 |
|---|---|
| ![재고 목록](docs/images/product-list.png) | ![상품 상세](docs/images/product-detail.png) |
| **상품 등록** | **업무 게시판** |
| ![상품 등록](docs/images/product-form.png) | ![게시글 상세](docs/images/board-detail.png) |

## 주요 기능

- **입출고:** 상품별로 입고와 출고를 처리하고 수량, 처리 후 재고, 담당자, 시각을 이력으로 남깁니다. 재고보다 많은 출고는 거절합니다.
- **상품:** 등록, 조회, 수정, 삭제와 상품명·상품코드 검색을 지원합니다. 안전재고보다 적으면 `재고 부족`으로 표시합니다.
- **회원:** 가입, 로그인, 로그아웃을 지원하고 세션으로 로그인 상태를 유지합니다.
- **업무 게시판:** 로그인한 회원이 글을 쓰고, 작성자만 수정하거나 삭제할 수 있습니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 백엔드 | Java 21, Spring Boot 4.2.0, Spring Data JPA, Bean Validation, BCrypt |
| 프론트엔드 | React 19, React Router 7, Axios, Vite 8 |
| DB | MySQL 8.0 (테스트 기본값은 H2) |
| 테스트·CI | JUnit 5, GitHub Actions |

## 구조와 ERD

```mermaid
flowchart LR
    UI[React 화면] -->|/api, 세션 쿠키| I[LoginInterceptor<br/>로그인 확인]
    I --> C[Controller<br/>입력값 검증]
    C --> S[Service<br/>트랜잭션, 업무 규칙]
    S --> R[Repository<br/>JPA]
    R --> DB[(MySQL)]
    S -. 예외 .-> E[GlobalExceptionHandler<br/>상태 코드와 안내 문구]
```

```mermaid
erDiagram
    products ||--o{ stock_movements : "입출고 이력"
    members |o..o{ stock_movements : "담당자"
    members |o..o{ boards : "작성자"

    products {
        bigint id PK
        varchar sku UK
        varchar name
        varchar category
        varchar location
        int quantity
        int min_quantity
    }
    stock_movements {
        bigint id PK
        varchar request_id UK
        bigint product_id FK
        varchar type
        int quantity
        int balance_after
        bigint member_id
        varchar member_name
        datetime created_at
    }
    members {
        bigint id PK
        varchar username UK
        varchar password
        varchar name
    }
    boards {
        bigint id PK
        varchar title
        varchar content
        bigint writer_id
        varchar writer_name
    }
```

점선은 외래 키 없이 회원 번호만 저장한 관계입니다.

```text
backend/    Spring Boot 서버와 테스트
frontend/   React 화면
docs/       README 이미지
```

## 문제 해결

### 1. 상품을 새로 등록했는데 기존 상품이 바뀜

- **증상:** 등록 요청에 기존 상품의 `id`를 넣으면 그 상품의 코드와 수량이 새 값으로 바뀌었습니다.
- **원인:** 요청 본문을 엔티티로 바로 받아 `save()`에 넘겼습니다. JPA는 `id`가 있으면 새 데이터가 아니라고 보고 수정합니다.
- **해결:** `id`가 없는 등록 전용 요청 객체([ProductCreateRequest](backend/src/main/java/com/example/react_project_server/dto/ProductCreateRequest.java))를 만들었습니다.
- **결과:** 같은 요청을 보내도 기존 상품이 그대로입니다. (위험 검증 08번)

### 2. 로그인하지 않아도 상품을 등록하고 삭제할 수 있음

- **증상:** 화면은 로그인을 요구했지만 API를 직접 호출하면 상품이 등록되고 삭제됐습니다.
- **원인:** 로그인 확인이 게시판 컨트롤러에만 있고 상품 API에는 없었습니다.
- **해결:** 상품과 게시판 API 앞에 [LoginInterceptor](backend/src/main/java/com/example/react_project_server/config/LoginInterceptor.java)를 두어 한곳에서 확인합니다.
- **결과:** 로그인하지 않은 요청은 401을 받고 데이터는 바뀌지 않습니다. (01~04번)

### 3. 동시에 출고하면 정상 요청까지 실패할 수 있음

- **증상:** 비교용 사본에서 행 잠금을 빼고 재고 50개에 100건을 동시에 출고하니 20건만 성공했습니다.
- **원인:** 이력을 저장할 때 상품 행에 공유 잠금이 걸리고, 이어서 여러 요청이 같은 행을 수정하려다 교착 상태(deadlock)가 생겼습니다.
- **해결:** [StockService](backend/src/main/java/com/example/react_project_server/service/StockService.java)에서 상품 행을 먼저 잠그고(`SELECT ... FOR UPDATE`) 재고 확인, 수량 변경, 이력 저장을 한 트랜잭션으로 처리합니다. 상품 정보 수정도 같은 잠금을 씁니다.
- **결과:** 재고가 있는 50건은 모두 성공하고 나머지 50건은 재고 부족으로 거절됩니다.

이 항목은 원본에 있던 버그가 아닙니다. 입출고를 새로 만들면서 잠금이 필요한지 확인한 실험입니다.

### 4. 응답을 못 받아 다시 누르면 두 번 출고될 수 있음

- **증상:** 서버가 출고를 처리한 뒤 응답이 끊기면 사용자는 실패로 알고 다시 누르게 됩니다.
- **원인:** 서버는 두 번째 요청이 재시도인지 새 출고인지 구분할 수 없습니다.
- **해결:** 화면이 요청마다 고유 번호(`requestId`)를 만들고, 재시도할 때 같은 번호를 보냅니다. 서버는 잠금을 잡은 뒤 처리한 번호인지 확인하고, DB의 UNIQUE 제약으로 한 번 더 막습니다.
- **결과:** 브라우저에서 응답을 일부러 끊고 다시 눌러도 재고는 한 번만 줄었습니다. 같은 요청 20개를 동시에 보내도 한 번만 반영됩니다.

### 5. 같은 아이디로 동시에 가입하면 서버 오류가 남

- **증상:** 20건을 동시에 보내면 1명만 저장됐지만, 겹치는 시점에 따라 최대 9건이 500 오류를 받았습니다.
- **원인:** 여러 요청이 중복 확인을 함께 통과한 뒤 DB의 UNIQUE 제약에서 실패했고, 그 예외를 처리하지 않았습니다.
- **해결:** [GlobalExceptionHandler](backend/src/main/java/com/example/react_project_server/exception/GlobalExceptionHandler.java)에서 제약 위반을 409로 바꿉니다.
- **결과:** 1건은 성공하고 19건은 409를 받습니다. (15번)

### 6. 로그인 직후 재고 목록이 비어 있음

- **증상:** 상품이 있어도 로그인 직후에는 `총 0개 상품`으로 보였습니다. 새로고침하면 세션이 살아 있는데도 로그인 화면이 나왔습니다.
- **원인:** 메뉴를 눌러야만 목록을 불러왔고, 로그인 상태를 React 메모리에만 두었습니다.
- **해결:** 로그인하면 목록을 불러오고, 화면을 열 때 서버에 로그인 상태를 확인합니다.
- **결과:** 로그인 직후 목록이 보이고 새로고침해도 로그인이 유지됩니다.

## API

실패하면 `{"message": "안내 문구"}`를 돌려줍니다. 상품과 게시판 API는 로그인이 필요합니다.

| 메서드 | 주소 | 설명 | 주요 실패 코드 |
|---|---|---|---|
| POST | `/api/members/signup` | 회원가입 | 400, 409 |
| POST | `/api/members/login` | 로그인 | 400, 401 |
| POST | `/api/members/logout` | 로그아웃 | |
| GET | `/api/members/me` | 로그인한 회원 이름 | |
| GET | `/api/members/my-id` | 로그인한 회원 번호 | |
| GET | `/api/products/list` | 상품 목록 | 401 |
| GET | `/api/products/{id}` | 상품 상세 | 401, 404 |
| POST | `/api/products/insert` | 상품 등록 | 400, 401, 409 |
| PUT | `/api/products/update/{id}` | 상품 정보 수정 | 400, 401, 404 |
| DELETE | `/api/products/delete/{id}` | 상품 삭제 | 401, 404, 409 |
| POST | `/api/products/{id}/movements` | 입고·출고 | 400, 401, 404, 409 |
| GET | `/api/products/{id}/movements` | 최근 이력 50건 | 401, 404 |
| GET | `/api/boards/list` | 게시글 목록 | 401 |
| GET | `/api/boards/{id}` | 게시글 상세 | 401, 404 |
| POST | `/api/boards/insert` | 게시글 작성 | 400, 401 |
| PUT | `/api/boards/update/{id}` | 게시글 수정 | 400, 401, 403, 404 |
| DELETE | `/api/boards/delete/{id}` | 게시글 삭제 | 401, 403, 404 |

출고 요청 예시:

```json
{ "requestId": "6f1c2c1e-1f0e-4a55-9c0e-6f7f0d0a1b2c", "type": "OUT", "quantity": 5 }
```

## 실행 방법

Java 21, Node.js 24 이상, MySQL 8.0이 필요합니다.

**1. DB 만들기**

```sql
CREATE DATABASE stockflow CHARACTER SET utf8mb4;
CREATE USER 'stockflow'@'localhost' IDENTIFIED BY '원하는-비밀번호';
GRANT ALL ON stockflow.* TO 'stockflow'@'localhost';
```

**2. 서버 실행**

`backend/.env.example`을 `backend/.env`로 복사하고 `DB_PASSWORD`를 채웁니다.

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=demo'
```

`demo` 프로필은 빈 DB에 시연용 상품과 계정(`demo` / `demo-1234`)을 넣습니다. 필요 없으면 `./gradlew bootRun`만 실행합니다. Windows PowerShell에서는 `.\gradlew.bat`을 씁니다.

**3. 화면 실행**

```bash
cd frontend
npm ci
npm run dev
```

`http://localhost:5173`에 접속합니다.

**4. 테스트**

```bash
cd backend
./gradlew test
```

기본은 메모리 DB(H2)라 설치 없이 실행됩니다. MySQL로 돌리려면 `TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`를 지정합니다. 테스트가 테이블을 지우고 다시 만들므로 반드시 테스트 전용 DB를 쓰세요.

## 검증 결과

[RiskVerificationTest](backend/src/test/java/com/example/react_project_server/RiskVerificationTest.java)는 HTTP 응답과 DB 값만 확인하므로 원본 코드에도 그대로 실행할 수 있습니다. 두 코드 모두 MySQL 8.0에서 돌렸습니다. 15번의 500 오류는 요청이 겹치는 시점에 따라 달라서, 수정 전 코드에서 첫 실행에는 9건, 두 번째 실행에는 0건이 나왔습니다.

| 번호 | 검증 내용 | 수정 전 | 수정 후 |
|---|---|---|---|
| 01 | 로그인 없이 상품 등록 | 등록됨 | 401 |
| 02 | 로그인 없이 상품 수정·삭제 | 삭제됨 | 401 |
| 03 | 로그인 없이 재고 조회 | 조회됨 | 401 |
| 04 | 로그인 없이 글쓰기 | 저장 안 됨, 응답은 200 | 401 |
| 05 | 다른 회원의 글 수정·삭제 | 막힘, 응답은 200 | 403 |
| 06 | 비밀번호 저장 | 평문 | BCrypt 해시 |
| 07 | 로그인 후 세션 ID | 그대로 | 새로 발급 |
| 08 | 등록 요청에 기존 `id` 포함 | 기존 상품 덮어씀 | 기존 상품 유지 |
| 09 | 상품코드 중복 | 500 | 409 |
| 10 | 음수 수량, 빈 상품명 | 저장됨 | 400 |
| 11 | 없는 상품·게시글 조회 | 200 | 404 |
| 12 | 600자 게시글 | 500 | 저장됨 |
| 13 | 비밀번호 없이 로그인 | 로그인 안 됨, 응답은 200 | 400 |
| 14 | 빈 아이디로 가입 | 가입됨 | 400 |
| 15 | 같은 아이디로 동시 가입 20건 | 1명 저장, 최대 9건은 500 | 1건 성공, 19건은 409 |
| 16 | 같은 상품코드로 동시 등록 20건 | 1건 저장, 19건은 500 | 1건 성공, 19건은 409 |

04, 05, 11, 13번은 데이터에는 문제가 없었고 응답 코드만 잘못됐던 항목입니다.

| 전체 검증 | 수정 전 | 수정 후 |
|---|---|---|
| 위험 검증 테스트 | 0 / 16 통과 | 16 / 16 통과 |
| 입출고 테스트 | 기능 없음 | 10 / 10 통과 |
| ESLint 오류 | 4개 | 0개 |
| `npm audit` 취약점 | 3개 | 0개 |

입출고 테스트는 [StockMovementTest](backend/src/test/java/com/example/react_project_server/StockMovementTest.java)에 있습니다. 비교용 사본에서 행 잠금을 빼면 이 중 동시성 테스트 3개가 실패합니다.

## 한계

- 실제 창고에서 운영한 적은 없습니다. 창고 한 곳을 가정하며 창고 간 이동, 로트, 유통기한, 바코드는 다루지 않습니다.
- 관리자 권한이 없어 로그인한 회원은 누구나 상품과 재고를 바꿀 수 있습니다.
- 잘못 처리한 입출고를 취소하는 기능이 없어 반대 방향으로 다시 처리해야 합니다.
- 두 사람이 같은 상품의 이름이나 위치를 동시에 고치면 나중에 저장한 값이 남습니다.
- 목록은 한 번에 모두 불러오며 페이지를 나누지 않습니다. 많은 데이터로 성능을 재지 않았습니다.
- 로그인 시도 횟수 제한이 없고, 배포와 HTTPS 설정은 포함하지 않았습니다.
- 원본 버전의 DB를 이어서 쓰려면 별도 작업이 필요합니다. 평문 비밀번호 계정은 다시 가입해야 하고, 게시글 본문 컬럼을 늘려야 하며, 기존 상품에는 최초 재고 이력이 없습니다.
