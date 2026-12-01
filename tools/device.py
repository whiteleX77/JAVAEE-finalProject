import argparse
import json
import math
import random
import time
import urllib.error
import urllib.request

KX = 102258.281
KY = 110574.0

ap = argparse.ArgumentParser(description="模拟机载设备：取回任务航线，沿航线飞行并每秒上报一次遥测")
ap.add_argument("drone", help="无人机编号，如 UAV-06")
ap.add_argument("--url", default="http://localhost:8080")
ap.add_argument("--key", default="uav-demo-key")
ap.add_argument("--fast", type=float, default=4, help="每秒推进几秒的航程，默认 4，填 1 为实时")
ap.add_argument("--drift", type=float, default=0, help="第 2、3 段航线上横向偏出的米数")
args = ap.parse_args()


def call(path, body=None):
    req = urllib.request.Request(args.url + path, method="GET" if body is None else "POST",
                                 data=None if body is None else json.dumps(body).encode(),
                                 headers={"X-Device-Key": args.key, "Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=10) as r:
            res = json.load(r)
    except urllib.error.HTTPError as e:
        res = json.load(e)
    if res["code"] != 0:
        raise SystemExit(res["msg"])
    return res["data"]


m = call("/api/device/mission?drone=" + args.drone)
lng0, lat0 = m["path"][0]
pts = [((lng - lng0) * KX, (lat0 - lat) * KY) for lng, lat in m["path"]]
home = pts[0]
x, y = home
seg, side, battery, back = 0, 0.0, 100.0, False
print(m["code"], m["route"], "共", len(pts) - 1, "段")
try:
    while True:
        step = m["speed"] * args.fast
        while step > 0 and seg < len(pts) - 1:
            qx, qy = pts[seg + 1]
            d = math.hypot(qx - x, qy - y)
            if d <= step:
                x, y, step, seg = qx, qy, step - d, seg + 1
            else:
                x, y, step = x + (qx - x) / d * step, y + (qy - y) / d * step, 0
        landed = seg >= len(pts) - 1
        side = 0.8 * side + 0.2 * (args.drift if seg in (1, 2) and not back else 0)
        i = min(seg, len(pts) - 2)
        dx, dy = pts[i + 1][0] - pts[i][0], pts[i + 1][1] - pts[i][1]
        l = math.hypot(dx, dy) or 1
        rx, ry = x - dy / l * side, y + dx / l * side
        if not landed:
            rx, ry = rx + random.gauss(0, 1), ry + random.gauss(0, 1)
        battery -= args.fast * 100 / 2400
        r = call("/api/device/telemetry", {
            "drone": args.drone, "lng": round(lng0 + rx / KX, 7), "lat": round(lat0 - ry / KY, 7),
            "alt": 0 if landed else round(m["alt"] + random.gauss(0, 0.4), 1),
            "speed": 0 if landed else round(m["speed"] + random.gauss(0, 0.3), 1),
            "battery": round(battery, 1), "landed": landed})
        print(f"航段 {seg}/{len(pts) - 1}  电量 {battery:.0f}%  {r['command']}", r["reason"] or "")
        if landed:
            break
        if r["command"] == "RETURN" and not back:
            back, pts, seg = True, [(x, y), home], 0
        time.sleep(1)
except KeyboardInterrupt:
    print("已停止上报")
