package kr.go.seoul.localtax.board.vo;

import kr.go.seoul.localtax.common.vo.ComDefaultVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 게시판(공지사항) Value Object.
 *
 * <h2>eGovFrame 공통컴포넌트 게시판 테이블 표준</h2>
 * <p>eGovFrame 공통컴포넌트의 게시판(cop/bbs)에서 사용하는
 * {@code COMTNBBS}, {@code COMTNBBSARTICLE} 테이블 구조를 참고하여
 * 단순화한 {@code LOCALTAX_BOARD} 테이블을 사용합니다.
 * 공통컴포넌트 필드명 관례(NTT_NO, NTT_SJ, NTT_CN, NTC_AT 등)를 그대로 따릅니다.</p>
 *
 * <h2>컬럼 명명 관례</h2>
 * <pre>
 * NTT_NO  → nttNo   (게시물 번호, No의 약어)
 * NTT_SJ  → nttSj   (게시물 제목, Subject의 약어)
 * NTT_CN  → nttCn   (게시물 내용, Content의 약어)
 * NTC_AT  → ntcAt   (공지 여부, At은 eGovFrame 관례상 Y/N 플래그)
 * BBS_ID  → bbsId   (게시판 ID - 게시판 유형 구분)
 * </pre>
 *
 * <h2>논리 삭제 필드</h2>
 * <p>{@code useAt = 'N'} 으로 논리 삭제합니다.
 * 조회 쿼리에서 {@code WHERE USE_AT = 'Y'} 조건이 항상 포함되어야 합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Getter
@Setter
public class BoardVO extends ComDefaultVO {

    private static final long serialVersionUID = 1L;

    /**
     * 게시물 번호 (PK).
     * <p>eGovFrame ID Generator 채번. 형식: "BRD" + 10자리 = "BRD0000000001"</p>
     */
    private String nttNo;

    /**
     * 게시판 ID.
     * <p>하나의 시스템에서 여러 게시판을 운영할 때 구분자로 사용합니다.
     * 이 프로젝트의 기본값: "NOTICE" (공지사항).</p>
     */
    private String bbsId;

    /** 게시물 제목. 검색 조건({@code searchCondition='01'}) 대상. */
    private String nttSj;

    /**
     * 게시물 내용.
     * <p>DB 컬럼 타입: CLOB. 대용량 텍스트 저장 가능.
     * HTML 태그를 포함할 수 있으므로 JSP 출력 시 XSS 방지 처리 필요
     * ({@code fn:escapeXml()} 또는 에디터 정책 적용).</p>
     */
    private String nttCn;

    /**
     * 공지 여부 ({@code Y}/{@code N}).
     * <p>공지사항으로 설정하면 목록 최상단에 고정 표시합니다.
     * SQL의 {@code ORDER BY NTC_AT DESC, REG_DT DESC}로 구현됩니다.</p>
     */
    private String ntcAt;

    /** 공지 시작일 (yyyyMMdd 형식). 공지 기간 제한 적용 시 사용. */
    private String ntcBgnde;

    /** 공지 종료일 (yyyyMMdd 형식). */
    private String ntcEndde;

    /**
     * 조회수.
     * <p>단건 조회 시 {@code BoardServiceImpl.selectBoard()}에서 1 증가합니다.
     * 동시 접근 시 Race Condition이 발생할 수 있으나 조회수는 정확도보다 참고지표 성격이므로 허용합니다.
     * 정확한 카운트가 필요하면 별도 Redis 카운터나 비동기 처리를 적용합니다.</p>
     */
    private int readCnt;

    /**
     * 사용 여부 ({@code Y}/{@code N}).
     * <p>논리 삭제 플래그. 'N'으로 변경하여 소프트 삭제합니다.
     * 조회 쿼리에서 {@code WHERE USE_AT = 'Y'} 조건으로 필터링됩니다.</p>
     */
    private String useAt;
}
