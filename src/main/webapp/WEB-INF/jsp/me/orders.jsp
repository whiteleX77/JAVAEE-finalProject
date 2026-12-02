<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>配送记录 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myorders"/>
<%@ include file="../common/nav.jspf" %>
<main class="page narrow">
    <div class="head">
        <h1>配送记录</h1>
        <span class="count num">${fn:length(list)} 张</span>
        <div class="actions"><a class="btn" href="${ctx}/me/orders/new">申请配送</a></div>
    </div>
    <div class="strips">
        <c:forEach items="${list}" var="o">
            <%@ include file="ostrip.jspf" %>
        </c:forEach>
        <c:if test="${empty list}"><div class="empty">还没有申请过配送。</div></c:if>
    </div>
</main>
</body>
</html>
