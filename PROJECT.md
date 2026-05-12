# PROJECT.md — 서울시 지방세 과세관리시스템 설계·구조 문서

> **대상 독자**: 이 프로젝트를 처음 인수받거나, 구조를 파악하고자 하는 개발자  
> **목적**: 파일 한 장을 읽고 시스템 전체 구조를 파악할 수 있도록 한다

---

## 목차

1. [시스템 개요](#1-시스템-개요)
2. [기술 스택](#2-기술-스택)
3. [전체 디렉터리 구조](#3-전체-디렉터리-구조)
4. [아키텍처 구조](#4-아키텍처-구조)
5. [Spring 컨텍스트 구성](#5-spring-컨텍스트-구성)
6. [요청 처리 흐름 (Request Lifecycle)](#6-요청-처리-흐름-request-lifecycle)
7. [데이터베이스 설계](#7-데이터베이스-설계)
8. [업무 모듈별 구조](#8-업무-모듈별-구조)
9. [공통 모듈 구조](#9-공통-모듈-구조)
10. [보안 구조 (Spring Security)](#10-보안-구조-spring-security)
11. [SQL 매핑 구조 (MyBatis)](#11-sql-매핑-구조-mybatis)
12. [설정 파일 상세](#12-설정-파일-상세)
13. [클래스 의존 관계도](#13-클래스-의존-관계도)
14. [주요 비즈니스 규칙](#14-주요-비즈니스-규칙)
15. [환경별 전환 가이드](#15-환경별-전환-가이드)

---

## 1. 시스템 개요

| 항목 | 내용 |
|---|---|
| 시스템명 | 서울시 지방세 과세관리시스템 |
| 영문명 | localtax-egov |
| 목적 | eGovFrame 4.3 기반 지방세 과세대장 등록·조회·수정·취소 관리 |
| 주요 기능 | 과세대장 CRUD / 공지사항 게시판 / 공통코드 관리 / 사용자 인증 |
| 개발 목적 | 서울시 지방세 종합과세시스템 JDK 업그레이드 온보딩 학습 프로젝트 |

### 1.1 핵심 업무 흐름

```
납세자 등록
    ↓
과세대장 등록 (세목코드 선택 → 과세표준액·세율 입력 → 세액 자동계산)
    ↓
부과 (처리상태: 01-부과)
    ↓
납부 완료 처리 (처리상태: 02-납부완료, 이후 수정·삭제 불가)
    또는
취소 처리 (처리상태: 03-취소, 논리 삭제)
    또는
체납 관리 (처리상태: 04-체납)
```

---

## 2. 기술 스택

### 2.1 핵심 프레임워크 및 라이브러리

| 분류 | 기술 | 버전 | 용도 |
|---|---|---|---|
| **기반 프레임워크** | eGovFrame | 4.3.0 | 공공 IT 표준 플랫폼 |
| **웹 프레임워크** | Spring MVC | 5.3.37 | HTTP 요청 처리 |
| **보안** | Spring Security | 5.8.13 | 인증·인가·CSRF |
| **데이터접근** | MyBatis | 3.5.16 | SQL 매핑 ORM |
| **DB(개발)** | H2 | 2.3.232 | 인메모리 DB, 자동 스키마 |
| **DB(운영)** | Oracle | 19c | 실제 운영 환경 |
| **커넥션풀** | Apache DBCP2 | 2.12.0 | DB 커넥션 관리 |
| **JSON** | Jackson | 2.17.2 | REST 응답 직렬화 |
| **빌드** | Maven | 3.8+ | 의존성 관리·빌드 |
| **JDK** | Java | 17 | 런타임 |
| **WAS(운영)** | JEUS | 8 | 운영 서버 |
| **WAS(개발)** | Tomcat | 9.x | 개발 서버 |

### 2.2 eGovFrame 실행환경 모듈 (패키지: `org.egovframe.rte`)

| 모듈 artifactId | 제공 클래스 | 용도 |
|---|---|---|
| `org.egovframe.rte.fdl.cmmn` | `EgovAbstractServiceImpl`, `EgovBizException` | 공통 기반, 업무 예외 |
| `org.egovframe.rte.fdl.property` | `EgovPropertyServiceImpl` | 프로퍼티 관리 |
| `org.egovframe.rte.fdl.idgnr` | `EgovTableIdGnrServiceImpl` | DB 기반 ID 채번 |
| `org.egovframe.rte.psl.dataaccess` | `MapperConfigurer`, `@Mapper` | MyBatis 연동 |
| `org.egovframe.rte.ptl.mvc` | `PaginationInfo`, `DefaultPaginationManager` | 페이징 처리 |
| `org.egovframe.rte.fdl.security` | Spring Security 래핑 설정 | 인증·인가 |

> **중요**: eGovFrame 3.x와 4.x는 패키지명이 완전히 다릅니다.  
> 3.x: `egovframework.rte.*` → 4.x: `org.egovframe.rte.*`  
> groupId, artifactId, Java import 경로 모두 변경됩니다.

---

## 3. 전체 디렉터리 구조

```
localtax-egov/
│
├── pom.xml                                    Maven 빌드 설정, 의존성 선언
├── README.md                                  eGovFrame 학습 가이드
├── PROJECT.md                                 ← 이 파일 (시스템 설계·구조 문서)
│
└── src/main/
    │
    ├── java/kr/go/seoul/localtax/             Java 소스 루트
    │   │
    │   ├── common/                            ★ 전체 모듈 공통
    │   │   ├── vo/ComDefaultVO.java           페이징·검색·감사 필드 베이스 VO
    │   │   ├── exception/
    │   │   │   ├── EgovComBizException.java   프로젝트 공통 업무 예외
    │   │   │   └── EgovComExceptionResolver.java  MVC 예외 처리기
    │   │   └── interceptor/
    │   │       ├── LoginCheckInterceptor.java 인증 확인 인터셉터
    │   │       └── LogInterceptor.java        요청 로그·처리시간 인터셉터
    │   │
    │   ├── login/                             ★ 인증 모듈
    │   │   ├── vo/LoginVO.java                사용자 VO (UserDetails 구현)
    │   │   ├── mapper/LoginMapper.java
    │   │   ├── service/LoginService.java
    │   │   ├── service/impl/LoginServiceImpl.java  UserDetailsService 구현
    │   │   └── controller/LoginController.java
    │   │
    │   ├── tax/                               ★ 과세대장 (핵심 업무)
    │   │   ├── vo/TaxLdgVO.java
    │   │   ├── mapper/TaxLdgMapper.java
    │   │   ├── service/TaxLdgService.java
    │   │   ├── service/impl/TaxLdgServiceImpl.java  세액 계산·ID 채번
    │   │   └── controller/TaxLdgController.java
    │   │
    │   ├── board/                             공지사항 게시판
    │   │   ├── vo/BoardVO.java
    │   │   ├── mapper/BoardMapper.java
    │   │   ├── service/BoardService.java
    │   │   ├── service/impl/BoardServiceImpl.java
    │   │   └── controller/BoardController.java
    │   │
    │   └── code/                              공통코드 조회 (AJAX 제공)
    │       ├── vo/CodeVO.java
    │       ├── mapper/CodeMapper.java
    │       ├── service/CodeService.java
    │       ├── service/impl/CodeServiceImpl.java
    │       └── controller/CodeController.java
    │
    ├── resources/                             클래스패스 리소스
    │   │
    │   ├── spring/                            ★ Spring 설정 파일 (Root Context)
    │   │   ├── context-common.xml             컴포넌트 스캔 (@Controller 제외)
    │   │   ├── context-datasource.xml         DataSource (H2/Oracle 전환)
    │   │   ├── context-mapper.xml             SqlSession + MapperConfigurer
    │   │   ├── context-transaction.xml        트랜잭션 관리자 + AOP
    │   │   ├── context-idgen.xml              ID Generator (board/taxLdg/file)
    │   │   ├── context-properties.xml         EgovPropertyService + MessageSource
    │   │   └── context-security.xml           Spring Security 인증·인가
    │   │
    │   ├── egovframework/
    │   │   ├── egovProps/globals.properties   시스템 전역 프로퍼티
    │   │   ├── message/
    │   │   │   ├── message-common_ko.properties  공통 메시지
    │   │   │   └── message-tax_ko.properties     과세 업무 메시지
    │   │   └── sqlmap/
    │   │       ├── config/SqlMapConfig.xml    MyBatis 전역 설정
    │   │       └── mappers/
    │   │           ├── login/Login_SQL.xml
    │   │           ├── board/Board_SQL.xml
    │   │           ├── code/Code_SQL.xml
    │   │           └── tax/TaxLdg_SQL.xml
    │   │
    │   ├── log4j2.xml                         로그 설정
    │   └── sql/
    │       ├── schema-h2.sql                  H2 DDL + 초기 데이터 (자동 실행)
    │       └── schema-oracle.sql              Oracle DDL (운영 전환 시 수동 실행)
    │
    └── webapp/
        ├── index.jsp                          루트 접속 시 /main.do 리다이렉트
        ├── resources/
        │   ├── css/common.css                 공통 스타일시트
        │   └── js/common.js                   공통 JavaScript
        └── WEB-INF/
            ├── web.xml                        서블릿 컨테이너 설정
            ├── spring/egov-com-servlet.xml    ★ Servlet Context 설정
            └── jsp/                           뷰 파일
                ├── login/login.jsp
                ├── common/
                │   ├── main.jsp
                │   ├── layout/top.jsp
                │   ├── layout/bottom.jsp
                │   ├── bizError.jsp           업무 예외 오류 화면
                │   ├── sysError.jsp           시스템 예외 오류 화면
                │   ├── error404.jsp
                │   └── error500.jsp
                ├── tax/
                │   ├── taxLdgList.jsp
                │   ├── taxLdgDetail.jsp
                │   ├── taxLdgRegist.jsp
                │   └── taxLdgUpdate.jsp
                └── board/
                    ├── boardList.jsp
                    ├── boardDetail.jsp
                    ├── boardRegist.jsp
                    └── boardUpdate.jsp
```

---

## 4. 아키텍처 구조

### 4.1 레이어드 아키텍처

```
┌──────────────────────────────────────────────────────────────────┐
│                         Presentation Layer                        │
│                                                                  │
│   JSP (.jsp)     ←→    Controller (@Controller)                  │
│   /WEB-INF/jsp/         kr.go.seoul.localtax.**.controller       │
│                         @GetMapping / @PostMapping               │
│                         @ModelAttribute, @AuthenticationPrincipal│
└───────────────────────────────┬──────────────────────────────────┘
                                │ 인터페이스를 통한 의존
                                ▼
┌──────────────────────────────────────────────────────────────────┐
│                          Business Layer                           │
│                                                                  │
│   Service Interface          ServiceImpl                         │
│   (TaxLdgService)    ←──    (TaxLdgServiceImpl)                  │
│                              extends EgovAbstractServiceImpl     │
│                              @Transactional                      │
│                              ID Generator, 세액 계산, 비즈니스 룰  │
└───────────────────────────────┬──────────────────────────────────┘
                                │ @Mapper 인터페이스
                                ▼
┌──────────────────────────────────────────────────────────────────┐
│                      Data Access Layer                            │
│                                                                  │
│   Mapper Interface   ←──    SQL XML                              │
│   (@Mapper)                  /egovframework/sqlmap/mappers/      │
│   MapperConfigurer           namespace = Mapper FQCN             │
│   (JDK Dynamic Proxy)        id = 메서드명                        │
└───────────────────────────────┬──────────────────────────────────┘
                                │ JDBC
                                ▼
┌──────────────────────────────────────────────────────────────────┐
│                       Database                                    │
│                                                                  │
│   H2 (개발: 인메모리, 앱 시작 시 schema-h2.sql 자동 실행)          │
│   Oracle 19c (운영: context-datasource.xml 전환)                  │
└──────────────────────────────────────────────────────────────────┘
```

### 4.2 패키지 구조 원칙

```
kr.go.seoul.localtax
├── {업무도메인}/
│   ├── vo/           {도메인}VO.java          데이터 전달 객체 (ComDefaultVO 상속)
│   ├── mapper/       {도메인}Mapper.java       DB 접근 인터페이스 (@Mapper)
│   ├── service/      {도메인}Service.java      비즈니스 인터페이스
│   │   └── impl/     {도메인}ServiceImpl.java  구현체 (EgovAbstractServiceImpl 상속)
│   └── controller/   {도메인}Controller.java   HTTP 요청 처리
└── common/           공통 유틸리티 (예외, 인터셉터, 베이스 VO)
```

---

## 5. Spring 컨텍스트 구성

### 5.1 두 개의 ApplicationContext — 부모/자식 관계

```
Root ApplicationContext (ContextLoaderListener)
│  web.xml의 contextConfigLocation으로 로드
│  Bean 종류: DataSource, SqlSession, Service, Mapper, TransactionManager
│             EgovPropertyService, EgovIdGnrService, Security 설정
│
│  context-common.xml        @Service, @Repository 컴포넌트 스캔
│  context-datasource.xml    BasicDataSource (H2 or Oracle)
│  context-mapper.xml        SqlSessionFactoryBean + MapperConfigurer
│  context-transaction.xml   DataSourceTransactionManager + AOP + @Transactional
│  context-idgen.xml         boardIdGnrService, taxLdgIdGnrService, fileIdGnrService
│  context-properties.xml    propertiesService, messageSource
│  context-security.xml      springSecurityFilterChain, passwordEncoder
│
└── Servlet ApplicationContext (DispatcherServlet) [자식 컨텍스트]
       egov-com-servlet.xml으로 로드
       Bean 종류: @Controller, ViewResolver, Interceptor, PaginationManager
       
       ★ 자식은 부모 Bean 참조 가능
       ★ 부모는 자식 Bean 참조 불가 (단방향)
       ★ @Controller를 Root Context에 등록하면 Security 필터 미적용 문제 발생
```

### 5.2 설정 파일별 책임

| 파일 | Bean ID / 주요 내용 | 의존 Bean |
|---|---|---|
| `context-datasource.xml` | `dataSource` (BasicDataSource) | — |
| `context-mapper.xml` | `sqlSession` (SqlSessionFactoryBean), MapperConfigurer | `dataSource` |
| `context-transaction.xml` | `txManager`, `tx:advice`, `aop:config` | `dataSource` |
| `context-idgen.xml` | `boardIdGnrService`, `taxLdgIdGnrService`, `fileIdGnrService` | `dataSource` |
| `context-properties.xml` | `propertiesService`, `messageSource` | globals.properties |
| `context-security.xml` | `passwordEncoder`, `authenticationManager` | `loginService` |
| `context-common.xml` | `@Service`, `@Repository` 컴포넌트 스캔 | — |
| `egov-com-servlet.xml` | `viewResolver`, `paginationManager`, interceptors, `@Controller` 스캔 | — |

### 5.3 egov-com-servlet.xml 핵심 설정

```xml
<!-- ViewResolver: "tax/taxLdgList" → /WEB-INF/jsp/tax/taxLdgList.jsp -->
prefix=/WEB-INF/jsp/, suffix=.jsp

<!-- PaginationManager: <ui:pagination type="default"> 태그 렌더러 등록 -->
rendererType["default"] = DefaultPaginationRenderer

<!-- 인터셉터 적용 순서 -->
1. LoginCheckInterceptor  - /**/*.do (login.do, logout.do, /code/** 제외)
2. LogInterceptor         - /**/*.do (전체)

<!-- MessageConverter: @ResponseBody JSON 응답 -->
MappingJackson2HttpMessageConverter (application/json;UTF-8)
```

---

## 6. 요청 처리 흐름 (Request Lifecycle)

### 6.1 일반 페이지 요청 흐름 (예: 과세대장 목록)

```
브라우저 GET /localtax-egov/tax/taxLdgList.do?pageIndex=2&searchKeyword=홍길동
    │
    ▼
[1] CharacterEncodingFilter
    → request, response 인코딩을 UTF-8로 강제 설정

    ▼
[2] DelegatingFilterProxy → springSecurityFilterChain
    → SecurityContextPersistenceFilter: 세션에서 Authentication 복원
    → AnonymousAuthenticationFilter: 미인증이면 anonymousUser 설정
    → FilterSecurityInterceptor: intercept-url 접근 권한 확인
      (/tax/taxLdgList.do → isAuthenticated() → 인증 없으면 /login.do 리다이렉트)

    ▼
[3] DispatcherServlet (*.do 패턴 매핑)
    → HandlerMapping: /tax/taxLdgList.do → TaxLdgController.selectTaxLdgList()

    ▼
[4] HandlerInterceptor.preHandle()
    LoginCheckInterceptor: SecurityContextHolder.getAuthentication() 확인
    LogInterceptor: request.setAttribute("__startTime", currentTimeMillis())

    ▼
[5] TaxLdgController.selectTaxLdgList()
    → @ModelAttribute("searchVO") TaxLdgVO: 요청 파라미터 자동 바인딩
      searchVO.pageIndex = 2
      searchVO.searchKeyword = "홍길동"
    → propertiesService.getInt("Globals.pageUnit") = 10
    → PaginationInfo 생성 및 설정
      firstRecordIndex = (2-1) * 10 = 10
      lastRecordIndex  = 10 + 10 = 20
    → taxLdgService.selectTaxLdgTotCnt(searchVO) → DB COUNT 쿼리 → 35
    → paginationInfo.setTotalRecordCount(35)
    → taxLdgService.selectTaxLdgList(searchVO) → DB SELECT (11~20번째)
    → model.addAttribute("resultList", ...) / "paginationInfo" / "resultCnt"
    → return "tax/taxLdgList"

    ▼
[6] HandlerInterceptor.postHandle()
    LogInterceptor: (이 프로젝트에서는 별도 처리 없음)

    ▼
[7] InternalResourceViewResolver
    "tax/taxLdgList" → /WEB-INF/jsp/tax/taxLdgList.jsp

    ▼
[8] taxLdgList.jsp 렌더링
    → ${resultList}: 10건 목록 출력
    → <ui:pagination paginationInfo="${paginationInfo}" type="default" jsFunction="fn_page"/>
      DefaultPaginationRenderer가 [이전][1][2][3][4][다음] HTML 생성
    → ${resultCnt}: 35건

    ▼
[9] HandlerInterceptor.afterCompletion()
    LogInterceptor: 처리시간 계산, 3초 초과 시 WARN 로그

    ▼
브라우저 HTML 응답 수신
```

### 6.2 폼 등록 요청 흐름 (PRG 패턴)

```
[등록 폼] GET /tax/taxLdgRegist.do
    → TaxLdgController.taxLdgRegistView()
    → model.addAttribute("taxLdgVO", new TaxLdgVO())
    → taxLdgRegist.jsp 렌더링

[등록 처리] POST /tax/taxLdgRegistProc.do
    → @ModelAttribute TaxLdgVO: 폼 데이터 바인딩
    → @AuthenticationPrincipal LoginVO: 현재 로그인 사용자 주입
    → taxLdgVO.setRgtrId(loginVO.getUserId())
    → taxLdgService.insertTaxLdg(taxLdgVO)
      └── @Transactional 시작
      └── taxLdgIdGnrService.getNextStringId() → "TLG0000000003"
      └── calcTaxAmountInternal(): 산출세액, 부과세액 계산
      └── taxLdgMapper.insertTaxLdg() → DB INSERT
      └── @Transactional 커밋
    → redirectAttrs.addFlashAttribute("alertMsg", "등록되었습니다.")
    → return "redirect:/tax/taxLdgList.do"   ← PRG 패턴 (302 응답)

[리다이렉트] GET /tax/taxLdgList.do
    → Flash Attribute에서 alertMsg 꺼내어 model에 자동 설정
    → 목록 페이지 렌더링 + 등록 완료 메시지 표시
    (브라우저 새로고침해도 중복 등록 없음)
```

### 6.3 AJAX 세액 계산 흐름

```
taxLdgRegist.jsp에서 과세표준액 또는 세율 변경 시:

jQuery $.getJSON("/localtax-egov/tax/taxCalcAmt.do", {taxStdAmt: 100000000, taxRate: 0.01, rdctAmt: 100000})
    │
    ▼
TaxLdgController.calcTaxAmount()
    @GetMapping + @ResponseBody
    → taxLdgService.calcTaxAmount(vo)
      산출세액 = 100000000 × 0.01 = 1000000
      부과세액 = max(0, 1000000 - 100000) = 900000
    → Map {"calcTaxAmt": 1000000, "assmTaxAmt": 900000, "result": "success"}
    → MappingJackson2HttpMessageConverter → JSON 직렬화

JSON 응답: {"calcTaxAmt":1000000,"assmTaxAmt":900000,"result":"success"}
    │
    ▼
JSP JavaScript에서 화면 업데이트
```

### 6.4 로그인 인증 흐름

```
POST /localtax-egov/login_proc.do (Spring Security가 가로챔)
    │
    ▼
UsernamePasswordAuthenticationFilter
    → request에서 userId, password 추출
    → LoginServiceImpl.loadUserByUsername("admin")
      └── LoginMapper.selectLoginVOById("admin") → DB 조회
      └── LoginVO (UserDetails 구현체) 반환
    → BCryptPasswordEncoder.matches("admin1234", "$2a$10$...")
      └── 일치 → 인증 성공
    → SecurityContextHolder에 UsernamePasswordAuthenticationToken 저장
    → HttpSession에 SPRING_SECURITY_CONTEXT 저장

인증 성공 → /main.do 리다이렉트
인증 실패 → /login.do?error=true 리다이렉트
             LoginController.loginView()에서 errorMsg model 추가
```

---

## 7. 데이터베이스 설계

### 7.1 테이블 목록

| 테이블명 | 분류 | 설명 |
|---|---|---|
| `LOCALTAX_LDG` | 업무 | 과세대장 (핵심 업무 테이블) |
| `LOCALTAX_BOARD` | 업무 | 공지사항 게시판 |
| `LOCALTAX_USER` | 업무 | 시스템 사용자 |
| `COMTCCMMNCODE` | 공통 | 공통코드 그룹 (eGovFrame 표준) |
| `COMTCCMMNDETAILCODE` | 공통 | 공통코드 상세 (eGovFrame 표준) |
| `COMTECOPSEQ` | 공통 | ID 채번 시퀀스 (eGovFrame 표준) |

### 7.2 LOCALTAX_LDG (과세대장) — 핵심 테이블

```
LOCALTAX_LDG
┌───────────────┬──────────────┬─────────┬───────────────────────────────┐
│ 컬럼명         │ 타입          │ NOT NULL│ 설명                           │
├───────────────┼──────────────┼─────────┼───────────────────────────────┤
│ TAX_LDG_NO    │ VARCHAR(20)  │   PK    │ 과세대장번호 (TLG+10자리)       │
│ TXPR_NO       │ VARCHAR(20)  │         │ 납세자번호                      │
│ TXPR_NM       │ VARCHAR(100) │    ●    │ 납세자명                        │
│ TXPR_ADDR     │ VARCHAR(300) │         │ 납세자 주소                     │
│ TXPR_TELNO    │ VARCHAR(20)  │         │ 납세자 연락처                   │
│ TAX_ITEM_CD   │ CHAR(2)      │    ●    │ 세목코드 (TAX_ITEM 그룹)        │
│ TAX_YR        │ CHAR(4)      │    ●    │ 과세연도 (예: 2024)             │
│ TAX_TERM_CD   │ CHAR(2)      │    ●    │ 과세기 (01:1기, 02:2기)         │
│ TAX_STD_AMT   │ BIGINT/NUMBER│         │ 과세표준액 (원)                 │
│ TAX_RATE      │ DECIMAL(8,6) │         │ 세율 (예: 0.010000 = 1%)       │
│ CALC_TAX_AMT  │ BIGINT/NUMBER│         │ 산출세액 = 표준액 × 세율        │
│ RDCT_AMT      │ BIGINT/NUMBER│         │ 감면액                          │
│ ASSM_TAX_AMT  │ BIGINT/NUMBER│         │ 부과세액 = 산출세액 - 감면액    │
│ DUE_DT        │ VARCHAR(10)  │         │ 납부기한 (yyyy-MM-dd)           │
│ PROC_STAT_CD  │ CHAR(2)      │         │ 처리상태 (PROC_STAT 그룹)       │
│ RGTR_ID       │ VARCHAR(20)  │         │ 등록자 ID (감사 필드)           │
│ REG_DT        │ TIMESTAMP    │         │ 등록일시 (DB 자동 설정)         │
│ MDFR_ID       │ VARCHAR(20)  │         │ 수정자 ID (감사 필드)           │
│ UPDT_DT       │ TIMESTAMP    │         │ 수정일시 (DB 자동 설정)         │
└───────────────┴──────────────┴─────────┴───────────────────────────────┘

처리상태코드 (PROC_STAT_CD):
  01: 부과       - 과세 등록 초기값
  02: 납부완료   - 수정·삭제 불가 (비즈니스 제약)
  03: 취소       - 논리 삭제 상태, 조회에서 제외
  04: 체납       - 납부기한 경과
```

### 7.3 COMTCCMMNDETAILCODE (공통코드 상세) — eGovFrame 표준

```
COMTCCMMNDETAILCODE
┌───────────┬──────────────┬──────────────────────────────────────────┐
│ CODE_ID   │ CODE  │ CODE_NM  │ 비고                                  │
├───────────┼───────┼──────────┼───────────────────────────────────────┤
│ TAX_ITEM  │ 01    │ 재산세   │ LOCALTAX_LDG.TAX_ITEM_CD 값            │
│ TAX_ITEM  │ 02    │ 자동차세 │                                        │
│ TAX_ITEM  │ 03    │ 주민세   │                                        │
│ TAX_ITEM  │ 04    │ 취득세   │                                        │
│ PROC_STAT │ 01    │ 부과     │ LOCALTAX_LDG.PROC_STAT_CD 값           │
│ PROC_STAT │ 02    │ 납부완료 │                                        │
│ PROC_STAT │ 03    │ 취소     │                                        │
│ PROC_STAT │ 04    │ 체납     │                                        │
└───────────┴───────┴──────────┴────────────────────────────────────────┘
```

### 7.4 COMTECOPSEQ (ID 채번 시퀀스) — eGovFrame 표준

```
COMTECOPSEQ
┌─────────────┬──────────┬───────────────────────────────────────────┐
│ TABLE_NAME  │ NEXT_ID  │ 연결된 EgovIdGnrService Bean              │
├─────────────┼──────────┼───────────────────────────────────────────┤
│ BOARD       │ (자동증가)│ boardIdGnrService (BRD + 10자리)         │
│ TAX_LDG     │ (자동증가)│ taxLdgIdGnrService (TLG + 10자리)        │
└─────────────┴──────────┴───────────────────────────────────────────┘

채번 원리:
  1. getNextStringId() 호출
  2. DB: UPDATE COMTECOPSEQ SET NEXT_ID = NEXT_ID + blockSize WHERE TABLE_NAME = 'TAX_LDG'
  3. 메모리에 blockSize(=10)개 캐싱
  4. 이후 10회는 DB 접근 없이 메모리에서 반환
  5. 캐시 소진 시 Step 2부터 반복
```

### 7.5 논리 삭제 전략

```
정부 시스템 데이터 보존 원칙:
  물리 삭제(DELETE)를 사용하지 않고, 상태 컬럼으로 논리 삭제

  과세대장: PROC_STAT_CD = '03' (취소)
  게시판:   USE_AT = 'N'

SQL WHERE 조건 (항상 포함):
  과세대장 목록: WHERE PROC_STAT_CD != '03'
  게시판 목록:   WHERE USE_AT = 'Y'
```

---

## 8. 업무 모듈별 구조

### 8.1 과세대장 모듈 (tax) — 핵심 업무

```
URL 패턴                          처리 메서드                        JSP 뷰
─────────────────────────────────────────────────────────────────────────
GET  /tax/taxLdgList.do          selectTaxLdgList()    → tax/taxLdgList
GET  /tax/taxLdgDetail.do        selectTaxLdg()        → tax/taxLdgDetail
GET  /tax/taxLdgRegist.do        taxLdgRegistView()    → tax/taxLdgRegist
POST /tax/taxLdgRegistProc.do    insertTaxLdg()        → redirect: 목록
GET  /tax/taxLdgUpdate.do        taxLdgUpdateView()    → tax/taxLdgUpdate
POST /tax/taxLdgUpdateProc.do    updateTaxLdg()        → redirect: 상세
POST /tax/taxLdgDeleteProc.do    deleteTaxLdg()        → redirect: 목록
GET  /tax/taxCalcAmt.do          calcTaxAmount()       → JSON (@ResponseBody)
```

**TaxLdgServiceImpl 핵심 메서드**:

```
insertTaxLdg(vo)
  ├── taxLdgIdGnrService.getNextStringId()   → "TLG0000000001"
  ├── calcTaxAmountInternal(vo)
  │     산출세액 = (long)(taxStdAmt × taxRate)
  │     부과세액 = max(0, 산출세액 - rdctAmt)
  ├── vo.setProcStatCd("01")                 → 부과 초기값
  └── taxLdgMapper.insertTaxLdg(vo)

updateTaxLdg(vo)
  ├── [검증] selectTaxLdg(vo) != null
  ├── [검증] procStatCd != "02"              → 납부완료 수정 불가
  ├── calcTaxAmountInternal(vo)
  └── taxLdgMapper.updateTaxLdg(vo)

deleteTaxLdg(vo)
  ├── [검증] selectTaxLdg(vo) != null
  ├── [검증] procStatCd != "02"              → 납부완료 삭제 불가
  ├── vo.setProcStatCd("03")                 → 취소(논리 삭제)
  └── taxLdgMapper.updateTaxLdgStatCd(vo)
```

### 8.2 게시판 모듈 (board)

```
URL 패턴                           처리 메서드               JSP 뷰
──────────────────────────────────────────────────────────────────────
GET  /board/boardList.do          selectBoardList()   → board/boardList
GET  /board/boardDetail.do        selectBoard()       → board/boardDetail
GET  /board/boardRegist.do        boardRegistView()   → board/boardRegist
POST /board/boardRegistProc.do    insertBoard()       → redirect: 목록
GET  /board/boardUpdate.do        boardUpdateView()   → board/boardUpdate
POST /board/boardUpdateProc.do    updateBoard()       → redirect: 상세
POST /board/boardDeleteProc.do    deleteBoard()       → redirect: 목록
```

**주요 특이사항**:
- 단건 조회(`selectBoard`) 시 조회수(`READ_CNT`) 1 증가 (같은 트랜잭션)
- 공지 여부(`NTC_AT='Y'`) 게시물은 목록 최상단 고정
- 논리 삭제: `USE_AT='N'`

### 8.3 공통코드 모듈 (code)

```
URL 패턴                               처리 메서드             응답
──────────────────────────────────────────────────────────────────────
GET /code/selectCodeList.do?codeId=TAX_ITEM   selectCodeList()   JSON
GET /code/selectCodeList.do?codeId=PROC_STAT  selectCodeList()   JSON
```

- Spring Security에서 `/code/**` 패턴은 인증 불필요 (`permitAll`)로 설정
- JSP 폼의 셀렉트박스 옵션을 동적으로 로딩하거나, Controller에서 직접 호출하여 model에 담는 방식 모두 사용 가능

---

## 9. 공통 모듈 구조

### 9.1 ComDefaultVO — 페이징·검색·감사 베이스 VO

```
ComDefaultVO (abstract)
├── [검색] searchCondition, searchKeyword
├── [페이징] pageIndex, pageUnit, pageSize, firstIndex, lastIndex, recordCountPerPage
└── [감사] rgtrId, regDt, mdfrId, updtDt

상속:
  TaxLdgVO extends ComDefaultVO   (+ 과세 관련 필드)
  BoardVO  extends ComDefaultVO   (+ 게시물 관련 필드)
  LoginVO  extends ComDefaultVO   (+ 사용자 관련 필드)

미상속:
  CodeVO (검색·페이징 불필요, 단순 코드 목록)
```

### 9.2 예외 처리 구조

```
요청 처리 중 예외 발생
    │
    ▼
EgovComExceptionResolver.resolveException()
    │
    ├── instanceof EgovBizException
    │     → model: errorMsg = ex.getMessage()   (비즈니스 메시지 직접 노출)
    │     → view:  common/bizError.jsp
    │
    └── 그 외 Exception (RuntimeException 등)
          → log.error() 스택트레이스 기록
          → model: errorMsg = "시스템 오류가 발생했습니다." (내부 정보 비노출)
          → view:  common/sysError.jsp

web.xml:
  404 → /WEB-INF/jsp/common/error404.jsp  (DispatcherServlet 밖의 오류)
  500 → /WEB-INF/jsp/common/error500.jsp
```

### 9.3 인터셉터 적용 순서와 범위

```
요청 URL            LoginCheckInterceptor  LogInterceptor
──────────────────  ─────────────────────  ──────────────
/login.do           ✗ (exclude)            ✓
/logout.do          ✗ (exclude)            ✓
/code/**            ✗ (exclude)            ✓
/tax/**/*.do        ✓ (인증 확인)           ✓ (시간 측정)
/board/**/*.do      ✓ (인증 확인)           ✓ (시간 측정)
/resources/**       ✗ (*.do 패턴 미해당)    ✗

실행 순서:
  preHandle:        LoginCheck → Log (등록 순서대로)
  postHandle:       Log → LoginCheck (역순)
  afterCompletion:  Log → LoginCheck (역순)
```

---

## 10. 보안 구조 (Spring Security)

### 10.1 필터 체인 구성

```
web.xml DelegatingFilterProxy → springSecurityFilterChain

주요 필터 실행 순서 (자동 구성):
1. SecurityContextPersistenceFilter    세션에서 SecurityContext 복원
2. UsernamePasswordAuthenticationFilter  POST /login_proc.do 처리
3. AnonymousAuthenticationFilter       미인증 시 익명 Authentication 설정
4. SessionManagementFilter             동시 세션 1개 제한
5. FilterSecurityInterceptor           URL 접근 권한 검사
```

### 10.2 접근 제어 규칙

```
URL 패턴                  접근 권한          비고
──────────────────────   ────────────────  ────────────────────
/login.do                permitAll         인증 전 접근 가능
/login_proc.do           permitAll         Spring Security 처리
/logout.do               permitAll         Spring Security 처리
/code/**                 permitAll         공통코드 API (JS에서 호출)
/**                      isAuthenticated() 나머지 모든 URL (인증 필요)
```

### 10.3 인증 정보 접근 방법

```java
// 방법 1: Controller 파라미터 (@AuthenticationPrincipal) - 권장
@GetMapping("/tax/taxLdgRegist.do")
public String view(@AuthenticationPrincipal LoginVO loginVO) {
    String userId = loginVO.getUserId();
}

// 방법 2: SecurityContextHolder 직접 접근 (인터셉터 등 Spring 컨텍스트 밖)
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
LoginVO loginVO = (LoginVO) auth.getPrincipal();

// 방법 3: JSP Spring Security 태그
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<sec:authentication property="principal.userNm"/>          <!-- 이름 출력 -->
<sec:authorize access="hasRole('ROLE_ADMIN')">             <!-- 권한 조건 -->
    <a href="/admin">관리자 메뉴</a>
</sec:authorize>
```

### 10.4 CSRF 보호

```
설정: <security:csrf disabled="false"/> (활성화)

JSP 폼 (POST 요청 필수):
<form action="${contextPath}/tax/taxLdgRegistProc.do" method="post">
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    ...
</form>

AJAX POST 요청:
$.ajax({
    type: "POST",
    url: "/tax/taxLdgDeleteProc.do",
    data: {
        "${_csrf.parameterName}": "${_csrf.token}",
        taxLdgNo: taxLdgNo
    }
});
```

---

## 11. SQL 매핑 구조 (MyBatis)

### 11.1 MyBatis 설정 연결도

```
context-mapper.xml
  └── sqlSession (SqlSessionFactoryBean)
        ├── dataSource: ref="dataSource"
        ├── mapperLocations: classpath:/egovframework/sqlmap/mappers/**/*.xml
        ├── configLocation:  classpath:/egovframework/sqlmap/config/SqlMapConfig.xml
        └── typeAliasesPackage: kr.go.seoul.localtax (VO 클래스 단축명)

  └── MapperConfigurer (eGovFrame)
        ├── basePackage: kr.go.seoul.localtax.**.mapper
        └── sqlSessionFactoryBeanName: "sqlSession"
              → @Mapper 인터페이스 스캔 → JDK Dynamic Proxy 생성 → Spring Bean 등록
```

### 11.2 SQL XML → Mapper 인터페이스 연결 규칙

```
파일                      namespace                                     메서드
──────────────────────   ────────────────────────────────────────────  ──────────────
Login_SQL.xml           kr.go.seoul.localtax.login.mapper.LoginMapper
  selectLoginVOById     ←────────────────────────────────────────────  selectLoginVOById(String)
  updateLoginFailCnt    ←────────────────────────────────────────────  updateLoginFailCnt(LoginVO)
  updateLoginSuccess    ←────────────────────────────────────────────  updateLoginSuccess(LoginVO)

Board_SQL.xml           kr.go.seoul.localtax.board.mapper.BoardMapper
  selectBoardList       ←────────────────────────────────────────────  selectBoardList(BoardVO)
  selectBoardTotCnt     ←────────────────────────────────────────────  selectBoardTotCnt(BoardVO)
  selectBoard           ←────────────────────────────────────────────  selectBoard(BoardVO)
  insertBoard           ←────────────────────────────────────────────  insertBoard(BoardVO)
  updateBoard           ←────────────────────────────────────────────  updateBoard(BoardVO)
  updateReadCnt         ←────────────────────────────────────────────  updateReadCnt(String)
  deleteBoard           ←────────────────────────────────────────────  deleteBoard(BoardVO)

Code_SQL.xml            kr.go.seoul.localtax.code.mapper.CodeMapper
  selectCodeList        ←────────────────────────────────────────────  selectCodeList(String)

TaxLdg_SQL.xml          kr.go.seoul.localtax.tax.mapper.TaxLdgMapper
  selectTaxLdgList      ←────────────────────────────────────────────  selectTaxLdgList(TaxLdgVO)
  selectTaxLdgTotCnt    ←────────────────────────────────────────────  selectTaxLdgTotCnt(TaxLdgVO)
  selectTaxLdg          ←────────────────────────────────────────────  selectTaxLdg(TaxLdgVO)
  insertTaxLdg          ←────────────────────────────────────────────  insertTaxLdg(TaxLdgVO)
  updateTaxLdg          ←────────────────────────────────────────────  updateTaxLdg(TaxLdgVO)
  updateTaxLdgStatCd    ←────────────────────────────────────────────  updateTaxLdgStatCd(TaxLdgVO)
```

### 11.3 동적 SQL 패턴

```xml
<!-- 검색 조건 동적 분기 -->
<where>
  AND PROC_STAT_CD != '03'
  <if test="searchCondition == '01' and searchKeyword != null and searchKeyword != ''">
    AND TAX_LDG_NO LIKE CONCAT('%', #{searchKeyword}, '%')
  </if>
  <if test="searchCondition == '02' and searchKeyword != null and searchKeyword != ''">
    AND TXPR_NM LIKE CONCAT('%', #{searchKeyword}, '%')
  </if>
  <if test="searchTaxYr != null and searchTaxYr != ''">
    AND TAX_YR = #{searchTaxYr}
  </if>
</where>

<!-- 페이징: H2 개발 환경 -->
ORDER BY A.REG_DT DESC
LIMIT #{lastIndex} OFFSET #{firstIndex}

<!-- 페이징: Oracle 운영 환경 (전환 시 교체) -->
SELECT * FROM (
    SELECT ROWNUM RN, INNER.* FROM (
        SELECT ... ORDER BY A.REG_DT DESC
    ) INNER WHERE ROWNUM <= #{lastIndex}
) WHERE RN > #{firstIndex}

<!-- 공통코드 JOIN (목록 조회 시 코드명 함께 조회) -->
LEFT JOIN COMTCCMMNDETAILCODE C1
    ON C1.CODE_ID = 'TAX_ITEM' AND C1.CODE = A.TAX_ITEM_CD AND C1.USE_AT = 'Y'
LEFT JOIN COMTCCMMNDETAILCODE C2
    ON C2.CODE_ID = 'PROC_STAT' AND C2.CODE = A.PROC_STAT_CD AND C2.USE_AT = 'Y'
```

---

## 12. 설정 파일 상세

### 12.1 globals.properties — 시스템 전역 프로퍼티

```properties
# Oracle 운영 DB 접속 정보
Globals.OracleUrl=jdbc:oracle:thin:@localhost:1521:ORCL
Globals.OracleUserName=LOCALTAX
Globals.OraclePassword=localtax123!
Globals.DbType=h2

# 페이징 설정
Globals.pageUnit=10        # 한 페이지당 레코드 수
Globals.pageSize=10        # 페이지 네비게이션 버튼 수

# 파일 업로드 경로
Globals.fileStorePath=/upload/localtax/

# 시스템 이름
Globals.systemName=서울시 지방세 과세관리시스템
```

### 12.2 context-transaction.xml — 트랜잭션 전략

```
AOP 방식 (메서드명 기반, 전체 ServiceImpl에 일괄 적용):
  insert*, update*, delete*, save*, process*  → REQUIRED + rollbackFor=Exception
  select*, get*, find*, list*, calc*           → REQUIRED + readOnly=true
  *                                            → REQUIRED + rollbackFor=Exception

@Transactional 방식 (개별 메서드에 명시):
  @Transactional                        → REQUIRED, readOnly=false
  @Transactional(readOnly=true)         → REQUIRED, readOnly=true
  @Transactional(rollbackFor=Exception) → checked exception도 롤백

우선순위: @Transactional > AOP XML (더 구체적인 설정이 우선)
```

### 12.3 context-security.xml — 보안 설정 요약

```
폼 로그인:
  login-page:            /login.do
  login-processing-url:  /login_proc.do   (Spring Security가 직접 처리)
  username-parameter:    userId
  password-parameter:    password
  default-target-url:    /main.do
  failure-url:           /login.do?error=true

로그아웃:
  logout-url:           /logout.do        (Spring Security가 직접 처리)
  logout-success-url:   /login.do?logout=true
  invalidate-session:   true
  delete-cookies:       JSESSIONID

세션 관리:
  max-sessions: 1       (동시 로그인 1개만 허용)
  expired-url: /login.do?expired=true

암호화:
  BCryptPasswordEncoder (strength=10, 약 100ms/해시)

UserDetailsService:
  loginService (LoginServiceImpl 구현)
```

### 12.4 context-idgen.xml — ID 채번 서비스

```
boardIdGnrService:
  tableName=COMTECOPSEQ, sequenceName=BOARD
  prefix=BRD, maxSize=10, fillChar=0, blockSize=10
  결과: BRD0000000001 ~ BRD9999999999

taxLdgIdGnrService:
  tableName=COMTECOPSEQ, sequenceName=TAX_LDG
  prefix=TLG, maxSize=10, fillChar=0, blockSize=10
  결과: TLG0000000001 ~ TLG9999999999

fileIdGnrService:
  EgovUUIdGnrServiceImpl (UUID v4 기반)
  결과: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

---

## 13. 클래스 의존 관계도

### 13.1 과세대장 모듈 전체 의존 관계

```
TaxLdgController
  ├── TaxLdgService (인터페이스, JDK Dynamic Proxy)
  │     └── TaxLdgServiceImpl
  │           ├── TaxLdgMapper (@Mapper, JDK Dynamic Proxy)
  │           │     → TaxLdg_SQL.xml (SQL 실행)
  │           │           → LOCALTAX_LDG (DB 테이블)
  │           │           → COMTCCMMNDETAILCODE (JOIN)
  │           ├── taxLdgIdGnrService (@Resource)
  │           │     → EgovTableIdGnrServiceImpl
  │           │           → COMTECOPSEQ (DB)
  │           └── [트랜잭션] DataSourceTransactionManager
  │                 → BasicDataSource → H2/Oracle
  │
  └── propertiesService (@Resource)
        → EgovPropertyServiceImpl
              → globals.properties
```

### 13.2 로그인 모듈 의존 관계

```
LoginController
  └── (view만 제공, 실제 인증은 Security가 처리)

Spring Security FilterChain
  └── UsernamePasswordAuthenticationFilter
        └── LoginServiceImpl.loadUserByUsername()
              ├── LoginMapper (@Mapper)
              │     → Login_SQL.xml → LOCALTAX_USER
              └── [인증 완료] SecurityContextHolder에 Authentication 저장
                    → HttpSession: SPRING_SECURITY_CONTEXT
                    → Controller: @AuthenticationPrincipal LoginVO
```

---

## 14. 주요 비즈니스 규칙

### 14.1 과세대장 상태 전이

```
[등록] → 부과(01)
                ↓ 납부처리
           납부완료(02) ─── 이 상태에서는 수정·삭제 불가
                ↓ (별도 취소 불필요)
       (취소 처리 시)
              ↓
           취소(03) ←── 부과(01) 상태에서만 취소 가능
                         납부완료(02)는 취소 불가

           체납(04) ←── 납부기한 경과 시 (배치 처리)
```

### 14.2 세액 계산 공식

```
산출세액 = floor(과세표준액 × 세율)   // 원 단위 절사
부과세액 = max(0, 산출세액 - 감면액)  // 음수 방지

예시:
  과세표준액 = 100,000,000원
  세율       = 0.010000 (1%)
  감면액     = 100,000원

  산출세액 = floor(100,000,000 × 0.01) = 1,000,000원
  부과세액 = max(0, 1,000,000 - 100,000) = 900,000원
```

### 14.3 논리 삭제 규칙

| 테이블 | 삭제 컬럼 | 삭제값 | 조회 조건 |
|---|---|---|---|
| LOCALTAX_LDG | PROC_STAT_CD | '03' | PROC_STAT_CD != '03' |
| LOCALTAX_BOARD | USE_AT | 'N' | USE_AT = 'Y' |
| LOCALTAX_USER | USE_AT | 'N' | USE_AT = 'Y' |

### 14.4 계정 잠금 정책

```
로그인 실패 5회 이상 → LoginVO.isAccountNonLocked() = false → 로그인 거부
잠금 해제: 관리자가 직접 DB에서 LOGIN_FAIL_CNT = 0으로 갱신
로그인 성공: LOGIN_FAIL_CNT = 0으로 자동 초기화
```

---

## 15. 환경별 전환 가이드

### 15.1 H2 → Oracle 전환 (3단계)

**Step 1: context-datasource.xml 수정**
```xml
<!-- H2 주석 처리 -->
<!--
<bean id="dataSource" class="org.apache.commons.dbcp2.BasicDataSource">
    <property name="driverClassName" value="org.h2.Driver"/>
    ...
</bean>
-->

<!-- Oracle 활성화 -->
<bean id="dataSource" class="org.apache.commons.dbcp2.BasicDataSource">
    <property name="driverClassName" value="oracle.jdbc.OracleDriver"/>
    <property name="url" value="${Globals.OracleUrl}"/>
    <property name="username" value="${Globals.OracleUserName}"/>
    <property name="password" value="${Globals.OraclePassword}"/>
    <property name="initialSize" value="3"/>
    <property name="maxTotal" value="20"/>
    <property name="validationQuery" value="SELECT 1 FROM DUAL"/>
</bean>
```

**Step 2: globals.properties에 Oracle 접속정보 설정**
```properties
Globals.OracleUrl=jdbc:oracle:thin:@{host}:{port}:{sid}
Globals.OracleUserName={username}
Globals.OraclePassword={password}
```

**Step 3: SQL XML 페이징 쿼리 교체 (TaxLdg_SQL.xml, Board_SQL.xml)**
```xml
<!-- H2 방식 제거 -->
<!-- LIMIT #{lastIndex} OFFSET #{firstIndex} -->

<!-- Oracle 방식으로 교체 -->
SELECT * FROM (
    SELECT ROWNUM RN, INNER.* FROM (
        SELECT ... ORDER BY A.REG_DT DESC
    ) INNER WHERE ROWNUM <= #{lastIndex}
) WHERE RN > #{firstIndex}
```

**추가 확인사항**:
- 날짜 함수: `CURRENT_TIMESTAMP` → `SYSDATE`
- 문자열 연결: `CONCAT('%', #{kw}, '%')` → `'%' || #{kw} || '%'`
- CLOB 처리: Oracle에서 `nttCn` CLOB 컬럼 처리 방식 확인

### 15.2 JEUS 8 배포 시 주의사항

```
1. war 패키징: pom.xml의 <packaging>war</packaging> 확인
2. JNDI DataSource: context-datasource.xml에서 JNDI 방식으로 전환
   <jee:jndi-lookup id="dataSource" jndi-name="jdbc/localtax"/>
3. ojdbc 라이브러리: JEUS가 제공하는 것과 충돌하지 않도록 provided scope 고려
4. 로그 설정: JEUS 로그 시스템과 Log4j2 연동 확인
5. 세션 설정: JEUS 세션 클러스터링 구성 시 Spring Security 세션 설정 조정
```

---

*문서 최종 수정: 2024년*  
*작성: Seoul Metropolitan Government Development Team*
