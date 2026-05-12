package kr.go.seoul.localtax.login.controller;

import kr.go.seoul.localtax.login.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 로그인 / 로그아웃 관련 Controller.
 *
 * <h2>Spring Security와의 역할 분담</h2>
 * <p>실제 인증 처리(아이디·비밀번호 검증)는 Spring Security의 FilterChain이 담당합니다.
 * 이 Controller는 로그인 폼 페이지 표시, 로그아웃 후 메시지 처리 등 UI 흐름만 담당합니다.</p>
 *
 * <h2>Spring Security 설정과의 연동 (context-security.xml)</h2>
 * <pre>
 * &lt;form-login
 *   login-page="/login.do"              ← GET /login.do 호출 → loginView()
 *   login-processing-url="/login_proc.do" ← POST /login_proc.do → Spring Security가 처리
 *   default-target-url="/main.do"         ← 로그인 성공 시 이동
 *   authentication-failure-url="/login.do?error=true" ← 실패 시 이동
 * /&gt;
 * &lt;logout
 *   logout-url="/logout.do"             ← POST /logout.do → Spring Security가 처리
 *   logout-success-url="/login.do?logout=true" ← 로그아웃 후 이동
 * /&gt;
 * </pre>
 *
 * <h2>로그인 폼과 Spring Security 설정 일치 요건</h2>
 * <pre>
 * login.jsp 폼:
 *   action="/localtax-egov/login_proc.do"  ← login-processing-url과 일치
 *   method="post"                           ← POST 필수
 *   &lt;input name="userId"&gt;                ← username-parameter="userId"와 일치
 *   &lt;input name="password" type="password"&gt; ← password-parameter="password"와 일치
 *   &lt;input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/&gt; ← CSRF 토큰 필수
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Slf4j
@Controller
public class LoginController {

    /**
     * 로그인 폼 페이지로 이동합니다.
     *
     * <h3>이미 로그인된 사용자 처리</h3>
     * <p>Spring Security의 {@code context-security.xml}에 적절한 설정이 있으면
     * 이미 인증된 사용자를 자동으로 리다이렉트하지만,
     * 이 Controller에서 {@code @AuthenticationPrincipal}로 확인하여 수동 처리할 수도 있습니다.</p>
     *
     * @param error   로그인 실패 시 Spring Security가 {@code ?error=true}를 붙여 리다이렉트
     * @param logout  로그아웃 후 Spring Security가 {@code ?logout=true}를 붙여 리다이렉트
     * @param loginVO 이미 로그인된 경우 현재 사용자 정보 (미인증이면 null)
     * @param model   JSP에 전달할 데이터
     */
    @GetMapping("/login.do")
    public String loginView(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            @AuthenticationPrincipal LoginVO loginVO,
            ModelMap model) {

        // [학습] 이미 로그인된 사용자가 /login.do에 접근하면 메인으로 이동
        //        context-security.xml의 <form-login> 설정만으로는 이 처리가 안 될 수 있음
        if (loginVO != null) {
            log.debug("이미 인증된 사용자 로그인 페이지 접근 → 메인으로 리다이렉트: userId={}", loginVO.getUserId());
            return "redirect:/main.do";
        }

        // Spring Security 인증 실패 시 ?error=true 파라미터 전달됨
        if ("true".equals(error)) {
            model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
            log.debug("로그인 실패 메시지 표시");
        }

        // 로그아웃 후 ?logout=true 파라미터 전달됨
        if ("true".equals(logout)) {
            model.addAttribute("infoMsg", "로그아웃 되었습니다.");
            log.debug("로그아웃 완료 메시지 표시");
        }

        return "login/login";
    }

    /**
     * 메인 페이지로 이동합니다.
     *
     * <p>로그인 성공 후 Spring Security가 {@code default-target-url="/main.do"}로 리다이렉트합니다.
     * 이 메서드가 그 요청을 받아 메인 JSP를 반환합니다.</p>
     *
     * @param loginVO 현재 로그인 사용자 정보 (@AuthenticationPrincipal 자동 주입)
     * @param model   JSP에 사용자 정보 전달
     */
    @GetMapping("/main.do")
    public String mainView(@AuthenticationPrincipal LoginVO loginVO, ModelMap model) {
        if (loginVO != null) {
            // [학습] model에 담긴 loginVO는 JSP에서 ${loginVO.userNm} 형태로 접근
            //        하지만 <sec:authentication property="principal.userNm"/> 태그로도 접근 가능
            model.addAttribute("loginVO", loginVO);
            log.debug("메인 페이지 접근: userId={}, role={}", loginVO.getUserId(), loginVO.getAuthorCode());
        }
        return "common/main";
    }
}
