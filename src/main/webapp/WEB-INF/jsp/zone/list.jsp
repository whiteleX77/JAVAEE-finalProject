<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>禁飞区 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="air"/>
<c:set var="tab" value="zones"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>禁飞区</h1>
        <span class="count num">${on} 处启用，共 ${fn:length(zones)} 处</span>
        <c:if test="${sessionScope.user.admin}">
            <div class="actions"><a class="btn" href="${ctx}/zones/new">新增禁飞区</a></div>
        </c:if>
    </div>
    <%@ include file="../common/airtabs.jspf" %>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" id="map" role="img" aria-label="禁飞区分布图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
            </svg>
            <p class="hint">虚线圆是已停用的禁飞区，航线校验和飞行告警只看启用的。</p>
        </div>
        <div>
            <form class="filters compact" method="get" action="${ctx}/zones">
                <input type="text" name="kw" value="${fn:escapeXml(kw)}" placeholder="编号或名称" aria-label="编号或名称">
                <select name="enabled" aria-label="状态">
                    <option value="">全部</option>
                    <option value="true" ${enabled != null && enabled ? 'selected' : ''}>启用</option>
                    <option value="false" ${enabled != null && !enabled ? 'selected' : ''}>停用</option>
                </select>
                <button class="btn ghost" type="submit">查询</button>
            </form>
            <div class="strips">
                <c:forEach items="${zones}" var="z">
                    <div class="strip zstrip ${z.enabled ? '' : 'off'}" data-code="${z.code}">
                        <span class="band"></span>
                        <span class="code"><c:out value="${z.code}"/></span>
                        <span><c:out value="${z.name}"/><span class="sub"><c:out value="${z.reason}"/></span></span>
                        <span class="num">${z.radius} m</span>
                        <span class="ops">
                            <c:if test="${sessionScope.user.admin}">
                                <a href="${ctx}/zones/${z.id}/edit">编辑</a>
                                <form method="post" action="${ctx}/zones/${z.id}/toggle">
                                    <button class="link-btn" type="submit">${z.enabled ? '停用' : '启用'}</button>
                                </form>
                                <form method="post" action="${ctx}/zones/${z.id}/delete"
                                      onsubmit="return confirm('删除禁飞区 ${fn:escapeXml(z.code)}？')">
                                    <button class="link-btn danger" type="submit">删除</button>
                                </form>
                            </c:if>
                            <c:if test="${!sessionScope.user.admin}">
                                <span class="muted">${z.enabled ? '启用' : '停用'}</span>
                            </c:if>
                        </span>
                    </div>
                </c:forEach>
                <c:if test="${empty zones}"><div class="empty">没有符合条件的禁飞区。</div></c:if>
            </div>
        </div>
    </div>
</main>
<script>
    function link(code, on) {
        document.querySelectorAll('[data-code="' + code + '"]').forEach(function (el) {
            el.classList.toggle('hl', on);
        });
    }

    document.querySelectorAll('[data-code]').forEach(function (el) {
        el.addEventListener('mouseenter', function () { link(el.dataset.code, true); });
        el.addEventListener('mouseleave', function () { link(el.dataset.code, false); });
    });
</script>
</body>
</html>
