<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${mission.code} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="missions"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/missions">返回任务列表</a>
    <div class="head">
        <h1 class="num">${mission.code}</h1>
        <span class="chip st-${mission.status}">${mission.statusName}</span>
        <span class="type-tag ty-${mission.type}">${mission.typeName}</span>
        <div class="actions">
            <c:if test="${mission.status != 'PENDING' && mission.type == 'PATROL'}">
                <a class="btn ghost" href="${ctx}/findings/new?missionId=${mission.id}">上报发现</a>
            </c:if>
            <c:if test="${mission.status == 'PENDING' && mission.type != 'DELIVERY'}">
                <form method="post" action="${ctx}/missions/${mission.id}/delete"
                      onsubmit="return confirm('删除 ${mission.code}？')">
                    <button class="btn ghost" type="submit">删除</button>
                </form>
                <form method="post" action="${ctx}/missions/${mission.id}/start">
                    <button class="btn" type="submit">派发起飞</button>
                </form>
            </c:if>
            <c:if test="${mission.status == 'PENDING' && mission.type == 'DELIVERY'}">
                <a class="btn" href="${ctx}/orders/${mission.orderId}">到服务单装货起飞</a>
            </c:if>
            <c:if test="${mission.status == 'FLYING'}">
                <a class="btn ghost" href="${ctx}/monitor">看实时大屏</a>
                <form method="post" action="${ctx}/missions/${mission.id}/abort"
                      onsubmit="return confirm('让 ${mission.droneCode} 中止任务并返航？')">
                    <button class="btn" type="submit">中止返航</button>
                </form>
            </c:if>
        </div>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg id="rp-svg" data-planned="1" viewBox="0 0 1720 1200" role="img" aria-label="计划航线与实际轨迹">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:choose>
                    <c:when test="${not empty route}">
                        <polyline class="leg" points="${planned}"/>
                        <polyline class="route-casing" points="${route.svgPoints}"/>
                        <polyline class="route-line" points="${route.svgPoints}"/>
                    </c:when>
                    <c:otherwise>
                        <polyline class="route-casing" points="${planned}"/>
                        <polyline class="route-line" points="${planned}"/>
                    </c:otherwise>
                </c:choose>
                <g class="pad" transform="translate(${drone.homeX} ${drone.homeY})">
                    <rect x="-14" y="-14" width="28" height="28"/>
                    <text y="40" text-anchor="middle">${drone.code}</text>
                </g>
                <c:forEach items="${findings}" var="pin">
                    <a href="${ctx}/findings/${pin.id}"><%@ include file="../finding/pin.jspf" %></a>
                </c:forEach>
                <g id="rp-layer"></g>
            </svg>
            <p class="hint">品红线是计划航线<c:if test="${not empty route}">，虚线是起降点往返航段</c:if>，墨色细线是遥测记录的实际轨迹（${points} 个点），红点是出问题的位置，灰点是正常节点<c:if
                    test="${not empty findings}">，图钉是这次任务上报的问题</c:if>。</p>
        </div>
        <div>
            <c:if test="${mission.status != 'PENDING'}">
                <%@ include file="../common/replay.jspf" %>
            </c:if>
            <div class="plate">
                <dl class="kv num">
                    <dt>${empty route ? '任务' : '航线'}</dt>
                    <dd><c:choose><c:when test="${not empty route}"><a href="${ctx}/routes/${mission.routeId}"><c:out
                            value="${mission.routeName}"/></a></c:when><c:otherwise><c:out value="${mission.title}"/></c:otherwise></c:choose><c:if
                            test="${not empty mission.orderId}">，<a href="${ctx}/orders/${mission.orderId}">看服务单</a></c:if>
                    </dd>
                    <c:if test="${not empty notes}">
                        <dt>航线处理</dt><dd><c:forEach items="${notes}" var="x"><div><c:out value="${x}"/></div></c:forEach></dd>
                    </c:if>
                    <dt>无人机</dt><dd>${mission.droneCode}，${mission.modelName}</dd>
                    <dt>创建人</dt><dd><c:out value="${mission.userName}"/></dd>
                    <dt>计划起飞</dt><dd><fmt:formatDate value="${mission.planTime}" pattern="yyyy-MM-dd HH:mm"/></dd>
                    <dt>实际起降</dt>
                    <dd><c:choose><c:when test="${empty mission.startTime}">还没起飞</c:when><c:otherwise>
                        <fmt:formatDate value="${mission.startTime}" pattern="MM-dd HH:mm:ss"/> 起飞<c:if
                            test="${not empty mission.endTime}">，<fmt:formatDate value="${mission.endTime}"
                                                                                pattern="HH:mm:ss"/> 落地</c:if>
                    </c:otherwise></c:choose></dd>
                    <dt>里程与耗电</dt>
                    <dd><c:choose><c:when test="${empty mission.distance}">落地后统计</c:when>
                        <c:otherwise>${mission.distance} m，${mission.batteryUsed}%</c:otherwise></c:choose></dd>
                    <dt>备注</dt><dd><c:out value="${empty mission.remark ? '无' : mission.remark}"/></dd>
                </dl>
            </div>
            <c:if test="${not empty scouted}">
                <h2 class="sec">这次侦察测到的风</h2>
                <table class="table num">
                    <thead><tr><th>区域</th><th>风速</th><th>风向</th><th>湍流</th></tr></thead>
                    <tbody>
                    <c:forEach items="${scouted}" var="w">
                        <tr><td>${w.zoneName}</td><td><fmt:formatNumber value="${w.windSpeed}" pattern="0.0"/> m/s</td>
                            <td>${w.dirName}</td><td>${w.turbulenceName}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:if>
            <div class="plate" style="margin-top: 16px">
                <c:choose>
                    <c:when test="${not empty risk}">
                        <p class="muted" style="margin: 0 0 8px">${mission.status == 'PENDING' ? '按现在的风况评估' : '按派发时的风况评估'}：<c:out
                                value="${risk.windNote}"/></p>
                        <%@ include file="risk.jspf" %>
                    </c:when>
                    <c:otherwise><div class="flash err"><c:out value="${riskError}"/></div></c:otherwise>
                </c:choose>
            </div>
            <c:if test="${not empty alerts}">
                <h2 class="sec">这次任务的告警</h2>
                <div class="strips">
                    <c:forEach items="${alerts}" var="a">
                        <div class="strip astrip-s lv-${a.level} ${a.status == 'CLOSED' ? 'closed' : ''}">
                            <span class="band"></span>
                            <span class="num"><fmt:formatDate value="${a.createdAt}" pattern="HH:mm:ss"/></span>
                            <span><c:out value="${a.message}"/></span>
                            <span class="muted">${a.status == 'CLOSED' ? '已处理' : '未处理'}</span>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
            <c:if test="${not empty findings}">
                <h2 class="sec">这次任务的巡检发现</h2>
                <div class="strips">
                    <c:forEach items="${findings}" var="x">
                        <div class="strip fstrip fs-${x.status}">
                            <span class="band"></span>
                            <span>
                                <a href="${ctx}/findings/${x.id}"><strong>${x.category}</strong></a>
                                <c:if test="${x.urgent}"><span class="tag-urgent">紧急</span></c:if>
                                <span class="sub"><c:out value="${x.description}"/></span>
                            </span>
                            <span>${x.dept}</span>
                            <span class="state">${x.statusName}</span>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>
    </div>
</main>
<c:if test="${mission.status != 'PENDING'}">
    <script src="${ctx}/static/js/replay.js?v=${applicationScope.ver}"></script>
    <script>replay(document.getElementById('rp-svg'), '${ctx}/api/missions/${mission.id}/replay');</script>
</c:if>
</body>
</html>
