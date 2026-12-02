<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>申请配送 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="me"/>
<%@ include file="../common/nav.jspf" %>
<main class="page narrow">
    <a class="back" href="${ctx}/me">返回我的服务</a>
    <div class="head"><h1>申请配送</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form class="plate" method="post" action="${ctx}/me/orders">
        <div class="grid2">
            <label class="field">
                <span>物品类别</span>
                <select name="category" id="category">
                    <c:forEach items="${catalog}" var="it">
                        <option value="${it.category}" data-weight="${it.weight}" data-pickup="${it.pickup}"
                                data-hint="${it.hint}" ${it.category == o.category ? 'selected' : ''}>${it.category}</option>
                    </c:forEach>
                </select>
            </label>
            <label class="field" id="canteenField">
                <span>从哪个饭堂取餐</span>
                <select name="pickupId">
                    <c:forEach items="${canteens}" var="p">
                        <option value="${p.id}" ${p.id == o.pickupId ? 'selected' : ''}><c:out value="${p.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <p class="field wide hint" id="hint"></p>
            <label class="field wide">
                <span>送什么</span>
                <input type="text" name="item" value="${fn:escapeXml(o.item)}" maxlength="128" required
                       placeholder="如：黄焖鸡米饭一份，少辣">
            </label>
            <label class="field">
                <span>重量（克）</span>
                <input type="number" name="weightG" id="weight" value="${o.weightG}" min="1" max="2700" required>
            </label>
            <label class="field">
                <span>送到哪个接驳柜</span>
                <select name="placeId" required>
                    <c:forEach items="${targets}" var="p">
                        <option value="${p.id}" ${p.id == o.placeId ? 'selected' : ''}><c:out value="${p.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="field wide">
                <span>备注</span>
                <input type="text" name="remark" value="${fn:escapeXml(o.remark)}" maxlength="255"
                       placeholder="可选，如：到了打我电话">
            </label>
        </div>
        <p class="muted">无人机不在楼顶投放。货物送到地面接驳柜，吊放前会先看柜旁有没有人。人多时会等一会儿或改到备用点，送达后凭取件码取件。</p>
        <div class="form-actions">
            <button class="btn" type="submit">提交申请</button>
            <a class="btn ghost" href="${ctx}/me">取消</a>
        </div>
    </form>
</main>
<script>
    (function () {
        var cat = document.getElementById('category');
        var weight = document.getElementById('weight');
        var canteen = document.getElementById('canteenField');
        var hint = document.getElementById('hint');
        var first = true;

        function sync() {
            var o = cat.options[cat.selectedIndex];
            canteen.style.display = o.dataset.pickup ? 'none' : '';
            canteen.querySelector('select').disabled = !!o.dataset.pickup;
            hint.textContent = o.dataset.hint + (o.dataset.pickup ? '，从' + o.dataset.pickup + '取货。' : '。');
            if (!first || !weight.value) {
                weight.value = o.dataset.weight;
            }
            first = false;
        }

        cat.addEventListener('change', sync);
        sync();
    })();
</script>
</body>
</html>
