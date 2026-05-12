<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags"%>
<jsp:include page="layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">메인 화면</h2>
    <div class="dashboard">
        <div class="card">
            <h3>공지사항</h3>
            <p><a href="${pageContext.request.contextPath}/board/boardList.do">공지사항 바로가기 →</a></p>
        </div>
        <div class="card">
            <h3>과세대장 관리</h3>
            <p><a href="${pageContext.request.contextPath}/tax/taxLdgList.do">과세대장 조회 →</a></p>
        </div>
    </div>

    <c:if test="${not empty alertMsg}">
        <div class="alert">${alertMsg}</div>
    </c:if>
</div>

<jsp:include page="layout/bottom.jsp"/>
