<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty drone.id ? '登记无人机' : '编辑无人机'} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="drones"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/drones">返回机队</a>
    <div class="head">
        <h1>${empty drone.id ? '登记无人机' : '编辑 '.concat(drone.code)}</h1>
    </div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/drones/save" enctype="multipart/form-data" class="formrow">
        <input type="hidden" name="id" value="${drone.id}">
        <div class="plate">
            <div class="grid2">
                <label class="field">
                    <span>编号</span>
                    <input type="text" name="code" value="${fn:escapeXml(drone.code)}" required maxlength="16"
                           placeholder="UAV-09">
                </label>
                <label class="field">
                    <span>序列号</span>
                    <input type="text" name="sn" value="${fn:escapeXml(drone.sn)}" required maxlength="32">
                </label>
                <label class="field">
                    <span>机型</span>
                    <select name="modelId" required>
                        <c:forEach items="${models}" var="m">
                            <option value="${m.id}" ${m.id == drone.modelId ? 'selected' : ''}>${m.name}</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">
                    <span>状态</span>
                    <select name="status">
                        <option value="IDLE" ${drone.status == 'IDLE' ? 'selected' : ''}>空闲</option>
                        <option value="MAINTAIN" ${drone.status == 'MAINTAIN' ? 'selected' : ''}>维护</option>
                        <option value="RETIRED" ${drone.status == 'RETIRED' ? 'selected' : ''}>退役</option>
                    </select>
                </label>
                <label class="field">
                    <span>接入方式</span>
                    <select name="link">
                        <option value="SIM">模拟器驱动</option>
                        <option value="DEVICE" ${drone.device ? 'selected' : ''}>机载设备上报</option>
                    </select>
                </label>
                <fieldset class="field wide duties">
                    <span>职能</span>
                    <label><input type="checkbox" name="duty" value="PATROL" ${drone.can('PATROL') ? 'checked' : ''}> 巡检和核实</label>
                    <label><input type="checkbox" name="duty" value="DELIVERY" ${drone.can('DELIVERY') ? 'checked' : ''}> 配送（要有吊运挂载）</label>
                    <label><input type="checkbox" name="duty" value="SCOUT" ${drone.can('SCOUT') ? 'checked' : ''}> 气象侦察</label>
                </fieldset>
                <label class="field">
                    <span>电池循环次数</span>
                    <input type="number" name="batteryCycles" value="${drone.batteryCycles}" min="0">
                </label>
                <label class="field">
                    <span>购入日期</span>
                    <input type="date" name="purchaseDate"
                           value="<fmt:formatDate value='${drone.purchaseDate}' pattern='yyyy-MM-dd'/>">
                </label>
                <label class="field">
                    <span>起降点经度</span>
                    <input type="number" id="homeLng" name="homeLng" value="${drone.homeLng}" step="0.0000001"
                           required>
                </label>
                <label class="field">
                    <span>起降点纬度</span>
                    <input type="number" id="homeLat" name="homeLat" value="${drone.homeLat}" step="0.0000001"
                           required>
                </label>
                <div class="field wide">
                    <span>照片</span>
                    <div class="photo">
                        <c:if test="${not empty drone.image}"><img src="${ctx}${drone.image}" alt=""></c:if>
                        <input type="file" name="file" aria-label="照片" accept="image/png,image/jpeg,image/webp,image/gif">
                    </div>
                </div>
                <label class="field wide">
                    <span>备注</span>
                    <textarea name="remark" rows="2" maxlength="255"><c:out value="${drone.remark}"/></textarea>
                </label>
            </div>
            <div class="form-actions">
                <button class="btn" type="submit">保存</button>
                <a class="btn ghost" href="${ctx}/drones">取消</a>
            </div>
        </div>
        <div class="picker">
            <svg id="picker" viewBox="0 0 1720 1200" role="img" aria-label="在校园图上选择起降点">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <g id="home" class="home-mark" visibility="hidden">
                    <path d="M-48,0 H48 M0,-48 V48"/>
                    <rect x="-20" y="-20" width="40" height="40"/>
                </g>
            </svg>
            <p class="hint">在图上点一下设置起降点，红色斜线区域是禁飞区。</p>
        </div>
    </form>
</main>
<script src="${ctx}/static/js/campus.js?v=${applicationScope.ver}"></script>
<script>
    var svg = document.getElementById('picker');
    var mark = document.getElementById('home');
    var lng = document.getElementById('homeLng');
    var lat = document.getElementById('homeLat');

    function place() {
        if (!lng.value || !lat.value) {
            return;
        }
        var p = CAMPUS.xy(+lng.value, +lat.value);
        mark.setAttribute('transform', 'translate(' + p[0] + ' ' + p[1] + ')');
        mark.setAttribute('visibility', 'visible');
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
    lng.addEventListener('input', place);
    lat.addEventListener('input', place);
    place();
</script>
</body>
</html>
