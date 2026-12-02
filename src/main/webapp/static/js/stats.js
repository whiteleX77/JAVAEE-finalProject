(function () {
    var data = JSON.parse(document.getElementById('stats-data').textContent);
    var INK = '#1d2930', INK2 = '#536068', GRID = '#e2e5df', AXIS = '#c4c9c2', SURFACE = '#f6f7f2';
    var FONT = 'B612, DengXian, "Microsoft YaHei", sans-serif';
    var C = {brand: '#a3236b', red: '#c33125', amber: '#bc8225', blue: '#26578b', green: '#247848', gray: '#8b949a'};
    var TURB = ['#cf88a8', '#bc5889', '#a3236b'];
    var esc = echarts.format.encodeHTML;
    var charts = [];

    function row(color, value, label) {
        return '<div style="display:flex;align-items:center;gap:8px;line-height:1.7">'
            + '<i style="display:inline-block;width:12px;height:2px;background:' + color + '"></i>'
            + '<b style="color:' + INK + '">' + value + '</b>'
            + '<span style="color:' + INK2 + '">' + esc(label) + '</span></div>';
    }

    function head(text) {
        return '<div style="color:' + INK2 + ';margin-bottom:2px">' + esc(text) + '</div>';
    }

    function mount(id, option, empty, height) {
        var el = document.getElementById(id);
        if (empty) {
            el.classList.add('none');
            el.textContent = '这段时间没有数据';
            return;
        }
        if (height) {
            el.style.height = height + 'px';
        }
        var chart = echarts.init(el, null, {renderer: 'svg'});
        chart.setOption(Object.assign({
            textStyle: {fontFamily: FONT, color: INK2, fontSize: 13},
            animationDuration: 300,
            tooltip: {
                trigger: 'item', backgroundColor: '#fff', borderColor: 'rgba(29,41,48,.15)', borderWidth: 1,
                padding: [8, 12], textStyle: {color: INK, fontFamily: FONT, fontSize: 13},
                extraCssText: 'border-radius:3px;box-shadow:none'
            }
        }, option));
        charts.push(chart);
    }

    function bar(name, color, values, stack, width) {
        return {
            name: name, type: 'bar', stack: stack, data: values, barMaxWidth: width || 24,
            itemStyle: {color: color, borderColor: SURFACE, borderWidth: stack ? 1 : 0},
            emphasis: {itemStyle: {opacity: .82}}
        };
    }

    function legend() {
        return {left: 0, top: 0, icon: 'rect', itemWidth: 12, itemHeight: 8, itemGap: 18, textStyle: {color: INK2}};
    }

    function valueAxis(whole) {
        return {
            type: 'value', minInterval: whole ? 1 : 0, splitLine: {lineStyle: {color: GRID}},
            axisLabel: {color: INK2}
        };
    }

    function categoryAxis(names, inverse) {
        return {
            type: 'category', data: names, inverse: !!inverse, axisTick: {show: false},
            axisLine: {lineStyle: {color: AXIS}}, axisLabel: {color: INK}
        };
    }

    function capped(rows, keys, radius) {
        var out = keys.map(function (k) {
            return rows.map(function (r) {
                return {value: r[k], itemStyle: {borderRadius: 0}};
            });
        });
        rows.forEach(function (r, i) {
            for (var j = keys.length - 1; j >= 0; j--) {
                if (r[keys[j]] > 0) {
                    out[j][i].itemStyle.borderRadius = radius;
                    break;
                }
            }
        });
        return out;
    }

    function ranked(id, rows, unit, whole) {
        mount(id, {
            grid: {left: 4, right: 64, top: 4, bottom: 0, containLabel: true},
            tooltip: {
                formatter: function (p) {
                    return row(C.brand, p.value + ' ' + unit, p.name);
                }
            },
            xAxis: valueAxis(whole),
            yAxis: categoryAxis(rows.map(function (r) { return r.name; }), true),
            series: [Object.assign(bar('', C.brand, rows.map(function (r) { return r.value; }), null, 16), {
                itemStyle: {color: C.brand, borderRadius: [0, 4, 4, 0]},
                label: {show: true, position: 'right', color: INK2, formatter: '{c} ' + unit}
            })]
        }, rows.length === 0, rows.length * 34 + 34);
    }

    function stacked(id, rows, parts, unit) {
        var keys = parts.map(function (p) { return p.key; });
        var values = capped(rows, keys, [0, 4, 4, 0]);
        mount(id, {
            legend: legend(),
            grid: {left: 4, right: 16, top: 34, bottom: 0, containLabel: true},
            tooltip: {
                trigger: 'axis', axisPointer: {type: 'shadow', shadowStyle: {color: 'rgba(29,41,48,.05)'}},
                formatter: function (ps) {
                    var r = rows[ps[0].dataIndex];
                    return head(r.name + '，共 ' + r.total + ' ' + unit) + ps.map(function (p) {
                        return row(p.color, p.value, p.seriesName);
                    }).join('');
                }
            },
            xAxis: valueAxis(true),
            yAxis: Object.assign(categoryAxis(rows.map(function (r) { return r.name; }), true), {
                axisLabel: {
                    formatter: function (v, i) { return '{n|' + v + '}  {t|' + rows[i].total + '}'; },
                    rich: {n: {color: INK, fontFamily: FONT}, t: {color: INK2, fontFamily: FONT}}
                }
            }),
            series: parts.map(function (p, j) { return bar(p.name, p.color, values[j], 'all', 16); })
        }, rows.length === 0, rows.length * 34 + 64);
    }

    function draw() {
        var daily = data.daily;
        var dayValues = capped(daily, ['done', 'aborted'], [4, 4, 0, 0]);
        mount('c-daily', {
            legend: legend(),
            grid: {left: 4, right: 8, top: 34, bottom: 0, containLabel: true},
            tooltip: {
                trigger: 'axis', axisPointer: {type: 'shadow', shadowStyle: {color: 'rgba(29,41,48,.05)'}},
                formatter: function (ps) {
                    return head(ps[0].axisValue) + ps.map(function (p) {
                        return row(p.color, p.value + ' 架次', p.seriesName);
                    }).join('');
                }
            },
            xAxis: Object.assign(categoryAxis(daily.map(function (d) { return d.day; })), {
                axisLabel: {color: INK2, hideOverlap: true}
            }),
            yAxis: valueAxis(true),
            series: [bar('完成', C.green, dayValues[0], 'n'), bar('中止', C.amber, dayValues[1], 'n')]
        }, daily.every(function (d) { return d.done + d.aborted === 0; }), 250);

        ranked('c-drones', data.drones, '分钟', true);
        ranked('c-routes', data.routes, '架次', true);
        ranked('c-depts', data.depts, '小时', false);

        stacked('c-alerts', data.alerts, [
            {key: 'warn', name: '一般', color: C.amber},
            {key: 'danger', name: '严重', color: C.red}
        ], '条');
        stacked('c-findings', data.findings, [
            {key: 'fresh', name: '待处理', color: C.red},
            {key: 'doing', name: '处理中', color: C.amber},
            {key: 'done', name: '已处理', color: C.blue},
            {key: 'checked', name: '已复核', color: C.green},
            {key: 'untrue', name: '不属实', color: C.gray}
        ], '条');
        stacked('c-orders', data.orders, [
            {key: 'done', name: '已送达', color: C.green},
            {key: 'doing', name: '进行中', color: C.blue},
            {key: 'dropped', name: '未受理或取消', color: C.gray}
        ], '张');
        ranked('c-minutes', data.orders.filter(function (o) { return o.value !== null && o.value !== undefined; })
            .sort(function (a, b) { return b.value - a.value; }), '分钟', false);

        var turb = data.turbulence;
        mount('c-turb', {
            grid: {left: 4, right: 8, top: 26, bottom: 0, containLabel: true},
            tooltip: {
                formatter: function (p) {
                    var t = turb[p.dataIndex];
                    var value = t.rate === null ? '无架次' : t.rate.toFixed(2) + ' 条/架次';
                    return row(TURB[p.dataIndex], value, t.name + '湍流，' + t.flights + ' 架次，' + t.alerts + ' 条告警');
                }
            },
            xAxis: Object.assign(categoryAxis(turb.map(function (t) { return t.name + '\n' + t.flights + ' 架次'; })), {
                axisLabel: {color: INK, lineHeight: 18}
            }),
            yAxis: valueAxis(false),
            series: [{
                type: 'bar', barMaxWidth: 24,
                data: turb.map(function (t, i) {
                    return {value: t.rate === null ? 0 : t.rate, itemStyle: {color: TURB[i], borderRadius: [4, 4, 0, 0]}};
                }),
                label: {
                    show: true, position: 'top', color: INK2,
                    formatter: function (p) {
                        var t = turb[p.dataIndex];
                        return t.rate === null ? '' : t.rate.toFixed(2);
                    }
                },
                emphasis: {itemStyle: {opacity: .82}}
            }]
        }, turb.every(function (t) { return t.flights === 0; }), 250);
    }

    (document.fonts ? document.fonts.ready : Promise.resolve()).then(draw);

    window.addEventListener('resize', function () {
        charts.forEach(function (c) { c.resize(); });
    });
})();
