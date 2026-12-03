<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>用户 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="users"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>用户</h1>
        <span class="count num">${page.total} 个账号</span>
        <div class="actions">
            <c:url var="eye" value="/users">
                <c:param name="kw" value="${kw}"/>
                <c:param name="role" value="${role}"/>
                <c:param name="enabled" value="${enabled}"/>
                <c:param name="page" value="${page.pageNum}"/>
                <c:if test="${!show}"><c:param name="show" value="true"/></c:if>
            </c:url>
            <a class="btn ghost" href="${eye}">${show ? '隐藏密码' : '显示密码'}</a>
            <a class="btn" href="${ctx}/users/new">新建账号</a>
        </div>
    </div>

    <form class="filters" method="get" action="${ctx}/users">
        <label class="field">
            <span>账号或姓名</span>
            <input type="text" name="kw" value="${fn:escapeXml(kw)}">
        </label>
        <label class="field">
            <span>角色</span>
            <select name="role">
                <option value="">全部角色</option>
                <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                <option value="OPERATOR" ${role == 'OPERATOR' ? 'selected' : ''}>值班员</option>
                <option value="TEACHER" ${role == 'TEACHER' ? 'selected' : ''}>教师</option>
                <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>学生</option>
            </select>
        </label>
        <label class="field">
            <span>状态</span>
            <select name="enabled">
                <option value="">全部状态</option>
                <option value="true" ${enabled == true ? 'selected' : ''}>启用</option>
                <option value="false" ${enabled != null && !enabled ? 'selected' : ''}>停用</option>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/users">清空条件</a>
    </form>

    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="strips">
        <div class="strip ustrip cap">
            <span class="band"></span><span>账号</span><span>密码</span><span>姓名</span><span>角色</span><span>手机</span>
            <span>创建日期</span><span>状态</span><span></span>
        </div>
        <c:forEach items="${page.list}" var="u">
            <div class="strip ustrip ${u.admin ? 'role-admin' : ''} ${u.enabled ? '' : 'closed'}">
                <span class="band"></span>
                <span class="code"><c:out value="${u.username}"/></span>
                <span class="num">
                    <c:choose>
                        <c:when test="${u.admin}"><span class="muted">管理员不显示</span></c:when>
                        <c:when test="${show}"><c:out value="${plain[u.id]}"/></c:when>
                        <c:otherwise><span class="muted">••••••</span></c:otherwise>
                    </c:choose>
                </span>
                <span><c:out value="${u.realName}"/><c:if test="${u.id == sessionScope.user.id}"><span
                        class="sub">当前登录</span></c:if></span>
                <span>${u.roleName}${u.pending ? '，待核对' : ''}<c:choose>
                    <c:when test="${u.pending}">
                        <form method="post" action="${ctx}/users/${u.id}/verify">
                            <button class="btn sm ghost" type="submit">核对通过</button>
                        </form>
                    </c:when>
                    <c:when test="${not empty u.dept || not empty u.placeName}">
                        <span class="sub"><c:out value="${empty u.dept ? u.placeName : u.dept}"/></span>
                    </c:when>
                </c:choose></span>
                <span class="num muted"><c:out value="${empty u.phone ? '未填' : u.phone}"/></span>
                <span class="num muted"><fmt:formatDate value="${u.createdAt}" pattern="yyyy-MM-dd"/></span>
                <span class="state">${u.enabled ? '启用' : '停用'}</span>
                <span class="ops">
                    <a href="${ctx}/users/${u.id}/edit">编辑</a>
                    <c:if test="${u.id != sessionScope.user.id}">
                        <form method="post" action="${ctx}/users/${u.id}/toggle">
                            <button class="link-btn" type="submit">${u.enabled ? '停用' : '启用'}</button>
                        </form>
                        <form method="post" action="${ctx}/users/${u.id}/delete"
                              onsubmit="return confirm('删除账号 ${u.username}？删除后不能登录，历史单据里保留姓名。')">
                            <button class="link-btn danger" type="submit">删除</button>
                        </form>
                    </c:if>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的账号。</div></c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="href" value="/users">
                    <c:param name="kw" value="${kw}"/>
                    <c:param name="role" value="${role}"/>
                    <c:param name="enabled" value="${enabled}"/>
                    <c:param name="page" value="${n}"/>
                    <c:if test="${show}"><c:param name="show" value="true"/></c:if>
                </c:url>
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${href}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">第 ${page.pageNum} 页，共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
