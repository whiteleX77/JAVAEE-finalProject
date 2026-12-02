<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>我的评价 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myratings"/>
<%@ include file="../common/nav.jspf" %>
<main class="page narrow">
    <div class="head">
        <h1>我的评价</h1>
        <span class="count num">${fn:length(list)} 条</span>
    </div>
    <div class="strips">
        <c:forEach items="${list}" var="r">
            <div class="strip rtstrip ${r.stars <= 2 ? 'low' : ''}">
                <span class="band"></span>
                <span class="stars" aria-label="${r.stars} 星">${fn:substring('★★★★★', 0, r.stars)}<i>${fn:substring('★★★★★', r.stars, 5)}</i></span>
                <span><c:out value="${empty r.comment ? '没有写评语' : r.comment}"/>
                    <span class="sub">${r.kind}：<c:out value="${r.subject}"/></span></span>
                <span>${r.dept}</span>
                <span class="num"><fmt:formatDate value="${r.createdAt}" pattern="MM-dd HH:mm"/></span>
            </div>
        </c:forEach>
        <c:if test="${empty list}"><div class="empty">还没有评价。配送签收后、上报处理完后可以评价。</div></c:if>
    </div>
</main>
</body>
</html>
