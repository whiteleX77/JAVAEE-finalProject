<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>服务评价 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="ratings"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>服务评价</h1>
        <span class="count num">${page.total} 条</span>
    </div>
    <c:if test="${not empty summary}">
        <div class="kpis num">
            <c:forEach items="${summary}" var="s">
                <div class="kpi"><span>${s.dept}</span><b>${s.avg}</b><small>星，${s.n} 条<c:if
                        test="${s.low > 0}">，${s.low} 条两星及以下</c:if></small></div>
            </c:forEach>
        </div>
    </c:if>
    <form class="filters" method="get" action="${ctx}/ratings">
        <label class="field">
            <span>评价对象</span>
            <select name="kind">
                <option value="">全部</option>
                <option value="配送" ${kind == '配送' ? 'selected' : ''}>配送</option>
                <option value="上报" ${kind == '上报' ? 'selected' : ''}>上报处理</option>
            </select>
        </label>
        <label class="field">
            <span>星级</span>
            <select name="stars">
                <option value="">全部</option>
                <c:forEach begin="1" end="5" var="n">
                    <option value="${6 - n}" ${stars == 6 - n ? 'selected' : ''}>${6 - n} 星</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>部门</span>
            <select name="dept">
                <option value="">全部部门</option>
                <c:forEach items="${depts}" var="x">
                    <option value="${x}" ${x == dept ? 'selected' : ''}>${x}</option>
                </c:forEach>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/ratings">清空条件</a>
    </form>
    <div class="strips">
        <c:forEach items="${page.list}" var="r">
            <div class="strip rtstrip ${r.stars <= 2 ? 'low' : ''}">
                <span class="band"></span>
                <span class="stars" aria-label="${r.stars} 星">${fn:substring('★★★★★', 0, r.stars)}<i>${fn:substring('★★★★★', r.stars, 5)}</i></span>
                <span><c:out value="${empty r.comment ? '没有写评语' : r.comment}"/>
                    <span class="sub">${r.kind}：<c:out value="${r.subject}"/></span></span>
                <span><c:out value="${r.userName}"/><span class="sub">${r.userRole == 'TEACHER' ? '教师' : '学生'}，${r.dept}</span></span>
                <span class="num"><fmt:formatDate value="${r.createdAt}" pattern="MM-dd HH:mm"/></span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">还没有评价。</div></c:if>
    </div>
    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="u" value="/ratings">
                    <c:param name="kind" value="${kind}"/>
                    <c:param name="stars" value="${stars}"/>
                    <c:param name="dept" value="${dept}"/>
                    <c:param name="page" value="${n}"/>
                </c:url>
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${u}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
