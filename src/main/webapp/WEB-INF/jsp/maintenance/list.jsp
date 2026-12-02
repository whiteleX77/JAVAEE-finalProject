<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>维保记录 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="drones"/>
<c:set var="tab" value="maintenance"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>机队</h1>
        <span class="count num">${page.total} 条维保记录</span>
        <div class="actions"><a class="btn" href="${ctx}/maintenance/new${empty droneId ? '' : '?droneId='}${droneId}">登记维保</a></div>
    </div>
    <%@ include file="../common/fleettabs.jspf" %>

    <form class="filters" method="get" action="${ctx}/maintenance">
        <label class="field">
            <span>无人机</span>
            <select name="droneId">
                <option value="">全部无人机</option>
                <c:forEach items="${drones}" var="d">
                    <option value="${d.id}" ${d.id == droneId ? 'selected' : ''}><c:out value="${d.code}"/></option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>类型</span>
            <select name="type">
                <option value="">全部类型</option>
                <c:forEach items="${types}" var="x">
                    <option value="${x}" ${x == type ? 'selected' : ''}>${x}</option>
                </c:forEach>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/maintenance">清空条件</a>
    </form>

    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>

    <div class="strips">
        <div class="strip mtstrip cap">
            <span class="band"></span><span>日期</span><span>无人机</span><span>类型</span><span>内容</span>
            <span>费用</span><span></span>
        </div>
        <c:forEach items="${page.list}" var="m">
            <div class="strip mtstrip ${m.type == '维修' ? 'repair' : ''}">
                <span class="band"></span>
                <span class="num"><fmt:formatDate value="${m.doneOn}" pattern="yyyy-MM-dd"/></span>
                <span class="code"><c:out value="${m.droneCode}"/></span>
                <span>${m.type}</span>
                <span><c:out value="${m.content}"/><span class="sub">登记人 <c:out value="${m.userName}"/></span></span>
                <span class="num"><fmt:formatNumber value="${m.cost}" pattern="#,##0.00"/> 元</span>
                <span class="ops">
                    <a href="${ctx}/maintenance/${m.id}/edit">编辑</a>
                    <c:if test="${sessionScope.user.admin}">
                        <form method="post" action="${ctx}/maintenance/${m.id}/delete"
                              onsubmit="return confirm('删除这条维保记录？')">
                            <button class="link-btn danger" type="submit">删除</button>
                        </form>
                    </c:if>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的维保记录。</div></c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="href" value="/maintenance">
                    <c:param name="droneId" value="${droneId}"/>
                    <c:param name="type" value="${type}"/>
                    <c:param name="page" value="${n}"/>
                </c:url>
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${href}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">第 ${page.pageNum} 页，共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
