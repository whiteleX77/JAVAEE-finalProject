function slide(box, key) {
    var mark = box.querySelector('.mark');
    var wash = box.querySelector('.wash');
    var on = box.querySelector('a.on');
    var shown = !!on;

    function place(el, x, w, still) {
        if (still) {
            el.style.transition = 'none';
        }
        el.style.transform = 'translateX(' + x + 'px)';
        el.style.width = w + 'px';
        if (still) {
            void el.offsetWidth;
            el.style.transition = '';
        }
    }

    function to(el, a, still) {
        place(el, a.offsetLeft, a.offsetWidth, still);
    }

    box.classList.add('slid');
    var s = JSON.parse(sessionStorage.getItem(key) || 'null');
    sessionStorage.removeItem(key);
    if (on) {
        if (s && Date.now() - s.t < 3000) {
            place(mark, s.x, s.w, true);
        }
        to(mark, on);
    } else {
        mark.style.visibility = 'hidden';
    }

    box.addEventListener('click', function (e) {
        var a = e.target.closest('a');
        if (!a || e.button || e.ctrlKey || e.metaKey || e.shiftKey || e.altKey) {
            return;
        }
        to(mark, a, !shown);
        mark.style.visibility = '';
        shown = true;
    });

    if (wash) {
        box.addEventListener('pointerover', function (e) {
            var a = e.target.closest('a');
            if (a) {
                to(wash, a, !box.classList.contains('hover'));
                box.classList.add('hover');
            }
        });
        box.addEventListener('pointerleave', function () {
            box.classList.remove('hover');
        });
    }

    addEventListener('pagehide', function () {
        if (!shown) {
            return;
        }
        var r = mark.getBoundingClientRect();
        var b = box.getBoundingClientRect();
        sessionStorage.setItem(key, JSON.stringify({x: r.left - b.left, w: r.width, t: Date.now()}));
    });

    addEventListener('pageshow', function (e) {
        if (!e.persisted) {
            return;
        }
        sessionStorage.removeItem(key);
        box.classList.remove('hover');
        if (on) {
            to(mark, on);
        } else {
            mark.style.visibility = 'hidden';
            shown = false;
        }
    });

    addEventListener('resize', function () {
        if (on) {
            to(mark, on, true);
        }
    });
}
