<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty u.id ? '新建账号' : '编辑账号'} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="users"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/users">返回用户列表</a>
    <div class="head"><h1>${empty u.id ? '新建账号' : '编辑账号'}</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/users/save" class="plate narrow">
        <c:if test="${not empty u.id}"><input type="hidden" name="id" value="${u.id}"></c:if>
        <div class="grid2">
            <label class="field">
                <span>账号</span>
                <c:choose>
                    <c:when test="${empty u.id}">
                        <input type="text" name="username" value="${fn:escapeXml(u.username)}" required
                               pattern="[A-Za-z0-9_]{3,32}" placeholder="3 到 32 位字母、数字或下划线">
                    </c:when>
                    <c:otherwise>
                        <input type="text" value="${fn:escapeXml(u.username)}" disabled>
                        <input type="hidden" name="username" value="${fn:escapeXml(u.username)}">
                    </c:otherwise>
                </c:choose>
            </label>
            <label class="field">
                <span>姓名</span>
                <input type="text" name="realName" value="${fn:escapeXml(u.realName)}" required maxlength="32">
            </label>
            <label class="field">
                <span>角色</span>
                <c:choose>
                    <c:when test="${u.id == sessionScope.user.id}">
                        <input type="text" value="${u.roleName}，不能改自己的角色" disabled>
                        <input type="hidden" name="role" value="${u.role}">
                    </c:when>
                    <c:otherwise>
                        <select name="role" id="role">
                            <option value="OPERATOR">部门值班员</option>
                            <option value="ADMIN" ${u.role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                            <option value="TEACHER" ${u.role == 'TEACHER' ? 'selected' : ''}>教师</option>
                            <option value="STUDENT" ${u.role == 'STUDENT' ? 'selected' : ''}>学生</option>
                        </select>
                    </c:otherwise>
                </c:choose>
            </label>
            <label class="field" data-for="OPERATOR">
                <span>所属部门</span>
                <select name="dept">
                    <c:forEach items="${depts}" var="x">
                        <option value="${x}" ${x == u.dept ? 'selected' : ''}>${x}</option>
                    </c:forEach>
                </select>
            </label>
            <label class="field" data-for="TEACHER">
                <span>默认送达地点</span>
                <select name="placeId">
                    <option value="">不设置</option>
                    <c:forEach items="${teacherPlaces}" var="x">
                        <option value="${x.id}" ${x.id == u.placeId ? 'selected' : ''}><c:out value="${x.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="field" data-for="STUDENT">
                <span>默认送达地点</span>
                <select name="placeId">
                    <option value="">不设置</option>
                    <c:forEach items="${studentPlaces}" var="x">
                        <option value="${x.id}" ${x.id == u.placeId ? 'selected' : ''}><c:out value="${x.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="field">
                <span>手机</span>
                <input type="text" name="phone" value="${fn:escapeXml(u.phone)}" pattern="1[0-9]{10}" maxlength="11">
            </label>
            <label class="field wide">
                <span>${empty u.id ? '初始密码，至少 6 位' : '重置密码，不改就留空'}</span>
                <input type="password" name="pwd" minlength="6" autocomplete="new-password" ${empty u.id ? 'required' : ''}>
            </label>
        </div>
        <div class="form-actions">
            <button class="btn" type="submit">保存</button>
            <a class="btn ghost" href="${ctx}/users">取消</a>
        </div>
    </form>
</main>
<script>
    (function () {
        var role = document.getElementById('role');

        function sync() {
            var r = role ? role.value : '${u.role}';
            document.querySelectorAll('[data-for]').forEach(function (f) {
                var on = f.dataset.for === r;
                f.style.display = on ? '' : 'none';
                f.querySelector('select').disabled = !on;
            });
        }

        if (role) {
            role.addEventListener('change', sync);
        }
        sync();
    })();
</script>
</body>
</html>
