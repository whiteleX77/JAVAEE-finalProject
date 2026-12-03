(function () {
    var ctx = document.body.dataset.ctx;
    var trails = {};
    var seen = null;
    var routesDrawn = '';
    var drawn = {};
    var busy = {};
    var quiet = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var today = '';

    function $(id) {
        return document.getElementById(id);
    }

    function esc(s) {
        var d = document.createElement('div');
        d.textContent = s == null ? '' : s;
        return d.innerHTML.replace(/"/g, '&quot;');
    }

    function drawPads() {
        var groups = {};
        PADS.forEach(function (p) {
            var k = Math.round(p.x) + ',' + Math.round(p.y);
            (groups[k] = groups[k] || {x: p.x, y: p.y, codes: []}).codes.push(p.code);
        });
        $('pads').innerHTML = Object.keys(groups).map(function (k) {
            var g = groups[k];
            return '<g class="pad" transform="translate(' + g.x + ' ' + g.y + ')"><rect x="-12" y="-12" width="24" height="24"/>'
                + '<text y="34" text-anchor="middle">' + g.codes.map(function (c) { return c.slice(4); }).join(' ')
                + '</text></g>';
        }).join('');
    }

    function drawWeather(w) {
        if (!w) {
            $('ws').textContent = '—';
            $('wdesc').textContent = '还没有风况记录';
            $('barb').innerHTML = '';
            return;
        }
        $('ws').textContent = Number(w.windSpeed).toFixed(1);
        $('wdesc').textContent = w.dirName + '，' + w.turbulenceName + '湍流';
        $('barb').innerHTML = BARB.svg(w.windSpeed, w.windDir, 72);
    }

    function drawRoutes(list) {
        var key = list.map(function (f) { return f.missionId; }).sort().join(',');
        if (key === routesDrawn) {
            return;
        }
        routesDrawn = key;
        $('routes').innerHTML = list.map(function (f) {
            return '<polyline class="route-casing" points="' + f.points + '"/>'
                + '<polyline class="route-line" points="' + f.points + '"/>';
        }).join('');
    }

    function drawFlights(list) {
        var live = {};
        var craft = [];
        var trail = [];
        list.forEach(function (f) {
            live[f.missionId] = true;
            var t = trails[f.missionId] = trails[f.missionId] || [];
            t.push(f.x + ',' + f.y);
            if (t.length > 120) {
                t.shift();
            }
            trail.push('<polyline class="trail" points="' + t.join(' ') + '"/>');
            craft.push('<g class="craft' + (f.phase === '返航中' ? ' ret' : '') + '" transform="translate(' + f.x + ' ' + f.y + ')">'
                + '<circle r="17"/><path d="M0,-15 L9,10 L0,5 L-9,10 Z" transform="rotate(' + f.heading + ')"/>'
                + '<text y="40" text-anchor="middle">' + esc(f.droneCode) + '</text></g>');
        });
        Object.keys(trails).forEach(function (id) {
            if (!live[id]) {
                delete trails[id];
            }
        });
        $('trails').innerHTML = trail.join('');
        $('craft').innerHTML = craft.join('');
        $('nfly').textContent = list.length;
        $('nfly').classList.toggle('on', list.length > 0);
        $('flights').innerHTML = list.length ? list.map(card).join('') : '<p class="muted">现在没有执行中的任务。</p>';
    }

    function card(f) {
        var lvl = f.battery < 20 ? 'crit' : f.battery < 30 ? 'low' : '';
        var state = f.phase === '通信中断' ? ' lost' : f.phase === '返航中' ? ' ret' : '';
        return '<div class="fl' + state + '"><div class="fl-top"><strong class="num">' + esc(f.droneCode) + '</strong>'
            + (f.device ? '<span class="tag-dev">真机</span>' : '')
            + '<span class="phase">' + f.phase + '</span></div>'
            + '<div class="fl-route"><a class="num" href="' + ctx + '/missions/' + f.missionId + '">' + esc(f.code) + '</a><span class="type-tag ty-' + f.type + '">'
            + esc(f.typeName) + '</span>' + esc(f.name) + '</div>'
            + '<div class="bat ' + lvl + '"><i style="width:' + Math.max(0, f.battery) + '%"></i></div>'
            + '<dl class="fl-nums num">' + cell('电量', Math.round(f.battery) + '%', lvl === 'crit')
            + cell('高度', f.alt + ' m') + cell('地速', f.speed + ' m/s')
            + cell('偏航', f.deviation + ' m', f.deviation > 15) + cell('进度', f.progress + '%') + '</dl></div>';
    }

    function cell(k, v, hot) {
        return '<div' + (hot ? ' class="hot"' : '') + '><dt>' + k + '</dt><dd>' + v + '</dd></div>';
    }

    function drawAlerts(list, total) {
        $('nalert').textContent = total;
        $('nalert').classList.toggle('hot', total > 0);
        $('alerts').innerHTML = list.map(function (a) {
            var c = a.createdAt || '';
            var t = c.slice(0, 10) === today ? c.slice(11, 19) : c.slice(5, 16);
            return '<li class="lv-' + a.level + '"><span class="num">' + t + '</span> ' + esc(a.message) + '</li>';
        }).join('') || '<li class="muted">没有未处理的告警</li>';
        var fresh = list.filter(function (a) { return seen && !seen[a.id] && a.x != null; });
        seen = seen || {};
        list.forEach(function (a) { seen[a.id] = true; });
        fresh.forEach(function (a) {
            var ring = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
            ring.setAttribute('class', 'ping' + (quiet ? ' still' : ''));
            ring.setAttribute('cx', a.x);
            ring.setAttribute('cy', a.y);
            ring.setAttribute('r', quiet ? 40 : 12);
            $('pings').appendChild(ring);
            setTimeout(function () { ring.remove(); }, 4000);
        });
    }

    function when(s) {
        return s.slice(0, 10) === today ? s.slice(11, 16) : s.slice(5, 16);
    }

    function todo(t) {
        var act = t.mine ? '<a class="btn sm' + (t.label ? '' : ' ghost') + '" href="' + ctx + t.link + '">' + (t.label || '查看') + '</a>'
            : '<span class="muted">归' + esc(t.dept) + '</span>';
        if (t.action && t.mine) {
            act = '<button class="btn sm" type="button" data-act="' + t.action + '"' + (busy[t.action] ? ' disabled' : '') + '>'
                + (busy[t.action] ? '处理中' : t.label) + '</button>';
        }
        return '<div class="todo ty-' + t.type + (t.urgent ? ' urgent' : '') + '"><a href="' + ctx + t.link + '">'
            + '<span class="td-top"><span class="type-tag ty-' + t.type + '">' + esc(t.tag) + '</span><span class="num">' + t.code
            + '</span>' + (t.urgent ? '<span class="tag-urgent">紧急</span>' : '') + '<b>' + esc(t.state) + '</b></span>'
            + '<span class="td-text"><span title="' + esc(t.title) + '">' + esc(t.title) + '</span><small class="num">' + esc(t.sub)
            + (t.since ? ' ' + when(t.since) : '') + '</small></span></a>' + act + '</div>';
    }

    function fill(id, list, none) {
        var key = JSON.stringify(list) + Object.keys(busy) + today;
        if (drawn[id] === key) {
            return;
        }
        drawn[id] = key;
        $(id).innerHTML = list.length ? list.map(todo).join('') : '<p class="muted">' + none + '</p>';
    }

    function drawTodos(d) {
        $('ntake').textContent = d.takeoffs.length;
        $('ntake').classList.toggle('on', d.takeoffs.length > 0);
        $('norder').textContent = d.orders.length;
        $('norder').classList.toggle('warn', d.orders.length > 0);
        $('nreport').textContent = d.reports.length;
        $('nreport').classList.toggle('hot', d.reports.length > 0);
        fill('takeoffs', d.takeoffs, '没有待起飞的任务。受理服务单后，派到的无人机会出现在这里。');
        fill('orders', d.orders, '没有待受理或排队的服务单。');
        fill('reports', d.reports, '没有待核实的师生上报。');
        var key = JSON.stringify(d.reports);
        if (drawn.sites !== key) {
            drawn.sites = key;
            $('sites').innerHTML = d.reports.map(function (r) {
                return '<a href="' + ctx + r.link + '"><g class="pin fs-' + r.status + '" transform="translate(' + r.x + ' ' + r.y
                    + ')"><title>' + esc(r.tag + '，' + r.title) + '</title><path d="M0,0 L-21,-42 A23,23 0 1,1 21,-42 Z"/>'
                    + (r.urgent ? '<text y="-42" text-anchor="middle">!</text>' : '') + '</g></a>';
            }).join('');
        }
    }

    function say(text, bad) {
        var d = document.createElement('div');
        d.className = 'flash toast' + (bad ? ' err' : '');
        d.textContent = text;
        document.querySelectorAll('.toast').forEach(function (x) { x.remove(); });
        document.querySelector('.live').appendChild(d);
    }

    function drawTargets(list) {
        $('faults').hidden = !list.length;
        var sel = $('target');
        var keep = sel.value;
        sel.innerHTML = list.length ? list.map(function (f) {
            return '<option value="' + f.missionId + '">' + esc(f.droneCode + '，' + f.name) + '</option>';
        }).join('') : '<option value="">没有在飞的架次</option>';
        if (keep && list.some(function (f) { return String(f.missionId) === keep; })) {
            sel.value = keep;
        }
    }

    function render(d) {
        $('clock').textContent = d.time.slice(11);
        today = d.time.slice(0, 10);
        $('date').textContent = today;
        drawWeather(d.weather);
        drawRoutes(d.flights);
        drawFlights(d.flights);
        drawAlerts(d.alerts, d.openAlerts);
        drawTodos(d);
        drawTargets(d.flights);
    }

    function refresh() {
        return fetch(ctx + '/api/monitor', {headers: {'X-Requested-With': 'XMLHttpRequest'}})
            .then(function (r) {
                if (r.status === 401) {
                    location.href = ctx + '/login';
                }
                return r.json();
            })
            .then(function (res) {
                if (res.code === 0) {
                    render(res.data);
                    $('link').textContent = '每秒刷新';
                    $('link').classList.remove('hot');
                }
            })
            .catch(function () {
                $('link').textContent = '连接中断，正在重试';
                $('link').classList.add('hot');
            });
    }

    function poll() {
        refresh().finally(function () { setTimeout(poll, 1000); });
    }

    document.querySelector('.side').addEventListener('click', function (e) {
        var b = e.target.closest('[data-act]');
        if (!b || busy[b.dataset.act]) {
            return;
        }
        var url = b.dataset.act;
        busy[url] = true;
        b.disabled = true;
        b.textContent = '处理中';
        fetch(ctx + '/api' + url, {method: 'POST', headers: {'X-Requested-With': 'XMLHttpRequest'}})
            .then(function (r) { return r.json(); })
            .then(function (res) { say(res.code === 0 ? res.data : res.msg, res.code !== 0); })
            .catch(function () { say('没有连上服务器，请重试', true); })
            .finally(function () {
                delete busy[url];
                refresh();
            });
    });

    document.querySelectorAll('[data-fault]').forEach(function (b) {
        b.addEventListener('click', function () {
            var id = $('target').value;
            if (!id) {
                return;
            }
            var type = b.dataset.fault;
            var url = type === 'abort' ? '/api/missions/' + id + '/abort' : '/api/missions/' + id + '/fault?type=' + type;
            fetch(ctx + url, {method: 'POST', headers: {'X-Requested-With': 'XMLHttpRequest'}})
                .then(function (r) { return r.json(); })
                .then(function (res) {
                    $('faultMsg').textContent = res.code === 0 ? b.textContent + '：已下达' : res.msg;
                })
                .catch(function () { $('faultMsg').textContent = '没有连上服务器，请重试'; });
        });
    });

    drawPads();
    poll();
})();
