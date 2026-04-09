# Agent狼人杀游戏实时观看平台

## 项目简介

狼人杀游戏实时观看平台是一个基于Java和WebSocket的实时游戏观看系统，允许用户通过Web界面实时观看狼人杀游戏的进行过程。

## 技术栈

### 后端

- **Java 15**
- AgentScope-java - 智能体和LLM管理
- **Maven** - 项目构建和依赖管理
- **Jetty** - Web服务器和WebSocket支持
- **Reactor** - 响应式编程库
- **SLF4J** - 日志框架

### 前端

- **HTML5** - 页面结构
- **CSS3** - 样式设计
- **JavaScript (ES6+)** - 前端逻辑
- **WebSocket** - 实时通信

## 功能特性

- 实时观看狼人杀游戏过程
- 显示玩家状态和角色信息
- 游戏日志实时更新
- 游戏规则和角色说明
- 响应式设计，支持多设备访问
- 实时WebSocket连接状态显示
- 游戏日志分类筛选
- 美观的动画效果

## 快速开始

### 环境要求

- Java 15 或更高版本
- Maven 3.6 或更高版本

### 安装步骤

1. **克隆项目**

```bash
https://github.com/moonloveforever/werewolves-game-viewer.git
cd werewolves-game-viewer
```

1. **构建项目**

```bash
mvn clean package
```

1. **运行项目**

```bash
java -jar target/werewolves-game-viewer-1.0.0.jar
```

1. **访问应用**

打开浏览器，访问 <http://localhost:8080>

## 项目结构

```
werewolves-game-viewer/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/zxl/soft/werewolves/
│   │   │       ├── WerewolvesMain.java         # 主入口类
│   │   │       ├── WerewolvesGame.java         # 游戏逻辑
│   │   │       ├── web/
│   │   │       │   ├── GameWebSocketServer.java  # WebSocket服务器
│   │   │       │   ├── GameWebSocket.java        # WebSocket连接处理
│   │   │       │   ├── HealthCheckServlet.java   # 健康检查
│   │   │       │   └── StaticFileServlet.java    # 静态文件服务
│   │   │       └── utils/
│   │   │           ├── GameLogger.java          # 游戏日志
│   │   │           ├── GameMonitor.java         # 游戏监控
│   │   │           ├── GameUtils.java           # 游戏工具
│   │   │           └── Players.java             # 玩家管理
│   │   └── resources/
│   │       └── html/
│   │           ├── index.html                  # 主页面
│   │           ├── style.css                   # 样式文件
│   │           └── app.js                      # 前端逻辑
│   └── test/
│       └── java/                               # 测试代码
├── pom.xml                                     # Maven配置
└── README.md                                    # 项目说明
```

## 核心功能

### 1. 游戏状态实时更新

- 轮次和阶段变化
- 玩家状态更新（存活/死亡）
- 玩家发言状态

### 2. 玩家信息展示

- 玩家角色图标
- 角色颜色标识
- 玩家状态显示
- 发言状态动画

### 3. 游戏日志

- 实时日志更新
- 日志分类（系统、玩家、主持人、错误）
- 日志筛选功能
- 日志清空功能

### 4. 连接管理

- WebSocket连接状态显示
- 自动重连机制
- 连接错误处理

### 5. 游戏规则和角色说明

- 欢迎界面展示游戏规则
- 角色能力说明
- 游戏流程介绍

## 配置项

| 配置项             | 描述          | 默认值             |
| --------------- | ----------- | --------------- |
| server.port     | 服务器端口       | 8080            |
| websocket.path  | WebSocket路径 | /ws             |
| game.roles      | 游戏角色配置      | 狼人,村民,预言家,女巫,猎人 |
| game.minPlayers | 最小玩家数       | 6               |
| game.maxPlayers | 最大玩家数       | 12              |

## 开发指南

### 前端开发

1. 前端代码位于 `src/main/resources/html/` 目录
2. 修改 `index.html` 文件调整页面结构
3. 修改 `style.css` 文件调整样式
4. 修改 `app.js` 文件调整前端逻辑

### 后端开发

1. 后端代码位于 `src/main/java/com/zxl/soft/werewolves/` 目录
2. `WerewolvesGame.java` 包含游戏核心逻辑
3. `web/` 目录包含WebSocket和Servlet相关代码
4. `utils/` 目录包含工具类

## 测试

运行单元测试：

```bash
mvn test
```

## 部署

### 生产环境部署

1. 构建生产版本：

```bash
mvn clean package -P production
```

1. 部署到服务器：

```bash
java -jar target/werewolves-game-viewer-1.0.0.jar --server.port=8080
```

### Docker部署

```bash
# 构建Docker镜像
docker build -t werewolves-game-viewer .

# 运行Docker容器
docker run -p 8080:8080 werewolves-game-viewer
```

## 贡献指南

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 详情请参阅 [LICENSE](LICENSE) 文件

## 联系方式

- 项目维护者: zxl
- 邮箱: <975378524@qq.com>
- 项目地址: <https://github.com/moonloveforever/werewolves-game-viewer.git>

## 鸣谢

- [Jetty](https://www.eclipse.org/jetty/) - 提供Web服务器和WebSocket支持
- [Reactor](https://projectreactor.io/) - 提供响应式编程支持
- [SLF4J](https://www.slf4j.org/) - 提供日志框架

