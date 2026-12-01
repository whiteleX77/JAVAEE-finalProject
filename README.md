# 园区无人机巡检调度与实时监控平台

《软件框架技术》课程大作业。以广州应用科技学院肇庆校区为作业区，管理巡检无人机、航线、禁飞区和巡检任务，并实时显示飞行状态和告警。

## 技术栈

Spring 6.2、Spring MVC、MyBatis 3.5，用 XML 配置；页面用 JSP 和 JSTL；数据库 MySQL 9；运行在 Tomcat 11 上，JDK 21 及以上。

## 运行

1. 在 MySQL 里依次执行 `sql/schema.sql` 和 `sql/data.sql`，会新建 `uav_patrol` 库并导入演示数据。
2. 把 `src/main/resources/db.properties.example` 复制一份，改名为 `db.properties`，填上自己的 MySQL 密码。
3. 用 IDEA 打开项目，等 Maven 导入完成，在右上角选 `Tomcat 11.0.20` 运行，浏览器打开 http://localhost:8080/ 。

演示账号：`admin` / `admin123` 是管理员，`op01` / `123456` 是操作员。

## 素材来源

- 校园底图根据 OpenStreetMap 数据绘制，© OpenStreetMap 贡献者，ODbL 许可。
- 机型参数取自大疆行业应用官网的规格页。
- 字体 B612 采用 SIL OFL 1.1 许可，图表库 Apache ECharts 采用 Apache-2.0 许可，许可证文件放在 `static` 目录下。
