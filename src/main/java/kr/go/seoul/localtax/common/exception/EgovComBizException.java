package kr.go.seoul.localtax.common.exception;

import org.egovframe.rte.fdl.cmmn.exception.EgovBizException;

/**
 * 지방세 과세관리시스템 공통 업무 예외 클래스.
 *
 * <h2>eGovFrame 예외 처리 계층</h2>
 * <pre>
 * Exception (Java 최상위)
 * └── RuntimeException
 *     └── EgovBizException (eGovFrame 제공)   ← 업무 예외의 최상위
 *         └── EgovComBizException (이 클래스) ← 프로젝트 커스텀
 * </pre>
 *
 * <h2>EgovBizException vs RuntimeException 구분 원칙</h2>
 * <ul>
 *   <li><b>EgovComBizException 사용</b>: 비즈니스 규칙 위반으로 발생하며
 *       사용자에게 구체적인 안내 메시지를 보여줘야 하는 경우.
 *       (예: "납부완료 과세는 수정할 수 없습니다", "해당 데이터가 없습니다")</li>
 *   <li><b>RuntimeException 사용</b>: DB 연결 실패, NullPointerException 등
 *       시스템 오류로 사용자에게는 일반적인 오류 메시지만 보여줍니다.</li>
 * </ul>
 *
 * <h2>처리 흐름</h2>
 * <ol>
 *   <li>ServiceImpl에서 {@code throw new EgovComBizException("메시지")} 발생</li>
 *   <li>{@link EgovComExceptionResolver#resolveException}이 예외 감지</li>
 *   <li>{@code instanceof EgovBizException} 체크로 업무 예외 판별</li>
 *   <li>업무 에러 페이지({@code common/bizError.jsp})로 이동하여 사용자에게 메시지 표시</li>
 * </ol>
 *
 * <h2>EgovBizException 생성자 제약 사항</h2>
 * <p>eGovFrame의 {@code EgovBizException}은 {@code String} 단일 파라미터 생성자만 제공합니다.
 * {@code (String, Throwable)} 형태의 생성자는 {@code super()} 호출 불가이므로
 * {@code initCause()}를 사용하여 원인 예외를 설정합니다.</p>
 *
 * <h2>사용 예시</h2>
 * <pre>{@code
 * // ServiceImpl에서 사용
 * if (existing == null) {
 *     throw new EgovComBizException("수정할 과세대장이 없습니다.");
 * }
 * if ("02".equals(existing.getProcStatCd())) {
 *     throw new EgovComBizException("납부완료 과세는 수정할 수 없습니다.");
 * }
 *
 * // 원인 예외가 있는 경우
 * try {
 *     externalService.call();
 * } catch (IOException e) {
 *     throw new EgovComBizException("외부 서비스 호출에 실패했습니다.", e);
 * }
 * }</pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.fdl.cmmn.exception.EgovBizException
 * @see     EgovComExceptionResolver
 */
public class EgovComBizException extends EgovBizException {

    private static final long serialVersionUID = 1L;

    /**
     * 메시지 문자열로 예외를 생성합니다.
     *
     * <p>가장 기본적이며 일반적인 생성자입니다. 사용자에게 표시할 메시지를
     * 직접 문자열로 전달합니다. 메시지 국제화가 필요한 경우에는
     * {@code EgovAbstractServiceImpl.processException(String msgKey)}를 사용합니다.</p>
     *
     * @param message 사용자에게 표시할 업무 오류 메시지 (한국어 직접 입력 가능)
     */
    public EgovComBizException(String message) {
        super(message);
    }

    /**
     * 메시지와 원인 예외를 포함하여 예외를 생성합니다.
     *
     * <p>{@code EgovBizException}이 {@code (String, Throwable)} 생성자를 제공하지 않으므로,
     * {@code super(message)} 호출 후 {@code initCause(cause)}를 사용하여 원인 예외를 설정합니다.
     * 이 방식으로도 {@code getCause()}로 원인 예외를 추적할 수 있습니다.</p>
     *
     * @param message 사용자에게 표시할 업무 오류 메시지
     * @param cause   이 예외를 유발한 원인 예외 (스택트레이스 추적에 사용)
     */
    public EgovComBizException(String message, Throwable cause) {
        // [학습] EgovBizException은 (String, Throwable) 생성자를 제공하지 않으므로
        //        super(message)만 호출한 후 initCause()로 원인 예외를 별도 설정한다.
        //        Java의 Throwable.initCause()는 생성자가 아닌 메서드로 cause를 설정하는 표준 방법.
        super(message);
        initCause(cause);
    }
}
