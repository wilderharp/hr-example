# 사원 관리 웹 서비스 요구사항 정의서 (PRD)

## 1. 프로젝트 개요

* **프로젝트명:** 사원 관리 시스템 (Employee Management System)
* **목적:** Spring(Java) 기반의 RESTful API 서버 구축 및 데이터베이스(H2) 연동·조작 역량 강화
* **주요 학습 포인트:**
  * Spring Boot 기반의 계층형 아키텍처(Controller - Service - Repository) 설계
  * JPA(또는 MyBatis)를 활용한 CRUD, 연관관계 매핑, 동적 쿼리, 페이징 처리
  * 일관된 RESTful API 설계 및 전역 예외 처리
  * 프론트엔드(Vue.js)와의 CORS 설정 및 JSON 데이터 통신

---

## 2. 기술 스택 (Tech Stack)

| 구분 | 기술 및 도구 | 비고 |
| :--- | :--- | :--- |
| **Backend** | Java 17 (또는 21), Spring Boot 3.x | RESTful API 서버 |
| **Data Access** | Spring Data JPA (또는 MyBatis) | DB 접근 및 쿼리 작성 연습 |
| **Database** | H2 Database | 개발/테스트용 인메모리 또는 파일 모드 (H2 Console 활성화) |
| **Frontend** | Vue.js 3 (Vite, Axios) | AI 에이전트를 활용하여 API 명세 기반으로 구현 |
| **API Docs** | Swagger (Springdoc OpenAPI) | API 테스트 및 프론트엔드 협업(선택 사항) |

---

## 3. 기능 요구사항 (Functional Requirements)

### 3.1. 사원 관리 (Core CRUD)

1. **사원 등록 (Create)**
   * 사원의 기본 정보(사번, 이름, 이메일, 연락처, 부서, 직급, 입사일 등)를 입력받아 DB에 저장한다.
   * 사번과 이메일은 중복될 수 없다.
2. **사원 목록 조회 (Read - List)**
   * 등록된 사원 목록을 조회한다.
   * **검색/필터링 (DB 쿼리 연습):** 이름(부분 일치), 부서별, 재직 상태(재직/퇴사)별 필터링 기능을 제공한다.
   * **페이징 및 정렬 (DB 쿼리 연습):** 페이지네이션(기본 10건씩) 및 입사일/이름순 정렬을 지원한다.
3. **사원 상세 조회 (Read - Detail)**
   * 특정 사원 ID(PK)를 통해 해당 사원의 모든 상세 정보를 조회한다.
4. **사원 정보 수정 (Update)**
   * 사원의 이름, 연락처, 부서, 직급, 재직 상태 등의 정보를 수정한다.
5. **사원 삭제 / 퇴사 처리 (Delete)**
   * 사원 정보를 삭제하거나, 실무 패턴 연습을 위해 `status`를 `RESIGNED`(퇴사)로 변경하는 **Soft Delete(논리 삭제)** 방식으로 처리한다. (학습 목적에 따라 물리 삭제 병행 가능)

### 3.2. 부서 관리 (DB 연관관계 학습용 - 권장)

* 사원(`Employee`)과 부서(`Department`) 간의 `N:1` 연관관계 매핑을 연습하기 위한 보조 기능.
* **부서 목록 조회:** 사원 등록/수정 시 선택할 수 있는 부서 리스트를 반환한다. (초기 데이터는 `data.sql`로 H2 실행 시 자동 삽입)

---

## 4. 데이터베이스 설계 (H2 DB)

### 4.1. `departments` (부서 테이블)

| 컬럼명 | 타입 | 제약조건 | 설명 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, Auto Increment | 부서 고유 ID |
| `code` | VARCHAR(20) | UNIQUE, NOT NULL | 부서 코드 (예: DEV, HR, SALES) |
| `name` | VARCHAR(50) | NOT NULL | 부서명 (예: 개발팀, 인사팀) |

### 4.2. `employees` (사원 테이블)

| 컬럼명 | 타입 | 제약조건 | 설명 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, Auto Increment | 사원 고유 ID |
| `employee_number` | VARCHAR(20) | UNIQUE, NOT NULL | 사번 (예: EMP-2026001) |
| `name` | VARCHAR(50) | NOT NULL | 사원 이름 |
| `email` | VARCHAR(100) | UNIQUE, NOT NULL | 이메일 |
| `phone` | VARCHAR(20) | NULL | 연락처 |
| `department_id` | BIGINT | FK (`departments.id`) | 소속 부서 ID |
| `position` | VARCHAR(30) | NOT NULL | 직급 (예: 사원, 대리, 과장, 팀장) |
| `hire_date` | DATE | NOT NULL | 입사일 |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | 재직 상태 (`ACTIVE`: 재직, `LEAVE`: 휴직, `RESIGNED`: 퇴사) |
| `created_at` | TIMESTAMP | NOT NULL | 데이터 생성일시 |
| `updated_at` | TIMESTAMP | NOT NULL | 데이터 수정일시 |

---

## 5. RESTful API 명세서

*(프론트엔드 AI 에이전트에게 전달할 인터페이스 규격)*

| 기능 | HTTP Method | Endpoint | Query / Path Params | 비고 |
| :--- | :--- | :--- | :--- | :--- |
| **사원 목록 조회** | `GET` | `/api/v1/employees` | `?name=&deptId=&status=&page=0&size=10&sort=hireDate,desc` | 페이징 및 동적 검색 |
| **사원 상세 조회** | `GET` | `/api/v1/employees/{id}` | `id` (Path) | 단건 조회 |
| **사원 등록** | `POST` | `/api/v1/employees` | Request Body (JSON) | 성공 시 `201 Created` |
| **사원 정보 수정** | `PUT` | `/api/v1/employees/{id}` | `id` (Path), Request Body (JSON) | 전체 또는 부분 수정 |
| **사원 퇴사/삭제** | `DELETE` | `/api/v1/employees/{id}` | `id` (Path) | 성공 시 `204 No Content` |
| **부서 목록 조회** | `GET` | `/api/v1/departments` | 없음 | 드롭다운 선택용 |

---

## 6. 백엔드 구현 및 학습 체크리스트 (비기능 요구사항)

1. **DTO 분리:** Entity를 Controller에서 직접 반환하지 않고, 요청용(`RequestDto`)과 응답용(`ResponseDto`)을 명확히 분리한다.
2. **입력값 유효성 검증 (Validation):** `@Valid`, `@NotBlank`, `@Email` 등을 활용하여 잘못된 데이터 유입을 차단한다.
3. **전역 예외 처리 (`@RestControllerAdvice`):**
   * 존재하지 않는 사원 조회 (`404 Not Found`)
   * 중복된 사번/이메일 등록 시도 (`409 Conflict`)
   * 유효성 검증 실패 (`400 Bad Request`)
   * 위 상황들에 대해 프론트엔드가 처리하기 쉬운 통일된 JSON 에러 응답 포맷을 반환한다.
4. **CORS 설정:** Vue.js 개발 서버(예: `http://localhost:5173`)에서 오는 API 요청을 허용하도록 `WebMvcConfigurer`에 CORS 설정을 추가한다.
5. **트랜잭션 관리:** 데이터 변경(등록, 수정, 삭제) 메서드에 `@Transactional`을 적용하고, 조회 전용 메서드에는 `@Transactional(readOnly = true)`를 적용해 성능을 최적화한다.
6. **초기 더미 데이터 세팅:** 서버 실행 시 테스트가 편리하도록 `data.sql` 또는 `CommandLineRunner`를 이용해 기본 부서 3\~4개와 사원 15\~20명의 데이터를 미리 넣어둔다.