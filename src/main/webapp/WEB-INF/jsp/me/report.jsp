<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${f.category} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myreports"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/me/reports">返回我的上报</a>
    <div class="head">
        <h1>${f.category}</h1>
        <span class="chip fs-${f.status}">${f.statusName}</span>
        <c:if test="${f.urgent}"><span class="tag-urgent">紧急</span></c:if>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="问题位置">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:set var="pin" value="${f}"/>
                <%@ include file="../finding/pin.jspf" %>
            </svg>
        </div>
        <div>
            <div class="plate">
                <c:if test="${not empty f.photo}"><img class="evidence" src="${ctx}${f.photo}" alt="现场照片"></c:if>
                <p class="desc"><c:out value="${f.description}"/></p>
                <dl class="kv num">
                    <dt>处理部门</dt><dd>${f.dept}</dd>
                    <dt>上报时间</dt><dd><fmt:formatDate value="${f.createdAt}" pattern="MM-dd HH:mm"/></dd>
                    <c:if test="${not empty f.verifyDrone}">
                        <dt>核实</dt><dd>${f.verifyDrone}<c:if test="${not empty f.arrivedAt}">，<fmt:formatDate
                            value="${f.arrivedAt}" pattern="HH:mm"/> 到达现场</c:if>，
                        <a href="${ctx}/me/flights/${f.verifyMissionId}">回放核实飞行</a></dd>
                    </c:if>
                    <c:if test="${not empty f.verifyNote}"><dt>核实结果</dt><dd><c:out value="${f.verifyNote}"/></dd></c:if>
                    <c:if test="${not empty aids}">
                        <dt>急救物资</dt>
                        <dd><c:forEach items="${aids}" var="x"><div><a
                                href="${ctx}/me/orders/${x.id}">${x.category}</a>，${x.statusName}</div></c:forEach></dd>
                    </c:if>
                    <c:if test="${not empty f.note}"><dt>处理说明</dt><dd><c:out value="${f.note}"/></dd></c:if>
                    <c:if test="${not empty f.handledAt}">
                        <dt>处理完成</dt><dd><fmt:formatDate value="${f.handledAt}" pattern="MM-dd HH:mm"/></dd>
                    </c:if>
                </dl>
            </div>
            <c:if test="${f.status == 'DONE' || f.status == 'CHECKED' || f.status == 'FALSE'}">
                <div class="plate">
                    <c:choose>
                        <c:when test="${not empty f.stars}">
                            <p>你的评价：<span class="stars">${fn:substring('★★★★★', 0, f.stars)}</span></p>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${ctx}/me/reports/${f.id}/rate" class="rate">
                                <span>给这次处理打分</span>
                                <span class="star-pick">
                                    <c:forEach begin="1" end="5" var="n">
                                        <input type="radio" name="stars" value="${6 - n}" id="s${6 - n}" ${n == 1 ? 'checked' : ''}>
                                        <label for="s${6 - n}" title="${6 - n} 星">★</label>
                                    </c:forEach>
                                </span>
                                <input type="text" name="comment" maxlength="255" aria-label="评价内容" placeholder="处理得及时吗？（可不填）">
                                <button class="btn" type="submit">提交评价</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </div>
    </div>
</main>
</body>
</html>
