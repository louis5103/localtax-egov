package kr.go.seoul.localtax.code.service;

import kr.go.seoul.localtax.code.vo.CodeVO;
import java.util.List;

/**
 * 공통코드 Service 인터페이스.
 *
 * <h2>성능 고려사항</h2>
 * <p>공통코드는 자주 변경되지 않으므로 캐싱을 적용하면 성능을 개선할 수 있습니다.
 * Spring Cache({@code @Cacheable})와 Ehcache, Redis 등을 연동하면
 * 매 요청마다 DB 조회하지 않고 캐시에서 반환할 수 있습니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
public interface CodeService {

    /**
     * 코드 그룹 ID로 상세 코드 목록을 조회합니다.
     * @param codeId 조회할 코드 그룹 ID
     * @return 코드 목록 (정렬 순서대로)
     */
    List<CodeVO> selectCodeList(String codeId) throws Exception;
}
