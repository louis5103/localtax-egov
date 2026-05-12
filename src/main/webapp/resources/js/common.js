/* 공통 JavaScript */

// CSRF 토큰 (Spring Security Ajax 요청용)
var CSRF_TOKEN  = document.querySelector("meta[name='_csrf']")?.content;
var CSRF_HEADER = document.querySelector("meta[name='_csrf_header']")?.content;

// fetch 기반 Ajax 유틸 (CSRF 헤더 자동 첨부)
function ajaxGet(url, params) {
    var query = params ? "?" + new URLSearchParams(params).toString() : "";
    return fetch(url + query, {
        method: "GET",
        headers: { "Accept": "application/json;charset=UTF-8" }
    }).then(function(res) { return res.json(); });
}

function ajaxPost(url, data) {
    var headers = {
        "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
        "X-Requested-With": "XMLHttpRequest"
    };
    if (CSRF_HEADER && CSRF_TOKEN) headers[CSRF_HEADER] = CSRF_TOKEN;

    return fetch(url, {
        method: "POST",
        headers: headers,
        body: new URLSearchParams(data).toString()
    }).then(function(res) { return res.json(); });
}

// flash 메시지 자동 표시 후 소멸
document.addEventListener("DOMContentLoaded", function() {
    var alerts = document.querySelectorAll(".alert");
    alerts.forEach(function(el) {
        setTimeout(function() { el.style.opacity = "0"; el.style.transition = "opacity 1s"; }, 3000);
    });
});
