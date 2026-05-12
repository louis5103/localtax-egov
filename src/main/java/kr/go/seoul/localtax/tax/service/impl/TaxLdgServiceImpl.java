package kr.go.seoul.localtax.tax.service.impl;

import kr.go.seoul.localtax.common.exception.EgovComBizException;
import kr.go.seoul.localtax.tax.mapper.TaxLdgMapper;
import kr.go.seoul.localtax.tax.service.TaxLdgService;
import kr.go.seoul.localtax.tax.vo.TaxLdgVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.egovframe.rte.fdl.property.EgovPropertyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 과세대장 Service 구현체.
 *
 * <h2>레이어 역할</h2>
 * <p>Service 레이어는 Controller와 Mapper(DB) 사이에서 **비즈니스 로직**을 담당합니다.
 * eGovFrame에서 Service 레이어의 책임:</p>
 * <ul>
 *   <li>입력값 검증 및 비즈니스 규칙 적용 (납부완료 과세 수정 금지 등)</li>
 *   <li>ID Generator로 PK 채번</li>
 *   <li>세액 계산 등 비즈니스 로직 처리</li>
 *   <li>트랜잭션 경계 정의</li>
 *   <li>업무 예외(EgovBizException) 발생</li>
 * </ul>
 *
 * <h2>eGovFrame 필수 상속</h2>
 * <p>모든 ServiceImpl은 {@code EgovAbstractServiceImpl}을 상속해야 합니다.
 * 이는 eGovFrame 호환성 확인의 필수 요건이며, 위반 시 심사 탈락합니다.</p>
 *
 * <h2>의존성 주입 방식 혼용 이유</h2>
 * <pre>
 * {@code @RequiredArgsConstructor} (Lombok 생성자 주입): taxLdgMapper
 *   → 타입(Type)으로 유일하게 결정되는 Bean. 깔끔하고 현대적인 방식.
 *
 * {@code @Resource(name="...")} (JSR-250 이름 주입): taxLdgIdGnrService, propertiesService
 *   → 같은 타입(EgovIdGnrService, EgovPropertyService)의 Bean이 여러 개 등록되어 있어
 *     타입만으로는 어떤 Bean을 주입할지 결정할 수 없음. 이름으로 명시 지정.
 * </pre>
 *
 * <h2>트랜잭션 전략</h2>
 * <p>이 클래스는 AOP XML 방식({@code context-transaction.xml})과
 * {@code @Transactional} 어노테이션 방식을 혼용합니다.
 * {@code @Transactional}이 XML AOP보다 우선 적용됩니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl
 * @see     TaxLdgService
 * @see     TaxLdgMapper
 * @see     org.egovframe.rte.fdl.idgnr.EgovIdGnrService
 */
@Slf4j
@Service("taxLdgService")
@RequiredArgsConstructor
public class TaxLdgServiceImpl extends EgovAbstractServiceImpl implements TaxLdgService {

    /**
     * 과세대장 MyBatis Mapper.
     * <p>eGovFrame {@code @Mapper} 어노테이션이 적용된 인터페이스로,
     * {@code MapperConfigurer}가 자동으로 Spring Bean으로 등록합니다.</p>
     */
    private final TaxLdgMapper taxLdgMapper;

    /**
     * 과세대장 ID 채번 서비스.
     *
     * <p>{@code context-idgen.xml}에 "taxLdgIdGnrService" Bean 이름으로 등록된
     * {@code EgovTableIdGnrServiceImpl}을 주입받습니다.
     * {@code EgovIdGnrService} 타입의 Bean이 여러 개(boardIdGnrService, taxLdgIdGnrService, fileIdGnrService)
     * 존재하므로 {@code @Resource(name=...)}으로 이름을 명시해야 합니다.</p>
     *
     * <p>채번 결과 예시: {@code TLG0000000001} (prefix="TLG", maxSize=10, fillChar='0')</p>
     */
    @Resource(name = "taxLdgIdGnrService")
    private EgovIdGnrService taxLdgIdGnrService;

    /**
     * eGovFrame 프로퍼티 서비스.
     * <p>{@code globals.properties}에서 페이징 설정값을 읽어옵니다.
     * {@code Globals.pageUnit}: 한 페이지당 레코드 수 (예: 10)
     * {@code Globals.pageSize}: 페이지 네비게이션 버튼 수 (예: 10)</p>
     */
    @Resource(name = "propertiesService")
    private EgovPropertyService propertiesService;

    // =========================================================
    // 목록 조회
    // =========================================================

    /**
     * 과세대장 목록을 페이징 처리하여 조회합니다.
     *
     * <h3>페이징 처리 흐름</h3>
     * <ol>
     *   <li>Controller에서 {@code PaginationInfo}로 {@code firstIndex}/{@code lastIndex} 계산</li>
     *   <li>이 메서드 호출 시 VO에 이미 페이징 인덱스가 설정되어 있음</li>
     *   <li>{@code propertiesService}로 {@code pageUnit} 재설정 (보안: 클라이언트 변조 방지)</li>
     *   <li>MyBatis SQL에서 {@code #{firstIndex}}, {@code #{lastIndex}}로 페이징 쿼리 실행</li>
     * </ol>
     *
     * <h3>H2 vs Oracle 페이징 SQL</h3>
     * <pre>
     * H2(개발):   LIMIT #{lastIndex} OFFSET #{firstIndex}
     * Oracle(운영): ROWNUM &lt;= #{lastIndex} AND ROWNUM &gt; #{firstIndex} (인라인 뷰 중첩)
     * </pre>
     *
     * @param vo 검색 조건 및 페이징 인덱스를 포함한 VO
     * @return 현재 페이지의 과세대장 목록
     * @throws Exception DB 조회 실패 시
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxLdgVO> selectTaxLdgList(TaxLdgVO vo) throws Exception {
        // [학습] propertiesService에서 pageUnit을 재설정하는 이유:
        //        클라이언트가 URL 파라미터로 pageUnit을 임의 변조할 수 없도록
        //        서버 측에서 신뢰할 수 있는 값으로 강제 설정
        int pageUnit = propertiesService.getInt("Globals.pageUnit");
        vo.setPageUnit(pageUnit);

        // [학습] firstIndex/lastIndex: Controller에서 이미 PaginationInfo로 계산했을 수 있으나
        //        여기서 재계산하는 이유는 pageUnit이 방금 설정되었기 때문
        vo.setFirstIndex((vo.getPageIndex() - 1) * pageUnit);
        vo.setLastIndex(vo.getFirstIndex() + pageUnit);

        log.debug("과세대장 목록 조회: pageIndex={}, firstIndex={}, lastIndex={}",
                  vo.getPageIndex(), vo.getFirstIndex(), vo.getLastIndex());

        return taxLdgMapper.selectTaxLdgList(vo);
    }

    /**
     * 페이징 계산을 위한 과세대장 총 건수를 조회합니다.
     *
     * <p>목록 조회 전에 반드시 호출하여 {@code PaginationInfo.setTotalRecordCount()}에
     * 설정해야 올바른 페이지 수와 네비게이션 버튼이 렌더링됩니다.</p>
     *
     * @param vo 검색 조건 VO (페이징 인덱스는 사용하지 않음)
     * @return 검색 조건에 해당하는 총 레코드 수
     */
    @Override
    @Transactional(readOnly = true)
    public int selectTaxLdgTotCnt(TaxLdgVO vo) throws Exception {
        return taxLdgMapper.selectTaxLdgTotCnt(vo);
    }

    /**
     * 과세대장번호로 단건 상세 정보를 조회합니다.
     *
     * @param vo 조회할 과세대장번호({@code taxLdgNo})를 포함한 VO
     * @return 과세대장 상세 정보
     * @throws EgovComBizException 해당 과세대장이 존재하지 않는 경우
     */
    @Override
    @Transactional(readOnly = true)
    public TaxLdgVO selectTaxLdg(TaxLdgVO vo) throws Exception {
        TaxLdgVO result = taxLdgMapper.selectTaxLdg(vo);
        // [학습] EgovComBizException vs null 반환:
        //        데이터 없음은 "업무적으로 있어서는 안 되는 상황"이므로 예외를 던진다.
        //        null을 반환하면 Controller에서 NullPointerException 위험이 있고,
        //        사용자에게 명확한 에러 메시지를 전달하기 어렵다.
        if (result == null) {
            throw new EgovComBizException("과세대장 정보를 찾을 수 없습니다. (taxLdgNo=" + vo.getTaxLdgNo() + ")");
        }
        return result;
    }

    // =========================================================
    // 등록
    // =========================================================

    /**
     * 과세대장을 신규 등록합니다.
     *
     * <h3>처리 순서</h3>
     * <ol>
     *   <li>eGovFrame ID Generator로 과세대장번호 채번 (TLG + 10자리 숫자)</li>
     *   <li>세액 자동 계산 (과세표준액 × 세율 - 감면액)</li>
     *   <li>초기 처리상태코드 설정 (01: 부과)</li>
     *   <li>DB INSERT</li>
     * </ol>
     *
     * <h3>ID Generator 채번 원리</h3>
     * <p>blockSize=10으로 설정되어 있어 최초 호출 시 DB에서 10개 블록을 가져와
     * 메모리에 캐싱합니다. 이후 10회 호출까지는 DB 접근 없이 메모리에서 반환합니다.
     * {@code EgovIdGnrService.getNextStringId()}는 checked Exception을 던지므로
     * {@code throws Exception} 선언이 필수입니다.</p>
     *
     * @param vo 등록할 과세 정보 VO (taxStdAmt, taxRate 필수)
     * @throws Exception ID 채번 실패 또는 DB INSERT 실패 시 (트랜잭션 롤백)
     */
    @Override
    @Transactional
    // [학습] @Transactional(기본): REQUIRED 전파, readOnly=false
    //        예외 발생 시 자동 롤백 (RuntimeException 계열은 기본적으로 롤백)
    //        checked Exception(Exception)까지 롤백하려면 rollbackFor=Exception.class 명시
    public void insertTaxLdg(TaxLdgVO vo) throws Exception {
        // Step 1: ID Generator로 과세대장번호 채번
        // [학습] getNextStringId()는 EgovTableIdGnrServiceImpl이 구현.
        //        내부적으로 COMTECOPSEQ 테이블의 NEXT_ID를 읽고 업데이트.
        //        반환값: "TLG" + "0000000001" (prefix + fillChar + 번호)
        String taxLdgNo = taxLdgIdGnrService.getNextStringId();
        vo.setTaxLdgNo(taxLdgNo);
        log.info("과세대장 신규 채번: {}", taxLdgNo);

        // Step 2: 세액 자동 계산
        calcTaxAmountInternal(vo);

        // Step 3: 초기 처리상태 설정 (부과: 01)
        vo.setProcStatCd("01");

        // Step 4: DB INSERT
        taxLdgMapper.insertTaxLdg(vo);
        log.info("과세대장 등록 완료: taxLdgNo={}, assmTaxAmt={}", vo.getTaxLdgNo(), vo.getAssmTaxAmt());
    }

    // =========================================================
    // 수정
    // =========================================================

    /**
     * 과세대장 정보를 수정합니다.
     *
     * <h3>비즈니스 규칙</h3>
     * <ul>
     *   <li>수정 대상이 존재하지 않으면 {@link EgovComBizException} 발생</li>
     *   <li>납부완료(02) 상태의 과세는 수정 불가 — 이중 납부 방지</li>
     * </ul>
     *
     * @param vo 수정할 과세 정보 VO
     * @throws EgovComBizException 대상 없음 또는 납부완료 상태인 경우 (롤백 없음 - DB 변경 없음)
     * @throws Exception DB UPDATE 실패 시 (트랜잭션 롤백)
     */
    @Override
    @Transactional
    public void updateTaxLdg(TaxLdgVO vo) throws Exception {
        // [학습] 수정 전 조회: 낙관적 잠금(Optimistic Lock) 패턴의 단순화 버전.
        //        실제 운영에서는 버전 컬럼(VERSION)으로 동시성 제어가 필요할 수 있음.
        TaxLdgVO existing = taxLdgMapper.selectTaxLdg(vo);
        if (existing == null) {
            throw new EgovComBizException("수정할 과세대장이 없습니다.");
        }

        // [학습] 비즈니스 규칙 적용: 납부완료 과세는 수정 금지
        //        이 규칙은 Controller에서도 UI로 제어하지만(수정 버튼 미표시),
        //        Service에서도 반드시 검증해야 함. (API 직접 호출 등 우회 공격 방어)
        if ("02".equals(existing.getProcStatCd())) {
            throw new EgovComBizException("납부완료된 과세는 수정할 수 없습니다.");
        }

        calcTaxAmountInternal(vo);
        taxLdgMapper.updateTaxLdg(vo);
        log.info("과세대장 수정 완료: taxLdgNo={}", vo.getTaxLdgNo());
    }

    // =========================================================
    // 논리 삭제 (상태 변경)
    // =========================================================

    /**
     * 과세대장을 논리적으로 삭제합니다 (처리상태를 '취소(03)'로 변경).
     *
     * <h3>논리 삭제 vs 물리 삭제</h3>
     * <p>정부 시스템에서는 데이터 감사(Audit) 요건으로 물리적 DELETE를 금지하고
     * 상태코드를 '취소'로 변경하는 논리 삭제 방식을 사용합니다.
     * 조회 쿼리에서 {@code PROC_STAT_CD != '03'} 조건으로 취소 건을 자동 제외합니다.</p>
     *
     * @param vo 삭제(취소)할 과세대장 VO (taxLdgNo, mdfrId 필요)
     * @throws EgovComBizException 대상 없음 또는 납부완료 상태인 경우
     */
    @Override
    @Transactional
    public void deleteTaxLdg(TaxLdgVO vo) throws Exception {
        TaxLdgVO existing = taxLdgMapper.selectTaxLdg(vo);
        if (existing == null) {
            throw new EgovComBizException("삭제할 과세대장이 없습니다.");
        }
        if ("02".equals(existing.getProcStatCd())) {
            throw new EgovComBizException("납부완료된 과세는 삭제할 수 없습니다.");
        }

        // [학습] 논리 삭제: DB에서 실제 행을 제거하지 않고 상태만 변경
        //        취소 코드: 03 (COMTCCMMNDETAILCODE: PROC_STAT/03='취소')
        vo.setProcStatCd("03");
        taxLdgMapper.updateTaxLdgStatCd(vo);
        log.info("과세대장 취소처리 완료: taxLdgNo={}", vo.getTaxLdgNo());
    }

    // =========================================================
    // 세액 계산 (공개 API)
    // =========================================================

    /**
     * 세액을 계산하여 VO에 반영합니다.
     *
     * <p>화면에서 실시간 계산 요청 시 AJAX로 호출됩니다.
     * 내부적으로 {@link #calcTaxAmountInternal(TaxLdgVO)}와 동일한 로직을 사용합니다.</p>
     *
     * @param vo 과세표준액({@code taxStdAmt}), 세율({@code taxRate}), 감면액({@code rdctAmt})이 설정된 VO
     * @return 계산 결과({@code calcTaxAmt}, {@code assmTaxAmt})가 채워진 VO
     */
    @Override
    public TaxLdgVO calcTaxAmount(TaxLdgVO vo) throws Exception {
        calcTaxAmountInternal(vo);
        return vo;
    }

    // =========================================================
    // private 헬퍼 메서드
    // =========================================================

    /**
     * 세액 계산 공통 내부 로직.
     *
     * <h3>계산 공식</h3>
     * <pre>
     * 산출세액  = 과세표준액 × 세율 (원 단위 절사)
     * 부과세액  = max(0, 산출세액 - 감면액)  [음수 방지]
     * </pre>
     *
     * <h3>세율 단위</h3>
     * <p>세율은 소수점 형태로 저장합니다. (예: 1% = 0.01, 2% = 0.02)
     * DB 컬럼 타입: {@code DECIMAL(8,6)}</p>
     *
     * @param vo 계산할 과세 정보 VO (taxStdAmt, taxRate 필수)
     * @throws IllegalArgumentException 과세표준액 또는 세율이 null인 경우
     */
    private void calcTaxAmountInternal(TaxLdgVO vo) {
        // [학습] null 체크: 필수 입력값이 없으면 계산 불가. IllegalArgumentException은
        //        프로그래밍 오류(잘못된 인자)를 나타내며, 비즈니스 예외(EgovBizException)와 다름.
        if (vo.getTaxStdAmt() == null || vo.getTaxRate() == null) {
            throw new IllegalArgumentException("과세표준액과 세율은 필수 입력값입니다.");
        }

        // [학습] 원 단위 절사: (long) 캐스팅으로 소수점 이하 버림 처리
        //        Math.round()를 사용하면 반올림. 세법상 절사가 표준이므로 (long) 캐스팅 사용.
        long calcTaxAmt = (long)(vo.getTaxStdAmt() * vo.getTaxRate());
        vo.setCalcTaxAmt(calcTaxAmt);

        long rdctAmt = vo.getRdctAmt() == null ? 0L : vo.getRdctAmt();
        vo.setRdctAmt(rdctAmt);

        // [학습] Math.max(0, ...) 로 음수 방지:
        //        감면액이 산출세액보다 크면 부과세액은 0원 (음수 과세 없음)
        vo.setAssmTaxAmt(Math.max(0L, calcTaxAmt - rdctAmt));

        log.debug("세액 계산 완료: 과세표준={}, 세율={}, 산출세액={}, 감면={}, 부과세액={}",
                  vo.getTaxStdAmt(), vo.getTaxRate(), calcTaxAmt, rdctAmt, vo.getAssmTaxAmt());
    }
}
