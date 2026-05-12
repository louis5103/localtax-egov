<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>로그인 - 서울시 지방세 과세관리시스템</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
</head>
<body class="login-page">
<div class="login-wrap">
    <div class="login-box">
        <h1 class="login-title">서울시 지방세 과세관리시스템</h1>

        <c:if test="${not empty errorMsg}">
            <div class="alert alert-error">${errorMsg}</div>
        </c:if>
        <c:if test="${not empty logoutMsg}">
            <div class="alert alert-info">${logoutMsg}</div>
        </c:if>

        <!--
            Spring Security 폼 로그인:
            action = context-security.xml의 login-processing-url="/login_proc.do"
            name  = username-parameter="userId", password-parameter="password"
            CSRF  = Spring Security가 자동으로 검증 (hidden 필드 삽입 필요)
        -->
        <form action="${pageContext.request.contextPath}/login_proc.do" method="post" class="login-form">
            <!-- CSRF 토큰 (Spring Security 필수) -->
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

            <div class="form-group">
                <label for="userId">아이디</label>
                <input type="text" id="userId" name="userId"
                       placeholder="아이디를 입력하세요" required autofocus
                       class="form-control"/>
            </div>
            <div class="form-group">
                <label for="password">비밀번호</label>
                <input type="password" id="password" name="password"
                       placeholder="비밀번호를 입력하세요" required
                       class="form-control"/>
            </div>
            <button type="submit" class="btn btn-primary btn-block">로그인</button>
        </form>

        <div class="login-hint">
            <small>테스트 계정: admin / admin1234 &nbsp;|&nbsp; testuser / user1234</small>
        </div>
    </div>
</div>
</body>
</html>
