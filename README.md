# 客户管理系统作业项目

本项目是 `web开发` 作业 1 的前后端分离实现。

## 技术栈

- 前端：Vue 3 + TypeScript + Vite
- 后端：Spring Boot + Spring Data JPA
- 数据库：MySQL 8

## 客户字段

- 姓名 `name`
- 手机号 `phone`
- 邮箱 `email`
- 所属公司 `company`
- 客户等级 `level`
- 备注 `remark`

## 目录结构

- `frontend`：前端项目
- `backend`：后端项目

## 运行前准备

1. 确保本机 MySQL 服务已启动
2. 本项目默认使用：
   - 数据库名：`web_customer_db`
   - 用户名：`root`
   - 密码：`123456`

## 后端启动

```bash
cd backend
mvn spring-boot:run
```

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认访问地址：

- [http://localhost:5173](http://localhost:5173)

后端默认访问地址：

- [http://localhost:8080/api/customers](http://localhost:8080/api/customers)
