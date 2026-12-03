<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${o.code} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="orders"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/orders">返回服务单列表</a>
    <div class="head">
        <h1 class="num">${o.code}</h1>
        <span class="chip os-${o.status}">${o.statusName}</span>
        <c:if test="${o.urgent}"><span class="tag-urgent">紧急</span></c:if>
        <c:if test="${o.postponed > 0}"><span class="tag-late">顺延 ${o.postponed} 次</span></c:if>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div class="mapbox">
            <svg viewBox="0 0 1720 1200" role="img" aria-label="取货点、送达点和计划航线">
                <%@ include file="../common/mapdefs.jspf" %>
                <%@ include file="../common/zones.jspf" %>
                <c:if test="${not empty planned}">
                    <polyline class="route-casing" points="${planned}"/>
                    <polyline class="route-line" points="${planned}"/>
                </c:if>
                <g class="stop-mk load" transform="translate(${o.px} ${o.py})">
                    <circle r="16"/><text y="-30" text-anchor="middle">取 <c:out value="${o.pickupName}"/></text>
                </g>
                <g class="stop-mk drop" transform="translate(${o.tx} ${o.ty})">
                    <rect x="-14" y="-14" width="28" height="28"/>
                    <text y="-30" text-anchor="middle">送 <c:out value="${o.targetName}"/></text>
                </g>
            </svg>
            <p class="hint">圆点是取货点，方块是送达的接驳柜<c:if test="${not empty planned}">，品红线是避开禁飞区规划的航线</c:if>。</p>
        </div>
        <div>
            <div class="plate">
                <p class="desc"><strong>${o.category}</strong>：<c:out value="${o.item}"/></p>
                <dl class="kv num">
                    <dt>申请人</dt>
                    <dd><c:out value="${o.userName}"/>，${o.userRole == 'TEACHER' ? '教师' : '学生'}<c:if
                            test="${not empty o.phone}">，${o.phone}</c:if></dd>
                    <dt>取货与送达</dt>
                    <dd><c:out value="${o.pickupName}"/> 到 <c:out value="${o.targetName}"/></dd>
                    <dt>重量</dt><dd>${o.weightG} 克</dd>
                    <dt>负责部门</dt><dd>${o.dept}<c:if test="${not empty o.staffName}">，<c:out value="${o.staffName}"/></c:if></dd>
                    <dt>提交</dt><dd><fmt:formatDate value="${o.createdAt}" pattern="MM-dd HH:mm"/></dd>
                    <c:if test="${not empty o.assignedAt}">
                        <dt>派机</dt><dd><fmt:formatDate value="${o.assignedAt}" pattern="MM-dd HH:mm"/>，${o.droneCode}，任务
                        <a href="${ctx}/missions/${o.missionId}">${o.missionCode}</a></dd>
                    </c:if>
                    <c:if test="${not empty o.deliveredAt}">
                        <dt>送达</dt><dd><fmt:formatDate value="${o.deliveredAt}" pattern="MM-dd HH:mm"/><c:if
                            test="${not empty o.pickupCode}">，取件码 ${o.pickupCode}</c:if></dd>
                    </c:if>
                    <c:if test="${not empty o.receivedAt}">
                        <dt>签收</dt><dd><fmt:formatDate value="${o.receivedAt}" pattern="MM-dd HH:mm"/></dd>
                    </c:if>
                    <c:if test="${not empty o.stars}">
                        <dt>评价</dt><dd class="stars">${fn:substring('★★★★★', 0, o.stars)}</dd>
                    </c:if>
                    <c:if test="${not empty o.remark}"><dt>申请备注</dt><dd><c:out value="${o.remark}"/></dd></c:if>
                    <c:if test="${not empty o.note}"><dt>处理说明</dt><dd><c:out value="${o.note}"/></dd></c:if>
                </dl>
            </div>

            <div class="plate flow">
                <c:choose>
                    <c:when test="${!sessionScope.user.admin && sessionScope.user.dept != o.dept}">
                        <p class="muted">这张单归${o.dept}处理，你可以查看，不能操作。</p>
                    </c:when>
                    <c:when test="${o.status == 'SUBMITTED'}">
                        <c:choose>
                            <c:when test="${not empty choice.drone}">
                                <p>受理后派 <strong>${choice.drone.code}</strong>（${choice.drone.model.name}），约 ${choice.risk.minutes} 分钟，风扰评估：
                                    <span class="verdict ${choice.risk.verdict == '可飞' ? 'v-ok' : 'v-caution'}">${choice.risk.verdict}</span></p>
                            </c:when>
                            <c:otherwise>
                                <p class="muted">现在派不出：<c:out value="${choice.why}"/>。受理后先排队，有空闲配送机会自动派。</p>
                            </c:otherwise>
                        </c:choose>
                        <form method="post" action="${ctx}/orders/${o.id}/accept">
                            <button class="btn" type="submit" data-wait="正在选机">受理</button>
                        </form>
                        <form method="post" action="${ctx}/orders/${o.id}/reject">
                            <input type="text" name="note" placeholder="不受理的原因，如：这款药需要医生面诊" required
                                   maxlength="255" aria-label="不受理的原因">
                            <button class="btn ghost" type="submit">不受理</button>
                        </form>
                    </c:when>
                    <c:when test="${o.status == 'QUEUED'}">
                        <p class="muted">排队中，${ahead == 0 ? '前面没有其他单' : '前面还有 ' += ahead += ' 单'}。${o.hold
                                ? '这张单等你重新派机，不会自动派。' : '有空闲配送机会自动派。'}</p>
                        <c:choose>
                            <c:when test="${not empty choice.drone}">
                                <p>将派 <strong>${choice.drone.code}</strong>（${choice.drone.model.name}），约 ${choice.risk.minutes} 分钟，风扰评估：
                                    <span class="verdict ${choice.risk.verdict == '可飞' ? 'v-ok' : 'v-caution'}">${choice.risk.verdict}</span></p>
                                <p class="muted"><c:out value="${choice.risk.windNote}"/></p>
                                <c:forEach items="${choice.risk.reasons}" var="why">
                                    <p class="muted">· <c:out value="${why}"/></p>
                                </c:forEach>
                                <form method="post" action="${ctx}/orders/${o.id}/assign">
                                    <button class="btn" type="submit" data-wait="正在选机">派机</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <div class="flash err"><c:out value="${choice.why}"/></div>
                                <c:forEach items="${choice.notes}" var="x"><p class="muted">· <c:out value="${x}"/></p></c:forEach>
                            </c:otherwise>
                        </c:choose>
                        <c:if test="${o.urgent && empty choice.drone}">
                            <h2 class="sec">紧急改派</h2>
                            <c:choose>
                                <c:when test="${empty options}">
                                    <p class="muted">没有可以顺延的普通单（只能顺延待起飞的普通单，在飞的配送不打断）。</p>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${ctx}/orders/${o.id}/preempt" class="preempt"
                                          onsubmit="return confirm('确认已经和相关值班人员沟通过，顺延这张普通单？')">
                                        <c:forEach items="${options}" var="x" varStatus="st">
                                            <label class="opt">
                                                <input type="radio" name="victimId" value="${x.order.id}" ${st.first ? 'checked' : ''}>
                                                <span class="num">${x.order.code}</span>
                                                <span>${x.order.category}，<c:out value="${x.order.userName}"/>，${x.order.dept}</span>
                                                <span class="num">${x.drone.code} 改送这单约 ${x.risk.minutes} 分钟</span>
                                            </label>
                                        </c:forEach>
                                        <textarea name="reason" rows="2" maxlength="200" required aria-label="改派说明"
                                                  placeholder="先打电话和被顺延单子的值班员沟通，写明和谁沟通、为什么改派"></textarea>
                                        <button class="btn" type="submit">顺延这单，改派给急救单</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                        <form method="post" action="${ctx}/orders/${o.id}/reject">
                            <input type="text" name="note" placeholder="不受理的原因" required maxlength="255"
                                   aria-label="不受理的原因">
                            <button class="btn ghost" type="submit">不受理</button>
                        </form>
                    </c:when>
                    <c:when test="${o.status == 'ASSIGNED'}">
                        <p>${o.droneCode} 已派单，在 <c:out value="${o.pickupName}"/> 备好货后起飞，无人机到取货点落地装货。</p>
                        <form method="post" action="${ctx}/orders/${o.id}/takeoff">
                            <button class="btn" type="submit" data-wait="正在起飞">备好货，起飞</button>
                        </form>
                        <form method="post" action="${ctx}/orders/${o.id}/unassign"
                              onsubmit="return confirm('撤回派单？${o.code} 会等你重新派机。')">
                            <button class="btn ghost" type="submit">撤回派单</button>
                        </form>
                    </c:when>
                    <c:when test="${o.status == 'DELIVERING'}">
                        <p>${o.droneCode} 配送中。<a href="${ctx}/monitor">看实时大屏</a></p>
                    </c:when>
                    <c:when test="${o.status == 'DELIVERED'}">
                        <p class="muted">已送到接驳柜，等申请人取件签收。</p>
                    </c:when>
                    <c:otherwise><p class="muted">流程已结束。</p></c:otherwise>
                </c:choose>
            </div>

            <c:if test="${not empty flights}">
                <h2 class="sec">飞行记录</h2>
                <div class="strips">
                    <c:forEach items="${flights}" var="m">
                        <div class="strip flstrip st-${m.status}">
                            <span class="band"></span>
                            <span class="num"><a href="${ctx}/missions/${m.id}#replay">${m.code}</a></span>
                            <span>${m.droneCode}<span class="sub num"><fmt:formatDate value="${m.startTime}"
                                                                                      pattern="MM-dd HH:mm"/></span></span>
                            <span class="state"><a href="${ctx}/missions/${m.id}#replay">回放</a></span>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>
    </div>
</main>
</body>
</html>
