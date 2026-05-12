package kr.go.seoul.localtax.code.service.impl;

import kr.go.seoul.localtax.code.mapper.CodeMapper;
import kr.go.seoul.localtax.code.service.CodeService;
import kr.go.seoul.localtax.code.vo.CodeVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 공통코드 Service 구현체.
 *
 * <h2>EgovAbstractServiceImpl 상속 이유</h2>
 * <p>단순 조회만 수행하는 Service라도 eGovFrame 호환성 심사 요건상
 * 반드시 {@code EgovAbstractServiceImpl}을 상속해야 합니다.
 * 이 클래스에서는 {@code processException}을 직접 사용하지 않지만,
 * 프레임워크 규약을 준수합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Service("codeService")
@RequiredArgsConstructor
public class CodeServiceImpl extends EgovAbstractServiceImpl implements CodeService {

    private final CodeMapper codeMapper;

    /**
     * 공통코드 목록을 조회합니다.
     *
     * <p>{@code readOnly = true}: 읽기 전용 트랜잭션으로 DB 옵티마이저가 추가 최적화를 수행할 수 있습니다.
     * 특히 Oracle에서 dirty read 방지를 위한 undo 로그 생성을 줄여 성능이 향상됩니다.</p>
     */
    @Override
    @Transactional(readOnly = true)
    public List<CodeVO> selectCodeList(String codeId) throws Exception {
        return codeMapper.selectCodeList(codeId);
    }
}
