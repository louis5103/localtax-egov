# 📘 전자정부 표준프레임워크(eGovFrame) 완전 학습 가이드
> **서울시 지방세 과세관리시스템** 프로젝트 기반 실전 교육 문서  
> eGovFrame 4.3 · Spring 5.3 · MyBatis 3.5 · JDK 17

---

## 목차
1. [전자정부 표준프레임워크란 무엇인가?](#1-전자정부-표준프레임워크란-무엇인가)
2. [공통 컴포넌트란 무엇인가?](#2-공통-컴포넌트란-무엇인가)
3. [지켜야 하는 규약·규칙·제약](#3-지켜야-하는-규약규칙제약)
4. [eGovFrame 내부 구조 및 핵심 클래스 종류](#4-egovframe-내부-구조-및-핵심-클래스-종류)
5. [핵심 내용 정리](#5-핵심-내용-정리)
6. [심화 내용](#6-심화-내용)
7. [Spring과의 연관관계](#7-spring과의-연관관계)
8. [프로젝트 실행 가이드](#8-프로젝트-실행-가이드)

---

## 1. 전자정부 표준프레임워크란 무엇인가?

### 1.1 개요
전자정부 표준프레임워크(eGovFrame)는 **행정안전부**가 주관하여 개발한 **대한민국 공공 IT 사업 표준 개발 플랫폼**입니다.

```
목적: 공공 IT 사업의 개발 비용 절감 + 품질 향상 + 유지보수 편의성
근거: 전자정부법 제51조 (공공기관 표준프레임워크 사용 권고)
버전: 4.3.0 (2024년 현재, Spring 5.3 기반)
```

### 1.2 등장 배경

| 문제 | eGovFrame 이전 | eGovFrame 이후 |
|---|---|---|
| 개발 표준 | 각 부처·사업자마다 다른 기술 스택 | Spring 기반 단일 표준 |
| 유지보수 | 담당자 교체 시 파악 어려움 | 표준 구조로 빠른 인수인계 |
| 공통 기능 | 각 사업마다 로그인·게시판 재개발 | 공통컴포넌트 재사용 |
| 비용 | 중복 개발 비용 발생 | 공통자산 공유로 절감 |

### 1.3 eGovFrame의 실체 — "Spring 위에 얹은 레이어"

```
┌─────────────────────────────────────────────────────┐
│              Your Business Code (업무 코드)            │
├─────────────────────────────────────────────────────┤
│   eGovFrame Runtime Environment (실행환경)             │
│   ┌──────────┬──────────┬──────────┬─────────────┐  │
│   │ fdl.cmmn │fdl.idgnr │fdl.prop  │ psl.data    │  │
│   │(공통기반) │(ID생성)  │(프로퍼티)│ (데이터접근) │  │
│   └──────────┴──────────┴──────────┴─────────────┘  │
├─────────────────────────────────────────────────────┤
│              Spring Framework 5.3                    │
│         (MVC, Security, TX, AOP, IoC/DI)            │
├─────────────────────────────────────────────────────┤
│              JDK 17 + WAS (JEUS/Tomcat)             │
└─────────────────────────────────────────────────────┘
```

> **핵심 인식**: eGovFrame은 Spring을 **대체**하는 것이 아니라 Spring을 **래핑(Wrapping)** 한 것입니다.
> Spring을 알면 eGovFrame을 80%는 이미 아는 것입니다.

### 1.4 버전별 패키지명 변경 — 가장 자주 실수하는 부분

```
버전 3.x   groupId: egovframework.rte
            artifactId: egovframework.rte.fdl.cmmn
            Java import: egovframework.rte.fdl.cmmn.EgovAbstractServiceImpl

버전 4.0+  groupId: org.egovframe.rte          ← 이 프로젝트 기준
            artifactId: org.egovframe.rte.fdl.cmmn
            Java import: org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl
```

---

## 2. 공통 컴포넌트란 무엇인가?

### 2.1 정의
공통 컴포넌트(Common Component)는 eGovFrame이 제공하는 **업무 기능 단위의 재사용 가능한 컴포넌트 라이브러리**입니다.
각 컴포넌트는 Controller→Service→Mapper→SQL→DB 테이블까지 완전한 형태로 제공됩니다.

### 2.2 공통 컴포넌트 분류 체계

```
공통컴포넌트 (254개, eGovFrame 4.3 기준)
├── 사용자 지원 (uss)
│   ├── 로그인·인증 (uat)        ← LoginVO, EgovUserDetailsServiceImpl
│   ├── 게시판관리 (bbs/cop)     ← BoardVO, BoardMapper 참고
│   ├── 설문관리
│   └── 공지사항
├── 시스템 관리 (sym)
│   ├── 공통코드관리             ← CodeVO, COMTCCMMNCODE 테이블
│   ├── 메뉴관리
│   ├── 권한관리
│   └── 사용자관리
├── 협업 지원 (cop)
├── 모바일 지원 (mbl)
└── 연계 지원 (itl)
```

### 2.3 이 프로젝트에서 활용한 공통 컴포넌트 DB 테이블

```sql
-- 공통코드 그룹 (공통컴포넌트 표준 테이블명)
COMTCCMMNCODE
  CODE_ID     : 코드 그룹 ID  (예: 'TAX_ITEM', 'PROC_STAT')
  CODE_ID_NM  : 코드 그룹명

-- 공통코드 상세
COMTCCMMNDETAILCODE
  CODE_ID / CODE : 복합 PK
  CODE_NM        : 코드명 (예: '재산세', '자동차세')

-- ID 생성 시퀀스 (EgovTableIdGnrServiceImpl 필수)
COMTECOPSEQ
  TABLE_NAME  : 채번 키 (context-idgen.xml의 sequenceName과 일치해야 함)
  NEXT_ID     : 다음 채번 번호
```

---

## 3. 지켜야 하는 규약·규칙·제약

### 3.1 eGovFrame 호환성 확인 4대 필수 조건

```
필수 1: ServiceImpl → EgovAbstractServiceImpl 반드시 상속
필수 2: org.egovframe.rte.ptl.mvc 의존성 포함
필수 3: org.egovframe.rte.fdl.cmmn 의존성 포함
필수 4: org.egovframe.rte.psl.dataaccess 의존성 포함
```

### 3.2 레이어 아키텍처 규칙

```
Controller → Service Interface → ServiceImpl → Mapper Interface → SQL XML
↑@Controller  ↑인터페이스 분리   ↑extends        ↑@Mapper          ↑namespace 일치
              필수                EgovAbstractServiceImpl
```

#### 왜 Service 인터페이스를 반드시 분리하는가?

```
이유 1: Spring AOP가 JDK Dynamic Proxy를 사용하려면 인터페이스 필요
        (@Transactional, 보안, 로깅 등 횡단관심사 적용을 위해 필수)
이유 2: 테스트 시 Mock 객체 주입 가능 (인터페이스 타입으로 의존성 주입)
이유 3: eGovFrame 호환성 체크에서 인터페이스 분리를 필수 요구사항으로 명시
이유 4: DIP(의존관계 역전 원칙) - 구현체가 아닌 추상화에 의존
```

### 3.3 파일/클래스 명명 규칙

```
VO (Value Object)    : XXXVO              (예: TaxLdgVO)
Service 인터페이스   : XXXService          (예: TaxLdgService)
Service 구현체       : XXXServiceImpl      (예: TaxLdgServiceImpl)
Mapper 인터페이스    : XXXMapper           (예: TaxLdgMapper)
Controller           : XXXController       (예: TaxLdgController)
SQL XML              : XXX_SQL.xml         (예: TaxLdg_SQL.xml)
```

### 3.4 메서드 명명 규칙 (context-transaction.xml AOP 패턴과 연동)

```java
List<TaxLdgVO> selectTaxLdgList(TaxLdgVO vo);   // select* → readOnly=true
int            selectTaxLdgTotCnt(TaxLdgVO vo);  // select* → readOnly=true
TaxLdgVO       selectTaxLdg(TaxLdgVO vo);        // select* → readOnly=true
void           insertTaxLdg(TaxLdgVO vo);         // insert* → REQUIRED + rollback
void           updateTaxLdg(TaxLdgVO vo);         // update* → REQUIRED + rollback
void           deleteTaxLdg(TaxLdgVO vo);         // delete* → REQUIRED + rollback
```

### 3.5 URL 패턴 규약

```
정부 프로젝트 표준: .do 확장자
  /tax/taxLdgList.do        목록 조회
  /tax/taxLdgDetail.do      상세 조회
  /tax/taxLdgRegist.do      등록 폼
  /tax/taxLdgRegistProc.do  등록 처리 (Proc 접미사)
  /tax/taxLdgUpdate.do      수정 폼
  /tax/taxLdgUpdateProc.do  수정 처리
  /tax/taxLdgDeleteProc.do  삭제 처리

Nexacro 연동: .xdo 확장자 (이 프로젝트에서는 미구현)
```

### 3.6 Spring 설정 파일 분리 규칙

```
Root ApplicationContext (web.xml ContextLoaderListener)
  context-common.xml      Component Scan (@Controller 제외)
  context-datasource.xml  DataSource
  context-mapper.xml      SqlSession, MapperConfigurer
  context-transaction.xml 트랜잭션 관리자
  context-idgen.xml       ID Generator 서비스
  context-properties.xml  EgovPropertyService, MessageSource
  context-security.xml    Spring Security

Servlet ApplicationContext (egov-com-servlet.xml)
  @Controller 스캔, ViewResolver, mvc:interceptors, PaginationManager
```

> **분리 이유**: Root Context는 Servlet Context의 부모입니다.
> Servlet Context는 Root Context Bean을 참조할 수 있지만, 역방향은 불가합니다.
> @Controller를 Root Context에 등록하면 Spring Security가 Controller에 적용되지 않는 문제 발생.

---

## 4. eGovFrame 내부 구조 및 핵심 클래스 종류

### 4.1 실행환경 모듈 전체 지도

```
org.egovframe.rte
├── Foundation (기반 서비스)
│   ├── fdl.cmmn         핵심 ★★★
│   │   ├── EgovAbstractServiceImpl    (모든 ServiceImpl의 부모)
│   │   └── exception.EgovBizException (업무 예외 최상위)
│   ├── fdl.idgnr        ID 생성 ★★
│   │   ├── EgovIdGnrService           (인터페이스)
│   │   ├── EgovTableIdGnrServiceImpl  (DB 테이블 기반 채번)
│   │   └── EgovUUIdGnrServiceImpl     (UUID 기반)
│   ├── fdl.property     프로퍼티 ★★
│   │   ├── EgovPropertyService        (인터페이스)
│   │   └── EgovPropertyServiceImpl    (globals.properties 읽기)
│   └── fdl.security     보안 (Spring Security 래핑)
├── Persistence (데이터 접근)
│   └── psl.dataaccess   핵심 ★★★
│       ├── mapper.Mapper              (@Mapper 어노테이션 정의)
│       └── mapper.MapperConfigurer    (Mapper 스캔 Bean)
└── Presentation (화면 처리)
    └── ptl.mvc          핵심 ★★
        ├── tags.ui.pagination.PaginationInfo      (페이징 계산)
        └── tags.ui.pagination.DefaultPaginationManager
```

### 4.2 각 컴포넌트 사용법 요약

#### EgovAbstractServiceImpl

```java
// 모든 ServiceImpl이 반드시 상속해야 하는 클래스
public class TaxLdgServiceImpl extends EgovAbstractServiceImpl implements TaxLdgService {

    // 제공되는 기능:
    // processException(String msgKey)           - 예외 생성 후 throw
    // processException(String msgKey, Exception e) - 예외 래핑
    // leaveaTrace(String msgKey)                - 처리 이력 기록
    // egovLogger                                - 공통 로거 (SLF4J 래퍼)
}
```

#### EgovTableIdGnrServiceImpl

```
동작 원리:
1. COMTECOPSEQ 테이블에서 sequenceName 행 조회
2. NEXT_ID를 blockSize만큼 증가 (DB 업데이트)
3. 메모리에 blockSize개 캐싱
4. getNextStringId() 호출 시 메모리에서 순차 반환
5. 소진 시 DB에서 다시 가져옴

결과: prefix + fillChar + 번호 = "TLG" + "0000000001"
```

#### PaginationInfo

```java
PaginationInfo paginationInfo = new PaginationInfo();
paginationInfo.setCurrentPageNo(pageIndex);       // 현재 페이지
paginationInfo.setRecordCountPerPage(pageUnit);   // 페이지당 레코드 수
paginationInfo.setPageSize(pageSize);             // 페이지 버튼 수
paginationInfo.setTotalRecordCount(totCnt);       // DB COUNT 결과

// 자동 계산
paginationInfo.getFirstRecordIndex();  // SQL OFFSET
paginationInfo.getLastRecordIndex();   // SQL LIMIT
```

#### @Mapper (eGovFrame 전용 - MyBatis @Mapper와 다름!)

```java
// eGovFrame 전용 @Mapper (MapperConfigurer가 스캔)
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

// MyBatis 표준 @Mapper (MapperScannerConfigurer가 스캔) - eGovFrame에서 사용 금지
import org.apache.ibatis.annotations.Mapper;

@Mapper("taxLdgMapper")  // Bean 이름도 함께 지정
public interface TaxLdgMapper { ... }
```

---

## 5. 핵심 내용 정리

### 5.1 "eGovFrame = Spring + 레이어 규약 + 공통 컴포넌트"

```
eGovFrame이 실제로 하는 일:
1. Spring을 그대로 사용하되
2. 레이어 구조(Controller-Service-Mapper)를 강제하는 추상 클래스 제공
3. 정부 사업에서 반복 개발하던 공통 기능을 컴포넌트화
4. ID 생성, 프로퍼티 관리, 페이징 등 실무 반복 작업을 서비스로 추상화
```

### 5.2 의존성 주입 방식 (@Autowired vs @Resource)

```java
// @Autowired: Spring 전용, 타입(Type)으로 Bean 찾음
@Autowired
private TaxLdgMapper taxLdgMapper;

// @Resource: Java 표준(JSR-250), 이름(Name)으로 Bean 찾음
// 같은 타입의 Bean이 여러 개일 때 사용 (ID Generator 등)
@Resource(name = "taxLdgIdGnrService")
private EgovIdGnrService taxLdgIdGnrService;

// eGovFrame 관례:
// - 일반 Mapper, Service: @Autowired 또는 @RequiredArgsConstructor
// - ID Generator, PropertyService: @Resource(name=...)
```

### 5.3 트랜잭션 전략 (XML AOP vs @Transactional)

```xml
<!-- AOP 방식 (레거시, 메서드명 기반) -->
<tx:method name="insert*" propagation="REQUIRED" rollback-for="Exception"/>
<tx:method name="select*" propagation="REQUIRED" read-only="true"/>
```

```java
// 어노테이션 방식 (현대적, 메서드별 제어)
@Transactional                    // REQUIRED + readOnly=false
@Transactional(readOnly = true)   // 읽기 전용
```

### 5.4 MyBatis SQL XML 핵심 원칙

```xml
<!-- namespace = Mapper 인터페이스 FQCN (완전히 일치해야 함) -->
<mapper namespace="kr.go.seoul.localtax.tax.mapper.TaxLdgMapper">

<!-- id = Mapper 인터페이스 메서드명 (완전히 일치해야 함) -->
<select id="selectTaxLdgList" ...>

<!-- #{} vs ${} -->
<!-- #{}: PreparedStatement 파라미터 (SQL Injection 방지) - 항상 사용 -->
<!-- ${}: 문자열 치환 (SQL Injection 위험) - 컬럼명 동적 지정 시에만 사용 -->

<!-- 페이징: H2(개발) vs Oracle(운영) -->
<!-- H2:    LIMIT #{lastIndex} OFFSET #{firstIndex} -->
<!-- Oracle: ROWNUM 기반 인라인 뷰 중첩 방식 -->
```

---

## 6. 심화 내용

### 6.1 EgovAbstractServiceImpl의 processException 메커니즘

```
ServiceImpl.processException("result.nodata.msg") 호출
    → EgovAbstractServiceImpl이 MessageSource로 메시지 번역
    → EgovBizException 생성 및 throw
    → context-transaction.xml AOP가 예외 감지
    → ExceptionTransfer(AOP Bean) 후처리 실행
    → EgovServiceExceptionHandler가 로그 기록
```

### 6.2 MapperConfigurer vs MapperScannerConfigurer

```xml
<!-- eGovFrame: org.egovframe.rte.psl.dataaccess.mapper.Mapper 어노테이션 스캔 -->
<bean class="org.egovframe.rte.psl.dataaccess.mapper.MapperConfigurer">
    <property name="basePackage" value="kr.go.seoul.localtax.**.mapper"/>
</bean>

<!-- MyBatis 표준: org.apache.ibatis.annotations.Mapper 어노테이션 스캔 -->
<!-- eGovFrame 프로젝트에서는 위의 MapperConfigurer 사용 권장 -->
<!-- 혼용 시 Bean 중복 등록 문제 발생 가능 -->
```

### 6.3 EgovIdGnrService 블록킹 채번 원리

```
blockSize = 10 일 때:

최초 호출:
  DB: NEXT_ID = 1 → 11 로 업데이트
  메모리 캐싱: {1, 2, 3, ..., 10}

1회~10회 호출: DB 접근 없이 메모리에서 반환
  "TLG0000000001", ..., "TLG0000000010"

11회 호출:
  DB: NEXT_ID = 11 → 21 로 업데이트
  메모리 캐싱: {11, 12, ..., 20}

장점: DB 접근을 10분의 1로 감소
주의: 서버 재시작 시 캐시 소실 → 번호 gap 발생 (정상 현상)
      분산 환경에서 각 인스턴스가 별도 블록 보유 → 유일성 보장
```

### 6.4 PaginationInfo 수치 계산 원리

```
설정: currentPageNo=3, recordCountPerPage=10, pageSize=10, totalRecordCount=95

자동 계산:
  firstRecordIndex = (3-1) * 10 = 20   SQL OFFSET
  lastRecordIndex  = 20 + 10  = 30     SQL LIMIT
  totalPageCount   = ceil(95/10) = 10  전체 페이지 수
  firstPageNo      = 1                 현재 네비 시작
  lastPageNo       = 10                현재 네비 끝

H2 SQL: LIMIT 30 OFFSET 20    21~30번째 레코드 반환
Oracle: ROWNUM <= 30 AND ROWNUM > 20
```

### 6.5 eGovFrame 예외 처리 계층

```
Exception
└── RuntimeException
    └── EgovBizException (eGovFrame)   업무 예외
        └── EgovComBizException        프로젝트 커스텀

처리 방침:
  EgovBizException → 사용자에게 구체적 메시지 표시 (입력 오류, 상태 불일치)
  RuntimeException → "시스템 오류" 일반 메시지 + 스택트레이스 로그만

EgovComExceptionResolver:
  instanceof EgovBizException → common/bizError.jsp
  그 외                       → common/sysError.jsp
```

### 6.6 XML AOP vs @Transactional 우선순위

```
이 프로젝트는 두 방식 혼용.
우선순위: @Transactional > XML AOP (더 구체적인 것 우선)

권장:
  XML AOP      레거시 프로젝트 (규칙 기반, 소스 수정 없이 정책 변경 가능)
  @Transactional 신규 프로젝트 (명시적, 메서드별 세밀한 제어)
```

---

## 7. Spring과의 연관관계

### 7.1 Spring의 어떤 부분을 사용하는가

```
Spring 기능                  eGovFrame 활용
────────────────────────────────────────────────────────
IoC/DI (ApplicationContext)  Bean 등록 및 의존성 주입
Spring MVC                   Controller, ViewResolver, Interceptor
Spring AOP                   트랜잭션, 예외 후처리
Spring Security              인증·인가 (eGovFrame이 XML 설정 간소화 래핑)
Spring TX                    DataSourceTransactionManager
Spring JDBC                  MyBatis 연동 (SqlSessionFactoryBean)
MessageSource                다국어 메시지 처리
```

### 7.2 eGovFrame이 Spring을 어떻게 확장했는가

```
Spring의 어느 부분          eGovFrame이 추가한 것
────────────────────────────────────────────────────────────
Service 레이어              EgovAbstractServiceImpl
(Spring에는 없음)           processException, leaveaTrace 제공

MyBatis Mapper              @Mapper (eGovFrame 전용) + MapperConfigurer
(MyBatis @Mapper와 다름)   eGovFrame 방식으로 Mapper 스캔·등록

페이징 처리                 PaginationInfo + <ui:pagination> JSP 태그
(Spring에는 없음)           표준 페이징 계산 + JSP 태그 지원

ID 생성                     EgovIdGnrService
(Spring에는 없음)           채번 테이블 기반 유일 ID 생성

프로퍼티 관리               EgovPropertyService
(Spring @Value 대체)        런타임 프로퍼티 로딩 + 타입 변환
```

### 7.3 Spring MVC Request 처리 흐름 (eGovFrame 맥락)

```
HTTP Request
  ↓ DelegatingFilterProxy (Spring Security 체인)
  ↓ CharacterEncodingFilter (UTF-8 강제)
  ↓ DispatcherServlet (*.do 패턴 매핑)
  ↓ HandlerMapping (URL → Controller 메서드)
  ↓ Interceptor.preHandle()
    - LoginCheckInterceptor: SecurityContext 인증 확인
    - LogInterceptor: 시작 시간 기록
  ↓ @Controller 메서드 실행
    - @ModelAttribute: 폼 데이터 VO 자동 바인딩
    - Service 호출 → @Transactional 적용
    - PaginationInfo 계산
    - model.addAttribute()로 데이터 전달
  ↓ Interceptor.postHandle()
  ↓ ViewResolver: "tax/taxLdgList" → /WEB-INF/jsp/tax/taxLdgList.jsp
  ↓ JSP 렌더링
    - ${} EL로 model 데이터 출력
    - <ui:pagination> 페이징 버튼 렌더링
    - <sec:authorize> 권한별 UI 제어
  ↓ Interceptor.afterCompletion(): 처리 시간 계산
HTTP Response
```

---

## 8. 프로젝트 실행 가이드

### 8.1 빌드

```bash
cd localtax-egov
mvn clean install -DskipTests
```

### 8.2 테스트 계정

```
admin    / admin1234  (ROLE_ADMIN)
testuser / user1234   (ROLE_USER)
```

### 8.3 Oracle 전환

1. `context-datasource.xml`: H2 Bean 주석처리 → Oracle Bean 주석해제
2. `globals.properties`: OracleUrl, OracleUserName, OraclePassword 설정
3. `schema-oracle.sql` 실행
4. SQL XML 페이징: `LIMIT/OFFSET` → ROWNUM 인라인 뷰 방식으로 교체

```sql
-- Oracle 페이징 (TaxLdg_SQL.xml, Board_SQL.xml 교체)
SELECT * FROM (
    SELECT ROWNUM RN, INNER.* FROM (
        SELECT ... ORDER BY REG_DT DESC
    ) INNER WHERE ROWNUM <= #{lastIndex}
) WHERE RN > #{firstIndex}
```

---

## 부록: 학습 로드맵

```
Level 1 (이 프로젝트 완료 후)
  ✅ Spring MVC + MyBatis 기본 구조
  ✅ eGovFrame 4.x 의존성 및 패키지 구조
  ✅ 레이어 아키텍처 (Controller-Service-Mapper)
  ✅ 페이징 (PaginationInfo + ui:pagination)
  ✅ ID Generator, EgovPropertyService

Level 2
  □ 공통컴포넌트 완전 통합 (egovframework.com.*)
  □ 파일 첨부 (EgovFileMngServiceImpl)
  □ Spring Security 권한 세분화
  □ 엑셀 업/다운로드 (org.egovframe.rte.fdl.excel)

Level 3 (심화)
  □ Nexacro Platinum xapi 연동
  □ 배치 처리 (org.egovframe.rte.bat.core)
  □ 암호화 (org.egovframe.rte.fdl.crypto)
  □ eGovFrame 호환성 확인 심사 통과
  □ JEUS 8 배포 및 운영
```
