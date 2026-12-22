# 部署文件说明

- `nginx-community.conf`：Nginx 配置模板，负责静态页面和 `/api` 反向代理。
- `community.service`：systemd 服务模板，负责启动后端 jar 并守护进程。
- `package-release.ps1`：Windows 本地一键构建 `community-release.tar.gz`。

完整步骤见 [`doc/部署文档.md`](../doc/部署文档.md)。
