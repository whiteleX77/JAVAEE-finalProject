<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty zone.id ? '新增禁飞区' : '编辑禁飞区'} | 无人机巡检调度台</title>
</head>
<body>
<c:set var="nav" value="zones"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/zones">返回禁飞区列表</a>
    <div class="head">
        <h1>${empty zone.id ? '新增禁飞区' : '编辑 '.concat(zone.code)}</h1>
    </div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/zones/save" class="formrow">
        <input type="hidden" name="id" value="${zone.id}">
        <div class="plate">
            <div class="grid2">
                <label class="field">
                    <span>编号</span>
                    <input type="text" id="code" name="code" value="${fn:escapeXml(zone.code)}" required maxlength="8"
                           placeholder="P-05">
                </label>
                <label class="field">
                    <span>名称</span>
                    <input type="text" name="name" value="${fn:escapeXml(zone.name)}" required maxlength="32">
                </label>
                <label class="field">
                    <span>半径（米）</span>
                    <input type="number" id="radius" name="radius" value="${zone.radius}" min="10" max="1000" required>
                </label>
                <label class="field">
                    <span>拖动调半径</span>
                    <input type="range" id="slider" min="10" max="300" step="5" value="${zone.radius}"
                           aria-label="半径">
                </label>
                <label class="field">
                    <span>圆心经度</span>
                    <input type="number" id="lng" name="centerLng" value="${zone.centerLng}" step="0.0000001" required>
                </label>
                <label class="field">
                    <span>圆心纬度</span>
                    <input type="number" id="lat" name="centerLat" value="${zone.centerLat}" step="0.0000001" required>
                </label>
                <label class="field wide">
                    <span>设立原因</span>
                    <textarea name="reason" rows="2" maxlength="128"><c:out value="${zone.reason}"/></textarea>
                </label>
                <label class="wide">
                    <input type="hidden" name="_enabled" value="on">
                    <input type="checkbox" name="enabled" value="true" ${zone.enabled ? 'checked' : ''}>
                    启用（航线校验和飞行告警会用到）
                </label>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit">保存</button>
                <a class="btn ghost" href="${ctx}/zones">取消</a>
            </div>
        </div>
        <div class="picker">
            <svg id="picker" viewBox="0 0 1720 1200" role="img" aria-label="在校园图上选择禁飞区圆心">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="edit" class="zone-g hl" visibility="hidden">
                    <circle class="zone" id="ring"/>
                    <g class="zone-tag" id="tag">
                        <rect x="-30" y="-15" width="60" height="26"/>
                        <text text-anchor="middle" y="5" id="tagText"></text>
                    </g>
                </g>
            </svg>
            <p class="hint">在图上点一下设圆心。图上其余红圈是已经启用的禁飞区。</p>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    var svg = document.getElementById('picker');
    var lng = document.getElementById('lng');
    var lat = document.getElementById('lat');
    var radius = document.getElementById('radius');
    var slider = document.getElementById('slider');
    var code = document.getElementById('code');

    function draw() {
        var g = document.getElementById('edit');
        if (!lng.value || !lat.value) {
            return;
        }
        var p = CAMPUS.xy(+lng.value, +lat.value);
        var r = +radius.value || 10;
        var ring = document.getElementById('ring');
        ring.setAttribute('cx', p[0]);
        ring.setAttribute('cy', p[1]);
        ring.setAttribute('r', r);
        document.getElementById('tag').setAttribute('transform', 'translate(' + p[0] + ' ' + (p[1] - r - 16) + ')');
        document.getElementById('tagText').textContent = code.value || '新';
        g.setAttribute('visibility', 'visible');
    }

    svg.addEventListener('click', function (e) {
        var pt = svg.createSVGPoint();
        pt.x = e.clientX;
        pt.y = e.clientY;
        var q = pt.matrixTransform(svg.getScreenCTM().inverse());
        var ll = CAMPUS.lngLat(q.x, q.y);
        lng.value = ll[0].toFixed(7);
        lat.value = ll[1].toFixed(7);
        draw();
    });
    slider.addEventListener('input', function () {
        radius.value = slider.value;
        draw();
    });
    radius.addEventListener('input', function () {
        slider.value = radius.value;
        draw();
    });
    [lng, lat, code].forEach(function (el) { el.addEventListener('input', draw); });
    draw();
</script>
</body>
</html>
