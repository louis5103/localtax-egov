package kr.go.seoul.localtax.common.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 업무 로그 기록 인터셉터.
 *
 * <h2>책임</h2>
 * <ul>
 *   <li>모든 요청의 URI, HTTP 메서드, 처리 시간을 기록합니다.</li>
 *   <li>처리 시간이 3초를 초과하는 경우 WARN 레벨로 슬로우 쿼리 경고를 기록합니다.</li>
 * </ul>
 *
 * <h2>HandlerInterceptor 3단계 활용 방식</h2>
 * <pre>
 * preHandle      → 시작 시간을 request attribute에 저장
 * postHandle     → (사용하지 않음)
 * afterCompletion → 현재 시간 - 시작 시간 = 처리 시간 계산 후 로그 기록
 * </pre>
 *
 * <h2>request.setAttribute 활용 이유</h2>
 * <p>인터셉터는 stateless(무상태)해야 합니다. 인스턴스 변수를 사용하면
 * 동시 요청 시 서로 다른 요청의 데이터가 섞이는 thread-safety 문제가 발생합니다.
 * {@code request.setAttribute()}는 요청 단위로 데이터를 저장하므로 안전합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Slf4j
public class LogInterceptor implements HandlerInterceptor {

    /** request attribute 키: 요청 시작 시간 (밀리초) */
    private static final String START_TIME_ATTR = "__localtax_startTime";

    /** 슬로우 요청 판단 기준 시간 (3000ms = 3초) */
    private static final long SLOW_REQUEST_THRESHOLD_MS = 3000L;

    /**
     * Handler(Controller) 실행 전에 요청 시작 시간을 기록합니다.
     *
     * <p>{@code System.currentTimeMillis()}를 request attribute에 저장합니다.
     * 이 값은 {@code afterCompletion}에서 처리 시간 계산에 사용됩니다.</p>
     *
     * @return 항상 {@code true} (로그 인터셉터는 요청을 중단하지 않음)
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                              Object handler) {
        // [학습] request.setAttribute(): 요청 스코프에 데이터 저장.
        //        같은 요청의 preHandle → afterCompletion 사이에서만 유효.
        //        Thread Local과 달리 요청 종료 시 서블릿 컨테이너가 자동 정리.
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());

        if (log.isDebugEnabled()) {
            log.debug("[REQ START] {} {} (IP: {})",
                      request.getMethod(), request.getRequestURI(), request.getRemoteAddr());
        }
        return true;
    }

    /**
     * Handler 실행 후, View 렌더링 전에 호출됩니다.
     *
     * <p>공통 model 데이터 추가가 필요한 경우 이 메서드에서 처리합니다.
     * 예: 모든 페이지 공통 메뉴 정보, 시스템 공지사항 등.</p>
     *
     * @param modelAndView Controller가 반환한 ModelAndView
     *                     ({@code @ResponseBody} 응답 시 null일 수 있음)
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler, ModelAndView modelAndView) {
        // 현재는 사용하지 않음. 향후 공통 model 데이터 주입이 필요하면 활성화.
    }

    /**
     * 요청 처리 완료 후 처리 시간을 계산하고 기록합니다.
     *
     * <p>예외 발생 여부와 무관하게 항상 실행됩니다. 리소스 정리, 처리 시간 측정에 적합합니다.</p>
     *
     * <h3>슬로우 요청 감지</h3>
     * <p>처리 시간이 {@value #SLOW_REQUEST_THRESHOLD_MS}ms를 초과하면
     * WARN 레벨로 경고를 기록합니다. 운영 환경에서 성능 병목 탐지에 활용합니다.</p>
     *
     * @param ex Handler 또는 View에서 발생한 예외 (정상 처리 시 null)
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
        if (startTime == null) return; // preHandle이 실행되지 않은 경우 방어

        long elapsedMs = System.currentTimeMillis() - startTime;

        if (elapsedMs > SLOW_REQUEST_THRESHOLD_MS) {
            // [학습] WARN 레벨: 시스템 오류는 아니지만 주의가 필요한 상황
            //        성능 모니터링, 쿼리 최적화 대상 탐지에 사용
            log.warn("[SLOW REQUEST] {} {} → {}ms (기준: {}ms)",
                     request.getMethod(), request.getRequestURI(),
                     elapsedMs, SLOW_REQUEST_THRESHOLD_MS);
        } else {
            log.debug("[REQ DONE] {} {} → {}ms",
                      request.getMethod(), request.getRequestURI(), elapsedMs);
        }

        // ex != null이면 예외가 발생한 요청임 (EgovComExceptionResolver에서 이미 처리)
        if (ex != null) {
            log.debug("[REQ EXCEPTION] {} → {}", request.getRequestURI(), ex.getClass().getSimpleName());
        }
    }
}
