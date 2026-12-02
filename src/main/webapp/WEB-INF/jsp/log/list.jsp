<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>操作日志 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="logs"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>操作日志</h1>
        <span class="count num">${page.total} 条</span>
    </div>

    <form class="filters" method="get" action="${ctx}/logs">
        <label class="field">
            <span>账号</span>
            <input type="text" name="username" value="${fn:escapeXml(username)}">
        </label>
        <label class="field">
            <span>操作</span>
            <input type="text" name="action" value="${fn:escapeXml(action)}" placeholder="如 派发">
        </label>
        <label class="field">
            <span>结果</span>
            <select name="ok">
                <option value="">全部</option>
                <option value="true" ${ok == true ? 'selected' : ''}>成功</option>
                <option value="false" ${ok != null && !ok ? 'selected' : ''}>失败</option>
            </select>
        </label>
        <label class="field">
            <span>从</span>
            <input type="date" name="from" value="${from}">
        </label>
        <label class="field">
            <span>到</span>
            <input type="date" name="to" value="${to}">
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/logs">清空条件</a>
    </form>

    <div class="plate flat">
        <table class="table logs">
            <thead>
            <tr><th>时间</th><th>账号</th><th>操作</th><th>请求</th><th>IP</th><th>耗时</th><th>结果</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="l">
                <tr class="${l.ok ? '' : 'bad'}">
                    <td class="num"><fmt:formatDate value="${l.createdAt}" pattern="MM-dd HH:mm:ss"/></td>
                    <td><c:out value="${empty l.username ? '未知' : l.username}"/></td>
                    <td>${l.action}</td>
                    <td class="num muted"><c:out value="${l.uri}"/></td>
                    <td class="num muted"><c:out value="${l.ip}"/></td>
                    <td class="num">${l.costMs} ms</td>
                    <td>${l.ok ? '成功' : '失败'}<c:if test="${not l.ok}"><span class="sub"><c:out
                            value="${l.error}"/></span></c:if></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的日志。</div></c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:url var="first" value="/logs">
                <c:param name="username" value="${username}"/>
                <c:param name="action" value="${action}"/>
                <c:param name="ok" value="${ok}"/>
                <c:param name="from" value="${from}"/>
                <c:param name="to" value="${to}"/>
            </c:url>
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${first}&page=${n}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">第 ${page.pageNum} 页，共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
