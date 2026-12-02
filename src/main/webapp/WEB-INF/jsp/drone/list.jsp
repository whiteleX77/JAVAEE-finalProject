<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>机队 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="drones"/>
<c:set var="tab" value="drones"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>机队</h1>
        <span class="count num">${page.total} 架</span>
        <c:if test="${sessionScope.user.admin}">
            <div class="actions"><a class="btn" href="${ctx}/drones/new">登记无人机</a></div>
        </c:if>
    </div>
    <%@ include file="../common/fleettabs.jspf" %>

    <form class="filters" method="get" action="${ctx}/drones">
        <label class="field">
            <span>编号或序列号</span>
            <input type="text" name="kw" value="${fn:escapeXml(kw)}" placeholder="如 UAV-03">
        </label>
        <label class="field">
            <span>机型</span>
            <select name="modelId">
                <option value="">全部机型</option>
                <c:forEach items="${models}" var="m">
                    <option value="${m.id}" ${m.id == modelId ? 'selected' : ''}>${m.name}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>状态</span>
            <select name="status">
                <option value="">全部状态</option>
                <option value="IDLE" ${status == 'IDLE' ? 'selected' : ''}>空闲</option>
                <option value="FLYING" ${status == 'FLYING' ? 'selected' : ''}>执行中</option>
                <option value="MAINTAIN" ${status == 'MAINTAIN' ? 'selected' : ''}>维护</option>
                <option value="RETIRED" ${status == 'RETIRED' ? 'selected' : ''}>退役</option>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/drones">清空条件</a>
    </form>

    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="strips">
        <div class="strip cap">
            <span class="band"></span><span>编号</span><span>机型</span><span>序列号</span><span>状态</span>
            <span>电池循环</span><span>累计飞行</span><span>备注</span><span></span>
        </div>
        <c:forEach items="${page.list}" var="d">
            <div class="strip st-${d.status}">
                <span class="band"></span>
                <span class="code"><c:out value="${d.code}"/><c:if test="${d.device}"><span
                        class="sub">机载设备上报</span></c:if><span class="sub">${d.dutiesName}</span></span>
                <span class="model">
                    <img src="${ctx}${d.image}" alt="">
                    <span>${d.model.name}<br><span class="muted num">续航 ${d.model.maxFlightMin} min</span></span>
                </span>
                <span class="num muted"><c:out value="${d.sn}"/></span>
                <span class="state">${d.statusName}</span>
                <span class="num">${d.batteryCycles} 次</span>
                <span class="num"><fmt:formatNumber value="${d.flightMinutes / 60}" minFractionDigits="1"
                                                    maxFractionDigits="1"/> h</span>
                <span class="muted"><c:out value="${d.remark}"/></span>
                <span class="ops">
                    <a href="${ctx}/maintenance?droneId=${d.id}">维保</a>
                    <c:if test="${sessionScope.user.admin}">
                        <a href="${ctx}/drones/${d.id}/edit">编辑</a>
                        <form method="post" action="${ctx}/drones/${d.id}/delete"
                              onsubmit="return confirm('删除 ${fn:escapeXml(d.code)}？删除后不能恢复。')">
                            <button class="link-btn danger" type="submit">删除</button>
                        </form>
                    </c:if>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}">
            <div class="empty">没有符合条件的无人机，换个条件再查。</div>
        </c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="u" value="/drones">
                    <c:param name="kw" value="${kw}"/>
                    <c:param name="modelId" value="${modelId}"/>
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
