<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">과세대장 상세</h2>

    <table class="detail-table">
        <tr>
            <th>과세대장번호</th><td>${result.taxLdgNo}</td>
            <th>처리상태</th><td>${result.procStatNm}</td>
        </tr>
        <tr>
            <th>납세자번호</th><td>${result.txprNo}</td>
            <th>납세자명</th><td>${result.txprNm}</td>
        </tr>
        <tr>
            <th>주소</th><td colspan="3">${result.txprAddr}</td>
        </tr>
        <tr>
            <th>연락처</th><td>${result.txprTelno}</td>
            <th>세목</th><td>${result.taxItemNm}</td>
        </tr>
        <tr>
            <th>과세연도</th><td>${result.taxYr}</td>
            <th>과세기</th><td>${result.taxTermCd}기</td>
        </tr>
        <tr>
            <th>과세표준액</th>
            <td><fmt:formatNumber value="${result.taxStdAmt}" pattern="#,###"/>원</td>
            <th>세율</th>
            <td><fmt:formatNumber value="${result.taxRate * 100}" pattern="#,##0.000"/>%</td>
        </tr>
        <tr>
            <th>산출세액</th>
            <td><fmt:formatNumber value="${result.calcTaxAmt}" pattern="#,###"/>원</td>
            <th>감면액</th>
            <td><fmt:formatNumber value="${result.rdctAmt}" pattern="#,###"/>원</td>
        </tr>
        <tr>
            <th class="highlight">부과세액</th>
            <td class="highlight num" colspan="3">
                <strong><fmt:formatNumber value="${result.assmTaxAmt}" pattern="#,###"/>원</strong>
            </td>
        </tr>
        <tr>
            <th>납부기한</th><td>${result.dueDt}</td>
            <th>등록일시</th><td>${result.regDt}</td>
        </tr>
    </table>

    <div class="btn-area">
        <a href="${pageContext.request.contextPath}/tax/taxLdgList.do" class="btn">목록</a>

        <%-- 납부완료(02) 상태가 아닐 때만 수정/삭제 가능 --%>
        <c:if test="${result.procStatCd != '02'}">
            <%-- [수정] taxLdgUpdate.do 로 연결 (기존 taxLdgRegist.do 오류 수정) --%>
            <a href="${pageContext.request.contextPath}/tax/taxLdgUpdate.do?taxLdgNo=${result.taxLdgNo}"
               class="btn btn-primary">수정</a>

            <form action="${pageContext.request.contextPath}/tax/taxLdgDeleteProc.do"
                  method="post" style="display:inline">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <input type="hidden" name="taxLdgNo" value="${result.taxLdgNo}"/>
                <button type="submit" class="btn btn-danger"
                        onclick="return confirm('취소처리 하시겠습니까?')">취소처리</button>
            </form>
        </c:if>
    </div>
</div>

<jsp:include page="../common/layout/bottom.jsp"/>
