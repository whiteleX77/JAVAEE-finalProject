<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>告警 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="alerts"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>告警</h1>
        <span class="count num">${page.total} 条</span>
    </div>
    <form class="filters" method="get" action="${ctx}/alerts">
        <label class="field">
            <span>类型</span>
            <select name="type">
                <option value="">全部类型</option>
                <option value="NO_FLY" ${type == 'NO_FLY' ? 'selected' : ''}>闯入禁飞区</option>
                <option value="DEVIATION" ${type == 'DEVIATION' ? 'selected' : ''}>偏航</option>
                <option value="LOW_BATTERY" ${type == 'LOW_BATTERY' ? 'selected' : ''}>低电量</option>
                <option value="WIND" ${type == 'WIND' ? 'selected' : ''}>大风</option>
                <option value="LINK" ${type == 'LINK' ? 'selected' : ''}>通信中断</option>
            </select>
        </label>
        <label class="field">
            <span>级别</span>
            <select name="level">
                <option value="">全部级别</option>
                <option value="DANGER" ${level == 'DANGER' ? 'selected' : ''}>严重</option>
                <option value="WARN" ${level == 'WARN' ? 'selected' : ''}>一般</option>
            </select>
        </label>
        <label class="field">
            <span>状态</span>
            <select name="status">
                <option value="">全部</option>
                <option value="OPEN" ${status == 'OPEN' ? 'selected' : ''}>未处理</option>
                <option value="CLOSED" ${status == 'CLOSED' ? 'selected' : ''}>已处理</option>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/alerts">清空条件</a>
    </form>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="strips">
        <c:forEach items="${page.list}" var="a">
            <div class="strip astrip lv-${a.level} ${a.status == 'CLOSED' ? 'closed' : ''}">
                <span class="band"></span>
                <span class="num"><fmt:formatDate value="${a.createdAt}" pattern="MM-dd HH:mm:ss"/></span>
                <span><strong>${a.typeName}</strong><span class="sub">${a.levelName}</span></span>
                <span><c:out value="${a.message}"/>
                    <span class="sub"><c:if test="${not empty a.missionId}"><a href="${ctx}/missions/${a.missionId}">${a.missionCode}</a></c:if></span>
                </span>
                <span>
                    <c:choose>
                        <c:when test="${a.status == 'CLOSED'}">
                            <span class="muted"><c:out value="${a.handlerName}"/> 已处理：<c:out value="${a.note}"/></span>
                        </c:when>
                        <c:otherwise>
                            <form class="close-form" method="post" action="${ctx}/alerts/${a.id}/close">
                                <input type="text" name="note" placeholder="处理说明，如：已返航检查" required
                                       maxlength="255" aria-label="处理说明">
                                <button class="btn ghost" type="submit">处理</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的告警。</div></c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="u" value="/alerts">
                    <c:param name="type" value="${type}"/>
                    <c:param name="level" value="${level}"/>
                    <c:param name="status" value="${status}"/>
                    <c:param name="page" value="${n}"/>
                </c:url>
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${u}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">第 ${page.pageNum} 页，共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
