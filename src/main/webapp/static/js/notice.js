(function () {
    var bar = document.querySelector('.bar');
    if (!bar) {
        return;
    }
    var ctx = bar.dataset.ctx;
    var here = location.pathname.slice(ctx.length);
    var key = 'notice-' + bar.dataset.user;
    var box = document.createElement('div');
    box.className = 'pops';
    box.setAttribute('aria-live', 'polite');
    document.body.appendChild(box);

    function badge(id, n) {
        var b = document.getElementById(id);
        if (b) {
            b.textContent = n;
            b.hidden = !n;
        }
    }

    function open(n) {
        var f = document.createElement('form');
        f.method = 'post';
        f.action = ctx + '/notices/read';
        [['id', n.id], ['to', n.link]].forEach(function (p) {
            var i = document.createElement('input');
            i.type = 'hidden';
            i.name = p[0];
            i.value = p[1];
            f.appendChild(i);
        });
        document.body.appendChild(f);
        f.submit();
    }

    function pop(n) {
        var d = document.createElement('div');
        d.className = 'pop' + (/^紧急/.test(n.text) ? ' sos' : '');
        var p = document.createElement('p');
        p.textContent = n.text;
        d.appendChild(p);
        if (n.link) {
            var go = document.createElement('button');
            go.type = 'button';
            go.className = 'btn sm';
            go.textContent = '去看看';
            go.addEventListener('click', function () { open(n); });
            d.appendChild(go);
        }
        var x = document.createElement('button');
        x.type = 'button';
        x.className = 'link-btn';
        x.textContent = '关闭';
        x.addEventListener('click', function () { d.remove(); });
        d.appendChild(x);
        box.appendChild(d);
        if (box.children.length > 3) {
            box.firstChild.remove();
        }
        setTimeout(function () { d.remove(); }, 15000);
    }

    function editing() {
        return document.querySelector('form[data-busy]')
            || [].some.call(document.querySelectorAll('main input[type=text], main textarea, main select'), function (i) {
                if (i.options) {
                    return i.selectedIndex !== Math.max(0, [].findIndex.call(i.options, function (o) { return o.defaultSelected; }));
                }
                return i.value !== i.defaultValue || i === document.activeElement;
            });
    }

    function stale(n) {
        var to = n.link || '';
        return here === '/notices' || to === here || to.indexOf(here + '/') === 0 || to.indexOf(here + '?') === 0;
    }

    function poll() {
        var last = sessionStorage.getItem(key);
        var out = false;
        fetch(ctx + '/notices/poll' + (last ? '?after=' + last : ''), {headers: {'X-Requested-With': 'XMLHttpRequest'}})
            .then(function (r) {
                out = r.status === 401;
                return r.ok ? r.json() : null;
            })
            .then(function (res) {
                if (!res || res.code !== 0) {
                    return;
                }
                sessionStorage.setItem(key, res.data.last);
                badge('n-unread', res.data.unread);
                badge('n-orders', res.data.orders);
                badge('n-reports', res.data.reports);
                var fresh = res.data.fresh.reverse();
                if (fresh.some(stale) && !editing()) {
                    sessionStorage.setItem(key + '-pop', JSON.stringify(fresh));
                    location.reload();
                    return;
                }
                fresh.forEach(pop);
            })
            .catch(function () {})
            .finally(function () {
                if (!out) {
                    setTimeout(poll, 4000);
                }
            });
    }

    JSON.parse(sessionStorage.getItem(key + '-pop') || '[]').forEach(function (n) {
        if (n.link !== here) {
            pop(n);
        }
    });
    sessionStorage.removeItem(key + '-pop');
    poll();
})();
