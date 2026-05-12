<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">공지사항 상세</h2>

    <table class="detail-table">
        <tr><th>제목</th><td colspan="3">${result.nttSj}</td></tr>
        <tr>
            <th>작성자</th><td>${result.rgtrId}</td>
            <th>조회수</th><td>${result.readCnt}</td>
        </tr>
        <tr>
            <th>공지여부</th><td>${result.ntcAt == 'Y' ? '공지' : '일반'}</td>
            <th>등록일</th><td>${result.regDt}</td>
        </tr>
        <tr>
            <th>내용</th>
            <td colspan="3" class="content-area">
                <pre>${result.nttCn}</pre>
            </td>
        </tr>
    </table>

    <div class="btn-area">
        <a href="${pageContext.request.contextPath}/board/boardList.do" class="btn">목록</a>
        <sec:authorize access="isAuthenticated()">
            <a href="${pageContext.request.contextPath}/board/boardUpdate.do?nttNo=${result.nttNo}&bbsId=${result.bbsId}" class="btn btn-primary">수정</a>
            <form action="${pageContext.request.contextPath}/board/boardDeleteProc.do" method="post" style="display:inline">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <input type="hidden" name="nttNo" value="${result.nttNo}"/>
                <input type="hidden" name="bbsId" value="${result.bbsId}"/>
                <button type="submit" class="btn btn-danger" onclick="return confirm('삭제하시겠습니까?')">삭제</button>
            </form>
        </sec:authorize>
    </div>
</div>

<jsp:include page="../common/layout/bottom.jsp"/>
