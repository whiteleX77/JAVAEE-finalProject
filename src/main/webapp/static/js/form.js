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
    var by = e.submitter;
    if (by && by.dataset.wait) {
        by.dataset.text = by.textContent;
    }
    setTimeout(function () {
        if (by && by.dataset.wait) {
            by.textContent = by.dataset.wait;
        }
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
            if (b.dataset.text) {
                b.textContent = b.dataset.text;
            }
        });
    });
});
