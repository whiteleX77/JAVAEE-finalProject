<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>登录 | 校园无人机巡检调度与实时监控平台</title>
</head>
<body>
<main class="login">
    <section class="chart" aria-label="肇庆校区作业区图">
        <svg viewBox="0 0 1720 1200">
            <%@ include file="common/mapdefs.jspf" %>
            <%@ include file="common/zones.jspf" %>
        </svg>
        <div class="legend">
            <span>肇庆校区作业区图</span>
            <span><i class="lz"></i>禁飞区 ${fn:length(zones)} 处</span>
        </div>
    </section>
    <section class="signin">
        <div class="site">广州应用科技学院 肇庆校区</div>
        <h1>校园无人机巡检<br>调度与实时监控平台</h1>
        <form method="post" action="${ctx}/login">
            <c:if test="${not empty error}">
                <div class="flash err"><c:out value="${error}"/></div>
            </c:if>
            <label class="field">
                <span>账号</span>
                <input type="text" name="username" value="${fn:escapeXml(username)}" required autofocus
                       autocomplete="username">
            </label>
            <label class="field">
                <span>密码</span>
                <input type="password" name="password" required autocomplete="current-password">
            </label>
            <button class="btn" type="submit">登录</button>
        </form>
    </section>
</main>
</body>
</html>
