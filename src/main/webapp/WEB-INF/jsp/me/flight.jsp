<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>飞行回放 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="${mission.type == 'VERIFY' ? 'myreports' : 'myorders'}"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}${back}">返回</a>
    <div class="head">
        <h1>飞行回放</h1>
        <span class="chip st-${mission.status}">${mission.statusName}</span>
        <span class="muted">${mission.typeName}，${mission.droneCode}，<fmt:formatDate value="${mission.startTime}"
                                                                                   pattern="MM-dd HH:mm"/> 起飞</span>
    </div>
    <div class="split">
        <div class="mapbox">
            <svg id="rp-svg" viewBox="0 0 1720 1200" role="img" aria-label="飞行回放">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="rp-layer"></g>
            </svg>
        </div>
        <div>
            <%@ include file="../common/replay.jspf" %>
        </div>
    </div>
</main>
<script src="${ctx}/static/js/replay.js?v=${applicationScope.ver}"></script>
<script>replay(document.getElementById('rp-svg'), '${ctx}/me/flights/${mission.id}/replay');</script>
</body>
</html>
