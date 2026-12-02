<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>${status} | 校园无人机服务平台</title>
</head>
<body>
<main class="error-page">
    <div class="status num">${status}</div>
    <p><c:out value="${msg}"/></p>
    <a class="btn ghost" href="${ctx}/">回到首页</a>
</main>
</body>
</html>
