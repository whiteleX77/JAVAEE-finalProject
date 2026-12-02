<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>风况 | 无人机巡检调度台</title>
</head>
<body>
<c:set var="nav" value="weather"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>风况</h1>
        <span class="count">派发任务时按最新一条风况做风扰评估</span>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div>
            <div class="plate wind-now">
                <c:choose>
                    <c:when test="${empty current}">
                        <p class="muted">还没有风况记录，先在下面录入一条。</p>
                    </c:when>
                    <c:otherwise>
                        <svg id="barbNow" viewBox="-90 -90 180 180" width="150" height="150" role="img"
                             aria-label="风羽图"></svg>
                        <div>
                            <div class="big num"><fmt:formatNumber value="${current.windSpeed}" pattern="0.0"/>
                                <small>m/s</small></div>
                            <div>${current.dirName}，${current.windDir}°，${current.turbulenceName}湍流</div>
                            <div class="muted num">60 m 高度阵风标准差
                                <fmt:formatNumber value="${sigma}" pattern="0.00"/> m/s，相关尺度
                                <fmt:formatNumber value="${scale}" pattern="0"/> m</div>
                            <div class="muted num"><fmt:formatDate value="${current.recordedAt}"
                                                                   pattern="yyyy-MM-dd HH:mm"/>
                                由 <c:out value="${current.userName}"/> 录入</div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <form class="plate" method="post" action="${ctx}/weather/save" style="margin-top: 16px">
                <div class="grid2">
                    <label class="field">
                        <span>平均风速（米每秒）</span>
                        <input type="number" name="windSpeed" min="0" max="30" step="0.1" required
                               value="${empty current ? 3.0 : current.windSpeed}">
                    </label>
                    <label class="field">
                        <span>风向（风从哪来）</span>
                        <select name="windDir">
                            <c:forEach items="${['北','东北','东','东南','南','西南','西','西北']}" var="dname"
                                       varStatus="s">
                                <option value="${s.index * 45}" ${current.windDir == s.index * 45 ? 'selected' : ''}>
                                        ${dname}风（${s.index * 45}°）</option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field wide">
                        <span>湍流等级（按 MIL-HDBK-1797 低空湍流分级）</span>
                        <select name="turbulence">
                            <option value="LIGHT" ${current.turbulence == 'LIGHT' ? 'selected' : ''}>轻度</option>
                            <option value="MODERATE" ${current.turbulence == 'MODERATE' ? 'selected' : ''}>中度
                            </option>
                            <option value="SEVERE" ${current.turbulence == 'SEVERE' ? 'selected' : ''}>重度</option>
                        </select>
                    </label>
                </div>
                <div class="form-actions">
                    <button class="btn" type="submit">录入当前风况</button>
                </div>
            </form>
        </div>
        <div>
            <form class="filters compact" method="get" action="${ctx}/weather">
                <select name="turbulence" aria-label="湍流等级">
                    <option value="">全部等级</option>
                    <option value="LIGHT" ${turbulence == 'LIGHT' ? 'selected' : ''}>轻度</option>
                    <option value="MODERATE" ${turbulence == 'MODERATE' ? 'selected' : ''}>中度</option>
                    <option value="SEVERE" ${turbulence == 'SEVERE' ? 'selected' : ''}>重度</option>
                </select>
                <button class="btn ghost" type="submit">查询</button>
            </form>
            <div class="strips">
                <c:forEach items="${page.list}" var="w">
                    <div class="strip wstrip lv-${w.turbulence}">
                        <span class="band"></span>
                        <span class="num"><fmt:formatDate value="${w.recordedAt}" pattern="MM-dd HH:mm"/></span>
                        <span class="num"><strong><fmt:formatNumber value="${w.windSpeed}" pattern="0.0"/></strong>
                            m/s</span>
                        <span>${w.dirName}</span>
                        <span>${w.turbulenceName}</span>
                        <span class="muted"><c:out value="${w.userName}"/></span>
                    </div>
                </c:forEach>
                <c:if test="${empty page.list}"><div class="empty">还没有风况记录。</div></c:if>
            </div>
            <c:if test="${page.pages > 1}">
                <nav class="pager num">
                    <c:forEach items="${page.navigatepageNums}" var="n">
                        <c:url var="u" value="/weather">
                            <c:param name="turbulence" value="${turbulence}"/>
                            <c:param name="page" value="${n}"/>
                        </c:url>
                        <c:choose>
                            <c:when test="${n == page.pageNum}"><span class="cur">${n}</span></c:when>
                            <c:otherwise><a href="${u}">${n}</a></c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <span class="total">共 ${page.total} 条</span>
                </nav>
            </c:if>
        </div>
    </div>
</main>
<c:if test="${not empty current}">
    <script src="${ctx}/static/js/barb.js?v=${applicationScope.ver}"></script>
    <script>
        document.getElementById('barbNow').innerHTML = BARB.svg(${current.windSpeed}, ${current.windDir}, 72);
    </script>
</c:if>
</body>
</html>
