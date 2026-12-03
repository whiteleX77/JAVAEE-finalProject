<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${f.category} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="findings"/>
<%@ include file="../common/nav.jspf" %>
<c:set var="pub" value="${f.source == 'PUBLIC'}"/>
<c:set var="own" value="${sessionScope.user.admin || sessionScope.user.dept == f.dept}"/>
<c:set var="todo" value="${f.status == 'NEW' || f.status == 'VERIFYING' || f.status == 'DOING'}"/>
<main class="page">
    <a class="back" href="${ctx}/findings">返回上报与发现列表</a>
    <div class="head">
        <h1>${f.category}</h1>
        <span class="chip fs-${f.status}">${f.statusName}</span>
        <c:if test="${f.urgent}"><span class="tag-urgent">紧急</span></c:if>
        <span class="tag-pub">${f.sourceName}</span>
        <div class="actions">
            <c:if test="${f.status == 'NEW' && sessionScope.user.admin && empty f.verifyMissionId}">
                <form method="post" action="${ctx}/findings/${f.id}/delete" onsubmit="return confirm('删除这条记录？')">
                    <button class="btn ghost" type="submit">删除</button>
                </form>
            </c:if>
            <c:if test="${f.status == 'NEW' && !pub}">
                <a class="btn ghost" href="${ctx}/findings/${f.id}/edit">修改</a>
            </c:if>
        </div>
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
                    <c:choose>
                        <c:when test="${pub}">
                            <dt>上报人</dt>
                            <dd><c:out value="${f.reporterName}"/>，${f.reporterRole == 'TEACHER' ? '教师' : '学生'}，<fmt:formatDate
                                    value="${f.createdAt}" pattern="MM-dd HH:mm"/></dd>
                            <c:if test="${not empty f.reporterPhone}">
                                <dt>联系电话</dt><dd>${f.reporterPhone}</dd>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <dt>所属任务</dt>
                            <dd><a href="${ctx}/missions/${f.missionId}">${f.missionCode}</a>，<c:out
                                    value="${f.routeName}"/>，${f.droneCode}</dd>
                            <dt>上报</dt>
                            <dd><c:out value="${f.reporterName}"/>，<fmt:formatDate value="${f.createdAt}"
                                                                                   pattern="MM-dd HH:mm"/></dd>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty f.verifyMissionId}">
                        <dt>无人机核实</dt>
                        <dd><a href="${ctx}/missions/${f.verifyMissionId}#replay">${f.verifyCode}</a>，${f.verifyDrone}，<c:choose><c:when
                            test="${not empty f.arrivedAt}"><fmt:formatDate value="${f.arrivedAt}"
                                                                                    pattern="HH:mm:ss"/> 到达现场</c:when>
                            <c:when test="${f.verifyStatus == 'FLYING'}">正在飞往现场</c:when>
                            <c:otherwise>没到现场</c:otherwise>
                        </c:choose></dd>
                    </c:if>
                    <c:if test="${not empty f.verifyNote}">
                        <dt>核实结果</dt><dd>${f.verified ? '属实' : '不属实'}，<c:out value="${f.verifyNote}"/></dd>
                    </c:if>
                    <c:if test="${not empty aids}">
                        <dt>急救派送</dt>
                        <dd><c:forEach items="${aids}" var="x"><div><a
                                href="${ctx}/orders/${x.id}">${x.code}</a>，${x.category}，${x.statusName}</div></c:forEach></dd>
                    </c:if>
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
                    <c:if test="${not empty f.stars}">
                        <dt>上报人评价</dt><dd class="stars">${fn:substring('★★★★★', 0, f.stars)}</dd>
                    </c:if>
                </dl>
            </div>
            <div class="plate flow">
                <c:choose>
                    <c:when test="${!own}">
                        <p class="muted">这条记录归${f.dept}处理，你可以查看，不能操作。</p>
                    </c:when>
                    <c:when test="${pub && (f.status == 'NEW' || f.status == 'VERIFYING')}">
                        <c:choose>
                            <c:when test="${f.status == 'NEW'}">
                                <form method="post" action="${ctx}/findings/${f.id}/verify">
                                    <button class="btn" type="submit" data-wait="正在选机">派无人机去现场核实</button>
                                </form>
                                <p class="muted">也可以先打电话问上报人，再直接填核实结果。</p>
                            </c:when>
                            <c:when test="${empty f.arrivedAt}">
                                <p>${f.verifyDrone} 正在飞往现场，<a href="${ctx}/monitor">看飞行</a>。到达后填核实结果。</p>
                            </c:when>
                            <c:otherwise><p>${f.verifyDrone} 已到达现场，请填核实结果。</p></c:otherwise>
                        </c:choose>
                        <form method="post" action="${ctx}/findings/${f.id}/judge" class="judge">
                            <input type="text" name="note" required maxlength="255"
                                   placeholder="核实说明，如：画面看到积水约 20 厘米深"
                                   aria-label="核实说明">
                            <button class="btn" type="submit" name="real" value="true">属实，开始处理</button>
                            <button class="btn ghost" type="submit" name="real" value="false">不属实</button>
                        </form>
                    </c:when>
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
                    <c:when test="${f.status == 'FALSE'}">
                        <p class="muted">核实后不属实，已通知上报人，流程结束。</p>
                    </c:when>
                    <c:otherwise><p class="muted">已复核，流程结束。</p></c:otherwise>
                </c:choose>
                <c:if test="${own && todo && f.category == '人员受伤'}">
                    <form method="post" action="${ctx}/findings/${f.id}/aid" class="aid"
                          onsubmit="return confirm('确认现场有人受伤，派无人机送急救物资？')">
                        <span>校医室派送</span>
                        <button class="btn" type="submit" name="category" value="急救包">急救包</button>
                        <button class="btn" type="submit" name="category" value="AED">AED</button>
                    </form>
                </c:if>
            </div>
        </div>
    </div>
</main>
</body>
</html>
