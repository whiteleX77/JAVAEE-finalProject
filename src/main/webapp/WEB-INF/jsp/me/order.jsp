<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${o.category}配送 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="myorders"/>
<%@ include file="../common/nav.jspf" %>
<main class="page narrow">
    <a class="back" href="${ctx}/me/orders">返回配送记录</a>
    <div class="head">
        <h1>${o.category}：<c:out value="${o.item}"/></h1>
        <span class="chip os-${o.status}">${o.statusName}</span>
        <c:if test="${o.urgent}"><span class="tag-urgent">紧急</span></c:if>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <c:set var="steps" value="${['SUBMITTED', 'QUEUED', 'ASSIGNED', 'DELIVERING', 'DELIVERED', 'DONE']}"/>
    <c:set var="at" value="-1"/>
    <c:forEach items="${steps}" var="s" varStatus="st"><c:if test="${s == o.status}"><c:set var="at" value="${st.index}"/></c:if></c:forEach>
    <c:if test="${at >= 0}">
        <ol class="steps">
            <c:forEach items="${['已提交', '已受理', '待起飞', '配送中', '已送达', '已签收']}" var="name" varStatus="st">
                <li class="${st.index < at || o.status == 'DONE' ? 'past' : st.index == at ? 'now' : ''}">${name}</li>
            </c:forEach>
        </ol>
    </c:if>

    <div class="plate">
        <c:if test="${o.status == 'DELIVERED' && not empty o.pickupCode}">
            <div class="pickup-code"><span>取件码</span><b class="num">${o.pickupCode}</b>
                <small><c:out value="${o.targetName}"/>接驳柜</small></div>
        </c:if>
        <dl class="kv num">
            <dt>单号</dt><dd>${o.code}</dd>
            <dt>取货与送达</dt><dd><c:out value="${o.pickupName}"/> 到 <c:out value="${o.targetName}"/></dd>
            <dt>负责部门</dt><dd>${o.dept}</dd>
            <dt>提交时间</dt><dd><fmt:formatDate value="${o.createdAt}" pattern="MM-dd HH:mm"/></dd>
            <c:if test="${o.status == 'QUEUED'}"><dt>排队</dt><dd>${ahead == 0 ? '前面没有其他单' : '前面还有 ' += ahead += ' 单'}</dd></c:if>
            <c:if test="${not empty o.droneCode}"><dt>无人机</dt><dd>${o.droneCode}</dd></c:if>
            <c:if test="${not empty o.deliveredAt}">
                <dt>送达时间</dt><dd><fmt:formatDate value="${o.deliveredAt}" pattern="MM-dd HH:mm"/></dd>
            </c:if>
            <c:if test="${o.postponed > 0}"><dt>顺延</dt><dd>${o.postponed} 次</dd></c:if>
            <c:if test="${not empty o.note}"><dt>说明</dt><dd><c:out value="${o.note}"/></dd></c:if>
        </dl>
        <div class="form-actions">
            <c:if test="${o.status == 'SUBMITTED' || o.status == 'QUEUED' || o.status == 'ASSIGNED'}">
                <form method="post" action="${ctx}/me/orders/${o.id}/cancel" onsubmit="return confirm('取消这张配送单？')">
                    <button class="btn ghost" type="submit">取消申请</button>
                </form>
            </c:if>
            <c:if test="${o.status == 'DELIVERED'}">
                <form method="post" action="${ctx}/me/orders/${o.id}/receive">
                    <button class="btn" type="submit">我已取件，确认签收</button>
                </form>
            </c:if>
        </div>
    </div>

    <c:if test="${o.status == 'DONE'}">
        <div class="plate">
            <c:choose>
                <c:when test="${not empty o.stars}">
                    <p>你的评价：<span class="stars">${fn:substring('★★★★★', 0, o.stars)}</span></p>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${ctx}/me/orders/${o.id}/rate" class="rate">
                        <span>给这次配送打分</span>
                        <span class="star-pick">
                            <c:forEach begin="1" end="5" var="n">
                                <input type="radio" name="stars" value="${6 - n}" id="s${6 - n}" ${n == 1 ? 'checked' : ''}>
                                <label for="s${6 - n}" title="${6 - n} 星">★</label>
                            </c:forEach>
                        </span>
                        <input type="text" name="comment" maxlength="255" aria-label="评价内容" placeholder="说说哪里好、哪里要改进（可不填）">
                        <button class="btn" type="submit">提交评价</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <c:if test="${not empty flights}">
        <h2 class="sec">飞行记录</h2>
        <div class="strips">
            <c:forEach items="${flights}" var="m">
                <div class="strip flstrip st-${m.status}">
                    <span class="band"></span>
                    <span class="num">${m.droneCode}，<fmt:formatDate value="${m.startTime}" pattern="MM-dd HH:mm"/> 起飞</span>
                    <span><c:out value="${empty m.remark ? m.statusName : m.remark}"/></span>
                    <span class="state"><a href="${ctx}/me/flights/${m.id}">回放这次飞行</a></span>
                </div>
            </c:forEach>
        </div>
    </c:if>
</main>
</body>
</html>
