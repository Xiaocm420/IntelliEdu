# IntelliEdu 测试记录（C/D/E 部分）

测试人：C/D/E 承担者｜测试日期：2026-12-22｜环境：Windows 11 + Tomcat 10.1.63 + MySQL 8.0 + JDK 17

---

## 1. 测试环境

| 项目 | 版本 / 路径 |
| --- | --- |
| JDK | Temurin 17.0.21.1，`D:\Develop\jdk-17` |
| 构建 | Maven 3.10.0，`D:\web-exp1\apache-maven-3.10.0` |
| 容器 | Tomcat 10.1.63，`D:\Develop\apache-tomcat-10.1.63`（Jakarta EE 9，Servlet 5.0） |
| 数据库 | MySQL 8.0，库 `intelliedu`，字符集 `utf8mb4` |
| 浏览器 | Chromium 内核内置浏览器，视口 967×897 |
| 构建命令 | `mvn -DskipTests clean package` → 产物 `target/IntelliEdu.war` |

## 2. 部署步骤（可复现）

```powershell
$env:JAVA_HOME = "D:\Develop\jdk-17"
$env:CATALINA_HOME = "D:\Develop\apache-tomcat-10.1.63"
# 1) 停容器
& "$env:CATALINA_HOME\bin\shutdown.bat"
# 2) 打包
cd D:\111\IntelliEdu ; mvn -DskipTests clean package
# 3) 部署
Copy-Item target\IntelliEdu.war "$env:CATALINA_HOME\webapps\IntelliEdu.war" -Force
# 4) 启动
Start-Process "$env:CATALINA_HOME\bin\catalina.bat" -ArgumentList "run" -WindowStyle Hidden
# 5) 冒烟
curl.exe http://localhost:8080/IntelliEdu/api/test
```

预期输出：`{"code":200,"message":"IntelliEdu 系统启动成功！","data":null}`

## 3. 功能测试用例与结果

### 3.1 认证与会话

| 编号 | 用例 | 预期 | 实测 |
| --- | --- | --- | --- |
| A-01 | admin/admin123 登录 | 200，返回 ADMIN 角色 | 通过 |
| A-02 | teacher01/teacher123 登录 | 200，返回 TEACHER | 通过 |
| A-03 | 20230001/student123 登录 | 200，返回 STUDENT 且 studentId=1 | 通过 |
| A-04 | 密码错误 | 401「用户名或密码错误」 | 通过 |
| A-05 | 未登录访问 `/api/students` | 401 JSON + 前端跳转 login.html | 通过 |
| A-06 | 退出登录后再访问业务接口 | 401 | 通过 |

### 3.2 学生管理

| 编号 | 用例 | 预期 | 实测 |
| --- | --- | --- | --- |
| S-01 | 列表分页（size=10） | 12 条分 2 页，第 1 页 10 条 | 通过 |
| S-02 | 关键字 `20230001` | 命中 1 条 | 通过 |
| S-03 | 专业筛选「软件工程」 | 3 条 | 通过 |
| S-04 | 新增学生 20230013 | 200，列表刷新后可见 | 通过 |
| S-05 | 新增重复学号 20230001 | 409「学号 20230001 已存在」 | 通过 |
| S-06 | 手机号 `12345` | 400「手机号应为 11 位…」 | 通过 |
| S-07 | 学号 `ab`（不足 4 位） | 400 学号格式错误 | 通过 |
| S-08 | 修改学生姓名 | 200，列表同步 | 通过 |
| S-09 | 删除有选课记录的学生（林晓） | 409「还有 N 条选课记录，请先退课」 | 通过 |
| S-10 | 删除无选课记录的学生 | 200 删除成功 | 通过 |
| S-11 | 前端空表单点保存 | 4 处红字必填提示，不发请求 | 通过（见截图 `07-validation-errors.png`） |

### 3.3 教师 / 课程

| 编号 | 用例 | 预期 | 实测 |
| --- | --- | --- | --- |
| T-01 | 教师列表 | 6 条，含「授课门数」 | 通过 |
| T-02 | 院系筛选 | 按院系过滤 | 通过 |
| T-03 | 删除仍有课程的教师（王强） | 409「还有 2 门课程…」 | 通过 |
| C-01 | 课程列表 | 8 条，含「选课/容量」 | 通过 |
| C-02 | 按教师 + 学期筛选 | 结果收敛 | 通过 |
| C-03 | 新增课程 CS204 | 200 | 通过 |
| C-04 | 容量改为小于已选人数（CS101 设 3） | 409「容量不能小于已选人数 6」 | 通过 |
| C-05 | 学期格式 `2026-1` | 400 学期格式错误 | 通过 |

### 3.4 选课 / 成绩

| 编号 | 用例 | 预期 | 实测 |
| --- | --- | --- | --- |
| E-01 | 选课列表 | 26 条分 3 页 | 通过 |
| E-02 | 办理选课（学生 12 + 课程 5） | 200，余量 -1 | 通过 |
| E-03 | 重复选同一门课 | 409「已选过《…》，不能重复选课」 | 通过 |
| E-04 | 选已满员课程 | 409「已满员（60/60）」 | 通过 |
| E-05 | 退课（无成绩） | 200 | 通过 |
| E-06 | 退课（已有成绩） | 200，成绩随选课级联删除 | 通过 |
| G-01 | 成绩列表含待录入行 | `score=null`，状态「待录入」 | 通过 |
| G-02 | 录入成绩 88.5 | 200，状态变「已录入」 | 通过 |
| G-03 | 同一选课重复录入 | 409「已录入成绩，请使用修改功能」 | 通过 |
| G-04 | 录入 120 分 | 400「成绩必须在 0-100 之间」 | 通过 |
| G-05 | 修改成绩 92 → 95 | 200 | 通过 |
| G-06 | 删除成绩 | 200，行回到「待录入」 | 通过 |

### 3.5 统计与推荐

| 编号 | 用例 | 预期 | 实测 |
| --- | --- | --- | --- |
| D-01 | `/api/dashboard/statistics` | 学生 12、教师 6、课程 8、选课 26、成绩 20、平均分 78.5 | 通过 |
| D-02 | 课程热度排序 | CS101（6 人）居首，降序 | 通过 |
| D-03 | 成绩分布 5 区间 | 合计 = 已录入成绩数 | 通过 |
| R-01 | `/api/recommendations/1` | 返回 ≤5 条，已排除已选课程 | 通过 |
| R-02 | 推荐首位 | 学生 1 首位为 CS203，55 分，理由含专业匹配 | 通过 |

## 4. 缺陷记录与修复

| # | 现象 | 根因 | 修复 |
| --- | --- | --- | --- |
| 1 | 录入成绩一直提示「该选课已录入成绩」 | `ScoreMapper.findByEnrollmentId` 使用 `LEFT JOIN enrollment`，只要选课存在就返回非空对象 | 改为直接查 `score` 表，按 `enrollment_id` 判断 |
| 2 | 删除学生只返回笼统 409 | `StudentService` 未区分子记录数 | 注入 `EnrollmentMapper.countByStudent`，提示「还有 N 条选课记录，请先退课」 |
| 3 | **静态页面中文乱码**（登录页显示「鐧诲綍」，即 README 记录的首页乱码） | 中文版 Windows 上 Tomcat `DefaultServlet` 按平台默认编码（GBK）读取 UTF-8 的 html/css/js，响应头仍写 `charset=UTF-8`，内容被二次编码 | `spring-mvc.xml` 用 `<mvc:resources mapping="/**" location="/"/>` 取代 `<mvc:default-servlet-handler/>`，由 Spring 原样输出字节流；实测响应头 `Content-Type: text/html; charset=UTF-8` 且正文含「登录」，渲染正常 |
| 4 | 改样式/改脚本后浏览器仍显示旧页面 | 静态资源被浏览器缓存，`<meta>` 禁缓存对已缓存副本无效 | 页面加 `Cache-Control: no-cache` 元标签，脚本与样式统一带版本号 `?v=6` |
| 5 | 表格列过多导致横向滚动，操作列看不见 | 视口 967px 下 8–9 列超出 624px 内容区 | 精简列（学生 8→7、选课 9→8、成绩 9→8），长内容列 `td.wrap` 允许换行，`≤1200px` 紧凑媒体查询 |
| 6 | 成绩页「学分」列全部为「—」 | `Score` 实体与 `ScoreMapper.xml` 未查 `course.credit` | 实体加 `credit` 字段、`columns` 增加 `c.credit`，接口返回 `credit=4.00` 等 |

**缺陷 3 对团队的价值**：A 负责的 `index.html` 若同样出现乱码，根因与修复方式完全相同，无需改文件编码，也不要改 `web.xml`，只需保留 `<mvc:resources>` 映射（或同样交给 Spring 输出）。

## 5. 回归结论

- 打包 `mvn -DskipTests clean package` 无编译错误，war 部署后 `/api/test` 返回 200。
- 六个页面（登录 + 五个管理页）均可正常渲染中文、无横向滚动，CRUD 全流程可用。
- 全部接口返回统一 `{code,message,data}` 且 HTTP 状态码语义正确，异常路径覆盖 400/401/404/409/500。
- 数据库演示数据已恢复为 12 学生 / 6 教师 / 8 课程 / 26 选课 / 20 成绩，可重复演示。
