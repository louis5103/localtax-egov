package kr.go.seoul.localtax.common.exception;

import org.egovframe.rte.fdl.cmmn.exception.EgovBizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * eGovFrame 공통 예외 처리기 (HandlerExceptionResolver 구현).
 *
 * <h2>Spring MVC 예외 처리 메커니즘</h2>
 * <p>Spring MVC의 {@code DispatcherServlet}은 요청 처리 중 예외가 발생하면
 * 등록된 {@code HandlerExceptionResolver}를 순서대로 탐색하여 예외를 처리합니다.
 * 이 클래스는 {@code egov-com-servlet.xml}에 Bean으로 등록되어 동작합니다.</p>
 *
 * <h2>처리 대상 예외와 전략</h2>
 * <ul>
 *   <li><b>{@code EgovBizException} 계열</b>: 비즈니스 규칙 위반 등 업무 예외.
 *       {@code exception.getMessage()}를 사용자에게 직접 표시.
 *       → {@code common/bizError.jsp}로 이동</li>
 *   <li><b>그 외 {@code Exception}</b>: DB 오류, NullPointerException 등 시스템 예외.
 *       상세 스택트레이스는 로그에만 기록하고 사용자에게는 일반 메시지만 표시.
 *       → {@code common/sysError.jsp}로 이동</li>
 * </ul>
 *
 * <h2>보안 고려사항</h2>
 * <p>시스템 예외의 경우 내부 스택트레이스를 클라이언트에 노출하면
 * 서버 구조, 사용 기술, 취약점 정보가 유출될 수 있습니다.
 * 로그에만 기록하고 사용자에게는 일반적인 메시지만 전달합니다.</p>
 *
 * <h2>등록 방법 (egov-com-servlet.xml)</h2>
 * <pre>{@code
 * <bean class="kr.go.seoul.localtax.common.exception.EgovComExceptionResolver"/>
 * }</pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.springframework.web.servlet.HandlerExceptionResolver
 * @see     EgovComBizException
 */
@Slf4j
public class EgovComExceptionResolver implements HandlerExceptionResolver {

    /**
     * Controller에서 발생한 예외를 처리하여 적절한 오류 뷰를 반환합니다.
     *
     * <h3>호출 시점</h3>
     * <p>{@code DispatcherServlet}이 Controller 메서드 실행 중 예외를 감지하면
     * 등록된 {@code HandlerExceptionResolver}의 이 메서드를 자동 호출합니다.</p>
     *
     * <h3>반환값 규칙</h3>
     * <ul>
     *   <li>{@code ModelAndView} 반환: 예외 처리 완료, 지정된 뷰로 이동</li>
     *   <li>{@code null} 반환: 이 Resolver가 처리하지 않음, 다음 Resolver가 시도</li>
     * </ul>
     *
     * @param request  현재 HTTP 요청 (요청 URI 등 디버깅 정보 추출에 사용)
     * @param response HTTP 응답 (필요 시 상태 코드 직접 설정 가능)
     * @param handler  예외가 발생한 Controller 핸들러 객체 (로깅에 사용)
     * @param ex       발생한 예외 객체
     * @return 오류 뷰와 모델 정보를 담은 {@code ModelAndView}
     */
    @Override
    public ModelAndView resolveException(HttpServletRequest request,
                                          HttpServletResponse response,
                                          Object handler, Exception ex) {
        ModelAndView mav = new ModelAndView();

        if (ex instanceof EgovBizException) {
            // -------------------------------------------------------
            // [학습] 업무 예외 처리
            // EgovBizException 계열은 사용자에게 구체적인 메시지 노출이 안전.
            // ex.getMessage()가 개발자가 직접 작성한 메시지이므로 신뢰 가능.
            // 로그는 WARN 레벨로 기록 (ERROR가 아닌 이유: 예상된 업무 예외이므로)
            // -------------------------------------------------------
            log.warn("[업무예외] handler={}, message={}", handler, ex.getMessage());

            mav.addObject("errorCode", "BIZ_ERROR");
            mav.addObject("errorMsg", ex.getMessage()); // 사용자에게 직접 표시
            mav.setViewName("common/bizError"); // → /WEB-INF/jsp/common/bizError.jsp

        } else {
            // -------------------------------------------------------
            // [학습] 시스템 예외 처리
            // RuntimeException, NullPointerException 등 예상하지 못한 시스템 오류.
            // 스택트레이스는 ERROR 레벨로 로그에 기록 (두 번째 파라미터로 전달).
            // 사용자에게는 일반적인 메시지만 노출 (보안 상 중요!)
            // -------------------------------------------------------
            log.error("[시스템예외] handler={}, uri={}",
                      handler, request.getRequestURI(), ex);

            mav.addObject("errorCode", "SYS_ERROR");
            mav.addObject("errorMsg", "시스템 오류가 발생했습니다. 관리자에게 문의하세요.");
            mav.setViewName("common/sysError");
        }

        // [학습] 요청 URI를 model에 포함: 오류 페이지에서 "어떤 URL에서 오류가 발생했는지" 표시
        mav.addObject("requestUri", request.getRequestURI());

        return mav;
    }
}
