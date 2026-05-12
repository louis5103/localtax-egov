<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="ui"  uri="http://egovframework.gov/ctl/ui"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">공지사항</h2>

    <form id="searchForm" action="${pageContext.request.contextPath}/board/boardList.do" method="get">
        <div class="search-box">
            <select name="searchCondition" class="form-control">
                <option value="01" <c:if test="${searchVO.searchCondition == '01'}">selected</c:if>>제목</option>
                <option value="02" <c:if test="${searchVO.searchCondition == '02'}">selected</c:if>>작성자</option>
            </select>
            <input type="text" name="searchKeyword" value="${searchVO.searchKeyword}"
                   placeholder="검색어 입력" class="form-control"/>
            <button type="submit" class="btn btn-search">검색</button>
            <a href="${pageContext.request.contextPath}/board/boardRegist.do" class="btn btn-primary">등록</a>
        </div>
    </form>

    <c:if test="${not empty alertMsg}">
        <div class="alert alert-success">${alertMsg}</div>
    </c:if>

    <table class="list-table">
        <colgroup>
            <col style="width:8%"/><col style="width:50%"/><col style="width:10%"/>
            <col style="width:15%"/><col style="width:17%"/>
        </colgroup>
        <thead>
            <tr>
                <th>번호</th><th>제목</th><th>공지</th><th>작성자</th><th>등록일</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty resultList}">
                    <tr><td colspan="5" class="no-data">등록된 게시물이 없습니다.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="board" items="${resultList}" varStatus="status">
                        <tr>
                            <td>${resultCnt - (searchVO.pageIndex - 1) * searchVO.pageUnit - status.index}</td>
                            <td class="text-left">
                                <a href="${pageContext.request.contextPath}/board/boardDetail.do?nttNo=${board.nttNo}&bbsId=${board.bbsId}">
                                    ${board.nttSj}
                                </a>
                            </td>
                            <td>
                                <c:if test="${board.ntcAt == 'Y'}">
                                    <span class="badge">공지</span>
                                </c:if>
                            </td>
                            <td>${board.rgtrId}</td>
                            <td>${fn:substring(board.regDt, 0, 10)}</td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>

    <!--
    =====================================================================
    [핵심] eGovFrame 페이징 태그 <ui:pagination>
    - paginationInfo : Controller가 model에 담은 PaginationInfo 객체
    - type           : egov-com-servlet.xml paginationManager의 rendererType 키
    - jsFunction     : 페이지 번호 클릭 시 호출할 JS 함수명
    =====================================================================
    -->
    <div class="paging">
        <ui:pagination paginationInfo="${paginationInfo}"
                       type="default"
                       jsFunction="fn_page"/>
    </div>
    <p class="total-cnt">총 <strong>${resultCnt}</strong>건</p>
</div>

<script>
function fn_page(pageIndex) {
    var form = document.getElementById("searchForm");
    var inp  = document.createElement("input");
    inp.type  = "hidden";
    inp.name  = "pageIndex";
    inp.value = pageIndex;
    form.appendChild(inp);
    form.method = "get";
    form.submit();
}
</script>

<jsp:include page="../common/layout/bottom.jsp"/>
