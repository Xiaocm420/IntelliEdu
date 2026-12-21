# IntelliEdu 智能教育管理平台

Web 编程框架课程项目 · 5 人协作 · 计划周期 3–4 周

IntelliEdu 面向高校教学管理。团队计划让管理员维护学生、教师和课程资料，为学生办理选课、录入成绩，并通过图表分析成绩分布和课程热度。课程推荐采用可解释的规则，展示推荐课程及理由。

**当前进度**　项目负责人已在本机通过首页按钮调用 `GET /api/test`，页面能显示后端返回的中文消息。首页标题和按钮仍有乱码。其他成员拉取代码后，请先按[本地运行](#本地运行)复现测试，再开始各自的模块。

## 项目进度

| 状态 | 功能 | 验收依据 |
| --- | --- | --- |
| 已完成 | 仓库初始化、Maven WAR 打包、Tomcat 部署 | 本地可访问 IntelliEdu 测试页 |
| 已验证 | Spring MVC 接口与 JavaScript Fetch 通信 | 点击按钮后显示“IntelliEdu 系统启动成功！” |
| 待修复 | 首页静态中文乱码 | 标题、按钮、返回消息均显示正常 |
| 待联调 | MySQL、MyBatis、登录与退出 | 能查询数据库，登录后建立会话，退出后受保护接口拒绝访问 |
| 计划开发 | 学生、教师、课程、选课和成绩管理 | 从新增学生到查询成绩的完整流程可重复演示 |
| 计划开发 | Dashboard 与课程推荐 | 图表和数据库统计一致，推荐结果有理由且排除已选课程 |

> 仓库初始化已完成。最新的 Spring MVC 配置和测试页是否已推送到 main，仍需 A 在 GitHub 核对。当前测试接口不依赖数据库。

## 五人分工

A 负责统筹和集成，并承担登录交互、首页数据接入与部署。下表约定各模块的主要维护人，涉及公共文件的改动先在组内同步。

| 成员 | 开发职责 | 主要维护范围 | 本轮验收 |
| --- | --- | --- | --- |
| **A · 项目负责人** | 需求与架构、GitHub、接口规范、登录交互、首页数据接入、联调、部署、答辩 PPT | README、构建与部署配置、登录及首页请求脚本 | 复核最新提交，组织 B、D 解决乱码并让组员复现接口 |
| **B · 前端界面** | 首页与登录页布局、公共导航、侧边栏、统一样式、ECharts | index.html、login.html、css、图表脚本 | 修复静态中文显示，提交首页布局和图表示例 |
| **C · 前端业务** | 五个管理页面、增删改查、搜索、分页、表单校验与 Fetch 请求 | student、teacher、course、enrollment、score 对应的 HTML 和 JS | 先做学生列表与新增表单，对接 D 的查询和新增接口 |
| **D · 后端业务** | Spring MVC、Controller、Service、登录验证、会话和业务校验 | controller、service、spring-mvc.xml | 保留测试接口，接入 E 的 Mapper，实现学生查询、新增和重复学号提示 |
| **E · 数据库与特色功能** | E-R 图、建表与演示数据、MyBatis、统计查询、推荐规则 | database、mapper、resources/mapper、推荐服务 | 提交可重复验证的建表步骤和虚构数据，向 D 提供学生查询与新增方法 |

### 交接约定

- **首页与登录**　B 维护页面结构与样式，A 编写请求和页面跳转，D 实现登录接口与会话校验。B 调整按钮或图表容器的 ID 时同步告知 A。
- **学生管理**　E 与 D 先确定实体字段及 Mapper 方法，D 提供 JSON 示例，C 据此开发页面。A 负责组织从浏览器到数据库的联调。
- **统计与推荐**　E 提供统计结果与推荐理由，D 通过 HTTP 接口返回，A 接入首页，B 渲染图表与推荐列表。
- **公共配置**　D、E 修改 Spring 或数据库配置时在合并请求中注明影响，A 在合并前重新打包验证。每人提交本模块的测试记录和演示截图。

## 本地运行

当前已验证环境为 Windows、JDK 17、Maven 3.9.16 和 Tomcat 10.1.63。后端采用 Spring MVC 6、Jakarta Servlet 和 Jackson，前端使用 HTML、CSS 与原生 JavaScript。MyBatis、MySQL 和 ECharts 将在业务阶段接入。

### 1. 获取代码

首次使用时，在准备存放项目的父目录中打开 PowerShell。

```powershell
git clone https://github.com/Xiaocm420/IntelliEdu.git
Set-Location IntelliEdu
```

已有本地仓库的成员直接进入项目根目录。使用 IntelliJ IDEA 打开包含 pom.xml 的目录，选择 JDK 17 并加载 Maven 项目。

### 2. 检查环境并打包

```powershell
java -version
javac -version
mvn -v
mvn clean package
```

看到 `BUILD SUCCESS` 后，确认生成 `target/IntelliEdu.war`。如果构建失败，先解决第一条 Maven 错误，再继续部署。

### 3. 部署到本地 Tomcat

先停止之前运行的 Tomcat。下面是 A 的安装路径，其他成员按本机实际位置修改第一行，路径末尾不要加 bin。

```powershell
$env:CATALINA_HOME = "D:\Develop\apache-tomcat-10.1.63"
Copy-Item ".\target\IntelliEdu.war" "$env:CATALINA_HOME\webapps\" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

保持终端运行，在浏览器中依次验证以下地址。需要停止时按 Ctrl + C。修改源码后，重新打包、复制 WAR 并启动 Tomcat。

| 访问地址 | 预期结果 |
| --- | --- |
| [Tomcat 首页](http://localhost:8080/) | 服务器欢迎页 |
| [后端测试接口](http://localhost:8080/IntelliEdu/api/test) | 返回 JSON |
| [IntelliEdu 测试页](http://localhost:8080/IntelliEdu/index.html) | 点击“测试后端连接”后显示绿色成功消息 |

测试接口的预期响应如下。

```json
{
  "code": 200,
  "message": "IntelliEdu 系统启动成功！",
  "data": null
}
```

## 项目目录与维护范围

| 路径 | 内容 | 维护人 |
| --- | --- | --- |
| `pom.xml` | Maven 依赖、编译和 WAR 打包 | A、D |
| `src/main/java/com/intelliedu/controller/` | 接收请求和返回 JSON | D |
| `src/main/java/com/intelliedu/service/` | 业务校验、统计与推荐服务 | D、E |
| `src/main/java/com/intelliedu/entity/` | Java 实体类 | D、E |
| `src/main/java/com/intelliedu/mapper/` | MyBatis 接口 | E |
| `src/main/resources/mapper/` | SQL 映射文件 | E |
| `src/main/resources/` | applicationContext.xml、spring-mvc.xml 和本地数据库配置 | D、E |
| `src/main/webapp/WEB-INF/web.xml` | Servlet、过滤器和监听器 | D |
| `src/main/webapp/` | 页面、样式、脚本与图片 | A、B、C |
| `database/` | 建表脚本、演示数据 | E |

## 下一次联调目标

**先完成一个可以保存、查询并验证的学生管理流程。** 以此作为教师和课程模块的开发参考。

1. E 创建学生表和学号唯一约束，准备两条虚构数据。
2. D 通过 MyBatis 查询数据库，并支持新增学生。
3. C 在浏览器中展示学生列表，提交新增表单并刷新列表。
4. B 检查表格、弹窗、错误提示和中文显示。
5. A 验证刷新后数据仍存在，重复添加同一学号时有明确提示且数据库没有新增重复记录。

### 接口约定

以下路径以应用地址 `http://localhost:8080/IntelliEdu` 为前缀。除测试接口外，其余均为拟定接口，开发前由 A 和对应成员确认字段与错误处理。

| 请求 | 用途 | 对接成员 |
| --- | --- | --- |
| GET /api/test | 已验证的通信测试 | A、D |
| POST /api/auth/login、POST /api/auth/logout | 登录和退出 | A、D、E |
| GET /api/students、POST /api/students | 学生列表和新增 | C、D、E |
| GET、PUT、DELETE /api/students/{id} | 学生详情、修改和删除 | C、D、E |
| /api/teachers、/api/courses | 沿用学生模块的增删改查方式 | C、D、E |
| GET、POST /api/enrollments，DELETE /api/enrollments/{id} | 查询、选课和退课 | C、D、E |
| GET、POST /api/scores，PUT /api/scores/{id} | 查询、录入和修改成绩 | C、D、E |
| GET /api/dashboard/statistics | 首页人数、选课量与成绩分布 | A、B、D、E |
| GET /api/recommendations/{studentId} | 课程及推荐理由 | A、B、D、E |

### 数据库设计草案

数据库名拟定为 `intelliedu`，由 E 统一维护初始化脚本。团队成员使用各自的本地数据库，避免直接修改他人的演示数据。

| 表名 | 业务规则 |
| --- | --- |
| student | 学号唯一，保存姓名、专业和班级 |
| teacher | 教师编号唯一，一位教师可以教授多门课程 |
| course | 课程编号唯一，通过 teacher_id 关联教师 |
| enrollment | 关联学生与课程，同一学生不能重复选择同一门课 |
| score | 仅为已选课学生录入成绩，分数范围为 0–100，同一选课记录只保存一份最终成绩 |
| sys_user | 用户名唯一，保存密码哈希和角色，学生账号关联本人 |

E 提供不含真实凭据的 `jdbc.properties.example` 后，组员将其复制为 `src/main/resources/jdbc.properties` 并填写本地参数。该文件只在本机使用。演示数据统一使用虚构信息。

## GitHub 协作流程

每次开发前先用 `git status` 检查本地修改，处理完未提交工作后再切换分支。以下以 C 开发学生页面为例。

```powershell
git switch main
git pull --ff-only origin main
git switch -c feature/student-page
```

完成后只暂存本次修改的文件。以下示例假设本次修改了学生页面。

```powershell
git add src/main/webapp/student.html
git diff --cached
git commit -m "feat: 完成学生列表页面"
git push -u origin feature/student-page
```

在 GitHub 发起合并到 main 的 Pull Request，写明功能、测试步骤、结果和待解决问题。A 负责协调审查和合并。已有功能分支再次开发时使用 `git switch 分支名`。

| 成员 | 建议分支 |
| --- | --- |
| A | feature/auth-dashboard |
| B | feature/ui-charts |
| C | feature/student-page |
| D | feature/student-api |
| E | feature/database-mapper |

提交前检查暂存内容，排除 `.idea/`、`target/`、本地数据库密码和访问令牌。每周至少联合验收一次，组员分别演示自己的代码和操作流程。

## 常见问题

| 现象 | 排查方法 |
| --- | --- |
| 首页中文乱码，接口返回中文正常 | 检查 index.html 源码、IDEA 保存编码、HTML 的 UTF-8 声明和浏览器网络面板中的响应编码。源码已乱码时先恢复中文再保存 |
| 点击按钮出现 404 | 从 8080 端口打开项目页，直接访问测试接口，核对请求地址和 WAR 文件名 |
| springMVC 初始化时报 500 | 查看日志最底部的 Caused by，检查 spring-mvc.xml 是否位于 resources 根目录及部署后的 WEB-INF/classes 下 |
| 修改后仍显示旧页面 | 确认重新打包并复制了最新 WAR，检查部署日志，再用 Ctrl + F5 刷新 |
| 终端停在服务器启动日志 | Tomcat 正在前台运行，另开终端执行其他命令 |

## 交付清单

- [x] 在负责人本机完成 Spring MVC 测试接口与前端通信
- [ ] 修复首页乱码，五名成员从同一版本独立完成部署
- [ ] 完成登录、退出和权限校验
- [ ] 完成学生、教师、课程管理
- [ ] 完成选课、退课、成绩录入和查询
- [ ] 完成 ECharts 统计图与规则课程推荐
- [ ] 提交数据库脚本、E-R 图、接口说明和测试记录
- [ ] 五人完成联合演示，A 汇总答辩 PPT 和最终版本
