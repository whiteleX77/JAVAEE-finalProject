function replay(svg, url) {
    var NS = 'http://www.w3.org/2000/svg';
    var $ = function (id) { return document.getElementById(id); };
    var play = $('rp-play');
    var seek = $('rp-seek');
    var speed = $('rp-speed');
    var list = $('rp-list');
    var data;
    var t = 0;
    var end = 0;
    var running = false;
    var last = 0;
    var dots = [];
    var rows = [];
    var whole = svg.getAttribute('viewBox');
    var near = null;

    function el(name, attrs, parent) {
        var e = document.createElementNS(NS, name);
        Object.keys(attrs).forEach(function (k) { e.setAttribute(k, attrs[k]); });
        parent.appendChild(e);
        return e;
    }

    function clock(s) {
        s = Math.max(0, Math.round(s));
        return Math.floor(s / 60) + ':' + ('0' + s % 60).slice(-2);
    }

    function at(time) {
        var tr = data.track;
        if (!tr.length) {
            return null;
        }
        if (time <= tr[0][2]) {
            return tr[0];
        }
        for (var i = 1; i < tr.length; i++) {
            if (tr[i][2] >= time) {
                var a = tr[i - 1];
                var b = tr[i];
                var k = b[2] === a[2] ? 1 : (time - a[2]) / (b[2] - a[2]);
                return [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, time, b[3], b[4], b[5],
                    Math.atan2(b[0] - a[0], a[1] - b[1]) * 180 / Math.PI];
            }
        }
        return tr[tr.length - 1];
    }

    function draw() {
        var tr = data.track;
        var pts = [];
        for (var i = 0; i < tr.length && tr[i][2] <= t; i++) {
            pts.push(tr[i][0] + ',' + tr[i][1]);
        }
        var p = at(t);
        if (p) {
            pts.push(p[0] + ',' + p[1]);
            $('rp-craft').setAttribute('transform', 'translate(' + p[0] + ' ' + p[1] + ')');
            if (p[6] !== undefined) {
                $('rp-arrow').setAttribute('transform', 'rotate(' + p[6] + ')');
            }
            $('rp-read').textContent = '高度 ' + Number(p[3]).toFixed(0) + ' m，地速 ' + Number(p[4]).toFixed(1)
                + ' m/s，电量 ' + p[5] + '%';
        }
        $('rp-trail').setAttribute('points', pts.join(' '));
        $('rp-time').textContent = clock(t) + ' / ' + clock(end);
        seek.value = end ? Math.round(t / end * 1000) : 0;
        data.marks.forEach(function (m, i) {
            var on = m.t <= t + 0.01;
            dots[i].classList.toggle('reached', on);
            rows[i].classList.toggle('reached', on);
        });
    }

    function frame(now) {
        if (!running) {
            return;
        }
        t += (now - last) / 1000 * Number(speed.value);
        last = now;
        if (t >= end) {
            t = end;
            stop();
        }
        draw();
        if (running) {
            requestAnimationFrame(frame);
        }
    }

    function start() {
        if (t >= end) {
            t = 0;
        }
        running = true;
        play.textContent = '暂停';
        last = performance.now();
        requestAnimationFrame(frame);
    }

    function stop() {
        running = false;
        play.textContent = t >= end ? '重新回放' : '继续回放';
    }

    function frame0() {
        var xs = [];
        var ys = [];
        data.track.forEach(function (p) { xs.push(p[0]); ys.push(p[1]); });
        (data.plan || '').split(' ').forEach(function (s) {
            var a = s.split(',');
            if (a.length === 2) {
                xs.push(+a[0]);
                ys.push(+a[1]);
            }
        });
        if (!xs.length) {
            return null;
        }
        var x0 = Math.min.apply(null, xs) - 110;
        var x1 = Math.max.apply(null, xs) + 110;
        var y0 = Math.min.apply(null, ys) - 110;
        var y1 = Math.max.apply(null, ys) + 110;
        var w = Math.max(x1 - x0, 560);
        var h = Math.max(y1 - y0, 391);
        if (w / h > 1720 / 1200) {
            h = w * 1200 / 1720;
        } else {
            w = h * 1720 / 1200;
        }
        if (w > 1400) {
            return null;
        }
        return [(x0 + x1 - w) / 2, (y0 + y1 - h) / 2, w, h].map(Math.round).join(' ');
    }

    function zoom(on) {
        svg.setAttribute('viewBox', on && near ? near : whole);
        $('rp-zoom').textContent = on ? '看全校' : '放大到航线';
        $('rp-zoom').dataset.on = on ? '1' : '';
    }

    function jump(time) {
        t = Math.max(0, Math.min(end, time));
        draw();
    }

    fetch(url, {headers: {'Accept': 'application/json'}}).then(function (r) { return r.json(); }).then(function (res) {
        if (res.code !== 0) {
            $('rp-read').textContent = res.msg || '没有可回放的轨迹';
            play.disabled = true;
            return;
        }
        data = res.data;
        var layer = $('rp-layer');
        if (data.plan && !svg.dataset.planned) {
            el('polyline', {'class': 'rp-plan', points: data.plan}, layer);
        }
        el('polyline', {'class': 'rp-ghost', points: data.track.map(function (p) { return p[0] + ',' + p[1]; }).join(' ')}, layer);
        el('polyline', {'class': 'rp-trail', id: 'rp-trail', points: ''}, layer);
        var marks = el('g', {'class': 'rp-marks'}, layer);
        data.marks.forEach(function (m, i) {
            var g = el('g', {'class': 'rp-dot lv-' + m.level, transform: 'translate(' + m.x + ' ' + m.y + ')'}, marks);
            el('circle', {r: m.level === 'INFO' ? 7 : 12}, g);
            var title = el('title', {}, g);
            title.textContent = m.time + ' ' + m.text;
            g.addEventListener('click', function () { stop(); jump(m.t); });
            dots.push(g);
            var li = document.createElement('li');
            li.className = 'lv-' + m.level;
            li.innerHTML = '<span class="num"></span><span></span>';
            li.firstChild.textContent = m.time;
            li.lastChild.textContent = m.text;
            li.addEventListener('click', function () { stop(); jump(m.t); });
            li.addEventListener('mouseenter', function () { g.classList.add('hl'); });
            li.addEventListener('mouseleave', function () { g.classList.remove('hl'); });
            list.appendChild(li);
            rows.push(li);
        });
        if (!data.marks.length) {
            list.innerHTML = '<li class="empty">这次飞行没有记录到事件。</li>';
        }
        var craft = el('g', {'class': 'rp-craft', id: 'rp-craft'}, layer);
        el('circle', {r: 16}, craft);
        el('path', {id: 'rp-arrow', d: 'M0,-14 L8,9 L0,5 L-8,9 Z'}, craft);
        end = Math.max(data.track.length ? data.track[data.track.length - 1][2] : 0,
            data.marks.length ? data.marks[data.marks.length - 1].t : 0);
        play.disabled = !data.track.length;
        near = frame0();
        $('rp-zoom').hidden = !near;
        zoom(true);
        draw();
        if (location.hash === '#replay' && data.track.length) {
            document.getElementById('replay').scrollIntoView();
            start();
        }
    }).catch(function () {
        $('rp-read').textContent = '没有连上服务器，请刷新重试';
        play.disabled = true;
    });

    play.addEventListener('click', function () {
        if (running) {
            stop();
        } else {
            start();
        }
    });
    $('rp-zoom').addEventListener('click', function () {
        zoom(!this.dataset.on);
    });
    seek.addEventListener('input', function () {
        stop();
        jump(seek.value / 1000 * end);
    });
}
