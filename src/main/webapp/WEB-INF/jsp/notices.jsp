<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>通知 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="notices"/>
<%@ include file="common/nav.jspf" %>
<main class="page narrow">
    <div class="head">
        <h1>通知</h1>
        <span class="count num">${unread} 条未读</span>
        <c:if test="${unread > 0}">
            <div class="actions">
                <form method="post" action="${ctx}/notices/read">
                    <button class="btn ghost" type="submit">全部标为已读</button>
                </form>
            </div>
        </c:if>
    </div>
    <div class="strips">
        <c:forEach items="${list}" var="n">
            <div class="strip nstrip go ${n.isRead ? 'read' : ''}">
                <span class="band"></span>
                <span class="num"><fmt:formatDate value="${n.createdAt}" pattern="MM-dd HH:mm"/></span>
                <span><c:out value="${n.text}"/></span>
                <span>
                    <c:if test="${not empty n.link}">
                        <form method="post" action="${ctx}/notices/read">
                            <input type="hidden" name="id" value="${n.id}">
                            <input type="hidden" name="to" value="${fn:escapeXml(n.link)}">
                            <button class="link-btn go-link" type="submit">查看</button>
                        </form>
                    </c:if>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty list}"><div class="empty">还没有通知。</div></c:if>
    </div>
</main>
</body>
</html>
