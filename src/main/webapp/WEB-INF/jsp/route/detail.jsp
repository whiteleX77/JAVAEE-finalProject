<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title><c:out value="${route.name}"/> | 无人机巡检调度台</title>
</head>
<body>
<c:set var="nav" value="routes"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/routes">返回航线列表</a>
    <div class="head">
        <h1><c:out value="${route.name}"/></h1>
        <span class="count">${route.purpose}</span>
        <div class="actions">
            <a class="btn ghost" href="${ctx}/routes/${route.id}/edit">编辑航线</a>
        </div>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="航线图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <polyline class="route-casing" points="${route.svgPoints}"/>
                <polyline class="route-line" points="${route.svgPoints}"/>
                <c:forEach items="${route.waypoints}" var="w" varStatus="s">
                    <g class="wp ${s.first ? 'first' : ''}" transform="translate(${w.x} ${w.y})">
                        <circle r="15"/>
                        <text text-anchor="middle" y="5">${w.seq}</text>
                    </g>
                </c:forEach>
            </svg>
        </div>
        <div class="plate">
            <div class="readouts num" style="margin-top: 0">
                <div><span>航线长度</span><b>${route.length}</b><small>m</small></div>
                <div><span>飞行高度</span><b>${route.altitude}</b><small>m</small></div>
                <div><span>预计用时</span><b>${route.minutes}</b><small>分钟</small></div>
            </div>
            <dl class="kv" style="margin-top: 18px">
                <dt>巡航速度</dt><dd class="num">${route.speed} m/s</dd>
                <dt>规划人</dt><dd><c:out value="${route.userName}"/></dd>
                <dt>规划时间</dt><dd class="num"><fmt:formatDate value="${route.createdAt}" pattern="yyyy-MM-dd HH:mm"/></dd>
            </dl>
            <h2 style="font-size: 1.07rem; margin: 22px 0 6px">航点</h2>
            <table class="table">
                <thead><tr><th>序号</th><th>经度</th><th>纬度</th></tr></thead>
                <tbody>
                <c:forEach items="${route.waypoints}" var="w">
                    <tr><td>${w.seq}</td><td>${w.lng}</td><td>${w.lat}</td></tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</main>
</body>
</html>
