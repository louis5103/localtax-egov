package kr.go.seoul.localtax.tax.service;

import kr.go.seoul.localtax.tax.vo.TaxLdgVO;
import java.util.List;

/**
 * 과세대장 Service 인터페이스.
 *
 * <h2>왜 Service 인터페이스를 반드시 분리해야 하는가?</h2>
 *
 * <h3>이유 1: eGovFrame 호환성 요건</h3>
 * <p>eGovFrame 호환성 확인 심사에서 Service 인터페이스 분리를 필수 요건으로 명시합니다.
 * 공공 IT 사업 수행 시 eGovFrame 인증이 요구되므로, 이 구조를 반드시 따라야 합니다.</p>
 *
 * <h3>이유 2: Spring AOP 적용 (가장 실질적인 이유)</h3>
 * <p>Spring은 @Transactional, @Cacheable 등의 AOP를 적용할 때 기본적으로
 * <b>JDK Dynamic Proxy</b>를 사용합니다. JDK Dynamic Proxy는 <b>인터페이스를 반드시 요구</b>합니다.
 * 인터페이스 없이 구현 클래스만 있으면 CGLIB Proxy를 사용하지만,
 * eGovFrame에서는 인터페이스 분리가 표준이므로 JDK Dynamic Proxy 방식이 적용됩니다.</p>
 * <pre>
 * Controller에서 주입:
 *   private final TaxLdgService taxLdgService;  ← 인터페이스 타입 (프록시 주입)
 *   // Spring이 TaxLdgServiceImpl을 감싸는 JDK Dynamic Proxy를 주입
 *   // 실제 메서드 호출 시: 프록시 → @Transactional 처리 → TaxLdgServiceImpl
 * </pre>
 *
 * <h3>이유 3: 의존 역전 원칙 (DIP)</h3>
 * <p>상위 모듈(Controller)이 하위 모듈(ServiceImpl)에 직접 의존하지 않고
 * 추상화(인터페이스)에 의존합니다. 구현체가 변경되어도 Controller는 수정이 불필요합니다.</p>
 *
 * <h3>이유 4: 테스트 용이성</h3>
 * <p>인터페이스가 있으면 단위 테스트 시 Mock 객체로 대체할 수 있습니다.</p>
 * <pre>
 * // 테스트에서 Mock으로 대체
 * TaxLdgService mockService = Mockito.mock(TaxLdgService.class);
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     kr.go.seoul.localtax.tax.service.impl.TaxLdgServiceImpl
 */
public interface TaxLdgService {

    /**
     * 페이징 처리된 과세대장 목록을 조회합니다.
     * @param vo 검색 조건 및 페이징 정보
     * @return 현재 페이지의 과세대장 목록
     */
    List<TaxLdgVO> selectTaxLdgList(TaxLdgVO vo) throws Exception;

    /**
     * 과세대장 총 건수를 조회합니다 (페이징 계산용).
     * @param vo 검색 조건
     * @return 총 레코드 수
     */
    int selectTaxLdgTotCnt(TaxLdgVO vo) throws Exception;

    /**
     * 과세대장 단건을 조회합니다.
     * @param vo taxLdgNo가 설정된 VO
     * @return 과세대장 상세 정보
     * @throws kr.go.seoul.localtax.common.exception.EgovComBizException 데이터 없음
     */
    TaxLdgVO selectTaxLdg(TaxLdgVO vo) throws Exception;

    /**
     * 과세대장을 신규 등록합니다 (ID 채번 + 세액 계산 + INSERT).
     * @param vo 등록할 과세 정보 (taxStdAmt, taxRate 필수)
     */
    void insertTaxLdg(TaxLdgVO vo) throws Exception;

    /**
     * 과세대장 정보를 수정합니다 (납부완료 상태 수정 불가).
     * @param vo 수정할 과세 정보 (taxLdgNo 필수)
     */
    void updateTaxLdg(TaxLdgVO vo) throws Exception;

    /**
     * 과세대장을 논리 삭제합니다 (처리상태 → 취소:03, 납부완료 삭제 불가).
     * @param vo taxLdgNo, mdfrId가 설정된 VO
     */
    void deleteTaxLdg(TaxLdgVO vo) throws Exception;

    /**
     * 세액을 즉시 계산합니다 (AJAX 응답용).
     * @param vo taxStdAmt, taxRate, rdctAmt가 설정된 VO
     * @return 계산 결과(calcTaxAmt, assmTaxAmt)가 채워진 VO
     */
    TaxLdgVO calcTaxAmount(TaxLdgVO vo) throws Exception;
}
