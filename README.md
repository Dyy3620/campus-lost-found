# 校园失物招领平台（Campus Lost &amp; Found）

> JavaEE 企业级开发课程 · 期中考核项目
> Spring Boot 4.1.1 + Java 21 + MySQL 8 + Spring Data JPA + Thymeleaf + Maven

**作者：陶磊　学号：20242122200**

---

## 一、项目简介

**项目名称**：校园失物招领平台
**面向对象**：全校师生（丢东西的人、捡到东西的人、宿舍/教学楼管理员）
**核心业务数据**：失物招领信息（`t_item`），围绕它实现完整的新增、查询、修改、删除。

平台把校园里"丢东西"和"捡到东西"两类需求放到同一个信息流里：

- 丢失物品 → 发布「寻物启事」，等待捡到的人联系或提交认领线索；
- 捡到物品 → 发布「失物招领」，等待失主提交认领申请；
- 发布者在「收到的申请」中处理申请，通过后信息状态自动变成「已认领」。

## 二、技术栈

| 层次 | 技术 / 版本 |
| --- | --- |
| 构建 | Maven 3.9.9，`spring-boot-starter-parent` 4.1.1 |
| 语言 / 运行时 | Java 21（Temurin 21.0.13） |
| Web | Spring Boot 4.1.1（Spring Framework 7.0.9）+ 内嵌 Tomcat 11 |
| 持久层 | Spring Data JPA（Hibernate ORM 7.4.5）+ MySQL 8（8.0.44） |
| 页面 | Thymeleaf 3.1.5 + 原生 CSS（无前端框架，纯服务端渲染） |
| 校验 | Jakarta Bean Validation（`spring-boot-starter-validation`） |
| 安全 | `spring-security-crypto` 的 BCrypt 做密码散列（登录态用 Session + 拦截器） |
| 配置 | `application.yml` |

## 三、功能清单

### 基本要求（必做）

| 功能 | 说明 |
| --- | --- |
| 新增 | 登录后发布失物招领信息，表单校验通过后写入 MySQL，跳转详情页 |
| 查询 | 列表页（条件查询 + 分页）、详情页、首页最新信息 |
| 修改 | 仅发布者（或管理员）可修改，表单回显原有数据 |
| 删除 | 仅发布者（或管理员）可删除，二次确认，关联认领申请一并删除 |
| 界面 | 统一设计语言、响应式布局、空状态、操作提示、错误页 |

### 拓展功能（选做）

| 功能 | 说明 |
| --- | --- |
| 网站首页 | 主视觉、平台统计、分类快捷入口、最新 6 条信息 |
| 登录 / 注册 | Session 登录，BCrypt 密码散列，登录拦截器保护写操作 |
| 条件查询 | 关键词（标题/地点/描述）+ 类型 + 分类 + 状态四条件组合 |
| 分页展示 | 每页 8 条，页码窗口 + 上一页/下一页 |
| 数据统计 | 总数、认领率、分类/类型/状态分布条形图（`group by` 聚合） |
| 认领流程 | 认领申请 → 发布者通过/拒绝 → 通过后信息状态自动变更 |
| 我的空间 | 我的发布 / 我的认领 / 收到的申请 |
| 权限控制 | 越权修改返回友好错误页；未登录访问受限页面重定向登录并回跳 |

## 四、工程结构

```
campus-lost-found
├── pom.xml                          Maven 依赖与构建配置
├── run.cmd                          Windows 一键启动（自动起 MySQL + 起项目）
├── start-mysql.cmd                  只启动 MySQL（已运行时会提示，不会重复启动）
├── stop-all.cmd                     停止项目(8080) 与 MySQL(3306)
├── README.md                        本文件
├── sql
│   ├── schema.sql                   建库建表脚本（4 张表）
│   └── test-data.sql                测试数据（3 用户 / 6 分类 / 14 条信息 / 6 条认领）
├── docs
│   ├── 实验报告-校园失物招领平台.docx   实验报告（25 页，含 17 张运行截图）
│   ├── 演示讲稿与问答.md               现场演示提纲与可能被追问的问题
│   └── screenshots                   运行截图（01-home.png … 17-received-claims.png）
└── src
    ├── main
    │   ├── java/com/campus/lostfound
    │   │   ├── CampusLostFoundApplication.java   启动类
    │   │   ├── common/SessionUtils.java          会话工具（当前登录用户）
    │   │   ├── config
    │   │   │   ├── AppConfig.java                PasswordEncoder Bean
    │   │   │   └── WebMvcConfig.java             注册拦截器
    │   │   ├── controller                        控制层（接收请求、组装模型、选择视图）
    │   │   │   ├── HomeController.java           / 与 /stats
    │   │   │   ├── ItemController.java           /items 的全部 CRUD
    │   │   │   ├── ClaimController.java          认领申请提交与处理
    │   │   │   ├── UserController.java           登录 / 注册 / 退出
    │   │   │   ├── MyController.java             /my/** 我的空间
    │   │   │   ├── GlobalModelAdvice.java        全局注入 loginUser
    │   │   │   └── GlobalExceptionHandler.java   业务异常 → 错误页
    │   │   ├── dto                                 表单对象与查询对象
    │   │   │   ├── ItemForm.java / ItemQuery.java / ClaimForm.java
    │   │   │   ├── LoginForm.java / RegisterForm.java
    │   │   │   └── StatsVO.java / NameCount.java
    │   │   ├── entity                              实体层（JPA 映射）
    │   │   │   ├── User.java / Category.java / Item.java / Claim.java
    │   │   │   └── ItemType.java / ItemStatus.java / ClaimStatus.java
    │   │   ├── exception/BizException.java
    │   │   ├── interceptor/LoginInterceptor.java   登录拦截
    │   │   ├── repository                          数据访问层（Spring Data JPA）
    │   │   │   ├── UserRepository.java / CategoryRepository.java
    │   │   │   └── ItemRepository.java / ClaimRepository.java
    │   │   └── service                             业务层（接口 + impl 实现）
    │   │       ├── ItemService.java / UserService.java / CategoryService.java
    │   │       ├── ClaimService.java / StatsService.java
    │   │       └── impl/*ServiceImpl.java
    │   └── resources
    │       ├── application.yml                    端口、数据源、JPA、Thymeleaf 配置
    │       ├── static/css/style.css               全站样式
    │       ├── static/js/main.js                  少量交互增强
    │       └── templates                          Thymeleaf 模板
    │           ├── fragments/layout.html          head / 导航 / 页脚 / 卡片片段
    │           ├── index.html                     首页
    │           ├── items/list.html                列表（筛选 + 分页）
    │           ├── items/detail.html              详情（含认领申请）
    │           ├── items/form.html                新增 / 修改表单
    │           ├── my/items.html                  我的发布
    │           ├── my/claims.html                 我的认领
    │           ├── my/received.html               收到的申请
    │           ├── auth/login.html                登录
    │           ├── auth/register.html             注册
    │           ├── stats.html                     数据统计
    │           ├── error.html                     全局错误页
    │           └── error/error.html               业务异常页
    └── test/java/com/campus/lostfound/dto/ItemQueryTest.java   单元测试
```

### 各层职责

| 层 | 包 | 职责 |
| --- | --- | --- |
| Controller | `controller` | 解析请求参数、调用 Service、往 Model 放数据、返回视图名或重定向；不写业务规则 |
| Service | `service` / `service.impl` | 业务规则（谁能改、状态怎么变、认领如何流转）、事务边界 `@Transactional` |
| Repository | `repository` | Spring Data JPA 接口，方法名派生查询 + `@Query`（多条件查询、分组统计） |
| Entity | `entity` | JPA 实体与数据库表映射，保存枚举类型与关系（`@ManyToOne`） |
| DTO | `dto` | 表单对象（带校验注解）、查询条件对象、统计视图对象，与实体解耦 |
| 模板 | `templates` | Thymeleaf 页面，公共片段复用，服务端渲染 |

## 五、数据库设计

数据库：`campus_lost_found`（utf8mb4）

### 1. t_user（用户）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| username | VARCHAR(40) UNIQUE | 登录账号 |
| password | VARCHAR(100) | BCrypt 散列值（不存明文） |
| real_name | VARCHAR(40) | 真实姓名 |
| phone | VARCHAR(30) | 手机号 |
| role | VARCHAR(20) | USER / ADMIN |
| created_at | DATETIME(6) | 注册时间 |

### 2. t_category（物品分类）

`id` / `name` / `icon`（emoji）/ `sort_order`

### 3. t_item（失物招领信息）—— 核心业务表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| title | VARCHAR(80) | 标题 |
| item_type | VARCHAR(16) | LOST 寻物启事 / FOUND 失物招领 |
| category_id | BIGINT FK → t_category | 分类 |
| happen_time | DATETIME(6) | 丢失/拾取时间 |
| location | VARCHAR(120) | 地点 |
| description | VARCHAR(1000) | 物品描述 |
| contact_name | VARCHAR(40) | 联系人 |
| contact_phone | VARCHAR(30) | 联系电话 |
| status | VARCHAR(16) | PUBLISHED / CLAIMED / CLOSED |
| publisher_id | BIGINT FK → t_user | 发布者 |
| created_at / updated_at | DATETIME(6) | 时间戳（`@PrePersist` / `@PreUpdate` 维护） |

### 4. t_claim（认领申请，拓展）

`id` / `item_id` FK / `applicant_id` FK / `message` / `status`（PENDING / APPROVED / REJECTED）/ `created_at` / `handled_at`

关系：一个用户可发布多条信息（1:N）；一条信息属于一个分类（N:1）；一条信息可收到多条认领申请（1:N）。

## 六、运行步骤

### 0. 工具链位置（重要）

JDK / Maven / MySQL 都在免安装的 `.toolchain` 目录里，脚本会**自动按顺序查找**：

1. 环境变量 `TOOLCHAIN` 指向的目录；
2. 与本项目**同级的** `.toolchain`（即 `campus-lost-found` 和 `.toolchain` 并排放在一起）；
3. 上一级目录的 `.toolchain`；
4. `D:\2\.toolchain`（当前机器上的位置）。

即使找不到 `.toolchain`，脚本也会继续尝试 `JAVA_HOME`、`PATH` 和 `D:\2\tools\jdk21` 等位置寻找 JDK 21；如果 MySQL 不可用，则自动进入 H2 内存数据库演示模式，所以**没有 MySQL 时双击 `run.cmd` 也能打开页面**。

所以**把整个文件夹搬到别处也能跑**：
- 只搬项目 → 保证 `D:\2\.toolchain` 还在，脚本会自动回落到它；
- 想完全独立 → 把 `.toolchain` 一起复制到项目同级目录，或执行
  `setx TOOLCHAIN "D:\你的路径\.toolchain"` 后重开命令行。
- 不依赖 `my.ini` 里的绝对路径：脚本用命令行参数指定 basedir/datadir，搬走不会失效。

### 1. 准备环境

本机已随项目放在 `D:\2\.toolchain` 下准备了免安装工具链：

| 工具 | 路径 |
| --- | --- |
| JDK 21（OpenJDK 21.0.13，目录联接） | `D:\2\.toolchain\jdk-21` |
| Maven 3.9.9 | `D:\2\.toolchain\apache-maven-3.9.9` |
| MySQL 8.0.44（免安装） | `D:\2\.toolchain\mysql`（数据目录 `D:\2\.toolchain\mysql-data`） |
| Maven 本地仓库 / settings | `D:\2\.toolchain\m2repo`、`D:\2\.toolchain\settings.xml` |

> 换了电脑/目录后第一次启动，Maven 需要能访问到 `.toolchain\m2repo`（本地仓库）；
> 若仓库不在，会自动联网下载依赖（首次约 1~2 分钟，需联网）。

### 2. 一键启动（推荐）

直接**双击项目根目录下的 `run.cmd`**，脚本会自动完成三件事：

1. 检查 JDK；
2. 检查 MySQL，若没在运行就以最小化窗口自动启动（等待端口 3306 就绪）；
3. 检查 8080 端口，若项目还没运行就编译并启动，启动完成后在浏览器打开 <http://localhost:8080>。

> 脚本窗口**不要关**（关闭窗口 = 停止项目）。若双击后窗口一闪而过，多半是服务本来就在运行或端口被占用，
> 新版脚本会把提示显示出来并停在窗口里等你按任意键。

需要停止服务时，双击 `stop-all.cmd` 即可（同时停止项目与 MySQL）。

### 3. 单独启动 MySQL（可选）

```bat
D:\2\.toolchain\mysql\bin\mysqld.exe --defaults-file=D:\2\.toolchain\my.ini
```

> 或双击 `start-mysql.cmd`；若 MySQL 已在运行，它会提示"已经在运行"而不会重复启动。

### 4. 建库并导入数据（只需一次）

```bat
D:\2\.toolchain\mysql\bin\mysql.exe -u root -p123456 --default-character-set=utf8mb4 < sql\schema.sql
D:\2\.toolchain\mysql\bin\mysql.exe -u root -p123456 --default-character-set=utf8mb4 < sql\test-data.sql
```

（root 密码为 `123456`，与 `application.yml` 中一致；换机器时改 `spring.datasource` 即可。
项目启动时 `ddl-auto: update` 也会自动补齐表结构。）

### 5. 手动启动项目（不使用 run.cmd 时）

```bat
set "JAVA_HOME=D:\2\.toolchain\jdk-21"
set "PATH=%JAVA_HOME%\bin;D:\2\.toolchain\apache-maven-3.9.9\bin;%PATH%"
mvn -s D:\2\.toolchain\settings.xml spring-boot:run
```

或者用打包好的 jar：

```bat
mvn -s D:\2\.toolchain\settings.xml clean package -DskipTests
"%JAVA_HOME%\bin\java.exe" -jar target\campus-lost-found.jar
```

访问 <http://localhost:8080>

### 5. 测试账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| tl | 123456 | 管理员 | 姓名 陶磊，可管理任意信息 |
| zhangsan | 123456 | 普通用户 | 4 条发布，2 条认领申请 |
| lisi | 123456 | 普通用户 | 4 条发布，3 条认领申请 |

## 七、接口 / 路由一览

| 方法 | 路径 | 说明 | 是否需要登录 |
| --- | --- | --- | --- |
| GET | `/` | 首页 | 否 |
| GET | `/stats` | 数据统计 | 否 |
| GET | `/items` | 列表（keyword/itemType/categoryId/status/page/size） | 否 |
| GET | `/items/{id}` | 详情 | 否 |
| GET | `/items/new` | 新增页面 | 是 |
| POST | `/items` | 提交新增 | 是 |
| GET | `/items/{id}/edit` | 修改页面 | 是（发布者/管理员） |
| POST | `/items/{id}` | 提交修改 | 是（发布者/管理员） |
| POST | `/items/{id}/delete` | 删除 | 是（发布者/管理员） |
| POST | `/items/{id}/claims` | 提交认领申请 | 是 |
| POST | `/claims/{id}/handle` | 通过/拒绝申请 | 是（发布者/管理员） |
| GET | `/my/items`、`/my/claims`、`/my/received` | 我的空间 | 是 |
| GET/POST | `/login`、`/register`，POST `/logout` | 登录注册退出 | 否 |

## 八、现场演示建议（5 分钟）

> 详细讲稿、演示顺序与可能被追问的问题见 [docs/演示讲稿与问答.md](docs/演示讲稿与问答.md)。

1. **首页**：讲主题与面向对象，指出统计数字来自 MySQL。
2. **条件查询**：关键词"雨伞"+ 分类"生活用品"筛选，讲 JPQL 动态条件与分页。
3. **新增**：发布一条"失物招领"，故意留空标题说明校验，再正确提交 → 详情页提示"发布成功"。
4. **修改**：在详情页点"编辑信息"改标题与状态 → 保存 → 页面标题已更新。
5. **认领流程**：退出用 `lisi` 登录，对刚发布的信息提交认领申请；再切回发布者账号"收到的申请"点"通过"，信息状态变为"已认领"。
6. **删除**：点"删除信息"确认，列表不再显示。
7. **数据库佐证**：执行 `SELECT * FROM t_item ORDER BY id DESC LIMIT 5;` 说明数据真实落库。
8. **工程讲解**：对照目录说明 Controller / Service / Repository / Entity 分工，指出 `application.yml` 中的数据库连接。

## 九、常见问题

> **最重要的一条**：工程和工具链所在的**路径不能包含中文、空格等特殊字符**。
> 例如 `D:\课程设计\campus-lost-found` 会因为 cmd/mysqld 对非 ASCII 路径处理不当，
> 出现 `Failed to set datadir`、`Can't find error-message file` 之类的错误而启动失败。
> 请使用 `D:\campus\campus-lost-found` 这类纯英文路径。

| 现象 | 原因与解决 |
| --- | --- |
| **双击 run.cmd / start-mysql.cmd 窗口一闪就没了** | 服务本来就在运行，或端口被占用。新版脚本会把原因显示出来并 `pause` 停在窗口里；若仍是旧版脚本，请确认文件是 Windows(CRLF) 换行 |
| MySQL 日志出现 `Failed to set datadir ...` / `Can't find error-message file` | **路径里有中文或空格**（mysqld 拿到的路径被截断）。把整个文件夹（含 `.toolchain`）移到纯英文路径后重试 |
| MySQL 日志出现 `another mysqld server` / 端口被占用 | 已有别的 MySQL 在跑：关掉它的窗口或结束进程（`tasklist \| findstr mysqld`） |
| MySQL 日志出现 `Unable to lock ./ibdata1` | 上一个实例没退干净：关掉所有 MySQL 窗口，等 30 秒重试；仍不行重启电脑（数据不会丢） |
| MySQL 日志出现 `Unable to create temporary file inside "C:\Users\...\Temp", errno: 13` | 系统临时目录不可写（受限账户/沙箱环境常见）。**脚本已把 MySQL 临时目录改到 `.toolchain\mysql-tmp` 并加 `--tmpdir`**，正常不再出现；若仍报错，确认 `.toolchain` 目录可写即可 |
| 提示缺少 `VCRUNTIME140.dll` | 双击 `.toolchain\vc_redist.x64.exe` 安装微软运行库 |
| 双击脚本提示"不是内部或外部命令" | 脚本被记事本另存成了 UTF-8/LF 格式；用项目里提供的原文件，不要重新保存 |
| 启动报 `Communications link failure` | MySQL 未启动，双击 `start-mysql.cmd` 或直接双击 `run.cmd`（会自动拉起 MySQL） |
| 启动报 `Port 8080 was already in use` | 项目已在运行（浏览器直接打开即可），或先运行 `stop-all.cmd` 再启动 |
| 启动报 `Access denied for user 'root'` | 密码与 `application.yml` 不一致，改配置或重设密码 |
| **MySQL 启动失败 / 窗口里 mysqld 一闪就退出** | 顺序排查：① 关掉所有 MySQL 窗口，等 10 秒再双击 `start-mysql.cmd`（上次进程被强杀时端口/数据文件要时间释放，脚本已自动重试 3 次）；② `netstat -ano \| findstr :3306` 看端口是否被别的程序占用；③ 关闭安全软件重试；④ 仍失败时脚本会自动打印 `mysql-data\error.log` 最后 15 行与处理建议 |
| MySQL 起来了但页面报数据库连接失败 | 项目启动早于 MySQL 就绪，等几秒刷新即可（Hikari 会自动重连，无需重启项目）；也可先双击 `start-mysql.cmd` 再双击 `run.cmd` |
| 手动启动 MySQL 的兜底命令 | `D:\2\.toolchain\mysql\bin\mysqld.exe --defaults-file=D:\2\.toolchain\my.ini --console`（窗口保持打开，看到 `ready for connections` 即成功） |
| 页面 404 / 静态资源不加载 | 确认访问的是 `http://localhost:8080`，不要用 `file://` 打开模板 |
| 8080 端口被占用 | 修改 `application.yml` 中 `server.port` |
| 中文乱码 | 确认数据库 `utf8mb4`、连接串带 `characterEncoding=utf8`，源码 UTF-8 保存 |

## 十、提交包与演示环境

### 10.1 提交包（56.7 MB，含预编译 jar）

```
D:\2\campus-lost-found-提交包.zip        ← 交作业 / 备份用
```

```
campus-lost-found
├── app\campus-lost-found.jar   预编译好的可执行 jar（免 Maven 编译，直接运行）
├── src\                        全部 Java 源码 + 模板 + 样式
├── sql\                        schema.sql / test-data.sql
├── docs\                       实验报告 docx + 演示讲稿 + screenshots（17 张截图）
├── pom.xml / README.md
├── run.cmd / start-mysql.cmd / stop-all.cmd
└── .gitignore
```

> 相比 6MB 的纯源码包，多了 56MB 的 jar —— 换来的是**不用编译、工程目录只读也能跑**。
> 提交时如果老师只看源码，只看 `src` 与 `sql` 即可；jar 只是让演示更省事。

### 10.2 两种运行模式（`run.cmd` 自动选择）

| 模式 | 触发条件 | 说明 |
| --- | --- | --- |
| **MySQL 模式**（正式演示） | 找得到可写目录 | 启动 MySQL 8 → 建库导数据 → 运行 jar。数据真实落库，符合课程要求 |
| **演示模式**（兜底） | 找不到可写目录，或 MySQL 起不来 | 改用内置 H2 内存数据库，启动时自动生成同样的演示数据，页面功能完全一致；**重启后数据重置**，控制台会提示当前模式 |

脚本会先按顺序探测可写目录：`.toolchain` → 工程目录 → `%LOCALAPPDATA%` → `%TEMP%`；
再尝试起 MySQL；任何一步失败都会**自动降级到演示模式**，所以"双击就能打开页面"。
强制使用演示模式可先执行 `set DSH_FORCE_DEMO=1`。

### 10.3 本机演示（推荐，已实测）

1. 把提交包解压到**纯英文路径**，例如 `D:\campus\campus-lost-found`；
2. **双击 `run.cmd`**，脚本会自动：找到工具链（JDK/Maven/MySQL；本机在 `D:\2\.toolchain`）
   → 启动 MySQL → 建库导数据 → 用 jar 启动项目（不编译）→ **等接口就绪后自动打开浏览器**；
3. 控制台出现 `启动完成！正在打开浏览器： http://localhost:8080` 即可开始演示，
   账号 `tl / zhangsan / lisi`，密码都是 `123456`。

> 运行期间会看到三个窗口，都别关：
> ① `run.cmd` 控制台（启动器，可最小化）；
> ② **校园失物招领 (8080)**（项目本体，关闭=停止项目）；
> ③ 最小化的 **MySQL 8 (3306)**（数据库，关闭=停止数据库）。

### 10.4 换到别的电脑演示时的三种做法

| 做法 | 操作 | 适用 |
| --- | --- | --- |
| ① 装标准环境 | 目标电脑安装 JDK 21、Maven 3.9+、MySQL 8，把 `application.yml` 里的密码改成自己的，然后 `mvn spring-boot:run` | 最通用，老师机器也能跑 |
| ② 带上工具链 | 把 `D:\2\.toolchain` 一起拷到目标电脑，与项目放同一层目录（脚本会自动识别），双击 `run.cmd` | 不想装环境 |
| ③ 临时打包 | 运行 `D:\2\tools\make_portable.py` 生成自带环境的便携包（约 450MB，可在 U 盘里放一份备用） | 演示机不能联网/不能装软件 |

> 无论哪种方式，**路径都不能含中文或空格**，否则 MySQL 会报 `Failed to set datadir`。

## 十一、AI 工具使用说明

本项目在需求梳理、代码生成、调试排错阶段使用了 AI 编程工具（DeepSeek Harness AI Agent）辅助：

- **辅助的部分**：页面样式与模板骨架、Repository 派生查询与统计 JPQL、README 与实验报告初稿。
- **人工确认的部分**：选题与功能范围、实体字段与表结构、权限与状态流转规则、所有页面在浏览器中的实际点击验证、报错定位与修复。
- **AI 生成代码的检查方式**：先用 `mvn -q package` 编译通过，再用浏览器（Edge）走一遍新增→查询→修改→删除→认领全流程，最后用 `SELECT` 语句核对数据库记录，确认与页面显示一致。
