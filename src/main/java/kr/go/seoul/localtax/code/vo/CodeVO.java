package kr.go.seoul.localtax.code.vo;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

/**
 * 공통코드 Value Object.
 *
 * <h2>eGovFrame 공통코드 테이블 구조</h2>
 * <p>eGovFrame 공통컴포넌트의 표준 공통코드 테이블 구조를 따릅니다.
 * 공통컴포넌트에서 실제 사용하는 테이블명인 {@code COMTCCMMNCODE}(그룹),
 * {@code COMTCCMMNDETAILCODE}(상세)를 그대로 사용합니다.</p>
 *
 * <h2>공통코드를 사용하는 이유</h2>
 * <p>세목코드(재산세, 자동차세 등), 처리상태코드(부과, 납부완료 등)처럼
 * 변경 가능한 코드값을 하드코딩하지 않고 DB에서 관리합니다.
 * 관리자가 UI 또는 직접 DB를 통해 코드값을 추가·변경할 수 있습니다.</p>
 *
 * <h2>JSP에서 공통코드 사용 패턴</h2>
 * <pre>
 * // 1. Controller에서 공통코드 목록 조회
 * model.addAttribute("taxItemCodes", codeService.selectCodeList("TAX_ITEM"));
 *
 * // 2. JSP에서 select 옵션으로 사용
 * &lt;c:forEach var="code" items="${taxItemCodes}"&gt;
 *     &lt;option value="${code.code}"&gt;${code.codeNm}&lt;/option&gt;
 * &lt;/c:forEach&gt;
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Getter
@Setter
public class CodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 코드 그룹 ID.
     * <p>이 프로젝트의 그룹 ID:
     * <ul>
     *   <li>{@code TAX_ITEM}: 세목코드 (재산세/자동차세/주민세/취득세)</li>
     *   <li>{@code PROC_STAT}: 처리상태코드 (부과/납부완료/취소/체납)</li>
     * </ul>
     * </p>
     */
    private String codeId;

    /** 코드 그룹명 (예: "세목코드", "처리상태코드"). */
    private String codeIdNm;

    /**
     * 코드값 (상세 코드의 실제 저장값).
     * <p>예: 세목코드의 "01", "02", "03", "04"
     * 이 값이 {@code LOCALTAX_LDG.TAX_ITEM_CD} 등 업무 테이블에 저장됩니다.</p>
     */
    private String code;

    /**
     * 코드명 (코드값에 대응하는 표시 문자열).
     * <p>예: "01" → "재산세", "02" → "자동차세"</p>
     */
    private String codeNm;

    /** 코드 설명. */
    private String codeDc;

    /**
     * 사용 여부 ({@code Y}/{@code N}).
     * <p>미사용 코드는 조회에서 제외됩니다. {@code WHERE USE_AT = 'Y'}</p>
     */
    private String useAt;

    /** 정렬 순서. SELECT 시 {@code ORDER BY SORT_ORDR ASC}로 정렬됩니다. */
    private int sortOrdr;
}
