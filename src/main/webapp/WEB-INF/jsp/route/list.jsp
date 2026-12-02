<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>航线 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="air"/>
<c:set var="tab" value="routes"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>航线</h1>
        <span class="count num">${fn:length(routes)} 条</span>
        <div class="actions"><a class="btn" href="${ctx}/routes/new">规划新航线</a></div>
    </div>
    <%@ include file="../common/airtabs.jspf" %>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="航线分布图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:forEach items="${shapes}" var="r">
                    <g class="route-g" data-route="${r.id}">
                        <polyline class="route-casing" points="${r.svgPoints}"/>
                        <polyline class="route-line" points="${r.svgPoints}"/>
                        <c:if test="${not empty r.waypoints}">
                            <text class="route-label" x="${r.waypoints[0].x + 14}" y="${r.waypoints[0].y - 12}">
                                <c:out value="${r.name}"/>
                            </text>
                        </c:if>
                    </g>
                </c:forEach>
            </svg>
        </div>
        <div>
            <form class="filters compact" method="get" action="${ctx}/routes">
                <input type="text" name="kw" value="${fn:escapeXml(kw)}" placeholder="航线名称" aria-label="航线名称">
                <select name="purpose" aria-label="用途">
                    <option value="">全部用途</option>
                    <c:forEach items="${purposes}" var="p">
                        <option value="${p}" ${p == purpose ? 'selected' : ''}>${p}</option>
                    </c:forEach>
                </select>
                <button class="btn ghost" type="submit">查询</button>
            </form>
            <div class="strips">
                <c:forEach items="${routes}" var="r">
                    <div class="strip rstrip" data-route="${r.id}">
                        <span class="band"></span>
                        <span>
                            <a href="${ctx}/routes/${r.id}"><strong><c:out value="${r.name}"/></strong></a>
                            <span class="sub muted">${r.purpose}，${r.pointCount} 个航点，<c:out value="${r.userName}"/> 规划</span>
                        </span>
                        <span class="num">${r.altitude} m<span class="sub muted">${r.speed} m/s</span></span>
                        <span class="num">${r.length} m<span class="sub muted">约 ${r.minutes} 分钟</span></span>
                        <span class="ops">
                            <a href="${ctx}/routes/${r.id}/edit">编辑</a>
                            <form method="post" action="${ctx}/routes/${r.id}/delete"
                                  onsubmit="return confirm('删除航线 ${fn:escapeXml(r.name)}？')">
                                <button class="link-btn danger" type="submit">删除</button>
                            </form>
                        </span>
                    </div>
                </c:forEach>
                <c:if test="${empty routes}"><div class="empty">还没有航线，点右上角规划一条。</div></c:if>
            </div>
        </div>
    </div>
</main>
<script>
    function link(id, on) {
        document.querySelectorAll('[data-route="' + id + '"]').forEach(function (el) {
            el.classList.toggle('hl', on);
        });
    }

    document.querySelectorAll('.strip[data-route]').forEach(function (el) {
        el.addEventListener('mouseenter', function () { link(el.dataset.route, true); });
        el.addEventListener('mouseleave', function () { link(el.dataset.route, false); });
    });
</script>
</body>
</html>
