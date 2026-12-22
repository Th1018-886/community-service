-- 社区服务系统初始化脚本
-- 数据库名与 backend 的 application.yml 保持一致：community_db
-- 执行方式：mysql -uroot -p < sql/init.sql

DROP DATABASE IF EXISTS community_db;
CREATE DATABASE community_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE community_db;

-- 用户表：role 取值 ADMIN（管理员）/ USER（居民）
CREATE TABLE `user` (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(50) NOT NULL,
  phone VARCHAR(20),
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  id_card VARCHAR(50),
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 社区服务申请表
CREATE TABLE service_info (
  id INT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(100),
  content TEXT,
  address VARCHAR(100),
  status VARCHAR(20) DEFAULT '待处理' COMMENT '待处理/处理中/已完成/已驳回',
  user_id INT COMMENT '申请人id，对应 user.id'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 消息通知表（多端联动核心）
-- 居民提交申请 -> 给所有 ADMIN 写入 message
-- 管理员修改申请状态 -> 给申请人写入 message
CREATE TABLE message (
  id INT PRIMARY KEY AUTO_INCREMENT,
  receive_user_id INT COMMENT '接收消息的用户id',
  content VARCHAR(200),
  create_time VARCHAR(30)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 演示账号：
-- 管理员 admin / 123456
-- 居民   zhangsan / 123456、lisi / 123456
INSERT INTO `user` (id, username, password, phone, role, id_card) VALUES
(1, 'admin', '123456', '13800000000', 'ADMIN', '420221199001010011'),
(2, 'zhangsan', '123456', '13900000000', 'USER', '420221199202020022'),
(3, 'lisi', '123456', '13700000000', 'USER', '420221199303030033');

-- 演示服务申请
INSERT INTO service_info (id, title, content, address, status, user_id) VALUES
(1, '帮忙代取快递', '11栋楼下取快递送到宿舍', '学校11栋', '待处理', 2),
(2, '楼道灯损坏报修', '3栋2单元楼道灯不亮', '学校3栋', '处理中', 3);

-- 演示消息
INSERT INTO message (id, receive_user_id, content, create_time) VALUES
(1, 1, '有新的社区服务申请：帮忙代取快递，请及时处理', '2026-12-22 18:00:00'),
(2, 1, '有新的社区服务申请：楼道灯损坏报修，请及时处理', '2026-12-22 18:05:00'),
(3, 3, '您的服务申请【楼道灯损坏报修】已提交，等待管理员处理', '2026-12-22 18:04:00'),
(4, 3, '您的服务申请【楼道灯损坏报修】状态已更新为：处理中', '2026-12-22 18:10:00'),
(5, 2, '您的服务申请【帮忙代取快递】已提交，等待管理员处理', '2026-12-22 18:00:00');
