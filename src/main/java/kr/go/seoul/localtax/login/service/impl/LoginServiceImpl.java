package kr.go.seoul.localtax.login.service.impl;

import kr.go.seoul.localtax.common.exception.EgovComBizException;
import kr.go.seoul.localtax.login.mapper.LoginMapper;
import kr.go.seoul.localtax.login.service.LoginService;
import kr.go.seoul.localtax.login.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 Service 구현체.
 *
 * <h2>클래스의 이중 책임 (Dual Responsibility)</h2>
 * <p>이 클래스는 두 인터페이스를 동시에 구현합니다:</p>
 * <ol>
 *   <li><b>{@link LoginService}</b>: 프로젝트 업무 인터페이스 (사용자 조회, 로그인 이력 갱신)</li>
 *   <li><b>{@link UserDetailsService}</b>: Spring Security 인증 인터페이스
 *       ({@code loadUserByUsername()}을 통해 인증 프레임워크와 통합)</li>
 * </ol>
 *
 * <h2>eGovFrame 필수 상속 규칙</h2>
 * <p>eGovFrame 호환성 확인 기준에 따라 모든 ServiceImpl은
 * {@code org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl}을 반드시 상속해야 합니다.
 * 이를 위반하면 eGovFrame 호환성 심사를 통과하지 못합니다.</p>
 *
 * <h2>Spring Security 인증 흐름에서의 역할</h2>
 * <pre>
 * 1. context-security.xml에서 이 Bean이 UserDetailsService로 등록됨:
 *    {@code <authentication-provider user-service-ref="loginService">}
 *
 * 2. 사용자가 POST /login_proc.do 제출
 *    → UsernamePasswordAuthenticationFilter 실행
 *    → loadUserByUsername(userId) 호출
 *    → DB에서 LoginVO 조회 후 반환
 *    → BCryptPasswordEncoder.matches(입력PW, DB해시PW) 검증
 *    → 성공 시 SecurityContextHolder에 Authentication 저장
 * </pre>
 *
 * <h2>트랜잭션 전략</h2>
 * <ul>
 *   <li>조회 메서드: {@code @Transactional(readOnly = true)} - DB 옵티마이저 힌트 및 성능 최적화</li>
 *   <li>갱신 메서드: {@code @Transactional} - 실패 시 자동 롤백</li>
 * </ul>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl
 * @see     org.springframework.security.core.userdetails.UserDetailsService
 * @see     LoginService
 * @see     LoginMapper
 */
@Slf4j
@Service("loginService") // [학습] Bean 이름 명시. context-security.xml의 user-service-ref="loginService"와 일치
@RequiredArgsConstructor // [학습] Lombok이 final 필드를 파라미터로 받는 생성자를 자동 생성 → 생성자 주입
public class LoginServiceImpl extends EgovAbstractServiceImpl
        implements LoginService, UserDetailsService {

    /**
     * 로그인 관련 DB 쿼리를 처리하는 MyBatis Mapper.
     * <p>@RequiredArgsConstructor에 의해 생성자 주입됩니다. 생성자 주입은
     * 필드 주입(@Autowired)보다 테스트 용이성과 불변성 측면에서 권장됩니다.</p>
     */
    private final LoginMapper loginMapper;

    // =========================================================
    // Spring Security UserDetailsService 구현
    // =========================================================

    /**
     * Spring Security 인증 프레임워크가 사용자 정보를 로드할 때 호출하는 메서드.
     *
     * <p>이 메서드는 개발자가 직접 호출하는 것이 아니라 Spring Security의
     * {@code UsernamePasswordAuthenticationFilter}가 폼 로그인 요청을 처리할 때
     * 자동으로 호출합니다.</p>
     *
     * <h3>호출 시점</h3>
     * <p>POST /login_proc.do → UsernamePasswordAuthenticationFilter →
     * {@code AuthenticationProvider.authenticate()} → 이 메서드 호출</p>
     *
     * <h3>반환값 활용</h3>
     * <p>반환된 {@link LoginVO}(UserDetails 구현체)의 {@code getPassword()}가
     * {@code BCryptPasswordEncoder.matches()}에 의해 입력 비밀번호와 비교됩니다.</p>
     *
     * @param userId 로그인 폼에서 입력한 사용자 ID
     *               ({@code context-security.xml}의 {@code username-parameter="userId"})
     * @return 인증에 사용할 사용자 정보 (LoginVO implements UserDetails)
     * @throws UsernameNotFoundException 사용자가 존재하지 않거나 비활성화된 경우
     */
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        log.debug("Spring Security 사용자 조회 요청: userId={}", userId);

        LoginVO loginVO = loginMapper.selectLoginVOById(userId);

        // [학습] null 체크: 존재하지 않는 사용자
        // UsernameNotFoundException을 throw하면 Spring Security가 인증 실패로 처리
        // → /login.do?error=true 로 리다이렉트됨
        if (loginVO == null) {
            log.warn("존재하지 않는 사용자 로그인 시도: userId={}", userId);
            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + userId);
        }

        // [학습] 계정 활성화 여부 확인
        // isEnabled()에서도 체크하지만 여기서 명시적 체크로 명확한 예외 메시지 제공
        if (!"Y".equals(loginVO.getUseAt())) {
            log.warn("비활성화된 계정 로그인 시도: userId={}", userId);
            throw new UsernameNotFoundException("비활성화된 계정입니다: " + userId);
        }

        // [학습] LoginVO가 UserDetails를 구현하므로 별도 변환 불필요
        // Spring Security가 loginVO.getPassword()를 BCrypt 비교에 사용
        return loginVO;
    }

    // =========================================================
    // LoginService 인터페이스 구현
    // =========================================================

    /**
     * 사용자 ID로 로그인 정보를 조회합니다.
     *
     * <p>{@code loadUserByUsername}과 달리 이 메서드는 직접 호출용입니다.
     * 예를 들어 사용자 정보 표시나 권한 확인이 필요한 경우 사용합니다.</p>
     *
     * @param userId 조회할 사용자 ID
     * @return 사용자 로그인 정보 VO
     * @throws EgovComBizException 사용자가 존재하지 않는 경우
     */
    @Override
    @Transactional(readOnly = true)
    // [학습] readOnly=true: 읽기 전용 트랜잭션. DB에 쓰기 작업이 없으므로 성능 최적화
    //        Oracle에서는 read-only 트랜잭션에 대해 추가 최적화를 수행할 수 있음
    public LoginVO selectLoginVOById(String userId) throws Exception {
        LoginVO loginVO = loginMapper.selectLoginVOById(userId);
        if (loginVO == null) {
            throw new EgovComBizException("해당 사용자 정보를 찾을 수 없습니다.");
        }
        return loginVO;
    }

    /**
     * 로그인 성공 후 사용자의 로그인 이력을 갱신합니다.
     *
     * <p>로그인 실패 횟수를 0으로 초기화하고 마지막 로그인 일시를 현재 시간으로 갱신합니다.
     * Spring Security 인증 성공 이벤트 핸들러에서 호출하거나, 별도 AOP로 처리할 수 있습니다.</p>
     *
     * @param loginVO 로그인에 성공한 사용자 정보 (userId, lastLoginDt 필드 필요)
     * @throws Exception DB 갱신 실패 시 (트랜잭션 롤백)
     */
    @Override
    @Transactional
    // [학습] @Transactional(기본값): REQUIRED + readOnly=false
    //        UPDATE 쿼리이므로 쓰기 트랜잭션 필요
    public void updateLoginSuccess(LoginVO loginVO) throws Exception {
        loginMapper.updateLoginSuccess(loginVO);
        log.info("로그인 성공 처리 완료: userId={}", loginVO.getUserId());
    }
}
