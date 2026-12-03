<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>地点与接驳柜 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="air"/>
<c:set var="tab" value="places"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>地点与接驳柜</h1>
        <span class="count num">${fn:length(list)} 处</span>
        <c:if test="${sessionScope.user.admin}">
            <div class="actions"><a class="btn" href="${ctx}/places/new">新增地点</a></div>
        </c:if>
    </div>
    <%@ include file="../common/airtabs.jspf" %>
    <form class="filters" method="get" action="${ctx}/places">
        <label class="field">
            <span>名称</span>
            <input type="text" name="kw" value="${fn:escapeXml(kw)}" placeholder="如：学思苑">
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
        <a href="${ctx}/places">清空条件</a>
    </form>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="接驳柜分布图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:forEach items="${list}" var="p">
                    <g class="spot" data-id="${p.id}">
                        <c:if test="${not empty p.bx}">
                            <line class="spot-link" x1="${p.x}" y1="${p.y}" x2="${p.bx}" y2="${p.by}"/>
                            <rect class="spot-alt" x="${p.bx - 7}" y="${p.by - 7}" width="14" height="14"/>
                        </c:if>
                        <rect class="spot-main" x="${p.x - 10}" y="${p.y - 10}" width="20" height="20"/>
                        <text x="${p.x}" y="${p.y - 18}" text-anchor="middle"><c:out value="${p.name}"/></text>
                    </g>
                </c:forEach>
            </svg>
            <p class="hint">实心方块是地面接驳柜，空心小方块是备用接驳点。无人机在接驳柜上空 15 米悬停，用绳索把货物吊放进柜，不在楼顶降落投放。鼠标移到地点上，图上显示它的名称。</p>
        </div>
        <div>
            <div class="strips">
                <c:forEach items="${list}" var="p">
                    <div class="strip pstrip" data-id="${p.id}">
                        <span class="band"></span>
                        <span><strong><c:out value="${p.name}"/></strong>
                            <span class="sub"><c:out value="${p.note}"/></span></span>
                        <span>${p.type}<span class="sub">${empty p.bx ? '无备用点' : '有备用点'}</span></span>
                        <c:if test="${sessionScope.user.admin}">
                            <span class="ops">
                                <a href="${ctx}/places/${p.id}/edit">修改</a>
                                <form method="post" action="${ctx}/places/${p.id}/delete"
                                      onsubmit="return confirm('删除 ${fn:escapeXml(p.name)}？')">
                                    <button class="link-btn" type="submit">删除</button>
                                </form>
                            </span>
                        </c:if>
                    </div>
                </c:forEach>
                <c:if test="${empty list}"><div class="empty">没有符合条件的地点。</div></c:if>
            </div>
        </div>
    </div>
</main>
<script>
    document.querySelectorAll('.pstrip[data-id]').forEach(function (el) {
        var spot = document.querySelector('.spot[data-id="' + el.dataset.id + '"]');
        el.addEventListener('mouseenter', function () { el.classList.add('hl'); if (spot) { spot.classList.add('hl'); spot.parentNode.append(spot); } });
        el.addEventListener('mouseleave', function () { el.classList.remove('hl'); if (spot) spot.classList.remove('hl'); });
    });
</script>
</body>
</html>
