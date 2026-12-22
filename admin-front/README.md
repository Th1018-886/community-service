# 管理员端（PC Web）

技术栈：Vue 3 + Vite + Vue Router + Axios + Element Plus。

## 本地运行

```bash
npm install
npm run dev
```

访问 `http://localhost:5173`，演示管理员账号：`admin / 123456`。

Vite 已配置代理：前端请求 `/api/**` 会转发到 `http://localhost:8080/**`，因此页面中不出现 `localhost:8080` 硬编码，部署后由 Nginx 接管 `/api`。

## 功能

- 管理员登录、退出、路由守卫
- 用户管理：列表、新增、编辑、删除
- 服务申请管理：列表、新增、编辑、删除、接单、完成、驳回
- 消息通知：查看后端写入的申请通知与状态通知

## 接口调用链

页面 `src/views/*.vue` → `src/api/*.js` → `src/utils/request.js`（`/api`）→ Vite/Nginx 代理 → Spring Boot Controller → Service → Mapper → MySQL。
