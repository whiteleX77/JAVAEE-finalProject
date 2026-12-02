<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${f.category} | 无人机巡检调度台</title>
</head>
<body>
<c:set var="nav" value="findings"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/findings">返回巡检发现列表</a>
    <div class="head">
        <h1>${f.category}</h1>
        <span class="chip fs-${f.status}">${f.statusName}</span>
        <c:if test="${f.urgent}"><span class="tag-urgent">紧急</span></c:if>
        <c:if test="${f.status == 'NEW'}">
            <div class="actions">
                <c:if test="${sessionScope.user.admin}">
                    <form method="post" action="${ctx}/findings/${f.id}/delete"
                          onsubmit="return confirm('删除这条巡检发现？')">
                        <button class="btn ghost" type="submit">删除</button>
                    </form>
                </c:if>
                <a class="btn ghost" href="${ctx}/findings/${f.id}/edit">修改</a>
            </div>
        </c:if>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="问题位置">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:set var="pin" value="${f}"/>
                <%@ include file="pin.jspf" %>
            </svg>
        </div>
        <div>
            <div class="plate">
                <c:if test="${not empty f.photo}">
                    <img class="evidence" src="${ctx}${f.photo}" alt="现场照片">
                </c:if>
                <p class="desc"><c:out value="${f.description}"/></p>
                <dl class="kv num">
                    <dt>责任部门</dt>
                    <dd>${f.dept}</dd>
                    <dt>所属任务</dt>
                    <dd><a href="${ctx}/missions/${f.missionId}">${f.missionCode}</a>，<c:out
                            value="${f.routeName}"/>，${f.droneCode}</dd>
                    <dt>上报</dt>
                    <dd><c:out value="${f.reporterName}"/>，<fmt:formatDate value="${f.createdAt}"
                                                                           pattern="MM-dd HH:mm"/></dd>
                    <c:if test="${not empty f.handledAt}">
                        <dt>处理完成</dt>
                        <dd><fmt:formatDate value="${f.handledAt}" pattern="MM-dd HH:mm"/></dd>
                    </c:if>
                    <c:if test="${not empty f.checkedAt}">
                        <dt>复核通过</dt>
                        <dd><fmt:formatDate value="${f.checkedAt}" pattern="MM-dd HH:mm"/></dd>
                    </c:if>
                    <c:if test="${not empty f.note}">
                        <dt>说明</dt>
                        <dd><c:out value="${f.note}"/></dd>
                    </c:if>
                </dl>
            </div>
            <div class="plate flow">
                <c:choose>
                    <c:when test="${f.status == 'NEW'}">
                        <form method="post" action="${ctx}/findings/${f.id}/start">
                            <input type="text" name="note" placeholder="可写派给谁、预计何时到场" maxlength="255"
                                   aria-label="说明">
                            <button class="btn" type="submit">开始处理</button>
                        </form>
                    </c:when>
                    <c:when test="${f.status == 'DOING'}">
                        <form method="post" action="${ctx}/findings/${f.id}/done">
                            <input type="text" name="note" placeholder="处理结果，如：已清理并拍照留档" required
                                   maxlength="255" aria-label="处理结果">
                            <button class="btn" type="submit">处理完成</button>
                        </form>
                    </c:when>
                    <c:when test="${f.status == 'DONE' && sessionScope.user.admin}">
                        <form method="post" action="${ctx}/findings/${f.id}/check">
                            <button class="btn" type="submit">复核通过</button>
                        </form>
                        <form method="post" action="${ctx}/findings/${f.id}/reject">
                            <input type="text" name="note" placeholder="退回原因" required maxlength="255"
                                   aria-label="退回原因">
                            <button class="btn ghost" type="submit">退回重做</button>
                        </form>
                    </c:when>
                    <c:when test="${f.status == 'DONE'}">
                        <p class="muted">已处理，等待管理员复核。</p>
                    </c:when>
                    <c:otherwise><p class="muted">已复核，流程结束。</p></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>
</body>
</html>
