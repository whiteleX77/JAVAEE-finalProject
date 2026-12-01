var CAMPUS = {w: 1720, h: 1200, lon0: 112.6621342, lat0: 23.278091, kx: 102258.281, ky: 110574.0};
CAMPUS.xy = function (lng, lat) {
    return [(lng - CAMPUS.lon0) * CAMPUS.kx, (CAMPUS.lat0 - lat) * CAMPUS.ky];
};
CAMPUS.lngLat = function (x, y) {
    return [CAMPUS.lon0 + x / CAMPUS.kx, CAMPUS.lat0 - y / CAMPUS.ky];
};
