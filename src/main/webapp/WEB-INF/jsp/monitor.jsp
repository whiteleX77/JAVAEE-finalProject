<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>实时监控 | 无人机巡检调度台</title>
</head>
<body data-ctx="${ctx}">
<c:set var="nav" value="monitor"/>
<%@ include file="common/nav.jspf" %>
<main class="monitor">
    <section class="live">
        <figure>
            <svg id="live" viewBox="-44 -44 1776 1256" role="img" aria-label="实时飞行地图">
                <clipPath id="sheet">
                    <rect width="1720" height="1200"/>
                </clipPath>
                <g clip-path="url(#sheet)">
                    <%@ include file="common/mapdefs.jspf" %>
                    <%@ include file="common/zones.jspf" %>
                    <g id="pads"></g>
                    <g id="routes"></g>
                    <g id="trails"></g>
                    <g id="craft"></g>
                    <g id="pings"></g>
                </g>
                <%@ include file="common/graticule.jspf" %>
            </svg>
            <figcaption class="legend">
                <span><i class="lz"></i>禁飞区 ${fn:length(zones)} 处</span>
                <span><i class="lg-route"></i>计划航线</span>
                <span><i class="lg-trail"></i>实际轨迹</span>
                <span><i class="lg-craft"></i>执行中</span>
                <span><i class="lg-craft back"></i>返航中</span>
                <span><i class="lg-pad"></i>起降点</span>
            </figcaption>
        </figure>
        <c:if test="${not empty msg}"><div class="flash toast"><c:out value="${msg}"/></div></c:if>
    </section>
    <aside class="side">
        <header class="side-head">
            <div class="clock num" id="clock">--:--:--</div>
            <div class="muted"><span class="num" id="date"></span> 北京时间，<span id="link">每秒刷新</span></div>
        </header>
        <div class="panel wind">
            <svg id="barb" viewBox="-90 -90 180 180" width="84" height="84" aria-hidden="true"></svg>
            <div>
                <div class="big num"><span id="ws">—</span><small>m/s</small></div>
                <div id="wdesc" class="muted"></div>
                <a href="${ctx}/weather">录入风况</a>
            </div>
        </div>
        <div class="counts">
            <a href="${ctx}/missions?status=FLYING"><span class="num" id="nfly">0</span>在飞架次</a>
            <a href="${ctx}/alerts?status=OPEN"><span class="num" id="nalert">0</span>未处理告警</a>
            <a href="${ctx}/missions?status=PENDING"><span class="num">${fn:length(pending)}</span>待派发</a>
        </div>
        <div class="panel">
            <h2>在飞架次</h2>
            <div id="flights"><p class="muted">现在没有执行中的任务。</p></div>
        </div>
        <div class="panel">
            <h2>未处理告警</h2>
            <ul id="alerts" class="alist"></ul>
            <a href="${ctx}/alerts?status=OPEN">去处理</a>
        </div>
        <div class="panel">
            <h2>待派发</h2>
            <c:forEach items="${pending}" var="m">
                <div class="pend">
                    <a class="num" href="${ctx}/missions/${m.id}">${m.code}</a>
                    <span><c:out value="${m.routeName}"/>，${m.droneCode}</span>
                    <form method="post" action="${ctx}/missions/${m.id}/start">
                        <button class="link-btn" type="submit">派发</button>
                    </form>
                </div>
            </c:forEach>
            <c:if test="${empty pending}"><p class="muted">没有待派发的任务，<a href="${ctx}/missions/new">新建一个</a>。</p></c:if>
        </div>
        <div class="panel">
            <h2>故障注入</h2>
            <p class="muted">演示用：对选中的架次注入故障，看告警和返航是否按规则触发。</p>
            <select id="target" aria-label="选择架次"></select>
            <div class="fault">
                <button class="btn ghost" type="button" data-fault="battery">电量骤降</button>
                <button class="btn ghost" type="button" data-fault="gust">强阵风</button>
                <button class="btn ghost" type="button" data-fault="drift">导航漂移</button>
                <button class="btn" type="button" data-fault="abort">中止返航</button>
            </div>
            <p id="faultMsg" class="muted num"></p>
        </div>
    </aside>
</main>
<script>
    var PADS = [<c:forEach items="${drones}" var="d" varStatus="s">{code: '${d.code}', x: ${d.homeX}, y: ${d.homeY}}${s.last ? '' : ','}</c:forEach>];
</script>
<script src="${ctx}/static/js/barb.js?v=${applicationScope.ver}"></script>
<script src="${ctx}/static/js/monitor.js?v=${applicationScope.ver}"></script>
</body>
</html>
