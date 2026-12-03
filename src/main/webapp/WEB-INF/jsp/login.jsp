<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>登录 | 校园无人机服务平台</title>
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
        <div class="signin-box">
            <img class="logo" src="${ctx}/static/img/logo.svg?v=${applicationScope.ver}" alt="" width="56" height="56">
            <div class="site">广州应用科技学院 肇庆校区</div>
            <h1>校园无人机服务平台</h1>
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
            <p class="sign-note">没有账号？<a href="${ctx}/register">学生、教师注册</a></p>
            <p class="muted sign-note">师生登录后可以申请配送、上报问题。值班员和管理员登录后进入调度台。</p>
        </div>
    </section>
</main>
</body>
</html>
