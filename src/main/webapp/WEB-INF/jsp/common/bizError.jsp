<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="layout/top.jsp"/>
<div class="content">
    <h2 class="page-title error-title">업무 처리 오류</h2>
    <div class="error-box">
        <p class="error-code">오류코드: ${errorCode}</p>
        <p class="error-msg">${errorMsg}</p>
        <p class="error-uri">요청 URI: ${requestUri}</p>
        <a href="javascript:history.back();" class="btn btn-primary">이전 화면으로</a>
    </div>
</div>
<jsp:include page="layout/bottom.jsp"/>
