<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty f.id ? '上报问题' : '修改巡检发现'} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="findings"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/findings">返回巡检发现列表</a>
    <div class="head"><h1>${empty f.id ? '上报巡检发现' : '修改巡检发现'}</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>
    <c:if test="${empty missions}">
        <div class="flash err">还没有起飞过的任务。巡检发现要挂在某次任务下，先派发一次任务再来上报。</div>
    </c:if>

    <form method="post" action="${ctx}/findings/save" enctype="multipart/form-data" class="split">
        <div class="picker">
            <svg id="picker" viewBox="0 0 1720 1200" role="img" aria-label="在地图上点出问题位置">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="mark" class="pin fs-NEW"><path d="M0,0 L-21,-42 A23,23 0 1,1 21,-42 Z"/></g>
            </svg>
            <p class="hint">点地图标出问题位置。从任务详情页进来时，图钉默认放在这次任务的最后一个遥测点。</p>
        </div>
        <div class="plate">
            <c:if test="${not empty f.id}"><input type="hidden" name="id" value="${f.id}"></c:if>
            <input type="hidden" id="lng" name="lng" value="${f.lng}">
            <input type="hidden" id="lat" name="lat" value="${f.lat}">
            <div class="grid2">
                <label class="field wide">
                    <span>所属任务</span>
                    <select name="missionId" required>
                        <c:forEach items="${missions}" var="m">
                            <option value="${m.id}" ${m.id == f.missionId ? 'selected' : ''}>
                                    ${m.code}，<c:out value="${m.routeName}"/>，${m.droneCode}，${m.statusName}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">
                    <span>问题类型</span>
                    <select name="category">
                        <c:forEach items="${categories}" var="x">
                            <option value="${x}" ${x == f.category ? 'selected' : ''}>${x}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">
                    <span>责任部门</span>
                    <select name="dept">
                        <c:forEach items="${depts}" var="x">
                            <option value="${x}" ${x == f.dept ? 'selected' : ''}>${x}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field wide">
                    <span>问题描述</span>
                    <textarea name="description" rows="3" maxlength="255" required
                              placeholder="如：环山渠翔溪桥下游约 30 米有大片漂浮垃圾"><c:out value="${f.description}"/></textarea>
                </label>
                <div class="field wide">
                    <span>${empty f.photo ? '现场照片' : '换一张现场照片（不选就保留原图）'}</span>
                    <input type="file" name="file" aria-label="现场照片" accept="image/png,image/jpeg,image/webp">
                </div>
                <label class="wide">
                    <input type="hidden" name="_urgent" value="on">
                    <input type="checkbox" name="urgent" value="true" ${f.urgent ? 'checked' : ''}> 紧急，需要优先处理
                </label>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit">${empty f.id ? '上报' : '保存'}</button>
                <a class="btn ghost" href="${ctx}/findings${empty f.id ? '' : '/'}${f.id}">取消</a>
            </div>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    var svg = document.getElementById('picker');
    var lng = document.getElementById('lng');
    var lat = document.getElementById('lat');

    function place() {
        var p = CAMPUS.xy(+lng.value, +lat.value);
        document.getElementById('mark').setAttribute('transform', 'translate(' + p[0] + ' ' + p[1] + ')');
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
    place();
</script>
</body>
</html>
