<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>注册 | 校园无人机服务平台</title>
</head>
<body>
<main class="login">
    <section class="atlas" aria-label="肇庆校区作业区图">
        <figure>
            <svg viewBox="-44 -44 1776 1256">
                <clipPath id="sheet">
                    <rect width="1720" height="1200"/>
                </clipPath>
                <g clip-path="url(#sheet)">
                    <%@ include file="common/mapdefs.jspf" %>
                    <%@ include file="common/zones.jspf" %>
                </g>
                <%@ include file="common/graticule.jspf" %>
            </svg>
            <figcaption class="legend">
                <span>肇庆校区作业区图</span>
                <span><i class="lz"></i>禁飞区 ${fn:length(zones)} 处</span>
            </figcaption>
        </figure>
    </section>
    <section class="signin">
        <div class="signin-box wide">
            <div class="site">校园无人机服务平台</div>
            <h1>注册账号</h1>
            <form method="post" action="${ctx}/register" id="reg">
                <c:if test="${not empty error}">
                    <div class="flash err"><c:out value="${error}"/></div>
                </c:if>
                <div class="roles" role="radiogroup" aria-label="身份">
                    <label><input type="radio" name="role" value="STUDENT" ${u.role == 'TEACHER' || u.role == 'OPERATOR' ? '' : 'checked'}><span>学生</span></label>
                    <label><input type="radio" name="role" value="TEACHER" ${u.role == 'TEACHER' ? 'checked' : ''}><span>教师</span></label>
                    <label><input type="radio" name="role" value="OPERATOR" ${u.role == 'OPERATOR' ? 'checked' : ''}><span>值班员</span></label>
                </div>
                <div class="notice-op" data-for="OPERATOR">
                    <strong>值班员账号不开放注册，请联系管理员</strong>
                    <p><c:out value="${admin.realName}"/><c:if test="${not empty admin.phone}">，<span
                            class="num"><c:out value="${admin.phone}"/></span></c:if>。管理员登录后在“用户”里开通，并指定你的部门。</p>
                </div>
                <fieldset>
                    <div class="grid2">
                        <label class="field">
                            <span>账号，建议用学号或工号</span>
                            <input type="text" name="username" value="${fn:escapeXml(u.username)}" required
                                   pattern="[A-Za-z0-9_]{3,32}" title="3 到 32 位字母、数字或下划线" autocomplete="username">
                        </label>
                        <label class="field">
                            <span>姓名</span>
                            <input type="text" name="realName" value="${fn:escapeXml(u.realName)}" required maxlength="32"
                                   autocomplete="name">
                        </label>
                        <label class="field">
                            <span>手机</span>
                            <input type="text" name="phone" value="${fn:escapeXml(u.phone)}" required pattern="1[0-9]{10}"
                                   maxlength="11" title="1 开头的 11 位数字" autocomplete="tel">
                        </label>
                        <label class="field" data-for="STUDENT">
                            <span>默认送到哪栋宿舍</span>
                            <select name="placeId">
                                <option value="">以后再选</option>
                                <c:forEach items="${studentPlaces}" var="x">
                                    <option value="${x.id}" ${x.id == u.placeId ? 'selected' : ''}><c:out value="${x.name}"/></option>
                                </c:forEach>
                            </select>
                        </label>
                        <label class="field" data-for="TEACHER">
                            <span>默认送到哪栋楼</span>
                            <select name="placeId">
                                <option value="">以后再选</option>
                                <c:forEach items="${teacherPlaces}" var="x">
                                    <option value="${x.id}" ${x.id == u.placeId ? 'selected' : ''}><c:out value="${x.name}"/></option>
                                </c:forEach>
                            </select>
                        </label>
                        <label class="field">
                            <span>密码，至少 6 位</span>
                            <input type="password" name="pwd" required minlength="6" autocomplete="new-password">
                        </label>
                        <label class="field">
                            <span>再输一次密码</span>
                            <input type="password" name="again" required minlength="6" autocomplete="new-password">
                        </label>
                    </div>
                    <button class="btn" type="submit">注册并登录</button>
                </fieldset>
            </form>
            <p class="sign-note">已有账号？<a href="${ctx}/login">去登录</a></p>
        </div>
    </section>
</main>
<script>
    (function () {
        var form = document.getElementById('reg');

        function sync() {
            var r = form.querySelector('[name=role]:checked').value;
            form.querySelector('fieldset').hidden = r === 'OPERATOR';
            form.querySelectorAll('[data-for]').forEach(function (f) {
                var on = f.dataset.for === r;
                f.hidden = !on;
                var s = f.querySelector('select');
                if (s) {
                    s.disabled = !on;
                }
            });
        }

        form.addEventListener('change', sync);
        sync();
    })();
</script>
</body>
</html>
