# 校园无人机巡检调度与实时监控平台

《软件框架技术》课程大作业。以广州应用科技学院肇庆校区为作业区，管理巡检无人机、航线、禁飞区和巡检任务，并实时显示飞行状态和告警。

## 技术栈

Spring 6.2、Spring MVC、MyBatis 3.5，用 XML 配置；页面用 JSP 和 JSTL；数据库 MySQL 9；运行在 Tomcat 11 上，JDK 21 及以上。

## 运行

1. 在 MySQL 里依次执行 `sql/schema.sql` 和 `sql/data.sql`，会新建 `uav_patrol` 库并导入演示数据。演示数据含近 30 天的巡检任务、轨迹、告警、巡检发现、维保和操作日志，时间都从导入时刻往前推算，什么时候导入统计页都有数据。
2. 把 `src/main/resources/db.properties.example` 复制一份，改名为 `db.properties`，填上自己的 MySQL 密码。
3. 用 IDEA 打开项目，等 Maven 导入完成，在右上角选 `Tomcat 11.0.20` 运行，浏览器打开 http://localhost:8080/ 。

演示账号：`admin` / `admin123` 是管理员，`op01` / `123456` 是操作员。

## 测试

`src/test/java` 下是 JUnit 5 测试，在 IDEA 里右键 `java` 目录选“运行所有测试”，或在项目目录执行 `mvn test`。

- `TurbulenceTest`、`RiskEvaluatorTest` 是纯单元测试，检查湍流公式和风扰评估的判定规则。
- `MissionServiceTest`、`FindingServiceTest`、`MaintenanceServiceTest` 加载 Spring 容器，连本机的 `uav_patrol` 库，要先导入演示数据。检查派发事务和维保事务失败时整体回滚、巡检发现的状态流转、删除任务后编号不重复。
- `WebLayerTest` 用 MockMvc 检查登录拦截器、管理员权限、停用账号即时失效和设备密钥。

大多数测试在事务里运行，结束后回滚。验证回滚效果的两个测试不能放在事务里，它们自己清理数据，跑完后库里的数据和导入时一样。

## 设备上报接口

机队里接入方式为“机载设备上报”的无人机，任务派发后模拟器不驱动它，平台等机载设备通过 HTTP 上报位置。演示数据里的 UAV-06 就是这种无人机。请求头都要带 `X-Device-Key`，密钥在 `src/main/resources/app.properties` 的 `device.key`，部署时要改掉默认值。

| 接口 | 说明 |
|---|---|
| `GET /api/device/mission?drone=UAV-06` | 取回这架无人机当前任务的航线。航线从起降点出发，经过各航点回到起降点，坐标写成 `[lng, lat]`，另附高度 `alt` 和速度 `speed` |
| `POST /api/device/telemetry` | 上报一次遥测。平台写入遥测记录，计算偏航，检查禁飞区和电量，再回复指令 |

上报示例：

```json
{"drone": "UAV-06", "lng": 112.6750427, "lat": 23.2749257, "alt": 50, "speed": 6, "battery": 92, "landed": false}
```

回复里的 `command` 有三种。`CONTINUE` 表示继续飞。`RETURN` 表示返航，原因写在 `reason` 里，例如人工中止或低电量。`LANDED` 表示已降落，任务结束。超过 30 秒没有上报，平台产生通信中断告警，这时在大屏上点“中止返航”会直接结束任务。

`tools/device.py` 用 Python 标准库模拟一台机载设备。派发 UAV-06 的任务后运行 `python tools/device.py UAV-06`，脚本取回航线，沿航线飞行并每秒上报一次。默认按 4 倍速飞，`--fast 1` 为实时速度，`--drift 40` 让它在第 2、3 段偏出航线 40 m，用来演示偏航告警。也可以用 Postman 按上面的格式手工上报。

## 素材来源

- 校园底图根据 OpenStreetMap 数据绘制，© OpenStreetMap 贡献者，ODbL 许可。
- 机型参数取自大疆行业应用官网的规格页。
- 字体 B612 采用 SIL OFL 1.1 许可，图表库 Apache ECharts 采用 Apache-2.0 许可，许可证文件放在 `static` 目录下。
