package kr.go.seoul.localtax.tax.controller;

import kr.go.seoul.localtax.login.vo.LoginVO;
import kr.go.seoul.localtax.tax.service.TaxLdgService;
import kr.go.seoul.localtax.tax.vo.TaxLdgVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.property.EgovPropertyService;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 과세대장 Controller.
 *
 * <h2>Controller의 역할 (eGovFrame 표준)</h2>
 * <p>Controller는 HTTP 요청을 받아 Service를 호출하고 결과를 뷰(JSP)에 전달합니다.
 * 비즈니스 로직은 반드시 Service 레이어에서 처리해야 하며, Controller는 얇게 유지합니다.</p>
 *
 * <h2>URL 설계 패턴 (정부 프로젝트 표준)</h2>
 * <pre>
 * GET  /tax/taxLdgList.do        목록 조회 (검색 포함)
 * GET  /tax/taxLdgDetail.do      상세 조회
 * GET  /tax/taxLdgRegist.do      등록 폼 진입
 * POST /tax/taxLdgRegistProc.do  등록 처리 (Proc 접미사: 처리 의미)
 * GET  /tax/taxLdgUpdate.do      수정 폼 진입 (기존 데이터 조회 후 전달)
 * POST /tax/taxLdgUpdateProc.do  수정 처리
 * POST /tax/taxLdgDeleteProc.do  삭제(취소) 처리
 * GET  /tax/taxCalcAmt.do        세액 계산 AJAX (JSON 응답)
 * </pre>
 *
 * <h2>PRG 패턴 (Post-Redirect-Get)</h2>
 * <p>등록·수정·삭제 처리 후 {@code redirect:}를 반환하여 브라우저 새로고침 시
 * 중복 제출이 발생하지 않도록 합니다. Flash Attribute로 처리 결과 메시지를 전달합니다.</p>
 *
 * <h2>PaginationInfo 활용 (eGovFrame 핵심 기능)</h2>
 * <p>eGovFrame의 {@code PaginationInfo}는 페이징 관련 수치를 자동 계산합니다.
 * JSP의 {@code <ui:pagination>} 태그와 함께 사용합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo
 * @see     TaxLdgService
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class TaxLdgController {

    /**
     * 과세대장 비즈니스 Service.
     * <p>인터페이스 타입으로 주입받아 구현체와의 결합도를 낮춥니다.
     * Spring AOP가 JDK Dynamic Proxy를 생성하므로 인터페이스 타입이 필수입니다.</p>
     */
    private final TaxLdgService taxLdgService;

    /**
     * eGovFrame 프로퍼티 서비스.
     * <p>{@code globals.properties}에서 페이징 설정을 읽어옵니다.
     * {@code EgovPropertyService} 타입 Bean이 하나이지만, eGovFrame 관례상 {@code @Resource} 사용.</p>
     */
    @Resource(name = "propertiesService")
    private EgovPropertyService propertiesService;

    // =========================================================
    // 목록 조회
    // =========================================================

    /**
     * 과세대장 목록 조회 페이지를 반환합니다.
     *
     * <h3>PaginationInfo 처리 흐름 (eGovFrame 표준 패턴)</h3>
     * <ol>
     *   <li>{@code PaginationInfo} 생성 및 현재 페이지, 페이지 크기 설정</li>
     *   <li>DB에서 총 건수 조회 → {@code PaginationInfo.setTotalRecordCount()}</li>
     *   <li>{@code getFirstRecordIndex()}, {@code getLastRecordIndex()}로 SQL 인덱스 계산</li>
     *   <li>목록 조회 후 model에 담아 JSP로 전달</li>
     *   <li>JSP에서 {@code <ui:pagination paginationInfo="${paginationInfo}">}로 버튼 렌더링</li>
     * </ol>
     *
     * <h3>searchVO의 역할</h3>
     * <p>{@code @ModelAttribute("searchVO")}는 요청 파라미터를 VO에 자동 바인딩하며,
     * model에도 "searchVO"라는 이름으로 자동 추가합니다.
     * JSP에서 검색 폼의 현재 값을 {@code ${searchVO.searchCondition}}으로 유지합니다.</p>
     *
     * @param searchVO   검색 조건 VO (검색어, 검색 조건, 연도 등) - 요청 파라미터 자동 바인딩
     * @param pageIndex  현재 페이지 번호 (기본값: 1)
     * @param model      JSP에 데이터를 전달하는 ModelMap
     * @return JSP 뷰 경로 (ViewResolver에 의해 /WEB-INF/jsp/tax/taxLdgList.jsp로 변환)
     */
    @GetMapping("/tax/taxLdgList.do")
    public String selectTaxLdgList(
            @ModelAttribute("searchVO") TaxLdgVO searchVO,
            // [학습] @RequestParam(defaultValue = "1"): URL 파라미터 ?pageIndex=3 처럼 전달됨
            //        pageIndex가 없으면 기본값 1 사용
            @RequestParam(defaultValue = "1") int pageIndex,
            ModelMap model) throws Exception {

        // EgovPropertyService로 globals.properties 값 조회
        int pageUnit = propertiesService.getInt("Globals.pageUnit"); // 10
        int pageSize = propertiesService.getInt("Globals.pageSize"); // 10

        searchVO.setPageIndex(pageIndex);
        searchVO.setPageUnit(pageUnit);

        // -------------------------------------------------------
        // [핵심] eGovFrame PaginationInfo 활용
        // PaginationInfo는 페이징 관련 모든 수치를 자동 계산해주는 eGovFrame 제공 클래스.
        // -------------------------------------------------------
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(pageIndex);        // 현재 페이지
        paginationInfo.setRecordCountPerPage(pageUnit);    // 페이지당 레코드 수
        paginationInfo.setPageSize(pageSize);              // 네비 버튼 수

        // [학습] firstRecordIndex = (pageIndex - 1) * recordCountPerPage
        //        lastRecordIndex  = firstRecordIndex + recordCountPerPage
        searchVO.setFirstIndex(paginationInfo.getFirstRecordIndex());
        searchVO.setLastIndex(paginationInfo.getLastRecordIndex());
        searchVO.setRecordCountPerPage(pageUnit);

        // 총 건수 조회 → PaginationInfo에 설정 (totalPageCount 등 자동 계산)
        int totCnt = taxLdgService.selectTaxLdgTotCnt(searchVO);
        paginationInfo.setTotalRecordCount(totCnt);

        List<TaxLdgVO> resultList = taxLdgService.selectTaxLdgList(searchVO);

        // [학습] ModelMap에 데이터 추가 → JSP에서 ${resultList}, ${paginationInfo}로 접근
        model.addAttribute("resultList", resultList);
        model.addAttribute("resultCnt", totCnt);
        model.addAttribute("paginationInfo", paginationInfo);

        // [학습] ViewResolver가 "tax/taxLdgList" → /WEB-INF/jsp/tax/taxLdgList.jsp 로 변환
        return "tax/taxLdgList";
    }

    // =========================================================
    // 상세 조회
    // =========================================================

    /**
     * 과세대장 상세 정보 페이지를 반환합니다.
     *
     * @param searchVO taxLdgNo 파라미터를 포함한 VO
     * @param model    상세 데이터를 담을 ModelMap
     * @return 상세 조회 JSP 경로
     * @throws Exception 해당 과세대장이 없는 경우 {@link kr.go.seoul.localtax.common.exception.EgovComBizException}
     */
    @GetMapping("/tax/taxLdgDetail.do")
    public String selectTaxLdg(
            @ModelAttribute("searchVO") TaxLdgVO searchVO,
            ModelMap model) throws Exception {
        model.addAttribute("result", taxLdgService.selectTaxLdg(searchVO));
        return "tax/taxLdgDetail";
    }

    // =========================================================
    // 등록
    // =========================================================

    /**
     * 과세대장 등록 폼 페이지로 이동합니다.
     *
     * <p>빈 VO를 model에 추가하여 JSP의 폼이 초기 빈 상태로 렌더링되도록 합니다.</p>
     */
    @GetMapping("/tax/taxLdgRegist.do")
    public String taxLdgRegistView(ModelMap model) {
        // [학습] 빈 VO를 model에 추가하는 이유:
        //        JSP에서 ${taxLdgVO.taxStdAmt} 같은 표현식이 NullPointerException 없이 동작하도록
        model.addAttribute("taxLdgVO", new TaxLdgVO());
        return "tax/taxLdgRegist";
    }

    /**
     * 과세대장 등록을 처리합니다.
     *
     * <p>{@code @AuthenticationPrincipal}로 현재 로그인 사용자 정보를 주입받아
     * 등록자 ID를 설정합니다. Spring Security의 {@code SecurityContextHolder}에서
     * 자동으로 주입되므로 세션 직접 접근 불필요합니다.</p>
     *
     * <h3>PRG 패턴 (Post-Redirect-Get)</h3>
     * <p>{@code "redirect:"}를 반환하면 Spring이 302 응답을 보내고,
     * 브라우저가 GET 요청으로 리다이렉트합니다. 새로고침 시 중복 등록 방지.</p>
     *
     * <h3>Flash Attribute</h3>
     * <p>{@code redirectAttrs.addFlashAttribute()}는 리다이렉트 후 한 번만 소비되는
     * 임시 속성을 설정합니다. 리다이렉트된 컨트롤러에서 model로 자동 전달됩니다.</p>
     *
     * @param taxLdgVO   등록할 과세 정보 (폼 데이터 자동 바인딩)
     * @param loginVO    현재 로그인 사용자 (@AuthenticationPrincipal 자동 주입)
     * @param redirectAttrs Flash Attribute 설정용
     * @return 목록 페이지로 리다이렉트
     */
    @PostMapping("/tax/taxLdgRegistProc.do")
    public String insertTaxLdg(
            @ModelAttribute TaxLdgVO taxLdgVO,
            @AuthenticationPrincipal LoginVO loginVO,
            // [학습] RedirectAttributes: 리다이렉트 후에도 전달할 데이터를 담는 컨테이너
            //        addFlashAttribute: 세션에 임시 저장 후 리다이렉트 완료 후 자동 삭제
            RedirectAttributes redirectAttrs) throws Exception {

        // [학습] @AuthenticationPrincipal: SecurityContextHolder에서 현재 인증 주체를 주입
        //        LoginVO가 UserDetails를 구현하므로 캐스팅 없이 바로 LoginVO로 주입 가능
        if (loginVO != null) {
            taxLdgVO.setRgtrId(loginVO.getUserId());
        }

        taxLdgService.insertTaxLdg(taxLdgVO);
        redirectAttrs.addFlashAttribute("alertMsg", "과세대장이 등록되었습니다.");
        return "redirect:/tax/taxLdgList.do";
    }

    // =========================================================
    // 수정
    // =========================================================

    /**
     * 과세대장 수정 폼 페이지로 이동합니다.
     *
     * <p>기존 데이터를 DB에서 조회하여 수정 폼에 pre-fill합니다.
     * 이를 통해 사용자가 변경하지 않은 필드도 기존 값을 유지합니다.</p>
     *
     * @param searchVO taxLdgNo를 포함한 VO
     * @param model    조회된 기존 데이터를 담을 ModelMap
     */
    @GetMapping("/tax/taxLdgUpdate.do")
    public String taxLdgUpdateView(
            @ModelAttribute("searchVO") TaxLdgVO searchVO,
            ModelMap model) throws Exception {
        // [학습] 수정 폼 진입 시 기존 데이터 조회 이유:
        //        목록이나 상세 화면에서 전달받은 PK만으로 DB 재조회하여
        //        최신 데이터를 폼에 채움. 클라이언트 캐시 의존도 제거.
        TaxLdgVO taxLdgVO = taxLdgService.selectTaxLdg(searchVO);
        model.addAttribute("taxLdgVO", taxLdgVO);
        return "tax/taxLdgUpdate";
    }

    /**
     * 과세대장 수정을 처리합니다.
     *
     * <p>처리 성공 후 상세 조회 페이지로 리다이렉트합니다.
     * taxLdgNo를 URL 파라미터로 전달하여 수정된 내용을 바로 확인할 수 있습니다.</p>
     */
    @PostMapping("/tax/taxLdgUpdateProc.do")
    public String updateTaxLdg(
            @ModelAttribute TaxLdgVO taxLdgVO,
            @AuthenticationPrincipal LoginVO loginVO,
            RedirectAttributes redirectAttrs) throws Exception {

        if (loginVO != null) taxLdgVO.setMdfrId(loginVO.getUserId());
        taxLdgService.updateTaxLdg(taxLdgVO);
        redirectAttrs.addFlashAttribute("alertMsg", "수정되었습니다.");
        // [학습] 수정 후 상세 페이지로 리다이렉트 (목록 대신 상세로 이동하여 수정 결과 즉시 확인)
        return "redirect:/tax/taxLdgDetail.do?taxLdgNo=" + taxLdgVO.getTaxLdgNo();
    }

    // =========================================================
    // 삭제 (논리 삭제)
    // =========================================================

    /**
     * 과세대장을 논리적으로 삭제(취소처리)합니다.
     *
     * <p>실제 DB에서 삭제하지 않고 처리상태코드를 '취소(03)'으로 변경합니다.
     * 정부 시스템의 데이터 감사 요건상 물리 삭제는 사용하지 않습니다.</p>
     */
    @PostMapping("/tax/taxLdgDeleteProc.do")
    public String deleteTaxLdg(
            @ModelAttribute TaxLdgVO taxLdgVO,
            @AuthenticationPrincipal LoginVO loginVO,
            RedirectAttributes redirectAttrs) throws Exception {

        if (loginVO != null) taxLdgVO.setMdfrId(loginVO.getUserId());
        taxLdgService.deleteTaxLdg(taxLdgVO);
        redirectAttrs.addFlashAttribute("alertMsg", "취소처리 되었습니다.");
        return "redirect:/tax/taxLdgList.do";
    }

    // =========================================================
    // AJAX - 세액 즉시 계산
    // =========================================================

    /**
     * 화면에서 세액을 즉시 계산하여 JSON으로 응답합니다.
     *
     * <h3>@ResponseBody + Jackson 동작 원리</h3>
     * <p>{@code @ResponseBody}가 붙으면 ViewResolver를 거치지 않고
     * {@code MappingJackson2HttpMessageConverter}가 반환값을 JSON으로 직렬화하여
     * HTTP 응답 바디에 직접 씁니다.</p>
     *
     * <h3>CSRF 고려사항</h3>
     * <p>GET 방식 AJAX이므로 CSRF 토큰 불필요. POST AJAX는 헤더에 CSRF 토큰 필수.</p>
     *
     * @param vo 계산에 필요한 taxStdAmt, taxRate, rdctAmt를 포함한 VO
     * @return 계산 결과 Map (JSON 직렬화됨)
     */
    @GetMapping("/tax/taxCalcAmt.do")
    @ResponseBody
    // [학습] @ResponseBody: 반환값을 HTTP 응답 바디에 직접 쓰도록 지시.
    //        egov-com-servlet.xml의 MappingJackson2HttpMessageConverter가 Map→JSON 변환.
    public Map<String, Object> calcTaxAmount(@ModelAttribute TaxLdgVO vo) throws Exception {
        TaxLdgVO result = taxLdgService.calcTaxAmount(vo);

        Map<String, Object> map = new HashMap<>();
        map.put("calcTaxAmt", result.getCalcTaxAmt());  // 산출세액
        map.put("assmTaxAmt", result.getAssmTaxAmt());  // 부과세액
        map.put("result", "success");
        return map;
        // [학습] 반환된 Map은 Jackson이 JSON으로 변환:
        //        {"calcTaxAmt":1000000,"assmTaxAmt":900000,"result":"success"}
    }
}
