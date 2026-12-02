<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>修改密码 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="password"/>
<%@ include file="common/nav.jspf" %>
<main class="page">
    <div class="head"><h1>修改密码</h1></div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/password" class="plate narrow">
        <p class="muted lead">当前账号 <strong class="num"><c:out value="${sessionScope.user.username}"/></strong>，${sessionScope.user.roleName}</p>
        <div class="grid2">
            <label class="field wide">
                <span>原密码</span>
                <input type="password" name="old" required autocomplete="current-password">
            </label>
            <label class="field">
                <span>新密码，至少 6 位</span>
                <input type="password" name="now" required minlength="6" autocomplete="new-password">
            </label>
            <label class="field">
                <span>再输一次新密码</span>
                <input type="password" name="again" required minlength="6" autocomplete="new-password">
            </label>
        </div>
        <div class="form-actions">
            <button class="btn" type="submit">修改密码</button>
        </div>
    </form>
</main>
</body>
</html>
