package kr.go.seoul.localtax.board.mapper;

import kr.go.seoul.localtax.board.vo.BoardVO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

/**
 * 게시판 Mapper 인터페이스.
 *
 * <h2>파라미터 전달 규칙</h2>
 * <pre>
 * 단일 원시타입/String → XML에서 #{파라미터명} (어떤 이름이든 가능)
 * VO 객체             → XML에서 #{fieldName}  (VO의 필드명)
 * 여러 파라미터        → @Param("name") 또는 Map으로 묶어서 전달
 * </pre>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 */
@Mapper("boardMapper")
public interface BoardMapper {

    /**
     * 게시판 목록 조회 (페이징, 검색, useAt='Y' 필터링 포함).
     * @param vo 검색 조건 + 페이징 인덱스
     * @return 게시물 목록 (삭제된 게시물 제외)
     */
    List<BoardVO> selectBoardList(BoardVO vo);

    /**
     * 검색 조건에 해당하는 총 건수 조회.
     * @param vo 검색 조건 (pageIndex, firstIndex, lastIndex 미사용)
     * @return 총 레코드 수
     */
    int selectBoardTotCnt(BoardVO vo);

    /**
     * 게시물 단건 조회.
     * <p>VO의 {@code nttNo}(게시물 번호) + {@code bbsId}(게시판 ID)로 조회합니다.</p>
     * @return 게시물 정보, 없으면 {@code null}
     */
    BoardVO selectBoard(BoardVO vo);

    /**
     * 게시물 신규 등록.
     * <p>PK인 {@code nttNo}는 Service에서 ID Generator로 채번 후 VO에 설정하여 전달합니다.</p>
     */
    void insertBoard(BoardVO vo);

    /**
     * 게시물 수정.
     * <p>{@code nttSj}, {@code nttCn}, {@code ntcAt} 등 수정 가능한 필드만 UPDATE합니다.</p>
     */
    void updateBoard(BoardVO vo);

    /**
     * 게시물 논리 삭제 ({@code useAt = 'N'} 으로 변경).
     * <p>물리 삭제(DELETE)를 수행하지 않습니다. 정부 시스템 데이터 보존 요건.</p>
     */
    void deleteBoard(BoardVO vo);

    /**
     * 조회수를 1 증가시킵니다.
     *
     * <p>단건 조회 시 함께 호출됩니다. {@code @Transactional} 안에서 실행되어 원자성 보장.</p>
     * @param nttNo 조회수를 증가시킬 게시물 번호
     */
    void updateReadCnt(String nttNo);
    // [학습] 단일 String 파라미터: XML에서 #{nttNo} 또는 #{_parameter}로 참조 가능
}
