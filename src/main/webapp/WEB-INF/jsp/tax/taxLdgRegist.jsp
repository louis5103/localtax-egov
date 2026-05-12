<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../common/layout/top.jsp"/>

<div class="content">
    <h2 class="page-title">과세대장 등록</h2>

    <form action="${pageContext.request.contextPath}/tax/taxLdgRegistProc.do" method="post" id="registForm">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

        <table class="form-table">
            <tr>
                <th>납세자번호</th>
                <td><input type="text" name="txprNo" class="form-control" maxlength="20"/></td>
                <th>납세자명 <span class="required">*</span></th>
                <td><input type="text" name="txprNm" class="form-control" required maxlength="100"/></td>
            </tr>
            <tr>
                <th>주소</th>
                <td colspan="3"><input type="text" name="txprAddr" class="form-control" maxlength="300"/></td>
            </tr>
            <tr>
                <th>연락처</th>
                <td><input type="text" name="txprTelno" class="form-control" maxlength="20" placeholder="02-0000-0000"/></td>
                <th>세목 <span class="required">*</span></th>
                <td>
                    <%-- 공통코드 API로 동적 로딩 (/code/selectDetailCodeList.do?codeId=TAX_ITEM) --%>
                    <select name="taxItemCd" id="taxItemCd" class="form-control" required>
                        <option value="">선택</option>
                        <option value="01">재산세</option>
                        <option value="02">자동차세</option>
                        <option value="03">주민세</option>
                        <option value="04">취득세</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th>과세연도 <span class="required">*</span></th>
                <td><input type="text" name="taxYr" class="form-control" required maxlength="4" placeholder="2024"/></td>
                <th>과세기</th>
                <td>
                    <select name="taxTermCd" class="form-control">
                        <option value="01">1기</option>
                        <option value="02">2기</option>
                    </select>
                </td>
            </tr>
            <tr>
                <th>과세표준액 <span class="required">*</span></th>
                <td><input type="number" name="taxStdAmt" id="taxStdAmt" class="form-control" required min="0" onchange="calcAmt()"/></td>
                <th>세율 <span class="required">*</span></th>
                <td>
                    <input type="number" name="taxRate" id="taxRate" class="form-control" required
                           step="0.001" min="0" max="1" placeholder="0.010 (1%)" onchange="calcAmt()"/>
                </td>
            </tr>
            <tr>
                <th>감면액</th>
                <td><input type="number" name="rdctAmt" id="rdctAmt" class="form-control" value="0" min="0" onchange="calcAmt()"/></td>
                <th>부과세액 (자동계산)</th>
                <td>
                    <input type="number" name="assmTaxAmt" id="assmTaxAmt" class="form-control" readonly style="background:#f5f5f5"/>
                    <input type="hidden" name="calcTaxAmt" id="calcTaxAmt"/>
                </td>
            </tr>
            <tr>
                <th>납부기한</th>
                <td><input type="date" name="dueDt" class="form-control"/></td>
                <th></th><td></td>
            </tr>
        </table>

        <div class="btn-area">
            <button type="button" class="btn btn-secondary" onclick="calcAmt()">세액 계산</button>
            <button type="submit" class="btn btn-primary" onclick="return validateForm()">저장</button>
            <a href="${pageContext.request.contextPath}/tax/taxLdgList.do" class="btn">취소</a>
        </div>
    </form>
</div>

<script>
/**
 * 세액 자동 계산
 * 서버 API (/tax/taxCalcAmt.do) 호출 또는 클라이언트 계산
 * 여기서는 클라이언트에서 직접 계산 (간단한 로직)
 */
function calcAmt() {
    var stdAmt  = parseFloat(document.getElementById("taxStdAmt").value) || 0;
    var rate    = parseFloat(document.getElementById("taxRate").value)    || 0;
    var rdctAmt = parseFloat(document.getElementById("rdctAmt").value)   || 0;

    var calcAmt  = Math.floor(stdAmt * rate);
    var assmAmt  = Math.max(0, calcAmt - rdctAmt);

    document.getElementById("calcTaxAmt").value  = calcAmt;
    document.getElementById("assmTaxAmt").value  = assmAmt;
}

function validateForm() {
    var assmAmt = document.getElementById("assmTaxAmt").value;
    if (!assmAmt) {
        alert("세액 계산 버튼을 먼저 클릭해주세요.");
        return false;
    }
    return true;
}
</script>

<jsp:include page="../common/layout/bottom.jsp"/>
