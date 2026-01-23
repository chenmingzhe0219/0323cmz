# Docker 部署说明

## 目录结构
- `ruoyi/auth`: 认证服务 Dockerfile
- `ruoyi/gateway`: 网关服务 Dockerfile
- `ruoyi/modules/*`: 各业务模块 Dockerfile
- `nginx`: 前端 Nginx Dockerfile 及配置
- `docker-compose.yml`: 容器编排文件

## 部署步骤

### 1. 编译后端代码
在项目根目录下执行 Maven 打包命令：
```bash
mvn clean package -Dmaven.test.skip=true
```

### 2. 编译前端代码
进入 `ruoyi-ui` 目录执行打包命令：
```bash
cd ruoyi-ui
npm install
npm run build:prod
```

### 3. 启动 Docker 容器
进入 `docker` 目录，执行 docker-compose 命令：
```bash
cd docker
docker-compose up -d
```

### 4. 初始化 Nacos 配置
1. 访问 Nacos 控制台：Wait for startup, then http://localhost:8848/nacos
2. 默认账号/密码：nacos/nacos
3. 导入配置文件：
   - 将 `config/nacos` 目录下的配置文件导入到 Nacos 配置管理中。
   - 注意：如果使用 PostgreSQL，确保 Nacos 配置或者 application.properties 正确配置了数据库连接（本 Docker 部署默认使用 Standalone 模式，内嵌数据库，如需持久化请修改 docker-compose.yml 连接外部 DB）。

### 5. 访问系统
访问 http://localhost 即可进入系统。

## 注意事项
- 默认 Nacos 运行在 Standalone 模式，配置数据重启可能丢失，生产环境建议配置外部 MySQL/PostgreSQL。
- PostgreSQL 数据挂载在 `docker/postgres/data`。
- Redis 数据挂载在 `docker/redis/data`。
