<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>服务单 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="orders"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>服务单</h1>
        <span class="count num">${page.total} 张</span>
    </div>
    <form class="filters" method="get" action="${ctx}/orders">
        <label class="field">
            <span>状态</span>
            <select name="status">
                <option value="">全部状态</option>
                <option value="TODO" ${status == 'TODO' ? 'selected' : ''}>全部待办</option>
                <option value="WAIT" ${status == 'WAIT' ? 'selected' : ''}>待派</option>
                <c:forEach items="${['SUBMITTED', 'QUEUED', 'ASSIGNED', 'DELIVERING', 'DELIVERED', 'DONE', 'REJECTED', 'CANCELLED']}"
                           var="x">
                    <option value="${x}" ${x == status ? 'selected' : ''}>${x == 'SUBMITTED' ? '待受理' : x == 'QUEUED' ? '排队中'
                            : x == 'ASSIGNED' ? '待起飞' : x == 'DELIVERING' ? '配送中' : x == 'DELIVERED' ? '已送达'
                            : x == 'DONE' ? '已签收' : x == 'REJECTED' ? '未受理' : '已取消'}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>物品</span>
            <select name="category">
                <option value="">全部物品</option>
                <c:forEach items="${catalog}" var="x">
                    <option value="${x.category}" ${x.category == category ? 'selected' : ''}>${x.category}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>负责部门</span>
            <select name="dept">
                <option value="">全部部门</option>
                <c:forEach items="${depts}" var="x">
                    <option value="${x}" ${x == dept ? 'selected' : ''}>${x}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>单号或申请人</span>
            <input type="text" name="kw" value="${fn:escapeXml(kw)}">
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/orders?dept=">清空条件</a>
    </form>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="strips">
        <c:forEach items="${page.list}" var="o">
            <c:set var="own" value="${sessionScope.user.admin || sessionScope.user.dept == o.dept}"/>
            <div class="strip ostrip go os-${o.status}">
                <span class="band"></span>
                <span class="num"><a class="go-link" href="${ctx}/orders/${o.id}">${o.code}</a>
                    <span class="sub"><fmt:formatDate value="${o.createdAt}" pattern="MM-dd HH:mm"/></span></span>
                <span><strong>${o.category}</strong><c:if test="${o.urgent}"><span class="tag-urgent">紧急</span></c:if><c:if
                        test="${o.postponed > 0}"><span class="tag-late">顺延 ${o.postponed} 次</span></c:if>
                    <span class="sub"><c:out value="${o.item}"/></span></span>
                <span><c:out value="${o.pickupName}"/> 到 <c:out value="${o.targetName}"/>
                    <span class="sub"><c:out value="${o.userName}"/>，${o.userRole == 'TEACHER' ? '教师' : '学生'}</span></span>
                <span>${o.dept}<span class="sub num">${empty o.droneCode ? '' : o.droneCode}</span></span>
                <span class="state">${o.statusName}</span>
                <span class="ops">
                    <c:choose>
                        <c:when test="${own && o.status == 'SUBMITTED'}">
                            <form method="post" action="${ctx}/orders/${o.id}/accept">
                                <button class="btn sm" type="submit" data-wait="正在选机">受理</button>
                            </form>
                        </c:when>
                        <c:when test="${own && o.status == 'QUEUED'}">
                            <form method="post" action="${ctx}/orders/${o.id}/assign">
                                <button class="btn sm" type="submit" data-wait="正在选机">派机</button>
                            </form>
                        </c:when>
                        <c:when test="${own && o.status == 'ASSIGNED'}">
                            <form method="post" action="${ctx}/orders/${o.id}/takeoff">
                                <button class="btn sm" type="submit" data-wait="正在起飞">备好货，起飞</button>
                            </form>
                        </c:when>
                        <c:when test="${o.status == 'DELIVERING'}"><a class="btn sm ghost" href="${ctx}/monitor">看飞行</a></c:when>
                        <c:otherwise><a class="btn sm ghost" href="${ctx}/orders/${o.id}">详情</a></c:otherwise>
                    </c:choose>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的服务单。</div></c:if>
    </div>
    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="u" value="/orders">
                    <c:param name="status" value="${status}"/>
                    <c:param name="category" value="${category}"/>
                    <c:param name="dept" value="${dept}"/>
                    <c:param name="kw" value="${kw}"/>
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
