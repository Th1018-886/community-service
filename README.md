# SpringBoot 社区服务系统（多端）

一个“管理员 PC 端 + 居民 H5 端 + Spring Boot 后端 + MySQL 数据库”的社区服务申请系统。居民提交服务申请，管理员收到消息并处理，状态变化后居民再收到消息，完整演示多角色、多端协同。

- 远程仓库：<https://github.com/Th1018-886/community-service>
- 管理员端：`admin-front/`（Vue 3 + Vite + Element Plus）
- 居民端：`h5-front/`（Vue 3 + Vite，移动端 H5）
- 后端：仓库根目录（Spring Boot 2.7 + MyBatis-Plus）
- 数据库脚本：`sql/init.sql`

## 界面预览

管理员端用户管理：

![管理员端用户管理](doc/images/admin-userlist.png)

管理员端服务申请（接单/完成/驳回）：

![管理员端服务申请](doc/images/admin-apply.png)

居民端 H5：

![居民端 H5 首页](doc/images/h5-home.png)

居民端消息（管理员改状态后收到）：

![居民端 H5 消息](doc/images/h5-messages.png)

## 一、验收要求对应

| 验收要求 | 本项目实现 |
| --- | --- |
| 前端增删改数据经过后端最终落到数据库 | 管理员端/居民端的所有操作都调用 `/api/**`，经 Controller → Service → Mapper 写入 MySQL |
| 多端、多角色互动 | 居民提交申请 → 管理员收到消息；管理员接单/完成/驳回 → 居民收到消息 |
| 远程仓库有每个人的提交记录 | 已统一到 `community-service` 仓库，保留后端与管理员端历史提交；团队成员按文档各自提交 |
| 部署到服务器、不同网络可访问 | 提供 Nginx + systemd + 一键打包脚本，部署后用手机流量访问公网 IP 验证 |

## 二、本地启动

环境：JDK 17、MySQL 8、Node.js 20.19+。

### 1. 初始化数据库

```bash
mysql -uroot -p < sql/init.sql
```

默认数据库名 `community_db`，后端默认连接 `root / 05091688`，可在 `src/main/resources/application.yml` 中修改，或通过环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖。

### 2. 启动后端

用 IDEA 运行 `src/main/java/com/community/CommunityApplication.java`，或者：

```bash
mvn spring-boot:run
# 或
mvn -DskipTests package
java -jar target/community-service-0.0.1-SNAPSHOT.jar
```

后端地址：`http://localhost:8080`。

### 3. 启动管理员端

```bash
cd admin-front
npm install
npm run dev
```

访问 <http://localhost:5173>，账号：`admin / 123456`。

### 4. 启动居民端 H5

```bash
cd h5-front
npm install
npm run dev
```

访问 <http://localhost:5174/h5/>，账号：`zhangsan / 123456`（也可以自行注册）。

> 两个前端在开发阶段都把 `/api` 代理到 `http://localhost:8080`，页面代码中没有写死 `localhost:8080`；部署后由 Nginx 接管 `/api`。

## 三、演示账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `123456` | 登录管理员端 |
| 居民 | `zhangsan` | `123456` | 登录 H5，已有演示申请 |
| 居民 | `lisi` | `123456` | 登录 H5，已有演示申请 |
| 居民 | 可自行注册 | 自设 | 注册后角色为 USER |

## 四、多端联动演示（核心）

1. 居民在 H5 登录 `zhangsan`，点击“提交申请”，填写并提交。
2. 数据库 `service_info` 新增一条“待处理”记录；后端同时给所有 `role=ADMIN` 的用户写入 `message`，并给居民写一条提交回执。
3. 管理员在 PC 端“消息管理”看到新申请通知。
4. 管理员在“服务申请”点击“接单/完成/驳回”。
5. 后端更新 `service_info.status`，并给申请人写入 `message`。
6. 居民在 H5“消息”页看到状态变化通知。

对应代码：

- 提交申请：`h5-front/src/views/Apply.vue` → `ServiceInfoController.add` → `ServiceInfoServiceImpl.submit` → `service_info`、`message`
- 状态流转：`admin-front/src/views/apply.vue` → `ServiceInfoController.update` → `ServiceInfoServiceImpl.updateStatus` → `service_info`、`message`
- 消息查询：`MessageController.list` → `message`

## 五、接口冒烟测试

后端启动后执行：

```bash
node scripts/smoke-test.js
```

脚本会自动验证登录、用户增删改查、服务申请增删改查，以及“居民提交 → 管理员收到消息 → 管理员改状态 → 居民收到消息”。

## 六、部署

详细步骤见 [`doc/部署文档.md`](doc/部署文档.md)。本地一键打包：

```powershell
powershell -ExecutionPolicy Bypass -File deploy/package-release.ps1
```

生成 `community-release.tar.gz`，上传到云服务器后按文档解压、配置 Nginx 和 systemd。部署完成后：

- 管理员端：`http://服务器公网IP/`
- 居民端：`http://服务器公网IP/h5/`
- 接口：`http://服务器公网IP/api/...`

需要放行云服务器安全组和系统防火墙的 80 端口。

## 七、文档

- [`doc/验收说明.md`](doc/验收说明.md)：验收标准逐条对应、接口与前后端代码对照、演示脚本、答辩问答
- [`doc/接口文档.md`](doc/接口文档.md)：全部接口的请求和响应示例
- [`doc/部署文档.md`](doc/部署文档.md)：云服务器部署步骤
- [`doc/团队协作与提交记录.md`](doc/团队协作与提交记录.md)：Git 提交规范、成员分工建议、贡献记录检查
- [`admin-front/README.md`](admin-front/README.md)、[`h5-front/README.md`](h5-front/README.md)：两端说明

## 八、目录结构

```text
community-service/
├── admin-front/         管理员端 PC Web
├── h5-front/            居民端 H5
├── src/                 后端 Java 代码
├── sql/init.sql         数据库初始化脚本
├── scripts/smoke-test.js 接口冒烟测试
├── deploy/              Nginx、systemd、打包脚本
├── doc/                 验收、接口、部署、团队协作文档
└── pom.xml
```

后端之所以在仓库根目录，是为了保留原有后端提交历史；`admin-front` 也保留了管理员端的历史提交。
