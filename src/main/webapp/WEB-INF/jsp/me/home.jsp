<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>我的服务 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="me"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>你好，<c:out value="${sessionScope.user.realName}"/></h1>
        <form class="inline-place" method="post" action="${ctx}/me/place">
            <label>默认送到
                <select name="placeId" onchange="this.form.submit()">
                    <option value="">未设置</option>
                    <c:forEach items="${targets}" var="p">
                        <option value="${p.id}" ${p.id == sessionScope.user.placeId ? 'selected' : ''}><c:out value="${p.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <noscript><button class="btn ghost" type="submit">保存</button></noscript>
        </form>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <c:if test="${sessionScope.user.pending}">
        <div class="notice-op">
            <strong>教师身份等管理员核对</strong>
            <p>核对后可以申请教学资料、实验耗材、急救包和 AED。现在可以申请外卖、快递、药品，也可以上报问题。</p>
        </div>
    </c:if>
    <section class="catalog">
        <c:forEach items="${catalog}" var="it">
            <a class="item ${it.urgent ? 'urgent' : ''}" href="${ctx}/me/orders/new?category=${it.category}">
                <strong>${it.category}</strong>
                <span>${it.hint}</span>
            </a>
        </c:forEach>
        <a class="item report" href="${ctx}/me/reports/new">
            <strong>上报问题</strong>
            <span>积水、设施损坏、消防隐患、有人受伤，值班员会派无人机先去核实</span>
        </a>
    </section>

    <div class="grid2 me-cols">
        <section>
            <h2 class="sec">进行中的配送</h2>
            <div class="strips">
                <c:forEach items="${open}" var="o">
                    <%@ include file="ostrip.jspf" %>
                </c:forEach>
                <c:if test="${empty open}"><div class="empty">没有进行中的配送。</div></c:if>
            </div>
            <c:if test="${not empty done}">
                <h2 class="sec">最近完成</h2>
                <div class="strips">
                    <c:forEach items="${done}" var="o">
                        <%@ include file="ostrip.jspf" %>
                    </c:forEach>
                </div>
                <p><a href="${ctx}/me/orders">全部配送记录</a></p>
            </c:if>
        </section>
        <section>
            <h2 class="sec">最新通知</h2>
            <div class="strips">
                <c:forEach items="${notices}" var="n">
                    <div class="strip nstrip ${n.isRead ? 'read' : ''}">
                        <span class="band"></span>
                        <span class="num"><fmt:formatDate value="${n.createdAt}" pattern="MM-dd HH:mm"/></span>
                        <span><c:out value="${n.text}"/></span>
                    </div>
                </c:forEach>
                <c:if test="${empty notices}"><div class="empty">还没有通知。</div></c:if>
            </div>
            <p><a href="${ctx}/notices">全部通知</a></p>
            <h2 class="sec">我的上报</h2>
            <div class="strips">
                <c:forEach items="${reports}" var="f">
                    <div class="strip fstrip fs-${f.status}">
                        <span class="band"></span>
                        <span><a href="${ctx}/me/reports/${f.id}"><strong>${f.category}</strong></a>
                            <span class="sub"><c:out value="${f.description}"/></span></span>
                        <span class="num"><fmt:formatDate value="${f.createdAt}" pattern="MM-dd HH:mm"/></span>
                        <span class="state">${f.statusName}</span>
                    </div>
                </c:forEach>
                <c:if test="${empty reports}"><div class="empty">还没有上报过问题。</div></c:if>
            </div>
        </section>
    </div>
</main>
</body>
</html>
