<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib prefix="ui"  uri="http://egovframework.gov/ctl/ui"%>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">과세대장 목록</h2>

    <form id="searchForm" action="${pageContext.request.contextPath}/tax/taxLdgList.do" method="get">
        <div class="search-box">
            <select name="searchCondition" class="form-control" style="width:120px">
                <option value="01" <c:if test="${searchVO.searchCondition=='01'}">selected</c:if>>과세번호</option>
                <option value="02" <c:if test="${searchVO.searchCondition=='02'}">selected</c:if>>납세자명</option>
                <option value="03" <c:if test="${searchVO.searchCondition=='03'}">selected</c:if>>납세자번호</option>
            </select>
            <input type="text" name="searchKeyword" value="${searchVO.searchKeyword}"
                   placeholder="검색어" class="form-control" style="width:200px"/>
            <input type="text" name="searchTaxYr" value="${searchVO.searchTaxYr}"
                   placeholder="과세연도 (예:2024)" class="form-control" style="width:150px" maxlength="4"/>
            <button type="submit" class="btn btn-search">검색</button>
            <a href="${pageContext.request.contextPath}/tax/taxLdgRegist.do" class="btn btn-primary">과세 등록</a>
        </div>
    </form>

    <c:if test="${not empty alertMsg}">
        <div class="alert alert-success">${alertMsg}</div>
    </c:if>

    <table class="list-table">
        <colgroup>
            <col style="width:12%"/><col style="width:10%"/><col style="width:15%"/>
            <col style="width:8%"/><col style="width:8%"/><col style="width:13%"/>
            <col style="width:10%"/><col style="width:10%"/><col style="width:14%"/>
        </colgroup>
        <thead>
            <tr>
                <th>과세대장번호</th><th>납세자번호</th><th>납세자명</th>
                <th>세목</th><th>과세연도</th><th>부과세액</th>
                <th>납부기한</th><th>처리상태</th><th>등록일</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${empty resultList}">
                    <tr><td colspan="9" class="no-data">조회된 과세대장이 없습니다.</td></tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="tax" items="${resultList}">
                        <tr>
                            <td>
                                <a href="${pageContext.request.contextPath}/tax/taxLdgDetail.do?taxLdgNo=${tax.taxLdgNo}">
                                    ${tax.taxLdgNo}
                                </a>
                            </td>
                            <td>${tax.txprNo}</td>
                            <td>${tax.txprNm}</td>
                            <td>${tax.taxItemNm}</td>
                            <td>${tax.taxYr}</td>
                            <td class="num"><fmt:formatNumber value="${tax.assmTaxAmt}" pattern="#,###"/>원</td>
                            <td>${tax.dueDt}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${tax.procStatCd == '02'}"><span class="badge badge-success">${tax.procStatNm}</span></c:when>
                                    <c:when test="${tax.procStatCd == '04'}"><span class="badge badge-danger">${tax.procStatNm}</span></c:when>
                                    <c:otherwise><span class="badge">${tax.procStatNm}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>${fn:substring(tax.regDt,0,10)}</td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>

    <div class="paging">
        <ui:pagination paginationInfo="${paginationInfo}" type="default" jsFunction="fn_page"/>
    </div>
    <p class="total-cnt">총 <strong>${resultCnt}</strong>건</p>
</div>

<script>
function fn_page(pageIndex) {
    var form = document.getElementById("searchForm");
    var inp = document.createElement("input");
    inp.type = "hidden"; inp.name = "pageIndex"; inp.value = pageIndex;
    form.appendChild(inp);
    form.submit();
}
</script>

<jsp:include page="../common/layout/bottom.jsp"/>
