<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"        uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="sec"      uri="http://www.springframework.org/security/tags"%>
<%@ taglib prefix="fn"       uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>서울시 지방세 과세관리시스템</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
<!-- CSRF 토큰 (Spring Security - AJAX 요청 시 헤더에 포함 필요) -->
<meta name="_csrf"        content="${_csrf.token}"/>
<meta name="_csrf_header" content="${_csrf.headerName}"/>
</head>
<body>
<div id="header">
    <div class="logo">서울시 지방세 과세관리시스템</div>
    <div class="user-info">
        <sec:authorize access="isAuthenticated()">
            <sec:authentication property="principal.userNm" var="userNm"/>
            <span><strong>${userNm}</strong>님 환영합니다</span>
            &nbsp;|&nbsp;
            <a href="${pageContext.request.contextPath}/logout.do">로그아웃</a>
        </sec:authorize>
    </div>
</div>
<div id="gnb">
    <ul>
        <li><a href="${pageContext.request.contextPath}/main.do">메인</a></li>
        <li><a href="${pageContext.request.contextPath}/board/boardList.do">공지사항</a></li>
        <li><a href="${pageContext.request.contextPath}/tax/taxLdgList.do">과세대장</a></li>
    </ul>
</div>
<div id="content-wrap">
