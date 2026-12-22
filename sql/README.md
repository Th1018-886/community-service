# 数据库说明

- `init.sql` 是完整初始化脚本，会创建 `community_db` 数据库、用户表、服务申请表、消息表，并写入演示数据。
- 数据库名、表名、字段名与后端 `application.yml` 和实体类一致。
- 重新初始化（会清空原有数据）：

```bash
mysql -uroot -p < sql/init.sql
```

- 当前本地数据库账号密码在 `src/main/resources/application.yml` 中，默认 `root / 05091688`。部署到服务器时请通过环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖，不要把服务器密码写进仓库。
