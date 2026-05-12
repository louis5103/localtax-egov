<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">공지사항 수정</h2>

    <form action="${pageContext.request.contextPath}/board/boardUpdateProc.do" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" name="nttNo" value="${result.nttNo}"/>
        <input type="hidden" name="bbsId" value="${result.bbsId}"/>

        <table class="form-table">
            <tr>
                <th>제목 <span class="required">*</span></th>
                <td><input type="text" name="nttSj" value="${result.nttSj}" class="form-control" required/></td>
            </tr>
            <tr>
                <th>공지여부</th>
                <td>
                    <select name="ntcAt" class="form-control">
                        <option value="N" <c:if test="${result.ntcAt == 'N'}">selected</c:if>>일반</option>
                        <option value="Y" <c:if test="${result.ntcAt == 'Y'}">selected</c:if>>공지</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th>내용</th>
                <td><textarea name="nttCn" rows="10" class="form-control">${result.nttCn}</textarea></td>
            </tr>
        </table>

        <div class="btn-area">
            <button type="submit" class="btn btn-primary">저장</button>
            <a href="${pageContext.request.contextPath}/board/boardDetail.do?nttNo=${result.nttNo}&bbsId=${result.bbsId}" class="btn">취소</a>
        </div>
    </form>
</div>

<jsp:include page="../common/layout/bottom.jsp"/>
