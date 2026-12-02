(function () {
    var ctx = document.body.dataset.ctx;
    var trails = {};
    var seen = null;
    var routesDrawn = '';
    var quiet = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var today = '';

    function $(id) {
        return document.getElementById(id);
    }

    function esc(s) {
        var d = document.createElement('div');
        d.textContent = s == null ? '' : s;
        return d.innerHTML;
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
            + '<div class="fl-route"><span class="num">' + esc(f.code) + '</span><span class="type-tag ty-' + f.type + '">'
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

    function drawTargets(list) {
        var sel = $('target');
        var keep = sel.value;
        sel.innerHTML = list.length ? list.map(function (f) {
            return '<option value="' + f.missionId + '">' + esc(f.droneCode + '，' + f.code + '，' + f.name) + '</option>';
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
        $('nqueue').textContent = d.queued;
        $('nreport').textContent = d.reports;
        $('nreport').classList.toggle('hot', d.reports > 0);
        drawTargets(d.flights);
    }

    function poll() {
        fetch(ctx + '/api/monitor', {headers: {'X-Requested-With': 'XMLHttpRequest'}})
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
            })
            .finally(function () { setTimeout(poll, 1000); });
    }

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
