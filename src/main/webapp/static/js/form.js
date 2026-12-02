document.addEventListener('submit', function (e) {
    var form = e.target;
    if (e.defaultPrevented) {
        return;
    }
    if (form.dataset.busy) {
        e.preventDefault();
        return;
    }
    form.dataset.busy = '1';
    setTimeout(function () {
        form.querySelectorAll('button').forEach(function (b) {
            b.disabled = true;
        });
    });
});

addEventListener('pageshow', function (e) {
    if (!e.persisted) {
        return;
    }
    document.querySelectorAll('form[data-busy]').forEach(function (form) {
        delete form.dataset.busy;
        form.querySelectorAll('button').forEach(function (b) {
            b.disabled = false;
        });
    });
});
