package kr.go.seoul.localtax.login.service;

import kr.go.seoul.localtax.login.vo.LoginVO;

/**
 * 로그인 Service 인터페이스.
 *
 * <h2>UserDetailsService와의 구분</h2>
 * <p>Spring Security의 {@code UserDetailsService}는 인증 프레임워크가 호출하는 계약(contract)이고,
 * 이 인터페이스는 업무 레이어의 계약입니다.
 * {@code LoginServiceImpl}은 두 인터페이스를 모두 구현합니다.</p>
 *
 * <pre>
 * LoginServiceImpl implements LoginService, UserDetailsService
 *   → LoginService     : 업무 호출 (직접 주입하여 사용)
 *   → UserDetailsService : Spring Security 인증 호출 (프레임워크가 자동 호출)
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     kr.go.seoul.localtax.login.service.impl.LoginServiceImpl
 */
public interface LoginService {

    /**
     * 사용자 ID로 로그인 정보를 조회합니다.
     * @param userId 조회할 사용자 ID
     * @return 사용자 정보 VO
     * @throws Exception 사용자 없음 또는 DB 오류
     */
    LoginVO selectLoginVOById(String userId) throws Exception;

    /**
     * 로그인 성공 후 이력을 갱신합니다 (로그인 실패 횟수 초기화, 마지막 로그인 일시 갱신).
     * @param loginVO 성공한 사용자 정보
     */
    void updateLoginSuccess(LoginVO loginVO) throws Exception;
}
