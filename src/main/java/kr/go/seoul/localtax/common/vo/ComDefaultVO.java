package kr.go.seoul.localtax.common.vo;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

/**
 * 공통 페이징·검색·감사(Audit) 필드를 제공하는 최상위 VO 추상 베이스 클래스.
 *
 * <h2>설계 배경</h2>
 * <p>전자정부 표준프레임워크(eGovFrame)의 공통컴포넌트는 {@code EgovDefaultVO}라는
 * 베이스 VO를 제공합니다. 이 클래스는 {@code egovframework.com.cmm.service.EgovDefaultVO}
 * 의 역할을 프로젝트 내부에서 자체 구현한 것으로, 공통컴포넌트 전체를 통합하지 않는
 * 특화 업무 시스템에서 널리 사용되는 패턴입니다.</p>
 *
 * <h2>주요 역할</h2>
 * <ul>
 *   <li><b>페이징 파라미터 전달</b>: Controller가 {@code PaginationInfo}로 계산한
 *       {@code firstIndex}/{@code lastIndex}를 MyBatis SQL로 전달하는 매개체</li>
 *   <li><b>검색 조건 통합</b>: {@code searchCondition} + {@code searchKeyword} 쌍으로
 *       모든 목록 화면의 검색 로직을 통일</li>
 *   <li><b>감사 필드 표준화</b>: {@code rgtrId}/{@code regDt}/{@code mdfrId}/{@code updtDt}를
 *       모든 VO가 동일하게 보유하도록 강제하여 DB 테이블 감사 필드와 매핑</li>
 * </ul>
 *
 * <h2>사용 패턴</h2>
 * <pre>{@code
 * // 1. Controller에서 PaginationInfo로 계산 후 VO에 반영
 * PaginationInfo paginationInfo = new PaginationInfo();
 * paginationInfo.setCurrentPageNo(pageIndex);
 * paginationInfo.setRecordCountPerPage(pageUnit);
 *
 * searchVO.setFirstIndex(paginationInfo.getFirstRecordIndex());
 * searchVO.setLastIndex(paginationInfo.getLastRecordIndex());
 *
 * // 2. MyBatis SQL에서 사용
 * // H2:    LIMIT #{lastIndex} OFFSET #{firstIndex}
 * // Oracle: WHERE ROWNUM <= #{lastIndex} ... WHERE RN > #{firstIndex}
 * }</pre>
 *
 * <h2>상속 규칙</h2>
 * <p>목록 조회가 있는 모든 업무 VO는 반드시 이 클래스를 상속해야 합니다.
 * 단건 조회만 있는 경우에도 감사 필드 공유를 위해 상속을 권장합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     kr.go.seoul.localtax.tax.vo.TaxLdgVO
 * @see     kr.go.seoul.localtax.board.vo.BoardVO
 * @see     org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo
 */
@Getter
@Setter
public abstract class ComDefaultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    // =========================================================
    // [학습] 검색 공통 필드
    //
    // eGovFrame 표준 검색 패턴:
    //   searchCondition: 검색 기준 코드 (01=ID, 02=이름, 03=제목 등)
    //   searchKeyword  : 실제 검색어
    //
    // JSP에서 <select name="searchCondition">로 받고,
    // MyBatis XML에서 <choose><when test="searchCondition == '01'"> 로 분기
    // =========================================================

    /**
     * 검색 조건 코드.
     * <p>화면마다 의미가 다르며, 각 업무 JSP의 검색 폼에서 {@code <select>}로 선택합니다.
     * MyBatis SQL에서 {@code <choose>} 동적 SQL로 분기합니다.</p>
     * <ul>
     *   <li>과세대장: 01=과세번호, 02=납세자명, 03=납세자번호</li>
     *   <li>게시판: 01=제목, 02=작성자</li>
     * </ul>
     */
    private String searchCondition = "";

    /**
     * 검색어.
     * <p>{@code searchCondition}과 쌍으로 사용됩니다.
     * SQL Injection 방지를 위해 MyBatis XML에서 반드시 {@code #{}} 바인딩을 사용합니다.</p>
     */
    private String searchKeyword = "";

    // =========================================================
    // [학습] 페이징 공통 필드
    //
    // PaginationInfo 계산 흐름:
    //   1. Controller에서 PaginationInfo 생성
    //   2. PaginationInfo.setTotalRecordCount(totCnt) 설정
    //   3. getFirstRecordIndex() → 이 VO의 firstIndex에 반영
    //   4. getLastRecordIndex()  → 이 VO의 lastIndex에 반영
    //   5. MyBatis SQL에서 #{firstIndex}, #{lastIndex}로 사용
    //
    // Oracle 페이징 예시:
    //   SELECT * FROM (
    //       SELECT ROWNUM RN, T.* FROM (...ORDER BY ...) T
    //       WHERE ROWNUM <= #{lastIndex}
    //   ) WHERE RN > #{firstIndex}
    //
    // H2 페이징 예시:
    //   SELECT ... LIMIT #{lastIndex} OFFSET #{firstIndex}
    // =========================================================

    /**
     * 현재 페이지 번호 (1부터 시작).
     * <p>Controller에서 {@code @RequestParam(defaultValue = "1")} 으로 받습니다.
     * 기본값 1은 "첫 번째 페이지"를 의미합니다.</p>
     */
    private int pageIndex = 1;

    /**
     * 한 페이지당 표시할 레코드 수.
     * <p>{@code EgovPropertyService}로 {@code globals.properties}의
     * {@code Globals.pageUnit} 값을 읽어 Controller에서 설정합니다. 기본값 10.</p>
     */
    private int pageUnit = 10;

    /**
     * 페이지 네비게이션에 표시할 페이지 버튼 수.
     * <p>{@code globals.properties}의 {@code Globals.pageSize} 값. 기본값 10.
     * 예를 들어 10이면 [1][2]...[10] 형태의 버튼 10개가 표시됩니다.</p>
     */
    private int pageSize = 10;

    /**
     * SQL 조회 시작 인덱스 (0-based OFFSET).
     * <p>{@code PaginationInfo.getFirstRecordIndex()}의 반환값을 그대로 반영합니다.
     * 계산식: {@code (pageIndex - 1) * pageUnit}</p>
     * <p>Oracle에서는 {@code ROWNUM > #{firstIndex}} 형태로 사용합니다.</p>
     */
    private int firstIndex = 0;

    /**
     * SQL 조회 종료 인덱스.
     * <p>{@code PaginationInfo.getLastRecordIndex()}의 반환값을 반영합니다.
     * 계산식: {@code firstIndex + pageUnit}</p>
     * <p>H2에서는 {@code LIMIT #{lastIndex}}, Oracle에서는 {@code ROWNUM <= #{lastIndex}}로 사용.</p>
     */
    private int lastIndex = 10;

    /**
     * 페이지당 레코드 수 ({@code pageUnit}과 동일).
     * <p>JSP의 {@code <ui:pagination>} 태그 및 일부 레거시 코드와의 호환성을 위해 유지됩니다.</p>
     */
    private int recordCountPerPage = 10;

    // =========================================================
    // [학습] 감사(Audit) 공통 필드
    //
    // 정부 프로젝트 DB 테이블에는 모든 테이블에 이 4개 컬럼이 필수로 존재합니다.
    // INSERT 시: rgtrId = 현재 로그인 사용자 ID, regDt = SYSDATE
    // UPDATE 시: mdfrId = 현재 로그인 사용자 ID, updtDt = SYSDATE
    //
    // 실무 관행: regDt/updtDt는 DB SYSDATE/CURRENT_TIMESTAMP로 처리하고,
    //            Java에서는 rgtrId/mdfrId만 설정하는 경우가 많습니다.
    // =========================================================

    /** 등록자 ID. INSERT 시 Controller에서 로그인 사용자 ID로 설정합니다. */
    private String rgtrId;

    /** 등록일시 문자열 (예: "2024-01-15 10:30:00"). DB에서 CAST/TO_CHAR로 변환하여 조회합니다. */
    private String regDt;

    /** 수정자 ID. UPDATE 시 Controller에서 로그인 사용자 ID로 설정합니다. */
    private String mdfrId;

    /** 수정일시 문자열. DB에서 CAST/TO_CHAR로 변환하여 조회합니다. */
    private String updtDt;
}
