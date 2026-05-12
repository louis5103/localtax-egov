<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">과세대장 수정</h2>

    <form action="${pageContext.request.contextPath}/tax/taxLdgUpdateProc.do" method="post" id="updateForm">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <%-- PK: 수정 대상 식별 --%>
        <input type="hidden" name="taxLdgNo" value="${taxLdgVO.taxLdgNo}"/>

        <table class="form-table">
            <tr>
                <th>과세대장번호</th>
                <td><strong>${taxLdgVO.taxLdgNo}</strong></td>
                <th>처리상태</th>
                <td>${taxLdgVO.procStatNm}</td>
            </tr>
            <tr>
                <th>납세자번호</th>
                <td><input type="text" name="txprNo" value="${taxLdgVO.txprNo}"
                           class="form-control" maxlength="20"/></td>
                <th>납세자명 <span class="required">*</span></th>
                <td><input type="text" name="txprNm" value="${taxLdgVO.txprNm}"
                           class="form-control" required maxlength="100"/></td>
            </tr>
            <tr>
                <th>주소</th>
                <td colspan="3">
                    <input type="text" name="txprAddr" value="${taxLdgVO.txprAddr}"
                           class="form-control" maxlength="300"/>
                </td>
            </tr>
            <tr>
                <th>연락처</th>
                <td><input type="text" name="txprTelno" value="${taxLdgVO.txprTelno}"
                           class="form-control" maxlength="20"/></td>
                <th>세목 <span class="required">*</span></th>
                <td>
                    <select name="taxItemCd" class="form-control" required>
                        <option value="">선택</option>
                        <option value="01" <c:if test="${taxLdgVO.taxItemCd == '01'}">selected</c:if>>재산세</option>
                        <option value="02" <c:if test="${taxLdgVO.taxItemCd == '02'}">selected</c:if>>자동차세</option>
                        <option value="03" <c:if test="${taxLdgVO.taxItemCd == '03'}">selected</c:if>>주민세</option>
                        <option value="04" <c:if test="${taxLdgVO.taxItemCd == '04'}">selected</c:if>>취득세</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th>과세연도 <span class="required">*</span></th>
                <td><input type="text" name="taxYr" value="${taxLdgVO.taxYr}"
                           class="form-control" required maxlength="4"/></td>
                <th>과세기</th>
                <td>
                    <select name="taxTermCd" class="form-control">
                        <option value="01" <c:if test="${taxLdgVO.taxTermCd == '01'}">selected</c:if>>1기</option>
                        <option value="02" <c:if test="${taxLdgVO.taxTermCd == '02'}">selected</c:if>>2기</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th>과세표준액 <span class="required">*</span></th>
                <td><input type="number" name="taxStdAmt" id="taxStdAmt"
                           value="${taxLdgVO.taxStdAmt}" class="form-control" required
                           min="0" onchange="calcAmt()"/></td>
                <th>세율 <span class="required">*</span></th>
                <td><input type="number" name="taxRate" id="taxRate"
                           value="${taxLdgVO.taxRate}" class="form-control" required
                           step="0.001" min="0" max="1" onchange="calcAmt()"/></td>
            </tr>
            <tr>
                <th>감면액</th>
                <td><input type="number" name="rdctAmt" id="rdctAmt"
                           value="${taxLdgVO.rdctAmt}" class="form-control"
                           min="0" onchange="calcAmt()"/></td>
                <th>부과세액 (자동계산)</th>
                <td>
                    <input type="number" name="assmTaxAmt" id="assmTaxAmt"
                           value="${taxLdgVO.assmTaxAmt}" class="form-control"
                           readonly style="background:#f5f5f5"/>
                    <input type="hidden" name="calcTaxAmt" id="calcTaxAmt"
                           value="${taxLdgVO.calcTaxAmt}"/>
                </td>
            </tr>
            <tr>
                <th>납부기한</th>
                <td><input type="date" name="dueDt" value="${taxLdgVO.dueDt}"
                           class="form-control"/></td>
                <th></th><td></td>
            </tr>
        </table>

        <div class="btn-area">
            <button type="button" class="btn btn-secondary" onclick="calcAmt()">세액 재계산</button>
            <button type="submit" class="btn btn-primary">저장</button>
            <a href="${pageContext.request.contextPath}/tax/taxLdgDetail.do?taxLdgNo=${taxLdgVO.taxLdgNo}"
               class="btn">취소</a>
        </div>
    </form>
</div>

<script>
function calcAmt() {
    var stdAmt  = parseFloat(document.getElementById("taxStdAmt").value) || 0;
    var rate    = parseFloat(document.getElementById("taxRate").value)    || 0;
    var rdctAmt = parseFloat(document.getElementById("rdctAmt").value)   || 0;

    var calcAmt = Math.floor(stdAmt * rate);
    var assmAmt = Math.max(0, calcAmt - rdctAmt);

    document.getElementById("calcTaxAmt").value  = calcAmt;
    document.getElementById("assmTaxAmt").value  = assmAmt;
}
</script>

<jsp:include page="../common/layout/bottom.jsp"/>
