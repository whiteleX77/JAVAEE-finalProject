<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="common/head.jspf" %>
    <title>统计 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="stats"/>
<%@ include file="common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>统计</h1>
        <span class="count num">${s.since} 起，近 ${days} 天</span>
    </div>

    <form class="filters" method="get" action="${ctx}/stats">
        <label class="field">
            <span>时间范围</span>
            <select name="days" onchange="this.form.submit()">
                <option value="7" ${days == 7 ? 'selected' : ''}>近 7 天</option>
                <option value="30" ${days == 30 ? 'selected' : ''}>近 30 天</option>
                <option value="90" ${days == 90 ? 'selected' : ''}>近 90 天</option>
            </select>
        </label>
        <button class="btn ghost" type="submit">查询</button>
    </form>

    <section class="kpis quad">
        <div class="kpi"><span>执行架次</span><b>${s.kpi.flights}</b><small>架次</small></div>
        <div class="kpi"><span>完成率</span>
            <c:choose>
                <c:when test="${empty s.kpi.rate}"><b>无</b></c:when>
                <c:otherwise><b><fmt:formatNumber value="${s.kpi.rate}" pattern="0.0"/></b><small>%</small></c:otherwise>
            </c:choose>
        </div>
        <div class="kpi"><span>飞行里程</span><b><fmt:formatNumber value="${s.kpi.km}" pattern="0.0"/></b><small>km</small></div>
        <div class="kpi"><span>飞行时长</span><b><fmt:formatNumber value="${s.kpi.hours}" pattern="0.0"/></b><small>小时</small></div>
        <div class="kpi"><span>告警</span><b>${s.kpi.alerts}</b><small>条，未处理 ${s.kpi.openAlerts}</small></div>
        <div class="kpi"><span>配送单</span><b>${s.kpi.orders}</b><small>张，已送达 ${s.kpi.delivered}</small></div>
        <div class="kpi"><span>服务评分</span><b>${empty s.kpi.stars ? '无' : s.kpi.stars}</b><small>星，${s.kpi.ratings} 条评价</small></div>
        <div class="kpi"><span>上报与发现</span><b>${s.kpi.findings}</b><small>条，已复核 ${s.kpi.checked}</small></div>
    </section>

    <section class="charts">
        <figure class="chart wide">
            <figcaption><h2>每日执行架次</h2><p class="note">按起飞日期统计，完成和中止的架次叠在一起</p></figcaption>
            <div id="c-daily" class="plot" role="img" aria-label="每日执行架次柱状图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>日期</th><th>完成</th><th>中止</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.daily}" var="d">
                        <c:if test="${d.done + d.aborted > 0}">
                            <tr><td class="num">${d.day}</td><td class="num">${d.done}</td><td class="num">${d.aborted}</td></tr>
                        </c:if>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>配送单类型与进度</h2><p class="note">按申请时间统计，类型名后是合计张数</p></figcaption>
            <div id="c-orders" class="plot" role="img" aria-label="配送单类型与进度条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>类型</th><th>已送达</th><th>进行中</th><th>未受理或取消</th><th>合计</th><th>平均星级</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.orders}" var="o">
                        <tr><td>${o.name}</td><td class="num">${o.done}</td><td class="num">${o.doing}</td>
                            <td class="num">${o.dropped}</td><td class="num">${o.total}</td>
                            <td class="num">${empty o.stars ? '无评价' : o.stars}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>各类配送平均用时</h2><p class="note">从受理到吊放完成，单位分钟，含排队和装货</p></figcaption>
            <div id="c-minutes" class="plot" role="img" aria-label="各类配送平均用时条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>类型</th><th>已送达</th><th>平均分钟</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.orders}" var="o">
                        <c:if test="${not empty o.value}">
                            <tr><td>${o.name}</td><td class="num">${o.done}</td><td class="num">${o.value}</td></tr>
                        </c:if>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>各无人机飞行时长</h2><p class="note">起飞到落地的累计时长，单位分钟</p></figcaption>
            <div id="c-drones" class="plot" role="img" aria-label="各无人机飞行时长条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>无人机</th><th>架次</th><th>分钟</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.drones}" var="d">
                        <tr><td><c:out value="${d.name}"/></td><td class="num">${d.flights}</td><td class="num">${d.value}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>各航线执行架次</h2><p class="note">完成和中止的架次都计入</p></figcaption>
            <div id="c-routes" class="plot" role="img" aria-label="各航线执行架次条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>航线</th><th>架次</th><th>里程（km）</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.routes}" var="r">
                        <tr><td><c:out value="${r.name}"/></td><td class="num">${r.value}</td>
                            <td class="num"><fmt:formatNumber value="${r.meters / 1000}" pattern="0.0"/></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>告警类型与级别</h2><p class="note">按告警产生时间统计，类型名后是合计条数</p></figcaption>
            <div id="c-alerts" class="plot" role="img" aria-label="告警类型与级别条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>类型</th><th>一般</th><th>严重</th><th>合计</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.alerts}" var="a">
                        <tr><td>${a.name}</td><td class="num">${a.warn}</td><td class="num">${a.danger}</td>
                            <td class="num">${a.total}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>湍流等级与告警</h2><p class="note">按派发时的风况分组，柱高是每架次平均告警条数</p></figcaption>
            <div id="c-turb" class="plot" role="img" aria-label="湍流等级与每架次告警数柱状图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>湍流</th><th>架次</th><th>告警</th><th>每架次</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.turbulence}" var="t">
                        <tr><td>${t.name}</td><td class="num">${t.flights}</td><td class="num">${t.alerts}</td>
                            <td class="num"><c:choose><c:when test="${empty t.rate}">无架次</c:when><c:otherwise><fmt:formatNumber
                                    value="${t.rate}" pattern="0.00"/></c:otherwise></c:choose></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>问题类型与状态</h2><p class="note">师生上报和巡检发现合在一起，类型名后是合计条数</p></figcaption>
            <div id="c-findings" class="plot" role="img" aria-label="问题类型与状态条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>类型</th><th>待处理</th><th>处理中</th><th>已处理</th><th>已复核</th><th>不属实</th><th>合计</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.findings}" var="f">
                        <tr><td>${f.name}</td><td class="num">${f.fresh}</td><td class="num">${f.doing}</td>
                            <td class="num">${f.done}</td><td class="num">${f.checked}</td><td class="num">${f.untrue}</td>
                            <td class="num">${f.total}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>

        <figure class="chart">
            <figcaption><h2>各部门平均处理时长</h2><p class="note">从上报到处理完成，单位小时，只算已经处理完的</p></figcaption>
            <div id="c-depts" class="plot" role="img" aria-label="各部门平均处理时长条形图"></div>
            <details class="data">
                <summary>查看数据表</summary>
                <table class="table">
                    <thead><tr><th>部门</th><th>条数</th><th>小时</th></tr></thead>
                    <tbody>
                    <c:forEach items="${s.depts}" var="d">
                        <tr><td>${d.name}</td><td class="num">${d.n}</td><td class="num">${d.value}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </details>
        </figure>
    </section>
</main>
<script type="application/json" id="stats-data">${json}</script>
<script src="${ctx}/static/js/echarts.min.js?v=${applicationScope.ver}"></script>
<script src="${ctx}/static/js/stats.js?v=${applicationScope.ver}"></script>
</body>
</html>
