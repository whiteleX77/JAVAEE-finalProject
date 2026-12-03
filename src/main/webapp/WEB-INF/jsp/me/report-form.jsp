<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>上报问题 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myreports"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/me">返回我的服务</a>
    <div class="head"><h1>上报问题</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>
    <div class="flash err sos">有人受伤、昏迷或起火时，先打校医室或保卫处电话、拨 120 或 119，再在这里上报，方便调度无人机送急救物资和到场核实。</div>

    <form method="post" action="${ctx}/me/reports" enctype="multipart/form-data" class="split">
        <div class="picker">
            <svg id="picker" viewBox="0 0 1720 1200" role="img" aria-label="在地图上点出问题位置">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="mark" class="pin fs-NEW"><path d="M0,0 L-21,-42 A23,23 0 1,1 21,-42 Z"/></g>
            </svg>
            <p class="hint">点地图标出问题位置，越准越好，核实的无人机会飞到这里。</p>
        </div>
        <div class="plate">
            <input type="hidden" id="lng" name="lng" value="${f.lng}">
            <input type="hidden" id="lat" name="lat" value="${f.lat}">
            <div class="grid2">
                <label class="field">
                    <span>问题类型</span>
                    <select name="category" id="category">
                        <c:forEach items="${categories}" var="x">
                            <option value="${x}" data-dept="${routing[x]}" ${x == f.category ? 'selected' : ''}>${x}</option>
                        </c:forEach>
                    </select>
                </label>
                <p class="field hint" id="route"></p>
                <label class="field wide">
                    <span>问题描述</span>
                    <textarea name="description" rows="3" maxlength="255" required
                              placeholder="如：J3 修齐楼东侧路灯杆倾斜，底座松动"><c:out value="${f.description}"/></textarea>
                </label>
                <div class="field wide">
                    <span>现场照片（可选）</span>
                    <input type="file" name="file" aria-label="现场照片" accept="image/png,image/jpeg,image/webp">
                </div>
                <label class="wide">
                    <input type="hidden" name="_urgent" value="on">
                    <input type="checkbox" name="urgent" value="true" ${f.urgent ? 'checked' : ''}> 紧急，需要马上处理
                </label>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit">上报</button>
                <a class="btn ghost" href="${ctx}/me">取消</a>
            </div>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    (function () {
        var svg = document.getElementById('picker');
        var lng = document.getElementById('lng');
        var lat = document.getElementById('lat');
        var cat = document.getElementById('category');

        function place() {
            var p = CAMPUS.xy(+lng.value, +lat.value);
            document.getElementById('mark').setAttribute('transform', 'translate(' + p[0] + ' ' + p[1] + ')');
        }

        function route() {
            var o = cat.options[cat.selectedIndex];
            document.getElementById('route').textContent = '由' + o.dataset.dept + '值班员处理'
                + (o.value === '人员受伤' || o.value === '消防隐患' ? '，自动标为紧急' : '');
        }

        svg.addEventListener('click', function (e) {
            var pt = svg.createSVGPoint();
            pt.x = e.clientX;
            pt.y = e.clientY;
            var q = pt.matrixTransform(svg.getScreenCTM().inverse());
            var ll = CAMPUS.lngLat(q.x, q.y);
            lng.value = ll[0].toFixed(7);
            lat.value = ll[1].toFixed(7);
            place();
        });
        cat.addEventListener('change', route);
        place();
        route();
    })();
</script>
</body>
</html>
