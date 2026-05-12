package kr.go.seoul.localtax.board.service.impl;

import kr.go.seoul.localtax.board.mapper.BoardMapper;
import kr.go.seoul.localtax.board.service.BoardService;
import kr.go.seoul.localtax.board.vo.BoardVO;
import kr.go.seoul.localtax.common.exception.EgovComBizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 게시판(공지사항) Service 구현체.
 *
 * <h2>eGovFrame 공통컴포넌트 게시판(cop/bbs) 참고</h2>
 * <p>eGovFrame 공통컴포넌트에는 다양한 게시판 유형(일반게시판, 자유게시판 등)을
 * 지원하는 cop/bbs 컴포넌트가 제공됩니다. 이 구현은 해당 패턴을 단순화하여
 * 프로젝트에 맞게 재구성한 것입니다.</p>
 *
 * <h2>조회수 처리 전략</h2>
 * <p>단건 조회 시 조회수를 1 증가시킵니다. 이 작업이 트랜잭션에 포함되어
 * 조회 실패 시 조회수 증가도 롤백됩니다. 주의: 이 방식은 동시 접근 시
 * 조회수가 정확하지 않을 수 있으며(Race Condition), 대용량 트래픽 환경에서는
 * 별도 Redis Counter 또는 비동기 처리를 고려해야 합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Slf4j
@Service("boardService")
@RequiredArgsConstructor
public class BoardServiceImpl extends EgovAbstractServiceImpl implements BoardService {

    private final BoardMapper boardMapper;

    /**
     * 게시판 ID 채번 서비스.
     * <p>context-idgen.xml에 등록된 "boardIdGnrService" Bean입니다.
     * 채번 결과: "BRD0000000001" (prefix="BRD", maxSize=10, fillChar='0')</p>
     */
    @Resource(name = "boardIdGnrService")
    private EgovIdGnrService boardIdGnrService;

    /**
     * 게시판 목록을 페이징 처리하여 조회합니다.
     *
     * <p>VO의 {@code bbsId} 필드로 게시판 유형을 구분합니다. (기본값: "NOTICE")
     * 삭제된 게시물({@code useAt = 'N'})은 SQL WHERE 조건에서 자동 제외됩니다.</p>
     */
    @Override
    @Transactional(readOnly = true)
    public List<BoardVO> selectBoardList(BoardVO vo) throws Exception {
        return boardMapper.selectBoardList(vo);
    }

    @Override
    @Transactional(readOnly = true)
    public int selectBoardTotCnt(BoardVO vo) throws Exception {
        return boardMapper.selectBoardTotCnt(vo);
    }

    /**
     * 게시물 단건을 조회하고 조회수를 1 증가시킵니다.
     *
     * <p>@Transactional 없이 개별 쿼리로 처리하면 조회와 카운트 증가가 별개의 트랜잭션이 됩니다.
     * 하나의 @Transactional 안에서 처리하여 원자성을 보장합니다.</p>
     *
     * @throws EgovComBizException 해당 게시물이 없거나 삭제된 경우
     */
    @Override
    @Transactional
    // [학습] readOnly=false 이유: updateReadCnt(조회수 증가) UPDATE 쿼리가 포함되기 때문
    public BoardVO selectBoard(BoardVO vo) throws Exception {
        // 조회수 먼저 증가 (예외 발생 시 롤백)
        boardMapper.updateReadCnt(vo.getNttNo());

        BoardVO result = boardMapper.selectBoard(vo);
        if (result == null) {
            throw new EgovComBizException("해당 게시물을 찾을 수 없습니다.");
        }
        return result;
    }

    /**
     * 게시물을 신규 등록합니다.
     *
     * <p>ID Generator로 게시물번호를 채번합니다. 초기 조회수는 0입니다.</p>
     *
     * @param vo 등록할 게시물 정보 (rgtrId 필요)
     * @throws Exception ID 채번 실패 시 (checked exception) 또는 DB INSERT 실패 시
     */
    @Override
    @Transactional
    public void insertBoard(BoardVO vo) throws Exception {
        // [학습] EgovIdGnrService.getNextStringId()는 checked Exception을 던지므로
        //        throws Exception이 메서드 시그니처에 필요하고, 이 Exception은 트랜잭션 롤백 대상이 아님.
        //        (Spring @Transactional의 기본 rollbackFor는 RuntimeException 계열만)
        //        DB INSERT 실패(DataAccessException = RuntimeException)는 자동 롤백됨.
        String nttNo = boardIdGnrService.getNextStringId();
        vo.setNttNo(nttNo);
        boardMapper.insertBoard(vo);
        log.info("게시물 등록 완료: nttNo={}, nttSj={}", nttNo, vo.getNttSj());
    }

    @Override
    @Transactional
    public void updateBoard(BoardVO vo) throws Exception {
        if (boardMapper.selectBoard(vo) == null) {
            throw new EgovComBizException("수정할 게시물이 없습니다.");
        }
        boardMapper.updateBoard(vo);
    }

    /**
     * 게시물을 논리적으로 삭제합니다 ({@code useAt = 'N'}으로 변경).
     *
     * <p>정부 시스템의 데이터 보존 요건상 물리 삭제 대신 논리 삭제를 사용합니다.</p>
     */
    @Override
    @Transactional
    public void deleteBoard(BoardVO vo) throws Exception {
        if (boardMapper.selectBoard(vo) == null) {
            throw new EgovComBizException("삭제할 게시물이 없습니다.");
        }
        // [학습] 논리 삭제: DB에서 행을 제거하지 않고 useAt='N'으로 상태 변경
        //        목록 쿼리의 WHERE useAt = 'Y' 조건으로 자동 제외됨
        boardMapper.deleteBoard(vo);
    }
}
