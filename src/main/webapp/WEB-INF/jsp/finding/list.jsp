<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>上报与发现 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="findings"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>上报与发现</h1>
        <span class="count num">${page.total} 条</span>
        <div class="actions"><a class="btn" href="${ctx}/findings/new">登记巡检发现</a></div>
    </div>
    <form class="filters" method="get" action="${ctx}/findings">
        <label class="field">
            <span>来源</span>
            <select name="source">
                <option value="">全部来源</option>
                <option value="PUBLIC" ${source == 'PUBLIC' ? 'selected' : ''}>师生上报</option>
                <option value="DRONE" ${source == 'DRONE' ? 'selected' : ''}>巡检发现</option>
            </select>
        </label>
        <label class="field">
            <span>问题类型</span>
            <select name="category">
                <option value="">全部类型</option>
                <c:forEach items="${categories}" var="x">
                    <option value="${x}" ${x == category ? 'selected' : ''}>${x}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field">
            <span>状态</span>
            <select name="status">
                <option value="">全部状态</option>
                <option value="OPEN" ${status == 'OPEN' ? 'selected' : ''}>待办</option>
                <option value="NEW" ${status == 'NEW' ? 'selected' : ''}>待处理或待核实</option>
                <option value="VERIFYING" ${status == 'VERIFYING' ? 'selected' : ''}>核实中</option>
                <option value="FALSE" ${status == 'FALSE' ? 'selected' : ''}>不属实</option>
                <option value="DOING" ${status == 'DOING' ? 'selected' : ''}>处理中</option>
                <option value="DONE" ${status == 'DONE' ? 'selected' : ''}>已处理</option>
                <option value="CHECKED" ${status == 'CHECKED' ? 'selected' : ''}>已复核</option>
            </select>
        </label>
        <label class="field">
            <span>责任部门</span>
            <select name="dept">
                <option value="">全部部门</option>
                <c:forEach items="${depts}" var="x">
                    <option value="${x}" ${x == dept ? 'selected' : ''}>${x}</option>
                </c:forEach>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/findings">清空条件</a>
    </form>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="巡检发现分布图">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:forEach items="${marks}" var="pin">
                    <a href="${ctx}/findings/${pin.id}"><%@ include file="pin.jspf" %></a>
                </c:forEach>
            </svg>
            <p class="hint">图钉颜色：红色待处理或待核实，品红核实中，琥珀处理中，蓝色已处理，绿色已复核，灰色不属实。带感叹号的是紧急问题。</p>
        </div>
        <div>
            <div class="strips">
                <c:forEach items="${page.list}" var="f">
                    <c:set var="own" value="${sessionScope.user.admin || sessionScope.user.dept == f.dept}"/>
                    <div class="strip fstrip go fs-${f.status}" data-id="${f.id}">
                        <span class="band"></span>
                        <span>
                            <a class="go-link" href="${ctx}/findings/${f.id}"><strong>${f.category}</strong></a>
                            <c:if test="${f.urgent}"><span class="tag-urgent">紧急</span></c:if>
                            <c:if test="${f.source == 'PUBLIC'}"><span class="tag-pub">师生上报</span></c:if>
                            <span class="sub"><c:out value="${f.description}"/></span>
                        </span>
                        <span>${f.dept}<span class="sub num"><fmt:formatDate value="${f.createdAt}"
                                                                              pattern="MM-dd HH:mm"/></span></span>
                        <span class="state">${f.statusName}<c:if
                                test="${own && (f.status == 'NEW' || f.status == 'VERIFYING' || f.status == 'DOING')
                                        || f.status == 'DONE' && sessionScope.user.admin}"><span
                                class="btn sm ${f.status == 'NEW' || f.status == 'VERIFYING' ? '' : 'ghost'}">${f.status == 'DOING' ? '填结果' : f.status == 'DONE' ? '去复核'
                                : f.status == 'VERIFYING' ? '填结果' : f.source == 'PUBLIC' ? '去核实' : '去处理'}</span></c:if></span>
                    </div>
                </c:forEach>
                <c:if test="${empty page.list}"><div class="empty">没有符合条件的记录。</div></c:if>
            </div>
            <c:if test="${page.pages > 1}">
                <nav class="pager num">
                    <c:forEach items="${page.navigatepageNums}" var="n">
                        <c:url var="u" value="/findings">
                            <c:param name="category" value="${category}"/>
                            <c:param name="status" value="${status}"/>
                            <c:param name="dept" value="${dept}"/>
                            <c:param name="source" value="${source}"/>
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
        </div>
    </div>
</main>
<script>
    document.querySelectorAll('.fstrip[data-id]').forEach(function (el) {
        var pin = document.querySelector('.pin[data-id="' + el.dataset.id + '"]');
        el.addEventListener('mouseenter', function () { el.classList.add('hl'); if (pin) pin.classList.add('hl'); });
        el.addEventListener('mouseleave', function () { el.classList.remove('hl'); if (pin) pin.classList.remove('hl'); });
    });
</script>
</body>
</html>
