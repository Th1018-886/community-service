# 居民端（H5 移动端）

技术栈：Vue 3 + Vite + Vue Router + Axios，纯移动端样式，无额外 UI 库。

## 本地运行

```bash
npm install
npm run dev
```

访问 `http://localhost:5174/h5/`，演示居民账号：`zhangsan / 123456`，也可以注册新居民。

Vite 已配置 `/api` 代理到 `http://localhost:8080`。

## 功能

- 居民注册、登录、退出
- 查看自己的服务申请
- 提交服务申请（后端通知管理员）
- 编辑/删除自己的服务申请
- 查看管理员修改状态后产生的消息通知

## 多端联动演示

1. 居民在 H5 提交服务申请；
2. 后端写入 `service_info`，同时给所有管理员写入 `message`；
3. 管理员端“消息管理”收到通知；
4. 管理员在“服务申请”点击“接单/完成/驳回”；
5. 后端更新 `service_info.status`，并给居民写入 `message`；
6. 居民 H5 的“消息”页收到状态变化通知。
