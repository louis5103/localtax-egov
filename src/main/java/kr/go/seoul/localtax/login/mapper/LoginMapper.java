package kr.go.seoul.localtax.login.mapper;

import kr.go.seoul.localtax.login.vo.LoginVO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

/**
 * 로그인 사용자 정보 Mapper 인터페이스.
 *
 * <h2>eGovFrame @Mapper 어노테이션</h2>
 * <p>이 인터페이스에 사용된 {@code @Mapper}는 eGovFrame 4.x 전용 어노테이션입니다.
 * ({@code org.egovframe.rte.psl.dataaccess.mapper.Mapper})</p>
 *
 * <h2>MyBatis @Mapper와의 차이점 (매우 중요!)</h2>
 * <pre>
 * eGovFrame @Mapper: org.egovframe.rte.psl.dataaccess.mapper.Mapper
 *   → context-mapper.xml의 {@code MapperConfigurer}가 스캔하여 Bean 등록
 *   → eGovFrame 프로젝트에서 반드시 이것을 사용해야 함
 *
 * MyBatis @Mapper: org.apache.ibatis.annotations.Mapper
 *   → mybatis-spring의 {@code MapperScannerConfigurer}가 스캔
 *   → eGovFrame 프로젝트에서 사용하면 MapperConfigurer가 감지하지 못함
 *   → Bean이 등록되지 않아 주입 실패 오류 발생
 * </pre>
 *
 * <h2>동작 원리</h2>
 * <ol>
 *   <li>애플리케이션 시작 시 {@code MapperConfigurer}가 {@code basePackage}를 스캔</li>
 *   <li>eGovFrame {@code @Mapper} 어노테이션이 붙은 인터페이스 발견</li>
 *   <li>JDK Dynamic Proxy로 구현체를 자동 생성</li>
 *   <li>Spring Bean으로 등록 (Bean 이름: "loginMapper")</li>
 *   <li>메서드 호출 시 namespace + 메서드명으로 SQL XML에서 statement 탐색</li>
 * </ol>
 *
 * <h2>SQL XML 연결 규칙</h2>
 * <pre>
 * SQL XML: Login_SQL.xml
 *   namespace="kr.go.seoul.localtax.login.mapper.LoginMapper"
 *                                                  ↑ 이 인터페이스 FQCN과 정확히 일치
 *
 *   &lt;select id="selectLoginVOById"&gt; ← 이 인터페이스의 메서드명과 정확히 일치
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.psl.dataaccess.mapper.Mapper
 * @see     kr.go.seoul.localtax.login.service.impl.LoginServiceImpl
 */
@Mapper("loginMapper")
// [학습] Bean 이름을 "loginMapper"로 명시. 생략하면 인터페이스명 첫글자 소문자로 자동 결정.
//        명시하는 이유: 같은 타입의 Bean이 여러 개일 때 이름으로 구분 가능
public interface LoginMapper {

    /**
     * 사용자 ID로 로그인 정보를 조회합니다.
     *
     * <p>Spring Security의 {@code loadUserByUsername()}에서 호출됩니다.
     * SQL XML에서 {@code LOCALTAX_USER} 테이블을 조회하며,
     * 결과 컬럼을 {@code resultType="kr.go.seoul.localtax.login.vo.LoginVO"}로 매핑합니다.</p>
     *
     * <p>존재하지 않는 사용자 ID인 경우 {@code null}을 반환합니다.
     * (MyBatis는 결과가 없으면 기본적으로 null 반환)</p>
     *
     * @param userId 조회할 사용자 로그인 ID
     * @return 사용자 정보 VO, 존재하지 않으면 {@code null}
     */
    LoginVO selectLoginVOById(String userId);
    // [학습] 파라미터가 단일 원시값/문자열일 때: parameterType 불필요, #{userId} 그대로 사용 가능
    //        MyBatis 3.x: 단일 파라미터는 이름에 관계없이 #{아무이름}으로 참조 가능

    /**
     * 로그인 실패 횟수를 1 증가시킵니다.
     *
     * <p>Spring Security 인증 실패 이벤트에서 호출할 수 있습니다.
     * 5회 이상이면 {@code LoginVO.isAccountNonLocked()}가 {@code false}를 반환하여
     * 계정이 잠깁니다.</p>
     *
     * @param loginVO 실패 횟수를 증가시킬 사용자 정보 (userId 필드 사용)
     */
    void updateLoginFailCnt(LoginVO loginVO);

    /**
     * 로그인 성공 처리를 수행합니다.
     *
     * <p>로그인 실패 횟수를 0으로 초기화하고 마지막 로그인 일시를 갱신합니다.
     * SQL: {@code UPDATE LOCALTAX_USER SET LOGIN_FAIL_CNT=0, LAST_LOGIN_DT=#{lastLoginDt}}</p>
     *
     * @param loginVO 성공한 사용자 정보 (userId, lastLoginDt 필드 사용)
     */
    void updateLoginSuccess(LoginVO loginVO);
}
