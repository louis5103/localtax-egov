package kr.go.seoul.localtax.board.service;

import kr.go.seoul.localtax.board.vo.BoardVO;
import java.util.List;

/**
 * 게시판 Service 인터페이스.
 *
 * <h2>인터페이스 분리의 실질적 효과</h2>
 * <p>Spring이 {@code @Transactional}을 처리할 때 JDK Dynamic Proxy를 생성합니다.
 * Proxy는 이 인터페이스를 구현하며, 메서드 호출 시 트랜잭션을 시작/커밋/롤백한 뒤
 * 실제 {@code BoardServiceImpl}의 메서드를 호출합니다.</p>
 *
 * <pre>
 * Controller → [Proxy(BoardService)] → BoardServiceImpl
 *                  ↑ 트랜잭션 관리
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     kr.go.seoul.localtax.board.service.impl.BoardServiceImpl
 */
public interface BoardService {

    List<BoardVO> selectBoardList(BoardVO vo) throws Exception;

    int selectBoardTotCnt(BoardVO vo) throws Exception;

    /** 단건 조회 + 조회수 1 증가. */
    BoardVO selectBoard(BoardVO vo) throws Exception;

    void insertBoard(BoardVO vo) throws Exception;

    void updateBoard(BoardVO vo) throws Exception;

    /** 논리 삭제 (useAt='N'). */
    void deleteBoard(BoardVO vo) throws Exception;
}
