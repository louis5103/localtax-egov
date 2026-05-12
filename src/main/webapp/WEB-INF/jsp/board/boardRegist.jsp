<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">공지사항 등록</h2>

    <form action="${pageContext.request.contextPath}/board/boardRegistProc.do" method="post" id="registForm">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" name="bbsId" value="NOTICE"/>

        <table class="form-table">
            <tr>
                <th><label for="nttSj">제목 <span class="required">*</span></label></th>
                <td><input type="text" id="nttSj" name="nttSj" class="form-control" required maxlength="200"/></td>
            </tr>
            <tr>
                <th><label for="ntcAt">공지여부</label></th>
                <td>
                    <select id="ntcAt" name="ntcAt" class="form-control">
                        <option value="N">일반</option>
                        <option value="Y">공지</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th><label for="nttCn">내용</label></th>
                <td><textarea id="nttCn" name="nttCn" rows="10" class="form-control"></textarea></td>
            </tr>
        </table>

        <div class="btn-area">
            <button type="submit" class="btn btn-primary">저장</button>
            <a href="${pageContext.request.contextPath}/board/boardList.do" class="btn">취소</a>
        </div>
    </form>
</div>

<jsp:include page="../common/layout/bottom.jsp"/>
