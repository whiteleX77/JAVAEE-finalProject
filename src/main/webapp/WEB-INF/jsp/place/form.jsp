<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty p.id ? '新增地点' : '修改地点'} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="air"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/places">返回地点列表</a>
    <div class="head"><h1>${empty p.id ? '新增地点' : '修改地点'}</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/places/save" class="split">
        <div class="picker">
            <svg id="picker" viewBox="0 0 1720 1200" role="img" aria-label="在地图上点出接驳柜位置">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <line id="link" class="spot-link"/>
                <rect id="alt" class="spot-alt" width="14" height="14"/>
                <rect id="main" class="spot-main" width="20" height="20"/>
            </svg>
            <p class="hint">接驳柜放在楼前空地，离出入口和主路有一段距离，离禁飞区边界至少 12 米。备用点离接驳柜 15 到 120 米。</p>
        </div>
        <div class="plate">
            <c:if test="${not empty p.id}"><input type="hidden" name="id" value="${p.id}"></c:if>
            <input type="hidden" id="lng" name="lng" value="${p.lng}">
            <input type="hidden" id="lat" name="lat" value="${p.lat}">
            <input type="hidden" id="blng" name="backupLng" value="${p.backupLng}">
            <input type="hidden" id="blat" name="backupLat" value="${p.backupLat}">
            <div class="grid2">
                <label class="field">
                    <span>名称</span>
                    <input type="text" name="name" value="${fn:escapeXml(p.name)}" maxlength="32" required>
                </label>
                <label class="field">
                    <span>类型</span>
                    <select name="type">
                        <c:forEach items="${types}" var="x">
                            <option value="${x}" ${x == p.type ? 'selected' : ''}>${x}</option>
                        </c:forEach>
                    </select>
                </label>
                <fieldset class="field wide seg-pick">
                    <span>点地图设置</span>
                    <label><input type="radio" name="pick" value="main" checked> 接驳柜</label>
                    <label><input type="radio" name="pick" value="alt"> 备用点</label>
                    <button class="link-btn" type="button" id="clearAlt">不设备用点</button>
                </fieldset>
                <label class="field wide">
                    <span>说明</span>
                    <input type="text" name="note" value="${fn:escapeXml(p.note)}" maxlength="64"
                           placeholder="如：宿舍区西南入口接驳柜，宿舍区上空禁飞">
                </label>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit">保存</button>
                <a class="btn ghost" href="${ctx}/places">取消</a>
            </div>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    (function () {
        var svg = document.getElementById('picker');
        var f = function (id) { return document.getElementById(id); };

        function draw() {
            var m = CAMPUS.xy(+f('lng').value, +f('lat').value);
            f('main').setAttribute('x', m[0] - 10);
            f('main').setAttribute('y', m[1] - 10);
            var has = f('blng').value !== '';
            f('alt').style.display = has ? '' : 'none';
            f('link').style.display = has ? '' : 'none';
            if (has) {
                var b = CAMPUS.xy(+f('blng').value, +f('blat').value);
                f('alt').setAttribute('x', b[0] - 7);
                f('alt').setAttribute('y', b[1] - 7);
                f('link').setAttribute('x1', m[0]);
                f('link').setAttribute('y1', m[1]);
                f('link').setAttribute('x2', b[0]);
                f('link').setAttribute('y2', b[1]);
            }
        }

        svg.addEventListener('click', function (e) {
            var pt = svg.createSVGPoint();
            pt.x = e.clientX;
            pt.y = e.clientY;
            var q = pt.matrixTransform(svg.getScreenCTM().inverse());
            var ll = CAMPUS.lngLat(q.x, q.y);
            var alt = document.querySelector('input[name=pick]:checked').value === 'alt';
            f(alt ? 'blng' : 'lng').value = ll[0].toFixed(7);
            f(alt ? 'blat' : 'lat').value = ll[1].toFixed(7);
            draw();
        });
        f('clearAlt').addEventListener('click', function () {
            f('blng').value = '';
            f('blat').value = '';
            draw();
        });
        draw();
    })();
</script>
</body>
</html>
