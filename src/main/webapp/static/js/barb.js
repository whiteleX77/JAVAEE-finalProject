var BARB = {
    svg: function (speed, from, len, color) {
        var c = color || '#1d2930';
        var ring = '<circle r="6" fill="none" stroke="' + c + '" stroke-width="2.5"/>';
        if (speed < 1) {
            return ring + '<circle r="13" fill="none" stroke="' + c + '" stroke-width="2.5"/>';
        }
        var v = Math.round(speed / 2) * 2;
        var pos = -len;
        var d = 'M0,-6 L0,' + (-len);
        var flags = '';
        while (v >= 20) {
            flags += 'M0,' + pos + ' L20,' + (pos + 6) + ' L0,' + (pos + 12) + ' Z ';
            pos += 15;
            v -= 20;
        }
        while (v >= 4) {
            d += ' M0,' + pos + ' L22,' + (pos - 9);
            pos += 9;
            v -= 4;
        }
        if (v >= 2) {
            if (pos === -len) {
                pos += 9;
            }
            d += ' M0,' + pos + ' L12,' + (pos - 5);
        }
        return '<g transform="rotate(' + from + ')">' + ring
            + '<path d="' + d + '" fill="none" stroke="' + c + '" stroke-width="3" stroke-linecap="round"/>'
            + (flags ? '<path d="' + flags + '" fill="' + c + '"/>' : '') + '</g>';
    }
};
