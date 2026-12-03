<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>任务 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="missions"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>飞行任务</h1>
        <span class="count num">${page.total} 个</span>
        <div class="actions"><a class="btn" href="${ctx}/missions/new">新建巡检任务</a></div>
    </div>

    <form class="filters" method="get" action="${ctx}/missions">
        <label class="field">
            <span>编号、航线或名称</span>
            <input type="text" name="kw" value="${fn:escapeXml(kw)}">
        </label>
        <label class="field">
            <span>类型</span>
            <select name="type">
                <option value="">全部类型</option>
                <option value="PATROL" ${type == 'PATROL' ? 'selected' : ''}>巡检</option>
                <option value="DELIVERY" ${type == 'DELIVERY' ? 'selected' : ''}>配送</option>
                <option value="VERIFY" ${type == 'VERIFY' ? 'selected' : ''}>核实</option>
                <option value="SCOUT" ${type == 'SCOUT' ? 'selected' : ''}>气象侦察</option>
            </select>
        </label>
        <label class="field">
            <span>状态</span>
            <select name="status">
                <option value="">全部状态</option>
                <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>待执行</option>
                <option value="FLYING" ${status == 'FLYING' ? 'selected' : ''}>执行中</option>
                <option value="DONE" ${status == 'DONE' ? 'selected' : ''}>已完成</option>
                <option value="ABORTED" ${status == 'ABORTED' ? 'selected' : ''}>已中止</option>
            </select>
        </label>
        <label class="field">
            <span>无人机</span>
            <select name="droneId">
                <option value="">全部</option>
                <c:forEach items="${drones}" var="d">
                    <option value="${d.id}" ${d.id == droneId ? 'selected' : ''}>${d.code}</option>
                </c:forEach>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
        <a href="${ctx}/missions">清空条件</a>
    </form>

    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="strips">
        <div class="strip mstrip cap">
            <span class="band"></span><span>编号</span><span>任务与无人机</span><span>状态</span>
            <span>计划与实际时间</span><span>里程</span><span>耗电</span><span></span>
        </div>
        <c:forEach items="${page.list}" var="m">
            <div class="strip mstrip go st-${m.status}">
                <span class="band"></span>
                <span><a class="code go-link" href="${ctx}/missions/${m.id}">${m.code}</a></span>
                <span><span class="type-tag ty-${m.type}">${m.typeName}</span><c:out value="${m.name}"/>
                    <span class="sub">${m.droneCode}，${m.modelName}，<c:out value="${m.userName}"/></span></span>
                <span class="state">${m.statusName}</span>
                <span class="num">
                    <fmt:formatDate value="${m.planTime}" pattern="MM-dd HH:mm"/> 计划
                    <c:if test="${not empty m.startTime}">
                        <span class="sub"><fmt:formatDate value="${m.startTime}" pattern="HH:mm"/> 起飞<c:if
                                test="${not empty m.endTime}">，用时 ${m.minutes} 分钟</c:if></span>
                    </c:if>
                </span>
                <span class="num">${empty m.distance ? '—' : m.distance.toString().concat(' m')}</span>
                <span class="num">${empty m.batteryUsed ? '—' : m.batteryUsed.toString().concat('%')}</span>
                <span class="ops">
                    <c:if test="${m.status == 'PENDING' && m.type == 'DELIVERY'}">
                        <a class="btn sm" href="${ctx}/orders/${m.orderId}">去起飞</a>
                    </c:if>
                    <c:if test="${m.status == 'PENDING' && m.type != 'DELIVERY'}">
                        <form method="post" action="${ctx}/missions/${m.id}/start"
                              onsubmit="return confirm('派发 ${m.code}？派发前会按当前风况做风扰评估。')">
                            <button class="btn sm" type="submit" data-wait="派发中">派发</button>
                        </form>
                        <form method="post" action="${ctx}/missions/${m.id}/delete"
                              onsubmit="return confirm('删除 ${m.code}？')">
                            <button class="link-btn danger" type="submit">删除</button>
                        </form>
                    </c:if>
                    <c:if test="${m.status == 'FLYING'}">
                        <a href="${ctx}/monitor">看大屏</a>
                    </c:if>
                    <a href="${ctx}/missions/${m.id}">详情</a>
                </span>
            </div>
        </c:forEach>
        <c:if test="${empty page.list}"><div class="empty">没有符合条件的任务。</div></c:if>
    </div>

    <c:if test="${page.pages > 1}">
        <nav class="pager num">
            <c:forEach items="${page.navigatepageNums}" var="n">
                <c:url var="u" value="/missions">
                    <c:param name="kw" value="${kw}"/>
                    <c:param name="status" value="${status}"/>
                    <c:param name="droneId" value="${droneId}"/>
                    <c:param name="type" value="${type}"/>
                    <c:param name="page" value="${n}"/>
                </c:url>
                <c:choose>
                    <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                    <c:otherwise><a href="${u}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <span class="total">第 ${page.pageNum} 页，共 ${page.pages} 页</span>
        </nav>
    </c:if>
</main>
</body>
</html>
