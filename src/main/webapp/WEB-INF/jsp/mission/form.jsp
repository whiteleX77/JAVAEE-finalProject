<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>新建任务 | 无人机巡检调度台</title>
</head>
<body data-ctx="${ctx}">
<c:set var="nav" value="missions"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/missions">返回任务列表</a>
    <div class="head"><h1>新建巡检任务</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/missions/save" class="split">
        <div class="mapbox">
            <svg id="map" viewBox="0 0 1720 1200" role="img" aria-label="任务航线预览">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="plan"></g>
            </svg>
            <p class="hint">品红实线是巡检航线，虚线是起降点往返的直线航段，往返航段也不能穿过禁飞区。</p>
        </div>
        <div class="plate">
            <div class="grid2">
                <label class="field wide">
                    <span>航线</span>
                    <select name="routeId" id="route">
                        <c:forEach items="${routes}" var="r">
                            <option value="${r.id}" ${r.id == mission.routeId ? 'selected' : ''}>
                                <c:out value="${r.name}"/>，${r.length} m，${r.purpose}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field wide">
                    <span>无人机</span>
                    <select name="droneId" id="drone">
                        <c:forEach items="${drones}" var="d">
                            <option value="${d.id}" ${d.id == mission.droneId ? 'selected' : ''}>
                                    ${d.code}，${d.model.name}，${d.statusName}，<c:out value="${d.remark}"/></option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">
                    <span>计划起飞时间</span>
                    <input type="datetime-local" name="planTime" required
                           value="<fmt:formatDate value='${mission.planTime}' pattern="yyyy-MM-dd'T'HH:mm"/>">
                </label>
                <label class="field wide">
                    <span>备注</span>
                    <textarea name="remark" rows="2" maxlength="255"><c:out value="${mission.remark}"/></textarea>
                </label>
            </div>
            <p class="muted" style="margin: 16px 0 0">
                <c:choose>
                    <c:when test="${empty weather}">还没有风况记录，<a href="${ctx}/weather">先去录入</a>。</c:when>
                    <c:otherwise>按当前风况评估：${weather.dirName}
                        <fmt:formatNumber value="${weather.windSpeed}" pattern="0.0"/> m/s，${weather.turbulenceName}湍流，
                        <a href="${ctx}/weather">修改</a></c:otherwise>
                </c:choose>
            </p>
            <div id="risk"></div>
            <div class="form-actions">
                <button class="btn" type="submit">创建任务</button>
                <a class="btn ghost" href="${ctx}/missions">取消</a>
            </div>
        </div>
    </form>
</main>
<script>
    var ctx = document.body.dataset.ctx;
    var routes = {<c:forEach items="${routes}" var="r" varStatus="s">${r.id}: '${r.svgPoints}'${s.last ? '' : ','}</c:forEach>};
    var drones = {<c:forEach items="${drones}" var="d" varStatus="s">${d.id}: {x: ${d.homeX}, y: ${d.homeY}, code: '${d.code}'}${s.last ? '' : ','}</c:forEach>};
    var routeSel = document.getElementById('route');
    var droneSel = document.getElementById('drone');

    function esc(s) {
        var d = document.createElement('div');
        d.textContent = s;
        return d.innerHTML;
    }

    function fixed(v, n) {
        return v == null ? '—' : Number(v).toFixed(n);
    }

    function draw() {
        var pts = routes[routeSel.value];
        var d = drones[droneSel.value];
        var plan = document.getElementById('plan');
        if (!pts || !d) {
            plan.innerHTML = '';
            return;
        }
        var list = pts.split(' ');
        var home = d.x + ',' + d.y;
        plan.innerHTML = '<polyline class="leg" points="' + home + ' ' + list[0] + '"/>'
            + '<polyline class="leg" points="' + list[list.length - 1] + ' ' + home + '"/>'
            + '<polyline class="route-casing" points="' + pts + '"/>'
            + '<polyline class="route-line" points="' + pts + '"/>'
            + '<g class="pad" transform="translate(' + home.replace(',', ' ') + ')">'
            + '<rect x="-14" y="-14" width="28" height="28"/><text y="40" text-anchor="middle">' + d.code + '</text></g>';
    }

    function riskHtml(r) {
        var cls = r.verdict === '可飞' ? 'v-ok' : r.verdict === '谨慎' ? 'v-caution' : 'v-no';
        var li = r.reasons.map(function (s) { return '<li>' + esc(s) + '</li>'; }).join('');
        return '<div class="risk"><div class="risk-head"><span class="verdict ' + cls + '">' + r.verdict + '</span>'
            + '<span class="muted">风扰评估，' + r.scenarios + ' 次阵风仿真</span></div>'
            + '<ul class="reasons">' + li + '</ul>'
            + '<div class="readouts num"><div><span>预计用时</span><b>' + r.minutes + '</b><small>分钟</small></div>'
            + '<div><span>预计耗电</span><b>' + fixed(r.battery, 0) + '</b><small>%</small></div>'
            + '<div><span>偏航 95% 分位</span><b>' + fixed(r.devP95, 1) + '</b><small>m</small></div></div>'
            + '<dl class="kv num"><dt>阵风标准差</dt><dd>' + fixed(r.sigma, 2) + ' m/s，相关尺度 ' + fixed(r.scale, 0)
            + ' m</dd><dt>侵入禁飞区</dt><dd>' + r.hits + ' / ' + r.scenarios + ' 次</dd>'
            + '<dt>平均最小裕度</dt><dd>' + (r.marginMean == null ? '没有启用的禁飞区' : fixed(r.marginMean, 1) + ' m')
            + '</dd></dl></div>';
    }

    function assess() {
        var box = document.getElementById('risk');
        box.innerHTML = '<p class="muted">正在评估…</p>';
        fetch(ctx + '/api/risk?routeId=' + routeSel.value + '&droneId=' + droneSel.value,
            {headers: {'X-Requested-With': 'XMLHttpRequest'}})
            .then(function (resp) { return resp.json(); })
            .then(function (res) {
                box.innerHTML = res.code === 0 ? riskHtml(res.data) : '<div class="flash err">' + esc(res.msg) + '</div>';
            })
            .catch(function () { box.innerHTML = '<div class="flash err">评估请求失败，请刷新重试</div>'; });
    }

    function update() {
        draw();
        assess();
    }

    routeSel.addEventListener('change', update);
    droneSel.addEventListener('change', update);
    update();
</script>
</body>
</html>
