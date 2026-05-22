# 客户管理系统作业项目

本项目是 `web开发` 作业 1 的前后端分离实现，用一个轻量客户管理系统练习 Vue 页面组织、REST API、表单校验、JPA 持久化和 MySQL 数据存储。

## 项目用途

- 作为课程作业展示客户管理业务的基本闭环。
- 练习前端页面、后端接口和数据库之间的联调流程。
- 为后续扩展权限、客户跟进和统计能力提供一个清晰起点。

当前仓库是课程展示版，不是面向生产环境的 CRM 系统。

## 技术栈

- 前端：Vue 3 + TypeScript + Vite
- 后端：Spring Boot + Spring Data JPA + Bean Validation
- 数据库：MySQL 8

## 功能概览

- 客户创建、编辑、删除和详情查看。
- 按姓名或公司关键词搜索客户。
- 按客户等级筛选并分页浏览。
- 展示客户总览、等级分布、公司分布和最近客户。
- 前端支持浅色与深色界面切换。

## 客户字段

- 姓名 `name`
- 手机号 `phone`
- 邮箱 `email`
- 所属公司 `company`
- 客户等级 `level`
- 备注 `remark`

## 目录结构

```text
.
|-- frontend/                  # Vue 前端
|   |-- src/components/        # 表单弹窗等页面组件
|   |-- src/services/          # 客户接口请求封装
|   `-- src/types/             # 前端类型定义
`-- backend/                   # Spring Boot 后端
    |-- src/main/java/...      # 控制器、服务、实体、仓储
    `-- src/main/resources/    # 应用配置与数据库说明
```

后端接口入口为 `/api/customers`，前端默认从本地 Vite 开发服务访问该接口。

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

## 当前状态

- 已完成客户管理主流程、基础统计视图和前后端联调配置。
- 数据库连接信息当前保存在 `backend/src/main/resources/application.yml`，适合本地课程演示环境。
