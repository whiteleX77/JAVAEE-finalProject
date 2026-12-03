<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>我的上报 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myreports"/>
<%@ include file="../common/nav.jspf" %>
<main class="page narrow">
    <div class="head">
        <h1>我的上报</h1>
        <span class="count num">${fn:length(list)} 条</span>
        <div class="actions"><a class="btn" href="${ctx}/me/reports/new">上报问题</a></div>
    </div>
    <div class="strips">
        <c:forEach items="${list}" var="f">
            <div class="strip fstrip go fs-${f.status}">
                <span class="band"></span>
                <span><a class="go-link" href="${ctx}/me/reports/${f.id}"><strong>${f.category}</strong></a><c:if test="${f.urgent}"><span
                        class="tag-urgent">紧急</span></c:if>
                    <span class="sub"><c:out value="${f.description}"/></span></span>
                <span>${f.dept}<span class="sub num"><fmt:formatDate value="${f.createdAt}" pattern="MM-dd HH:mm"/></span></span>
                <span class="state">${f.statusName}</span>
            </div>
        </c:forEach>
        <c:if test="${empty list}"><div class="empty">还没有上报过问题。</div></c:if>
    </div>
</main>
</body>
</html>
