package kr.go.seoul.localtax.common.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 로그인(인증) 확인 인터셉터.
 *
 * <h2>인터셉터 vs 서블릿 필터 비교</h2>
 * <pre>
 * 서블릿 필터 (javax.servlet.Filter)
 *   - DispatcherServlet 밖(앞)에서 동작
 *   - 모든 요청에 적용 (정적 리소스 포함)
 *   - web.xml 또는 @WebFilter로 등록
 *   - Spring Bean을 직접 주입받을 수 없음 (DelegatingFilterProxy 경유 필요)
 *   - Spring Security FilterChain이 이 방식 사용
 *
 * Spring MVC 인터셉터 (HandlerInterceptor)
 *   - DispatcherServlet 안에서 동작 (Handler 앞뒤)
 *   - egov-com-servlet.xml의 mvc:interceptors로 등록
 *   - Spring Bean 직접 주입 가능 (@Autowired, @Resource)
 *   - URL 패턴 include/exclude 세밀하게 제어 가능
 *   - eGovFrame 프로젝트에서 업무 인터셉터 표준 방식
 * </pre>
 *
 * <h2>Spring Security와의 관계</h2>
 * <p>이 프로젝트에서 실제 인증 처리는 Spring Security의 FilterChain이 담당합니다.
 * 이 인터셉터는 Spring Security가 설정한 {@code SecurityContext}를 확인하는
 * 보조 역할을 합니다. Spring Security의 {@code <intercept-url access="isAuthenticated()">}
 * 설정으로도 동일한 효과를 낼 수 있으나, 인터셉터 방식이 eGovFrame 관례상 표준입니다.</p>
 *
 * <h2>HandlerInterceptor 3단계</h2>
 * <ul>
 *   <li>{@code preHandle}: Handler(Controller) 실행 전. false 반환 시 요청 처리 중단.</li>
 *   <li>{@code postHandle}: Handler 실행 후, View 렌더링 전. 공통 model 데이터 추가 가능.</li>
 *   <li>{@code afterCompletion}: View 렌더링 완료 후. 예외 발생 여부와 무관하게 항상 실행.</li>
 * </ul>
 *
 * <h2>egov-com-servlet.xml 등록 방법</h2>
 * <pre>{@code
 * <mvc:interceptors>
 *   <mvc:interceptor>
 *     <mvc:mapping path="/**\/*.do"/>
 *     <mvc:exclude-mapping path="/login.do"/>
 *     <bean class="...LoginCheckInterceptor"/>
 *   </mvc:interceptor>
 * </mvc:interceptors>
 * }</pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.springframework.web.servlet.HandlerInterceptor
 */
@Slf4j
public class LoginCheckInterceptor implements HandlerInterceptor {

    /**
     * Handler(Controller) 실행 전에 인증 여부를 확인합니다.
     *
     * <h3>인증 확인 방법</h3>
     * <p>Spring Security가 인증 성공 후 {@code SecurityContextHolder}에 저장한
     * {@code Authentication} 객체를 통해 인증 여부를 확인합니다.
     * 세션 직접 접근 없이 Spring Security의 표준 API를 사용합니다.</p>
     *
     * <h3>"anonymousUser" 체크 이유</h3>
     * <p>Spring Security는 미인증 상태에서도 "anonymousUser"라는 Principal을 가진
     * 익명 Authentication을 생성합니다. 이를 구분하지 않으면 미인증 사용자도
     * {@code auth.isAuthenticated() == true}가 됩니다.</p>
     *
     * <h3>AJAX 요청 처리</h3>
     * <p>AJAX 요청 시 리다이렉트는 의미가 없으므로 401 상태 코드와 JSON 응답을 반환합니다.
     * JavaScript에서 이를 감지하여 로그인 페이지 이동 등의 처리를 합니다.</p>
     *
     * @param request  현재 HTTP 요청
     * @param response HTTP 응답 (리다이렉트 또는 JSON 응답 작성에 사용)
     * @param handler  실행될 Controller 핸들러
     * @return {@code true}: 요청 처리 계속 진행 / {@code false}: 요청 처리 중단
     * @throws Exception 응답 쓰기 실패 시
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler) throws Exception {

        // [학습] SecurityContextHolder: Spring Security가 현재 쓰레드의 인증 정보를 저장하는 컨테이너.
        //        ThreadLocal 기반이므로 현재 요청을 처리하는 쓰레드의 인증 정보만 반환.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // [학습] 인증된 상태 판단 조건:
        //        1. auth != null: 인증 객체 존재
        //        2. auth.isAuthenticated() == true: 인증 완료 상태
        //        3. "anonymousUser"가 아님: 익명 사용자 제외
        boolean authenticated = auth != null
                && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal().toString());

        if (!authenticated) {
            log.warn("미인증 사용자 접근 시도: URI={}, IP={}", request.getRequestURI(), getClientIp(request));

            // AJAX 요청 여부 판단 (XMLHttpRequest 헤더 확인)
            if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                // [학습] AJAX 요청은 리다이렉트가 동작하지 않으므로 JSON으로 직접 응답
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"result\":\"NOLOGIN\",\"message\":\"로그인이 필요합니다.\"}");
                return false;
            }

            // 일반 요청: 로그인 페이지로 리다이렉트
            response.sendRedirect(request.getContextPath() + "/login.do");
            return false; // false 반환 → 이후 Handler, postHandle, View 렌더링 모두 실행 안 됨
        }

        return true; // true 반환 → 다음 인터셉터 또는 Handler(Controller) 실행
    }

    /**
     * Handler 실행 후 View 렌더링 전에 호출됩니다.
     *
     * <p>이 메서드에서 {@code model}에 공통 데이터를 추가할 수 있습니다.
     * 예: 메뉴 목록, 사용자 권한 정보 등을 모든 뷰에서 사용해야 하는 경우.</p>
     *
     * @param modelAndView Controller가 반환한 ModelAndView (null일 수 있음)
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler, ModelAndView modelAndView) throws Exception {
        // 현재는 별도 처리 없음. 공통 메뉴 구성 등이 필요하면 여기에 추가.
    }

    /**
     * 요청 처리가 완료된 후 (View 렌더링 포함) 항상 호출됩니다.
     *
     * <p>예외 발생 여부와 무관하게 실행됩니다.
     * 리소스 정리, 쓰레드 로컬 변수 정리 등에 사용합니다.</p>
     *
     * @param ex Controller 또는 View에서 발생한 예외 (정상 처리 시 null)
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, Exception ex) throws Exception {
        // 현재는 별도 처리 없음.
    }

    /**
     * 클라이언트 실제 IP 주소를 추출합니다.
     *
     * <p>리버스 프록시(Nginx, L4 스위치)를 사용하는 환경에서는
     * {@code X-Forwarded-For} 헤더에 실제 클라이언트 IP가 포함됩니다.
     * 정부망 환경에서는 대부분 L4/L7 장비를 거치므로 이 처리가 필요합니다.</p>
     *
     * @param request HTTP 요청
     * @return 클라이언트 실제 IP 주소
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For는 쉼표로 구분된 여러 IP가 있을 수 있음. 첫 번째가 실제 클라이언트 IP.
        return (ip != null && ip.contains(",")) ? ip.split(",")[0].trim() : ip;
    }
}
