package kr.go.seoul.localtax.code.controller;

import kr.go.seoul.localtax.code.service.CodeService;
import kr.go.seoul.localtax.code.vo.CodeVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공통코드 Controller.
 *
 * <h2>역할</h2>
 * <p>폼 페이지에서 셀렉트박스 옵션 데이터를 AJAX로 동적 로딩할 때 사용합니다.
 * 또는 각 업무 Controller에서 직접 {@code CodeService.selectCodeList()}를 호출하여
 * model에 담아 전달하는 방식도 많이 사용합니다.</p>
 *
 * <h2>@RestController 대신 @Controller + @ResponseBody</h2>
 * <p>이 컨트롤러는 JSON만 반환하므로 {@code @RestController}(= {@code @Controller} + 클래스 수준 {@code @ResponseBody})를
 * 사용해도 됩니다. eGovFrame 레거시 프로젝트에서는 {@code @Controller}를 주로 사용하므로
 * 메서드 수준 {@code @ResponseBody}를 사용하는 방식을 유지합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@org.springframework.stereotype.Controller
@RequiredArgsConstructor
public class CodeController {

    private final CodeService codeService;

    /**
     * 코드 그룹 ID로 공통코드 목록을 JSON으로 반환합니다.
     *
     * <p>JSP 폼의 셀렉트박스를 동적으로 구성할 때 AJAX로 호출합니다.</p>
     *
     * <pre>
     * // 호출 예: GET /code/selectCodeList.do?codeId=TAX_ITEM
     * // 응답:    [{"code":"01","codeNm":"재산세",...}, ...]
     * $.getJSON("/localtax-egov/code/selectCodeList.do?codeId=TAX_ITEM", function(data) {
     *     $.each(data, function(i, item) {
     *         $('#taxItemCd').append($('&lt;option&gt;').val(item.code).text(item.codeNm));
     *     });
     * });
     * </pre>
     *
     * @param codeId 조회할 코드 그룹 ID (URL 파라미터)
     * @return 공통코드 목록 (Jackson이 JSON으로 직렬화)
     */
    @GetMapping("/code/selectCodeList.do")
    @ResponseBody
    // [학습] @ResponseBody: ViewResolver를 거치지 않고 Jackson ObjectMapper로 직렬화하여
    //        HTTP 응답 바디에 직접 JSON을 작성합니다.
    //        Content-Type 자동 설정: application/json;charset=UTF-8
    public List<CodeVO> selectCodeList(@RequestParam String codeId) throws Exception {
        return codeService.selectCodeList(codeId);
    }
}
