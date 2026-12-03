<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>${empty m.id ? '登记维保' : '修改维保记录'} | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="drones"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <a class="back" href="${ctx}/maintenance">返回维保记录</a>
    <div class="head"><h1>${empty m.id ? '登记维保' : '修改维保记录'}</h1></div>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <form method="post" action="${ctx}/maintenance/save" class="plate narrow">
        <c:if test="${not empty m.id}"><input type="hidden" name="id" value="${m.id}"></c:if>
        <div class="grid2">
            <c:choose>
                <c:when test="${empty m.id}">
                    <label class="field">
                        <span>无人机</span>
                        <select name="droneId" required>
                            <c:forEach items="${drones}" var="d">
                                <option value="${d.id}" ${d.id == m.droneId ? 'selected' : ''}
                                    ${d.status == 'FLYING' ? 'disabled' : ''}><c:out
                                        value="${d.code}"/>，${d.statusName}</option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field">
                        <span>类型</span>
                        <select name="type">
                            <c:forEach items="${types}" var="x">
                                <option value="${x}" ${x == m.type ? 'selected' : ''}>${x}</option>
                            </c:forEach>
                        </select>
                    </label>
                </c:when>
                <c:otherwise>
                    <div class="field">
                        <span>无人机</span>
                        <input type="text" value="${fn:escapeXml(m.droneCode)}" aria-label="无人机" disabled>
                    </div>
                    <div class="field">
                        <span>类型</span>
                        <input type="text" value="${m.type}" aria-label="类型" disabled>
                    </div>
                </c:otherwise>
            </c:choose>
            <label class="field wide">
                <span>维保内容</span>
                <textarea name="content" rows="3" maxlength="255" required
                          placeholder="如：更换左前电机，试飞正常"><c:out value="${m.content}"/></textarea>
            </label>
            <label class="field">
                <span>费用（元）</span>
                <input type="number" name="cost" value="${m.cost}" min="0" max="999999.99" step="0.01">
            </label>
            <label class="field">
                <span>日期</span>
                <input type="date" name="doneOn" value="<fmt:formatDate value="${m.doneOn}" pattern="yyyy-MM-dd"/>" required>
            </label>
            <c:if test="${empty m.id}">
                <label class="field wide">
                    <span>维保后这架无人机的状态</span>
                    <select name="after">
                        <option value="IDLE" ${after == 'IDLE' ? 'selected' : ''}>空闲，可以派任务</option>
                        <option value="MAINTAIN" ${after == 'MAINTAIN' ? 'selected' : ''}>维护，暂不派任务</option>
                        <option value="RETIRED" ${after == 'RETIRED' ? 'selected' : ''}>退役</option>
                    </select>
                </label>
                <p class="hint wide">类型选“换电池”时，保存后这架无人机的电池循环次数清零。登记记录和更新无人机状态在同一个事务里完成。</p>
            </c:if>
        </div>
        <div class="form-actions">
            <button class="btn" type="submit">保存</button>
            <a class="btn ghost" href="${ctx}/maintenance">取消</a>
        </div>
    </form>
</main>
</body>
</html>
