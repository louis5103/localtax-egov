package kr.go.seoul.localtax.tax.vo;

import kr.go.seoul.localtax.common.vo.ComDefaultVO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 과세대장 Value Object.
 *
 * <h2>eGovFrame VO 설계 원칙</h2>
 * <p>eGovFrame에서 VO(Value Object)는 레이어 간 데이터 전달의 유일한 수단입니다.
 * Controller → Service → Mapper → SQL XML 방향으로 데이터가 전달되고,
 * SQL XML → Mapper → Service → Controller 방향으로 결과가 반환됩니다.
 * VO는 이 모든 레이어를 관통하며, 일반적으로 하나의 VO 클래스가 입력·출력 모두에 사용됩니다.</p>
 *
 * <h2>Lombok 활용</h2>
 * <p>{@code @Getter} + {@code @Setter}: 모든 필드의 getter/setter를 자동 생성합니다.
 * MyBatis ResultMap 없이 {@code resultType}으로 사용할 때 setter가 반드시 있어야 합니다.
 * 폼 바인딩({@code @ModelAttribute}) 시에도 setter가 필요합니다.</p>
 *
 * <h2>상속 구조</h2>
 * <p>{@code ComDefaultVO} 상속으로 페이징·검색·감사 필드를 자동으로 보유합니다.
 * 이 VO가 Controller에서 {@code @ModelAttribute}로 받을 때,
 * 상위 클래스의 {@code searchCondition}, {@code pageIndex} 등도 자동으로 바인딩됩니다.</p>
 *
 * <h2>DB 테이블 컬럼 매핑</h2>
 * <pre>
 * LOCALTAX_LDG 컬럼    ↔   Java 필드 (SQL XML resultType 매핑)
 * TAX_LDG_NO           ↔   taxLdgNo     (camelCase 자동 변환)
 * TXPR_NO              ↔   txprNo
 * TAX_ITEM_CD          ↔   taxItemCd
 * TAX_STD_AMT          ↔   taxStdAmt
 * ASSM_TAX_AMT         ↔   assmTaxAmt
 * PROC_STAT_CD         ↔   procStatCd
 * </pre>
 *
 * <h2>JOIN 결과 필드</h2>
 * <p>{@code taxItemNm}, {@code procStatNm}은 DB 컬럼이 아니라 SQL JOIN 결과 별칭 필드입니다.
 * SQL XML에서 {@code COMTCCMMNDETAILCODE} 테이블과 LEFT JOIN하여 코드명을 가져옵니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     ComDefaultVO
 * @see     kr.go.seoul.localtax.tax.mapper.TaxLdgMapper
 */
@Getter
@Setter
@ToString
public class TaxLdgVO extends ComDefaultVO {

    private static final long serialVersionUID = 1L;

    // =====================================================================
    // [핵심 식별자]
    // =====================================================================

    /**
     * 과세대장번호 (PK).
     * <p>eGovFrame {@code EgovTableIdGnrServiceImpl}이 채번합니다.
     * 형식: "TLG" + 10자리 숫자 = "TLG0000000001"
     * context-idgen.xml 설정: prefix="TLG", maxSize=10, fillChar='0', sequenceName="TAX_LDG"</p>
     */
    private String taxLdgNo;

    // =====================================================================
    // [납세자 정보]
    // =====================================================================

    /** 납세자 고유번호 (주민등록번호 또는 사업자번호 기반 내부 ID). */
    private String txprNo;

    /** 납세자 이름. 검색 조건({@code searchCondition='02'}) 대상. */
    private String txprNm;

    /** 납세자 주소. */
    private String txprAddr;

    /** 납세자 연락처. */
    private String txprTelno;

    // =====================================================================
    // [과세 기준 정보]
    // =====================================================================

    /**
     * 세목코드. 공통코드 TAX_ITEM 그룹의 코드값.
     * <ul>
     *   <li>01: 재산세</li>
     *   <li>02: 자동차세</li>
     *   <li>03: 주민세</li>
     *   <li>04: 취득세</li>
     * </ul>
     */
    private String taxItemCd;

    /** 세목명 (JOIN 조회 결과). DB 컬럼 없음, SQL의 {@code CODE_NM AS taxItemNm}으로 매핑. */
    private String taxItemNm;

    /** 과세연도 (4자리 연도, 예: "2024"). 검색 조건 대상. */
    private String taxYr;

    /** 과세기 코드 (01: 1기, 02: 2기). */
    private String taxTermCd;

    // =====================================================================
    // [세액 계산 필드]
    // =====================================================================

    /**
     * 과세표준액 (원).
     * <p>세액 계산의 기준이 되는 금액입니다.
     * 재산세: 공시가격 × 공정시장가액비율 / 자동차세: 차량 cc × cc당 세액</p>
     */
    private Long taxStdAmt;

    /**
     * 세율 (소수점 형태).
     * <p>예: 1% = 0.01, 0.5% = 0.005. DB 컬럼 타입: {@code DECIMAL(8,6)}.
     * JSP에서 표시 시: {@code <fmt:formatNumber value="${result.taxRate * 100}" pattern="#,##0.000"/>%}</p>
     */
    private Double taxRate;

    /**
     * 산출세액 = 과세표준액 × 세율 (원 단위 절사).
     * <p>{@code TaxLdgServiceImpl.calcTaxAmountInternal()}에서 계산합니다.</p>
     */
    private Long calcTaxAmt;

    /** 감면액 (원). 세금 감면 혜택 금액. */
    private Long rdctAmt;

    /**
     * 부과세액 = 산출세액 - 감면액 (원, 최소 0).
     * <p>실제로 납세자가 납부해야 하는 금액입니다. 음수가 되지 않도록 {@code Math.max(0, ...)} 처리.</p>
     */
    private Long assmTaxAmt;

    /** 납부기한 (yyyy-MM-dd 형식). */
    private String dueDt;

    // =====================================================================
    // [처리 상태]
    // =====================================================================

    /**
     * 처리상태코드. 공통코드 PROC_STAT 그룹의 코드값.
     * <ul>
     *   <li>01: 부과 (초기 등록)</li>
     *   <li>02: 납부완료 (수정·삭제 불가)</li>
     *   <li>03: 취소 (논리 삭제)</li>
     *   <li>04: 체납</li>
     * </ul>
     */
    private String procStatCd;

    /** 처리상태명 (JOIN 조회 결과). DB 컬럼 없음, SQL의 {@code CODE_NM AS procStatNm}으로 매핑. */
    private String procStatNm;
}
