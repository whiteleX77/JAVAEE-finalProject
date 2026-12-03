DROP DATABASE IF EXISTS uav_patrol;
CREATE DATABASE uav_patrol DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE uav_patrol;

CREATE TABLE place (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(32)   NOT NULL UNIQUE,
    type VARCHAR(8)    NOT NULL,
    lng  DECIMAL(10,7) NOT NULL,
    lat  DECIMAL(10,7) NOT NULL,
    backup_lng DECIMAL(10,7),
    backup_lat DECIMAL(10,7),
    note VARCHAR(64),
    CONSTRAINT ck_place_type CHECK (type IN ('宿舍', '教学楼', '办公楼', '食堂', '校医室', '快递站', '图书馆', '体育馆', '其他'))
) COMMENT '地点：坐标是地面无人机接驳点（取货或吊放），另有备用接驳点';

CREATE TABLE sys_user (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    username   VARCHAR(32) NOT NULL UNIQUE,
    password   CHAR(32)    NOT NULL,
    salt       CHAR(8)     NOT NULL,
    pwd_sealed VARCHAR(255),
    real_name  VARCHAR(32) NOT NULL,
    role       VARCHAR(16) NOT NULL,
    phone      VARCHAR(20),
    dept       VARCHAR(16),
    place_id   INT,
    enabled    TINYINT     NOT NULL DEFAULT 1,
    verified   TINYINT     NOT NULL DEFAULT 1,
    deleted    TINYINT     NOT NULL DEFAULT 0,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_place FOREIGN KEY (place_id) REFERENCES place (id),
    CONSTRAINT ck_user_role CHECK (role IN ('ADMIN', 'OPERATOR', 'TEACHER', 'STUDENT')),
    CONSTRAINT ck_user_dept CHECK (dept IS NULL OR dept IN ('保卫处', '后勤处', '校医室', '宿管中心', '教务处'))
) COMMENT '用户：管理员、部门值班员、教师、学生';

CREATE TABLE drone_model (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    name           VARCHAR(48)  NOT NULL UNIQUE,
    maker          VARCHAR(32)  NOT NULL,
    max_flight_min INT          NOT NULL,
    max_speed      DECIMAL(4,1) NOT NULL,
    max_wind       DECIMAL(4,1) NOT NULL,
    weight_g       INT          NOT NULL,
    mtow_g         INT          NOT NULL,
    ip_rating      VARCHAR(16),
    temp_range     VARCHAR(32),
    payload        VARCHAR(64),
    max_payload_g  INT          NOT NULL DEFAULT 0,
    image          VARCHAR(255),
    CONSTRAINT ck_model CHECK (max_flight_min > 0 AND max_speed > 0 AND max_wind > 0 AND mtow_g >= weight_g
        AND max_payload_g >= 0)
) COMMENT '机型';

CREATE TABLE drone (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    code           VARCHAR(16)   NOT NULL UNIQUE,
    sn             VARCHAR(32)   NOT NULL UNIQUE,
    model_id       INT           NOT NULL,
    status         VARCHAR(16)   NOT NULL DEFAULT 'IDLE',
    link           VARCHAR(8)    NOT NULL DEFAULT 'SIM',
    duties         VARCHAR(32)   NOT NULL DEFAULT 'PATROL',
    battery_cycles INT           NOT NULL DEFAULT 0,
    flight_minutes INT           NOT NULL DEFAULT 0,
    home_lng       DECIMAL(10,7) NOT NULL,
    home_lat       DECIMAL(10,7) NOT NULL,
    purchase_date  DATE,
    photo          VARCHAR(255),
    remark         VARCHAR(255),
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drone_model FOREIGN KEY (model_id) REFERENCES drone_model (id),
    CONSTRAINT ck_drone_status CHECK (status IN ('IDLE', 'RESERVED', 'FLYING', 'MAINTAIN', 'RETIRED')),
    CONSTRAINT ck_drone_link CHECK (link IN ('SIM', 'DEVICE')),
    CONSTRAINT ck_drone_count CHECK (battery_cycles >= 0 AND flight_minutes >= 0)
) COMMENT '无人机';

CREATE TABLE maintenance (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    drone_id INT          NOT NULL,
    type     VARCHAR(16)  NOT NULL,
    content  VARCHAR(255) NOT NULL,
    cost     DECIMAL(8,2) NOT NULL DEFAULT 0,
    done_on  DATE         NOT NULL,
    user_id  INT          NOT NULL,
    CONSTRAINT fk_mt_drone FOREIGN KEY (drone_id) REFERENCES drone (id),
    CONSTRAINT fk_mt_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT ck_mt_type CHECK (type IN ('保养', '维修', '换电池', '固件升级')),
    CONSTRAINT ck_mt_cost CHECK (cost >= 0)
) COMMENT '维保记录';

CREATE TABLE no_fly_zone (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    code       VARCHAR(8)    NOT NULL UNIQUE,
    name       VARCHAR(32)   NOT NULL,
    center_lng DECIMAL(10,7) NOT NULL,
    center_lat DECIMAL(10,7) NOT NULL,
    radius     INT           NOT NULL,
    reason     VARCHAR(128),
    enabled    TINYINT       NOT NULL DEFAULT 1,
    CONSTRAINT ck_zone_radius CHECK (radius BETWEEN 10 AND 1000)
) COMMENT '禁飞区';

CREATE TABLE route (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(32)  NOT NULL UNIQUE,
    purpose    VARCHAR(16)  NOT NULL,
    altitude   INT          NOT NULL,
    speed      DECIMAL(4,1) NOT NULL,
    length     INT          NOT NULL DEFAULT 0,
    user_id    INT          NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_route_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT ck_route CHECK (altitude BETWEEN 20 AND 120 AND speed > 0)
) COMMENT '航线';

CREATE TABLE waypoint (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    route_id INT           NOT NULL,
    seq      INT           NOT NULL,
    lng      DECIMAL(10,7) NOT NULL,
    lat      DECIMAL(10,7) NOT NULL,
    UNIQUE KEY uk_waypoint (route_id, seq),
    CONSTRAINT fk_wp_route FOREIGN KEY (route_id) REFERENCES route (id) ON DELETE CASCADE
) COMMENT '航点';

CREATE TABLE weather (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    wind_speed  DECIMAL(4,1) NOT NULL,
    wind_dir    INT          NOT NULL,
    turbulence  VARCHAR(16)  NOT NULL,
    zone        VARCHAR(8),
    source      VARCHAR(8)   NOT NULL DEFAULT 'MANUAL',
    mission_id  INT,
    user_id     INT          NOT NULL,
    recorded_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_weather_time (recorded_at),
    CONSTRAINT fk_weather_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT ck_weather CHECK (wind_speed >= 0 AND wind_dir BETWEEN 0 AND 359
        AND turbulence IN ('LIGHT', 'MODERATE', 'SEVERE')
        AND (zone IS NULL OR zone IN ('WEST', 'CENTER', 'EAST'))
        AND source IN ('MANUAL', 'SCOUT', 'FORECAST'))
) COMMENT '风况：人工录入、气象侦察实测（分区）或按天气预报估算';

CREATE TABLE forecast (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    for_time    DATETIME     NOT NULL UNIQUE,
    wind_speed  DECIMAL(4,1) NOT NULL,
    wind_dir    INT          NOT NULL,
    temperature DECIMAL(4,1),
    fetched_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_forecast CHECK (wind_speed >= 0 AND wind_dir BETWEEN 0 AND 359)
) COMMENT '天气预报，逐小时，10 米高风速';

CREATE TABLE mission (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    code         VARCHAR(20)  NOT NULL UNIQUE,
    type         VARCHAR(8)   NOT NULL DEFAULT 'PATROL',
    route_id     INT,
    order_id     INT,
    title        VARCHAR(64),
    path         TEXT,
    altitude     INT,
    speed        DECIMAL(4,1),
    drone_id     INT          NOT NULL,
    user_id      INT          NOT NULL,
    weather_id   INT,
    status       VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    plan_time    DATETIME     NOT NULL,
    start_time   DATETIME,
    end_time     DATETIME,
    distance     INT,
    battery_used INT,
    remark       VARCHAR(255),
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mission_route FOREIGN KEY (route_id) REFERENCES route (id),
    CONSTRAINT fk_mission_drone FOREIGN KEY (drone_id) REFERENCES drone (id),
    CONSTRAINT fk_mission_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_mission_weather FOREIGN KEY (weather_id) REFERENCES weather (id),
    CONSTRAINT ck_mission_status CHECK (status IN ('PENDING', 'FLYING', 'DONE', 'ABORTED')),
    CONSTRAINT ck_mission_type CHECK (type IN ('PATROL', 'DELIVERY', 'VERIFY', 'SCOUT')
        AND (route_id IS NOT NULL OR (type IN ('DELIVERY', 'VERIFY') AND path IS NOT NULL))),
    CONSTRAINT ck_mission_battery CHECK (battery_used IS NULL OR battery_used BETWEEN 0 AND 100)
) COMMENT '飞行任务：巡检、配送、核实、气象侦察';

CREATE TABLE telemetry (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    mission_id INT           NOT NULL,
    ts         DATETIME      NOT NULL,
    lng        DECIMAL(10,7) NOT NULL,
    lat        DECIMAL(10,7) NOT NULL,
    alt        DECIMAL(5,1)  NOT NULL,
    speed      DECIMAL(4,1)  NOT NULL,
    battery    INT           NOT NULL,
    deviation  DECIMAL(5,1)  NOT NULL DEFAULT 0,
    KEY idx_telemetry (mission_id, ts),
    CONSTRAINT fk_tel_mission FOREIGN KEY (mission_id) REFERENCES mission (id) ON DELETE CASCADE,
    CONSTRAINT ck_tel_battery CHECK (battery BETWEEN 0 AND 100)
) COMMENT '遥测记录';

CREATE TABLE mission_event (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    mission_id INT           NOT NULL,
    ts         DATETIME      NOT NULL,
    lng        DECIMAL(10,7) NOT NULL,
    lat        DECIMAL(10,7) NOT NULL,
    level      VARCHAR(8)    NOT NULL,
    text       VARCHAR(255)  NOT NULL,
    KEY idx_event (mission_id, ts),
    CONSTRAINT fk_event_mission FOREIGN KEY (mission_id) REFERENCES mission (id) ON DELETE CASCADE,
    CONSTRAINT ck_event_level CHECK (level IN ('INFO', 'WARN', 'DANGER'))
) COMMENT '飞行事件：装货、投放检查、带回等节点，回放时标在地图上';

CREATE TABLE alert (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    mission_id INT,
    drone_id   INT           NOT NULL,
    type       VARCHAR(16)   NOT NULL,
    level      VARCHAR(8)    NOT NULL,
    message    VARCHAR(255)  NOT NULL,
    lng        DECIMAL(10,7),
    lat        DECIMAL(10,7),
    status     VARCHAR(16)   NOT NULL DEFAULT 'OPEN',
    handler_id INT,
    handled_at DATETIME,
    note       VARCHAR(255),
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_alert_time (created_at),
    CONSTRAINT fk_alert_mission FOREIGN KEY (mission_id) REFERENCES mission (id) ON DELETE SET NULL,
    CONSTRAINT fk_alert_drone FOREIGN KEY (drone_id) REFERENCES drone (id),
    CONSTRAINT fk_alert_handler FOREIGN KEY (handler_id) REFERENCES sys_user (id),
    CONSTRAINT ck_alert CHECK (type IN ('LOW_BATTERY', 'NO_FLY', 'DEVIATION', 'WIND', 'LINK')
        AND level IN ('WARN', 'DANGER') AND status IN ('OPEN', 'CLOSED'))
) COMMENT '告警';

CREATE TABLE finding (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    source      VARCHAR(8)    NOT NULL DEFAULT 'DRONE',
    mission_id  INT,
    category    VARCHAR(16)   NOT NULL,
    urgent      TINYINT       NOT NULL DEFAULT 0,
    description VARCHAR(255)  NOT NULL,
    lng         DECIMAL(10,7) NOT NULL,
    lat         DECIMAL(10,7) NOT NULL,
    photo       VARCHAR(255),
    dept        VARCHAR(16)   NOT NULL,
    status      VARCHAR(16)   NOT NULL DEFAULT 'NEW',
    reporter_id INT           NOT NULL,
    verify_mission_id INT,
    verified    TINYINT,
    verify_note VARCHAR(255),
    arrived_at  DATETIME,
    note        VARCHAR(255),
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handled_at  DATETIME,
    checked_at  DATETIME,
    KEY idx_finding_status (status),
    CONSTRAINT fk_finding_mission FOREIGN KEY (mission_id) REFERENCES mission (id),
    CONSTRAINT fk_finding_verify FOREIGN KEY (verify_mission_id) REFERENCES mission (id),
    CONSTRAINT fk_finding_reporter FOREIGN KEY (reporter_id) REFERENCES sys_user (id),
    CONSTRAINT ck_finding CHECK (category IN ('积水', '漂浮物', '屋顶破损', '围墙破损', '人员聚集', '人员受伤', '消防隐患',
                                              '设施损坏', '其他')
        AND dept IN ('后勤处', '保卫处', '宿管中心', '校医室', '教务处', '其他')
        AND status IN ('NEW', 'VERIFYING', 'FALSE', 'DOING', 'DONE', 'CHECKED')
        AND source IN ('DRONE', 'PUBLIC') AND (source = 'PUBLIC' OR mission_id IS NOT NULL))
) COMMENT '巡检发现和师生上报的问题';

CREATE TABLE service_order (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    code         VARCHAR(20)   NOT NULL UNIQUE,
    user_id      INT           NOT NULL,
    category     VARCHAR(8)    NOT NULL,
    item         VARCHAR(128)  NOT NULL,
    weight_g     INT           NOT NULL,
    pickup_id    INT           NOT NULL,
    place_id     INT,
    target_lng   DECIMAL(10,7),
    target_lat   DECIMAL(10,7),
    urgent       TINYINT       NOT NULL DEFAULT 0,
    dept         VARCHAR(16)   NOT NULL,
    status       VARCHAR(16)   NOT NULL DEFAULT 'SUBMITTED',
    mission_id   INT,
    finding_id   INT,
    staff_id     INT,
    postponed    INT           NOT NULL DEFAULT 0,
    hold         TINYINT       NOT NULL DEFAULT 0,
    pickup_code  CHAR(4),
    remark       VARCHAR(255),
    note         VARCHAR(255),
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at  DATETIME,
    assigned_at  DATETIME,
    delivered_at DATETIME,
    received_at  DATETIME,
    KEY idx_order_status (status, urgent, created_at),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_order_pickup FOREIGN KEY (pickup_id) REFERENCES place (id),
    CONSTRAINT fk_order_place FOREIGN KEY (place_id) REFERENCES place (id),
    CONSTRAINT fk_order_mission FOREIGN KEY (mission_id) REFERENCES mission (id),
    CONSTRAINT fk_order_finding FOREIGN KEY (finding_id) REFERENCES finding (id),
    CONSTRAINT fk_order_staff FOREIGN KEY (staff_id) REFERENCES sys_user (id),
    CONSTRAINT ck_order CHECK (category IN ('外卖', '快递', '药品', '教学资料', '实验耗材', '急救包', 'AED')
        AND status IN ('SUBMITTED', 'QUEUED', 'ASSIGNED', 'DELIVERING', 'DELIVERED', 'DONE', 'REJECTED', 'CANCELLED')
        AND weight_g > 0 AND postponed >= 0
        AND (place_id IS NOT NULL OR (target_lng IS NOT NULL AND target_lat IS NOT NULL)))
) COMMENT '服务单：师生申请的配送';

CREATE TABLE rating (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    user_id    INT          NOT NULL,
    order_id   INT UNIQUE,
    finding_id INT UNIQUE,
    stars      TINYINT      NOT NULL,
    comment    VARCHAR(255),
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rating_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_rating_order FOREIGN KEY (order_id) REFERENCES service_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_finding FOREIGN KEY (finding_id) REFERENCES finding (id) ON DELETE CASCADE,
    CONSTRAINT ck_rating CHECK (stars BETWEEN 1 AND 5 AND ((order_id IS NULL) <> (finding_id IS NULL)))
) COMMENT '服务评价';

CREATE TABLE notice (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    user_id    INT          NOT NULL,
    text       VARCHAR(255) NOT NULL,
    link       VARCHAR(128),
    is_read    TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_notice_user (user_id, is_read),
    KEY idx_notice_link (link),
    CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) COMMENT '站内通知';

CREATE TABLE op_log (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    INT,
    username   VARCHAR(32),
    action     VARCHAR(64)  NOT NULL,
    uri        VARCHAR(128),
    ip         VARCHAR(45),
    cost_ms    INT,
    ok         TINYINT      NOT NULL,
    error      VARCHAR(255),
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_log_time (created_at),
    CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE SET NULL
) COMMENT '操作日志';

ALTER TABLE weather ADD CONSTRAINT fk_weather_mission FOREIGN KEY (mission_id) REFERENCES mission (id);
ALTER TABLE mission ADD CONSTRAINT fk_mission_order FOREIGN KEY (order_id) REFERENCES service_order (id);
