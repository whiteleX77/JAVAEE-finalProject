<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>风况 | 校园无人机服务平台</title>
</head>
<body>
<c:set var="nav" value="weather"/>
<%@ include file="../common/nav.jspf" %>
<main class="page">
    <div class="head">
        <h1>风况</h1>
        <span class="count">派发前按航线经过的测风区取最新风况评估，几个区取风最大的</span>
    </div>
    <c:if test="${not empty msg}"><div class="flash"><c:out value="${msg}"/></div></c:if>
    <c:if test="${not empty error}"><div class="flash err"><c:out value="${error}"/></div></c:if>

    <div class="split">
        <div>
            <div class="plate scout">
                <div>
                    <strong>气象侦察</strong>
                    <c:choose>
                        <c:when test="${scoutedToday}">
                            <span class="verdict v-ok">今天已侦察</span>
                            <p class="muted num"><fmt:formatDate value="${scout.recordedAt}" pattern="HH:mm"/> 由侦察机实测，
                                <a href="${ctx}/missions/${scout.missionId}">看这次侦察</a></p>
                        </c:when>
                        <c:otherwise>
                            <span class="verdict v-caution">今天还没侦察</span>
                            <p class="muted">没侦察前派发的任务一律按“谨慎”处理。</p>
                        </c:otherwise>
                    </c:choose>
                    <p class="muted">每天早上 7 点自动派一架侦察机沿气象侦察环线飞一圈，测西区、中区、东区的风。风大起来时可以随时再侦察一次。</p>
                </div>
                <form method="post" action="${ctx}/weather/scout">
                    <button class="btn" type="submit">开始气象侦察</button>
                </form>
            </div>

            <div class="zone-winds">
                <c:forEach items="${windZones}" var="e">
                    <c:set var="w" value="${e.value}"/>
                    <div class="plate zw">
                        <span class="zw-name">${e.key == 'WEST' ? '西区' : e.key == 'CENTER' ? '中区' : '东区'}</span>
                        <c:choose>
                            <c:when test="${empty w}"><span class="muted">没有记录</span></c:when>
                            <c:otherwise>
                                <div class="zw-row">
                                    <svg class="barb-s" data-speed="${w.windSpeed}" data-dir="${w.windDir}"
                                         viewBox="-90 -90 180 180" width="44" height="44" aria-hidden="true"></svg>
                                    <b class="num"><fmt:formatNumber value="${w.windSpeed}" pattern="0.0"/></b>
                                    <small>m/s</small>
                                </div>
                                <span>${w.dirName}，${w.turbulenceName}湍流</span>
                                <span class="muted num"><fmt:formatDate value="${w.recordedAt}" pattern="MM-dd HH:mm"/>
                                    ${w.zoneName == '全校' ? '全校' : ''}${w.sourceName}</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
            <p class="hint">西区靠北岭山边风大，中区楼群挡风，东区开阔。气象侦察实测写分区记录，人工录入可以写全校或单个区，评估时取最新的一条。</p>

            <div class="plate wind-now">
                <c:choose>
                    <c:when test="${empty current}">
                        <p class="muted">还没有全校风况记录，先做一次气象侦察或在下面录入。</p>
                    </c:when>
                    <c:otherwise>
                        <svg id="barbNow" viewBox="-90 -90 180 180" width="150" height="150" role="img"
                             aria-label="风羽图"></svg>
                        <div>
                            <div class="muted">全校最新</div>
                            <div class="big num"><fmt:formatNumber value="${current.windSpeed}" pattern="0.0"/>
                                <small>m/s</small></div>
                            <div>${current.dirName}，${current.windDir}°，${current.turbulenceName}湍流</div>
                            <div class="muted num">阵风标准差按 <fmt:formatNumber value="${sigma}" pattern="0.0"/> m/s 计</div>
                            <div class="muted num"><fmt:formatDate value="${current.recordedAt}"
                                                                   pattern="yyyy-MM-dd HH:mm"/>
                                ${current.sourceName}，<c:out value="${current.userName}"/></div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <form class="plate" method="post" action="${ctx}/weather/save" style="margin-top: 16px">
                <div class="grid2">
                    <label class="field">
                        <span>测风区</span>
                        <select name="zone">
                            <option value="">全校</option>
                            <option value="WEST">西区</option>
                            <option value="CENTER">中区</option>
                            <option value="EAST">东区</option>
                        </select>
                    </label>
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
                    <label class="field">
                        <span>湍流等级</span>
                        <select name="turbulence">
                            <option value="LIGHT" ${current.turbulence == 'LIGHT' ? 'selected' : ''}>轻度</option>
                            <option value="MODERATE" ${current.turbulence == 'MODERATE' ? 'selected' : ''}>中度</option>
                            <option value="SEVERE" ${current.turbulence == 'SEVERE' ? 'selected' : ''}>重度</option>
                        </select>
                    </label>
                </div>
                <div class="form-actions">
                    <button class="btn" type="submit">录入人工观测</button>
                </div>
            </form>
        </div>
        <div>
            <div class="plate">
                <div class="fc-head">
                    <strong>天气预报（只作参考）</strong>
                    <form method="post" action="${ctx}/weather/forecast">
                        <button class="btn ghost" type="submit">获取天气预报</button>
                    </form>
                </div>
                <c:choose>
                    <c:when test="${empty forecast}">
                        <p class="muted">还没有未来几小时的预报。每天 18 点会自动获取第二天的预报，也可以点右上角手动获取。</p>
                    </c:when>
                    <c:otherwise>
                        <table class="table num fc">
                            <thead><tr><th>时间</th><th>10 米风速</th><th>60 米估算</th><th>风向</th><th>气温</th></tr></thead>
                            <tbody>
                            <c:forEach items="${forecast}" var="x">
                                <tr class="${x.windSpeed * alpha > limit ? 'windy' : ''}">
                                    <td><fmt:formatDate value="${x.forTime}" pattern="MM-dd HH:mm"/></td>
                                    <td><fmt:formatNumber value="${x.windSpeed}" pattern="0.0"/> m/s</td>
                                    <td><fmt:formatNumber value="${x.windSpeed * alpha}" pattern="0.0"/> m/s</td>
                                    <td>${x.windDir}°</td>
                                    <td><c:if test="${not empty x.temperature}"><fmt:formatNumber value="${x.temperature}"
                                                                                                pattern="0"/> ℃</c:if></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
                <p class="hint">预报来自挪威气象局 MET Norway（CC BY 4.0），<c:if test="${not empty fetched}"><fmt:formatDate
                        value="${fetched}" pattern="MM-dd HH:mm"/> 获取，</c:if>60 米高度按风速随高度的幂律估算。预报只用来提前安排，起飞前以当天侦察实测为准。标红的时段估算风速超过普通配送的吊运上限 <fmt:formatNumber value="${limit}" pattern="0"/> m/s。</p>
            </div>

            <form class="filters compact" method="get" action="${ctx}/weather">
                <select name="source" aria-label="来源">
                    <option value="">全部来源</option>
                    <option value="SCOUT" ${source == 'SCOUT' ? 'selected' : ''}>气象侦察实测</option>
                    <option value="MANUAL" ${source == 'MANUAL' ? 'selected' : ''}>人工录入</option>
                    <option value="FORECAST" ${source == 'FORECAST' ? 'selected' : ''}>按预报估算</option>
                </select>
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
                        <span>${w.zoneName}</span>
                        <span class="num"><strong><fmt:formatNumber value="${w.windSpeed}" pattern="0.0"/></strong>
                            m/s</span>
                        <span>${w.dirName}，${w.turbulenceName}</span>
                        <span class="muted">${w.sourceName}</span>
                    </div>
                </c:forEach>
                <c:if test="${empty page.list}"><div class="empty">还没有风况记录。</div></c:if>
            </div>
            <c:if test="${page.pages > 1}">
                <nav class="pager num">
                    <c:forEach items="${page.navigatepageNums}" var="n">
                        <c:url var="u" value="/weather">
                            <c:param name="turbulence" value="${turbulence}"/>
                            <c:param name="source" value="${source}"/>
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
<script src="${ctx}/static/js/barb.js?v=${applicationScope.ver}"></script>
<script>
    <c:if test="${not empty current}">
    document.getElementById('barbNow').innerHTML = BARB.svg(${current.windSpeed}, ${current.windDir}, 72);
    </c:if>
    document.querySelectorAll('.barb-s').forEach(function (s) {
        s.innerHTML = BARB.svg(+s.dataset.speed, +s.dataset.dir, 72);
    });
</script>
</body>
</html>
