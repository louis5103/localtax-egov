package kr.go.seoul.localtax.board.controller;

import kr.go.seoul.localtax.board.service.BoardService;
import kr.go.seoul.localtax.board.vo.BoardVO;
import kr.go.seoul.localtax.login.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.property.EgovPropertyService;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.annotation.Resource;
import java.util.List;

/**
 * 게시판(공지사항) Controller.
 *
 * <h2>URL 설계</h2>
 * <pre>
 * GET  /board/boardList.do        목록
 * GET  /board/boardDetail.do      상세 (조회수 증가)
 * GET  /board/boardRegist.do      등록 폼
 * POST /board/boardRegistProc.do  등록 처리
 * GET  /board/boardUpdate.do      수정 폼
 * POST /board/boardUpdateProc.do  수정 처리
 * POST /board/boardDeleteProc.do  삭제 처리
 * </pre>
 *
 * <h2>게시판 bbsId 고정값</h2>
 * <p>이 프로젝트는 공지사항 게시판 하나만 운영하므로 bbsId를 "NOTICE"로 고정합니다.
 * 복수 게시판이 필요하면 URL 경로나 파라미터로 bbsId를 전달받아 처리합니다.</p>
 *
 * @author  Seoul Metropolitan Government Development Team
 * @version 1.0.0
 * @since   2024-01-01
 * @see     BoardService
 * @see     org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @Resource(name = "propertiesService")
    private EgovPropertyService propertiesService;

    /** 이 컨트롤러가 담당하는 게시판 ID. */
    private static final String BBS_ID = "NOTICE";

    /**
     * 게시판 목록을 조회합니다.
     *
     * <h3>eGovFrame 페이징 표준 패턴</h3>
     * <ol>
     *   <li>propertiesService로 pageUnit, pageSize 조회</li>
     *   <li>PaginationInfo 생성 및 currentPageNo, recordCountPerPage, pageSize 설정</li>
     *   <li>Service에서 총 건수 조회 → PaginationInfo.setTotalRecordCount()</li>
     *   <li>PaginationInfo의 firstRecordIndex, lastRecordIndex로 SQL 인덱스 설정</li>
     *   <li>목록 조회 후 model에 resultList, paginationInfo, resultCnt 담기</li>
     *   <li>JSP에서 {@code <ui:pagination paginationInfo="${paginationInfo}">} 렌더링</li>
     * </ol>
     *
     * @param searchVO  검색 조건 (폼 파라미터 자동 바인딩)
     * @param pageIndex 현재 페이지 (기본값 1)
     * @param model     JSP 데이터 전달 컨테이너
     */
    @GetMapping("/board/boardList.do")
    public String selectBoardList(
            @ModelAttribute("searchVO") BoardVO searchVO,
            @RequestParam(defaultValue = "1") int pageIndex,
            ModelMap model) throws Exception {

        int pageUnit = propertiesService.getInt("Globals.pageUnit");
        int pageSize = propertiesService.getInt("Globals.pageSize");

        searchVO.setBbsId(BBS_ID);
        searchVO.setPageIndex(pageIndex);
        searchVO.setPageUnit(pageUnit);

        // [학습] eGovFrame 표준 PaginationInfo 사용 패턴
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(pageIndex);
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        searchVO.setFirstIndex(paginationInfo.getFirstRecordIndex());
        searchVO.setLastIndex(paginationInfo.getLastRecordIndex());
        searchVO.setRecordCountPerPage(pageUnit);

        int totCnt = boardService.selectBoardTotCnt(searchVO);
        paginationInfo.setTotalRecordCount(totCnt);

        List<BoardVO> resultList = boardService.selectBoardList(searchVO);

        model.addAttribute("resultList", resultList);
        model.addAttribute("resultCnt", totCnt);
        model.addAttribute("paginationInfo", paginationInfo);

        return "board/boardList";
    }

    /**
     * 게시물 상세 조회 (조회수 1 증가).
     *
     * <p>Service의 {@code selectBoard()}가 트랜잭션 안에서 조회수 증가와 단건 조회를 함께 처리합니다.</p>
     */
    @GetMapping("/board/boardDetail.do")
    public String selectBoard(@ModelAttribute("searchVO") BoardVO searchVO,
                               ModelMap model) throws Exception {
        searchVO.setBbsId(BBS_ID);
        model.addAttribute("result", boardService.selectBoard(searchVO));
        return "board/boardDetail";
    }

    /**
     * 게시물 등록 폼.
     * <p>빈 VO를 model에 추가하여 JSP 폼이 NullPointerException 없이 렌더링되도록 합니다.</p>
     */
    @GetMapping("/board/boardRegist.do")
    public String boardRegistView(ModelMap model) {
        model.addAttribute("boardVO", new BoardVO());
        return "board/boardRegist";
    }

    /**
     * 게시물 등록 처리.
     *
     * <p>{@code @AuthenticationPrincipal}로 현재 로그인 사용자를 주입받아
     * 등록자 ID({@code rgtrId})를 자동으로 설정합니다.
     * PRG 패턴으로 처리 후 목록 페이지로 리다이렉트합니다.</p>
     *
     * @param loginVO Spring Security 인증 주체 (@AuthenticationPrincipal 자동 주입)
     */
    @PostMapping("/board/boardRegistProc.do")
    public String insertBoard(@ModelAttribute BoardVO boardVO,
                               @AuthenticationPrincipal LoginVO loginVO,
                               RedirectAttributes redirectAttrs) throws Exception {
        boardVO.setBbsId(BBS_ID);
        if (loginVO != null) boardVO.setRgtrId(loginVO.getUserId());
        boardService.insertBoard(boardVO);
        redirectAttrs.addFlashAttribute("alertMsg", "게시물이 등록되었습니다.");
        return "redirect:/board/boardList.do";
    }

    /**
     * 게시물 수정 폼.
     * <p>DB에서 기존 데이터를 조회하여 폼에 pre-fill합니다.</p>
     */
    @GetMapping("/board/boardUpdate.do")
    public String boardUpdateView(@ModelAttribute("searchVO") BoardVO searchVO,
                                   ModelMap model) throws Exception {
        searchVO.setBbsId(BBS_ID);
        model.addAttribute("boardVO", boardService.selectBoard(searchVO));
        return "board/boardUpdate";
    }

    @PostMapping("/board/boardUpdateProc.do")
    public String updateBoard(@ModelAttribute BoardVO boardVO,
                               @AuthenticationPrincipal LoginVO loginVO,
                               RedirectAttributes redirectAttrs) throws Exception {
        boardVO.setBbsId(BBS_ID);
        if (loginVO != null) boardVO.setMdfrId(loginVO.getUserId());
        boardService.updateBoard(boardVO);
        redirectAttrs.addFlashAttribute("alertMsg", "수정되었습니다.");
        return "redirect:/board/boardDetail.do?nttNo=" + boardVO.getNttNo() + "&bbsId=" + BBS_ID;
    }

    /**
     * 게시물 논리 삭제 처리.
     * <p>{@code useAt='N'} 으로 상태를 변경합니다. 물리 삭제는 수행하지 않습니다.</p>
     */
    @PostMapping("/board/boardDeleteProc.do")
    public String deleteBoard(@ModelAttribute BoardVO boardVO,
                               @AuthenticationPrincipal LoginVO loginVO,
                               RedirectAttributes redirectAttrs) throws Exception {
        boardVO.setBbsId(BBS_ID);
        if (loginVO != null) boardVO.setMdfrId(loginVO.getUserId());
        boardService.deleteBoard(boardVO);
        redirectAttrs.addFlashAttribute("alertMsg", "삭제되었습니다.");
        return "redirect:/board/boardList.do";
    }
}
