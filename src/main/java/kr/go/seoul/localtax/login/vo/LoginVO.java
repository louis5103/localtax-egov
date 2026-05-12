package kr.go.seoul.localtax.login.vo;

import kr.go.seoul.localtax.common.vo.ComDefaultVO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 로그인 사용자 정보 VO.
 *
 * <h2>이중 역할 (Dual Role)</h2>
 * <p>이 클래스는 두 가지 역할을 동시에 수행합니다:</p>
 * <ol>
 *   <li><b>도메인 VO</b>: 사용자 기본 정보(이름, 이메일, 부서 등)를 담는 데이터 컨테이너</li>
 *   <li><b>Spring Security UserDetails 구현체</b>: Spring Security 인증 프레임워크와
 *       직접 통합하여 별도의 변환 과정 없이 인증 정보로 사용</li>
 * </ol>
 *
 * <h2>eGovFrame 공통컴포넌트 참고</h2>
 * <p>eGovFrame 공통컴포넌트의 {@code egovframework.com.uat.uia.vo.EgovOgnlVO} 및
 * {@code LoginVO}의 구조를 참고하여 프로젝트에 맞게 재구성했습니다.</p>
 *
 * <h2>Spring Security 인증 흐름에서의 역할</h2>
 * <pre>
 * POST /login_proc.do
 *   → UsernamePasswordAuthenticationFilter
 *   → LoginServiceImpl.loadUserByUsername(userId)
 *   → LoginMapper.selectLoginVOById(userId)  [DB 조회]
 *   → LoginVO 반환 (UserDetails 구현체)
 *   → BCryptPasswordEncoder.matches(입력비밀번호, DB저장비밀번호)
 *   → 인증 성공 시 SecurityContextHolder에 저장
 *   → @AuthenticationPrincipal LoginVO loginVO 로 Controller에서 접근 가능
 * </pre>
 *
 * <h2>세션 관리</h2>
 * <p>인증 성공 후 Spring Security가 {@code SPRING_SECURITY_CONTEXT} 키로
 * HttpSession에 SecurityContext(Authentication 포함)를 자동 저장합니다.
 * 이후 요청마다 {@code SecurityContextPersistenceFilter}가 세션에서 복원합니다.</p>
 *
 * <h2>비밀번호 정책</h2>
 * <p>DB에는 BCrypt 해시 값이 저장됩니다. 평문 비밀번호는 절대 저장하지 않습니다.
 * {@code BCryptPasswordEncoder(strength=10)}을 {@code context-security.xml}에 등록합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.springframework.security.core.userdetails.UserDetails
 * @see     kr.go.seoul.localtax.login.service.impl.LoginServiceImpl
 */
@Getter
@Setter
@ToString(exclude = "password") // [학습] 로그에 비밀번호가 출력되지 않도록 제외
public class LoginVO extends ComDefaultVO implements UserDetails {

    private static final long serialVersionUID = 1L;

    // =========================================================
    // [학습] 로그인 인증 관련 핵심 필드
    // =========================================================

    /**
     * 사용자 로그인 ID (Primary Key).
     * <p>로그인 폼의 {@code name="userId"} 파라미터와 매핑되며,
     * {@code context-security.xml}의 {@code username-parameter="userId"} 설정과 일치해야 합니다.
     * Spring Security의 {@link #getUsername()}도 이 필드를 반환합니다.</p>
     */
    private String userId;

    /**
     * BCrypt 암호화된 비밀번호.
     * <p>DB에는 반드시 BCrypt 해시 값만 저장합니다. {@code @ToString(exclude="password")}로
     * 로그 출력에서 제외됩니다. 폼의 {@code name="password"} 파라미터와 매핑됩니다.</p>
     */
    private String password;

    // =========================================================
    // [학습] 사용자 기본 정보 필드
    // =========================================================

    /** 사용자 이름. JSP에서 {@code <sec:authentication property="principal.userNm"/>}로 접근. */
    private String userNm;

    /** 이메일 주소. */
    private String email;

    /** 전화번호. */
    private String telNo;

    /** 소속 조직/부서 코드. */
    private String orgnztId;

    /** 소속 조직/부서명. */
    private String orgnztNm;

    // =========================================================
    // [학습] 권한 및 계정 상태 필드
    // =========================================================

    /**
     * 권한 코드.
     * <p>Spring Security의 {@code GrantedAuthority}로 변환됩니다.
     * {@code context-security.xml}의 {@code <intercept-url access="hasRole('ROLE_ADMIN')">}와
     * JSP의 {@code <sec:authorize access="hasRole('ROLE_ADMIN')">}에서 사용됩니다.</p>
     * <ul>
     *   <li>{@code ROLE_ADMIN}: 시스템 관리자 (모든 기능 접근)</li>
     *   <li>{@code ROLE_USER}: 일반 사용자 (업무 기능 접근)</li>
     *   <li>{@code ROLE_VIEWER}: 조회 전용</li>
     * </ul>
     */
    private String authorCode;

    /**
     * 계정 활성화 여부 ({@code Y}/{@code N}).
     * <p>Spring Security의 {@link #isEnabled()}에서 이 값을 기반으로 계정 활성화 여부를 반환합니다.
     * {@code N}이면 로그인이 거부됩니다.</p>
     */
    private String useAt = "Y";

    /** 마지막 로그인 일시. 로그인 성공 시 갱신됩니다. */
    private String lastLoginDt;

    /**
     * 연속 로그인 실패 횟수.
     * <p>Spring Security의 {@link #isAccountNonLocked()}에서 5회 이상이면 계정을 잠급니다.
     * 로그인 성공 시 0으로 초기화됩니다.</p>
     */
    private int loginFailCnt;

    // =========================================================
    // [학습] Spring Security UserDetails 인터페이스 구현 메서드
    //
    // Spring Security는 이 메서드들을 통해 사용자 인증 및 계정 상태를 확인합니다.
    // isAccountNonLocked() 등이 false를 반환하면 로그인이 자동으로 거부됩니다.
    // =========================================================

    /**
     * Spring Security 인증에서 사용자를 식별하는 고유 이름을 반환합니다.
     * <p>이 구현에서는 {@code userId}를 반환합니다.
     * {@code context-security.xml}의 {@code username-parameter="userId"}와 연동됩니다.</p>
     *
     * @return 사용자 로그인 ID
     */
    @Override
    public String getUsername() {
        return this.userId;
    }

    /**
     * 비밀번호(BCrypt 해시)를 반환합니다.
     * <p>Spring Security가 {@code BCryptPasswordEncoder.matches(입력값, getPassword())}로
     * 비밀번호를 검증합니다. DB에 저장된 해시 값을 그대로 반환해야 합니다.</p>
     *
     * @return BCrypt 해시 비밀번호
     */
    @Override
    public String getPassword() {
        return this.password;
    }

    /**
     * 사용자에게 부여된 권한 목록을 반환합니다.
     * <p>{@code authorCode} 필드를 {@code SimpleGrantedAuthority}로 변환합니다.
     * 이 프로젝트에서는 권한이 1개뿐이므로 {@code singletonList}로 단순화했습니다.</p>
     *
     * @return 권한 목록 (최소 1개 이상이어야 Spring Security가 정상 처리)
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // [학습] authorCode가 null이거나 비어있으면 기본 권한 ROLE_USER 부여
        String role = (authorCode != null && !authorCode.isEmpty())
                ? authorCode : "ROLE_USER";
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    /**
     * 계정 만료 여부를 반환합니다. {@code false}이면 로그인 거부.
     * <p>이 프로젝트에서는 만료 기능을 사용하지 않으므로 항상 {@code true}(만료되지 않음) 반환.</p>
     */
    @Override
    public boolean isAccountNonExpired() { return true; }

    /**
     * 계정 잠금 여부를 반환합니다. {@code false}이면 로그인 거부.
     * <p>로그인 실패 5회 이상이면 계정을 잠급니다 ({@code false} 반환).
     * 잠금 해제는 관리자가 직접 DB에서 {@code LOGIN_FAIL_CNT}를 0으로 초기화합니다.</p>
     */
    @Override
    public boolean isAccountNonLocked() { return loginFailCnt < 5; }

    /**
     * 자격증명(비밀번호) 만료 여부를 반환합니다. {@code false}이면 로그인 거부.
     * <p>비밀번호 주기적 변경 정책을 구현하려면 이 메서드에서 마지막 변경일을 확인합니다.</p>
     */
    @Override
    public boolean isCredentialsNonExpired() { return true; }

    /**
     * 계정 활성화 여부를 반환합니다. {@code false}이면 로그인 거부.
     * <p>DB의 {@code USE_AT} 컬럼 값 {@code 'Y'}이면 활성화된 계정입니다.</p>
     */
    @Override
    public boolean isEnabled() { return "Y".equals(useAt); }
}
