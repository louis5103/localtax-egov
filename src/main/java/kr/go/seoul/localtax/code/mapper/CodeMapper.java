package kr.go.seoul.localtax.code.mapper;

import kr.go.seoul.localtax.code.vo.CodeVO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

/**
 * 공통코드 Mapper 인터페이스.
 *
 * <h2>사용 위치</h2>
 * <p>Controller에서 JSP 폼의 셀렉트박스 옵션 데이터를 준비할 때 사용합니다.
 * 또는 공통 Model에 미리 담아두어 모든 JSP에서 접근하게 할 수도 있습니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Mapper("codeMapper")
public interface CodeMapper {

    /**
     * 특정 코드 그룹의 상세 코드 목록을 조회합니다.
     *
     * <p>SQL: {@code SELECT CODE, CODE_NM, ... FROM COMTCCMMNDETAILCODE
     * WHERE CODE_ID = #{codeId} AND USE_AT = 'Y' ORDER BY SORT_ORDR}</p>
     *
     * @param codeId 조회할 코드 그룹 ID (예: "TAX_ITEM", "PROC_STAT")
     * @return 사용 중인 코드 상세 목록
     */
    List<CodeVO> selectCodeList(String codeId);
    // [학습] 단일 String 파라미터: XML에서 #{codeId} 또는 #{_parameter} 로 참조
    //        MyBatis는 단일 비-VO 파라미터에 @Param 없어도 XML에서 #{변수명}으로 접근 가능
}
