SET NAMES utf8mb4;

USE uav_patrol;



INSERT INTO sys_user (username, password, salt, real_name, role, phone) VALUES
    ('admin', 'ac7de0a03c2a9f327d71380e22601cb8', 'idxyvfkv', '系统管理员', 'ADMIN', '13800000001'),
    ('op01', '542ebefcaac7995504c93aa61ea6df4a', 'apgrx2se', '李晓明', 'OPERATOR', '13800000002'),
    ('op02', 'f43c9fb51ba3263b7d538a0298c29043', 'ben3wnme', '陈思远', 'OPERATOR', '13800000003'),
    ('op03', 'bd8a0036edd4cf8895c6f287fd92bbc6', 'pnyfsvti', '黄嘉怡', 'OPERATOR', '13800000004'),
    ('gjh', '063a047f32cb009f3cfd72a662989781', 'et6wiucz', 'gjh', 'ADMIN', NULL);

INSERT INTO drone_model (id, name, maker, max_flight_min, max_speed, max_wind, weight_g, mtow_g, ip_rating, temp_range, payload, image) VALUES
    (1, 'DJI Matrice 350 RTK', '大疆', 55, 23.0, 12.0, 6470, 9200, 'IP55', '-20℃ 至 50℃', '开放挂载，如禅思 H20T', '/static/img/models/m350.svg'),
    (2, 'DJI Matrice 30T', '大疆', 41, 23.0, 12.0, 3770, 4069, 'IP55', '-20℃ 至 50℃', '广角、变焦、红外热成像、激光测距', '/static/img/models/m30t.svg'),
    (3, 'DJI Matrice 4T', '大疆', 49, 21.0, 12.0, 1219, 1420, NULL, '-10℃ 至 40℃', '广角、中长焦、长焦、红外热成像、激光测距', '/static/img/models/m4t.svg'),
    (4, 'DJI Mavic 3T', '大疆', 45, 21.0, 12.0, 920, 1050, NULL, '-10℃ 至 40℃', '广角、长焦、红外热成像', '/static/img/models/m3t.svg');

INSERT INTO drone (code, sn, model_id, status, battery_cycles, flight_minutes, home_lng, home_lat, purchase_date, remark) VALUES
    ('UAV-01', '1ZNBJ7R00C0041', 1, 'IDLE', 186, 3120, 112.6730869, 23.2735691, '2024-03-15', '起降点：田径场'),
    ('UAV-02', '1ZNBJ7R00C0057', 1, 'MAINTAIN', 241, 4015, 112.6730869, 23.2735691, '2024-03-15', '起降点：田径场'),
    ('UAV-03', '1ZNDH1D0010R3K', 2, 'IDLE', 152, 2280, 112.6763433, 23.2725834, '2024-09-02', '起降点：行政中心楼顶'),
    ('UAV-04', '1ZNDH1D0010R5P', 2, 'IDLE', 133, 1975, 112.6763433, 23.2725834, '2024-09-02', '起降点：行政中心楼顶'),
    ('UAV-05', '1581F8HHD24A00Q7', 3, 'IDLE', 64, 1010, 112.6750427, 23.2749257, '2025-06-20', '起降点：图书馆楼顶'),
    ('UAV-06', '1581F8HHD24A00R2', 3, 'IDLE', 58, 905, 112.6750427, 23.2749257, '2025-06-20', '起降点：图书馆楼顶'),
    ('UAV-07', '1581F8HHD24A01B9', 3, 'IDLE', 21, 330, 112.6687351, 23.270024, '2026-03-08', '起降点：修齐楼楼顶'),
    ('UAV-08', '1581F5BKD23B004M', 4, 'RETIRED', 412, 5560, 112.6687351, 23.270024, '2023-05-10', '起降点：修齐楼楼顶');

INSERT INTO no_fly_zone (code, name, center_lng, center_lat, radius, reason) VALUES
    ('P-01', '学思苑 A–F 宿舍区', 112.6768029, 23.2762823, 110, '宿舍区上空不飞，保护住宿学生隐私'),
    ('P-02', '学思苑 H–K 宿舍区', 112.6676105, 23.270856, 120, '宿舍区上空不飞，保护住宿学生隐私'),
    ('P-03', '桃蹊饭堂', 112.6663979, 23.2690473, 60, '用餐时段人流密集'),
    ('P-04', '广茂铁路沿线', 112.6744559, 23.2711273, 70, '铁路线路安全保护');
