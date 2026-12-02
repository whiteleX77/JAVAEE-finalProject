<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty route.id ? '规划新航线' : '编辑航线'} | 无人机巡检调度台</title>
</head>
<body>
<c:set var="nav" value="routes"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/routes">返回航线列表</a>
    <div class="head">
        <h1>${empty route.id ? '规划新航线' : '编辑航线'}</h1>
    </div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/routes/save" class="split" id="routeForm">
        <input type="hidden" name="id" value="${route.id}">
        <input type="hidden" name="points" id="points" value="${fn:escapeXml(points)}">
        <div class="mapbox">
            <svg id="editor" viewBox="0 0 1720 1200" role="application" aria-label="航线编辑地图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="layer"></g>
            </svg>
            <p class="hint">点空白处加航点，拖动航点调整位置，双击航点删除。穿过禁飞区的航段显示为红色虚线。</p>
        </div>
        <div class="plate">
            <div class="grid2">
                <label class="field wide">
                    <span>航线名称</span>
                    <input type="text" name="name" value="${fn:escapeXml(route.name)}" required maxlength="32">
                </label>
                <label class="field">
                    <span>用途</span>
                    <select name="purpose">
                        <c:forEach items="${purposes}" var="p">
                            <option value="${p}" ${p == route.purpose ? 'selected' : ''}>${p}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">
                    <span>飞行高度（米）</span>
                    <input type="number" name="altitude" value="${route.altitude}" min="20" max="120" required>
                </label>
                <label class="field">
                    <span>巡航速度（米每秒）</span>
                    <input type="number" id="speed" name="speed" value="${route.speed}" min="2" max="15" step="0.5"
                           required>
                </label>
            </div>
            <div class="readouts num">
                <div><span>航点</span><b id="count">0</b><small>个</small></div>
                <div><span>航线长度</span><b id="len">0</b><small>m</small></div>
                <div><span>预计用时</span><b id="dur">0</b><small>分钟</small></div>
            </div>
            <ul class="warn-list" id="warns"></ul>
            <div class="tools">
                <button class="btn ghost" type="button" id="undo">撤销上一个航点</button>
                <button class="btn ghost" type="button" id="clear">清空</button>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit" id="save">保存航线</button>
                <a class="btn ghost" href="${ctx}/routes">取消</a>
            </div>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    var zones = [<c:forEach items="${zones}" var="z" varStatus="s">{code: '${z.code}', x: ${z.x}, y: ${z.y}, r: ${z.radius}}${s.last ? '' : ','}</c:forEach>];
    var NS = 'http://www.w3.org/2000/svg';
    var svg = document.getElementById('editor');
    var layer = document.getElementById('layer');
    var input = document.getElementById('points');
    var pts = [];
    var drag = -1;
    var moved = false;

    if (input.value) {
        input.value.split(';').forEach(function (s) {
            var a = s.split(',');
            pts.push(CAMPUS.xy(+a[0], +a[1]));
        });
    }

    function toSvg(e) {
        var pt = svg.createSVGPoint();
        pt.x = e.clientX;
        pt.y = e.clientY;
        var q = pt.matrixTransform(svg.getScreenCTM().inverse());
        return [Math.max(0, Math.min(CAMPUS.w, q.x)), Math.max(0, Math.min(CAMPUS.h, q.y))];
    }

    function segDist(p, a, b) {
        var dx = b[0] - a[0], dy = b[1] - a[1];
        var len2 = dx * dx + dy * dy;
        var t = len2 === 0 ? 0 : Math.max(0, Math.min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / len2));
        return Math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dy);
    }

    function el(name, attrs, parent) {
        var e = document.createElementNS(NS, name);
        Object.keys(attrs).forEach(function (k) { e.setAttribute(k, attrs[k]); });
        parent.appendChild(e);
        return e;
    }

    function render() {
        layer.textContent = '';
        var len = 0;
        var warns = [];
        for (var i = 0; i + 1 < pts.length; i++) {
            var a = pts[i], b = pts[i + 1];
            len += Math.hypot(b[0] - a[0], b[1] - a[1]);
            var hit = zones.filter(function (z) { return segDist([z.x, z.y], a, b) < z.r; });
            hit.forEach(function (z) { warns.push('第 ' + (i + 1) + ' 段穿过禁飞区 ' + z.code); });
            el('line', {x1: a[0], y1: a[1], x2: b[0], y2: b[1], class: 'seg' + (hit.length ? ' bad' : '')}, layer);
            var mx = (a[0] + b[0]) / 2, my = (a[1] + b[1]) / 2;
            var ang = Math.atan2(b[1] - a[1], b[0] - a[0]) * 180 / Math.PI;
            el('path', {d: 'M-9,-8 L9,0 L-9,8 Z', fill: hit.length ? '#c33125' : '#a3236b',
                transform: 'translate(' + mx + ' ' + my + ') rotate(' + ang + ')'}, layer);
        }
        pts.forEach(function (p, i) {
            var g = el('g', {class: 'wp' + (i === 0 ? ' first' : ''), transform: 'translate(' + p[0] + ' ' + p[1] + ')',
                'data-i': i}, layer);
            el('circle', {r: 15}, g);
            el('text', {'text-anchor': 'middle', y: 5}, g).textContent = i + 1;
        });
        var speed = +document.getElementById('speed').value || 1;
        document.getElementById('count').textContent = pts.length;
        document.getElementById('len').textContent = Math.round(len);
        document.getElementById('dur').textContent = Math.ceil(len / speed / 60);
        var ul = document.getElementById('warns');
        ul.textContent = '';
        warns.forEach(function (w) { el('li', {}, ul).textContent = w; });
        input.value = pts.map(function (p) {
            var ll = CAMPUS.lngLat(p[0], p[1]);
            return ll[0].toFixed(7) + ',' + ll[1].toFixed(7);
        }).join(';');
    }

    layer.addEventListener('pointerdown', function (e) {
        var g = e.target.closest('.wp');
        if (!g) {
            return;
        }
        drag = +g.dataset.i;
        moved = false;
        svg.setPointerCapture(e.pointerId);
    });
    svg.addEventListener('pointermove', function (e) {
        if (drag < 0) {
            return;
        }
        moved = true;
        pts[drag] = toSvg(e);
        render();
    });
    svg.addEventListener('pointerup', function () {
        setTimeout(function () { drag = -1; }, 0);
    });
    svg.addEventListener('click', function (e) {
        if (drag >= 0 || moved || e.target.closest('.wp')) {
            moved = false;
            return;
        }
        pts.push(toSvg(e));
        render();
    });
    layer.addEventListener('dblclick', function (e) {
        var g = e.target.closest('.wp');
        if (g) {
            pts.splice(+g.dataset.i, 1);
            render();
        }
    });
    document.getElementById('undo').addEventListener('click', function () {
        pts.pop();
        render();
    });
    document.getElementById('clear').addEventListener('click', function () {
        pts = [];
        render();
    });
    document.getElementById('speed').addEventListener('input', render);
    document.getElementById('routeForm').addEventListener('submit', function (e) {
        if (pts.length < 2) {
            e.preventDefault();
            alert('至少要有两个航点');
        }
    });
    render();
</script>
</body>
</html>
