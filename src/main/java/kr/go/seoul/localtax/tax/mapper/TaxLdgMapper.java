package kr.go.seoul.localtax.tax.mapper;

import kr.go.seoul.localtax.tax.vo.TaxLdgVO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

/**
 * 과세대장 Mapper 인터페이스 (eGovFrame @Mapper 방식).
 *
 * <h2>eGovFrame Mapper 인터페이스 패턴</h2>
 * <p>eGovFrame 4.x에서 권장하는 데이터 접근 방식입니다.
 * 인터페이스만 작성하면 {@code MapperConfigurer}가 JDK Dynamic Proxy로
 * 구현체를 자동 생성하여 Spring Bean으로 등록합니다.</p>
 *
 * <h2>두 가지 DAO 방식 비교</h2>
 * <pre>
 * 방식 1: @Mapper 인터페이스 방식 (이 클래스) ← 신규 프로젝트 권장
 *   - 인터페이스만 작성
 *   - MapperConfigurer가 Bean 자동 등록
 *   - 메서드명 = SQL XML statement id
 *   - 간결하고 현대적인 방식
 *
 * 방식 2: EgovAbstractMapper 클래스 상속 방식 (레거시)
 *   - 클래스를 extends EgovAbstractMapper
 *   - 메서드 내부에서 getSqlSession().selectList("queryId") 직접 호출
 *   - 레거시 프로젝트 또는 마이그레이션 시 사용
 *   - queryId는 "namespace.statementId" 형식 문자열
 * </pre>
 *
 * <h2>SQL XML 연결 규칙</h2>
 * <pre>
 * 이 인터페이스 FQCN: kr.go.seoul.localtax.tax.mapper.TaxLdgMapper
 *
 * TaxLdg_SQL.xml:
 *   namespace="kr.go.seoul.localtax.tax.mapper.TaxLdgMapper"  ← 완전 일치
 *   &lt;select id="selectTaxLdgList"&gt;  ← 메서드명과 완전 일치
 *   &lt;select id="selectTaxLdgTotCnt"&gt;
 *   &lt;select id="selectTaxLdg"&gt;
 *   &lt;insert id="insertTaxLdg"&gt;
 *   &lt;update id="updateTaxLdg"&gt;
 *   &lt;update id="updateTaxLdgStatCd"&gt;
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     org.egovframe.rte.psl.dataaccess.mapper.Mapper
 * @see     kr.go.seoul.localtax.tax.service.impl.TaxLdgServiceImpl
 */
@Mapper("taxLdgMapper")
public interface TaxLdgMapper {

    /**
     * 검색 조건과 페이징 정보로 과세대장 목록을 조회합니다.
     *
     * <p>MyBatis SQL XML의 {@code selectTaxLdgList} statement를 실행합니다.
     * VO의 {@code firstIndex}/{@code lastIndex}를 사용하여 페이징 처리합니다.</p>
     *
     * <p>내부적으로 공통코드(COMTCCMMNDETAILCODE) 테이블을 LEFT JOIN하여
     * 세목명({@code taxItemNm}), 처리상태명({@code procStatNm})을 함께 조회합니다.</p>
     *
     * @param vo 검색 조건(searchCondition, searchKeyword, searchTaxYr 등)과
     *           페이징 인덱스(firstIndex, lastIndex)를 포함한 VO
     * @return 현재 페이지의 과세대장 목록 (빈 목록이면 빈 List 반환, null 없음)
     */
    List<TaxLdgVO> selectTaxLdgList(TaxLdgVO vo);

    /**
     * 검색 조건에 해당하는 과세대장 총 건수를 조회합니다.
     *
     * <p>{@code PaginationInfo.setTotalRecordCount()} 설정에 사용됩니다.
     * 페이징 인덱스(firstIndex, lastIndex)는 이 쿼리에서 사용하지 않습니다.</p>
     *
     * @param vo 검색 조건을 포함한 VO
     * @return 총 레코드 수 (결과 없으면 0)
     */
    int selectTaxLdgTotCnt(TaxLdgVO vo);

    /**
     * 과세대장번호로 단건을 조회합니다.
     *
     * <p>상세 조회, 수정 전 검증, 삭제 전 검증에 사용됩니다.
     * 해당하는 과세대장이 없으면 {@code null}을 반환합니다.</p>
     *
     * @param vo {@code taxLdgNo} 필드가 설정된 VO
     * @return 과세대장 상세 정보, 없으면 {@code null}
     */
    TaxLdgVO selectTaxLdg(TaxLdgVO vo);

    /**
     * 과세대장을 신규 등록합니다.
     *
     * <p>PK인 {@code taxLdgNo}는 Service에서 ID Generator로 채번하여 VO에 설정 후 전달합니다.
     * {@code rgtrId}, {@code regDt}(DB CURRENT_TIMESTAMP), {@code procStatCd}("01:부과")이
     * SQL에서 자동 설정됩니다.</p>
     *
     * @param vo 등록할 과세 정보 (taxLdgNo가 미리 설정되어 있어야 함)
     */
    void insertTaxLdg(TaxLdgVO vo);

    /**
     * 과세대장 정보를 수정합니다.
     *
     * <p>SQL XML에서 {@code <set>} + {@code <if>} 동적 SQL로 null이 아닌 필드만 UPDATE합니다.
     * {@code mdfrId}, {@code updtDt}(DB CURRENT_TIMESTAMP)는 항상 갱신됩니다.</p>
     *
     * @param vo 수정할 정보가 담긴 VO (taxLdgNo, mdfrId 필수)
     */
    void updateTaxLdg(TaxLdgVO vo);

    /**
     * 과세대장의 처리상태코드만 변경합니다 (논리 삭제 용도).
     *
     * <p>전체 정보 수정({@link #updateTaxLdg})과 달리 상태 코드 변경만 수행합니다.
     * 취소 처리 시 {@code procStatCd = '03'}으로 설정하여 논리 삭제합니다.</p>
     *
     * @param vo {@code taxLdgNo}, {@code procStatCd}, {@code mdfrId} 필드가 설정된 VO
     */
    void updateTaxLdgStatCd(TaxLdgVO vo);
}
