# 在本机跑起来（IntelliJ IDEA + Tomcat 10.1 + MySQL 8）

> 目标：拉下仓库后，用 IDEA 打开 `D:\111\IntelliEdu`，10 分钟内把项目跑在 `http://localhost:8080/IntelliEdu`。
> 本文只涉及 C/D/E 的实现与部署；`index.html`（首页图表）与 `login.html`（登录页）由 A、B 负责，当前仓库里的 `login.html` 还是空壳，联调时请等 B 提交，或在本地临时用自己的登录页（不要提交）。

---

## 1. 需要先装好的三样东西

| 软件 | 版本 | 本机路径 | 备注 |
| --- | --- | --- | --- |
| JDK | **17**（必须 17，编译器 `release=17`） | `D:\Develop\jdk-17` | Tomcat 10.1 需要 JDK 11+；高版本 JDK 27 在本项目未验证 |
| Maven | 3.8+ | `D:\web-exp1\apache-maven-3.10.0` | 用 IDEA 自带 Maven 也可以 |
| Tomcat | **10.1.x**（Jakarta 命名空间） | `D:\Develop\apache-tomcat-10.1.63` | 不能用 Tomcat 9，`jakarta.servlet.*` 不兼容 |
| MySQL | 8.0 | 服务名 `MySQL80` | 库名 `intelliedu` |

## 2. 导入数据库

```powershell
cd D:\111\IntelliEdu
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\intelliedu.sql
```

脚本可重复执行（先 DROP 再建表），会写入演示数据：12 学生 / 6 教师 / 8 课程 / 26 选课 / 20 成绩 / 3 账号。

## 3. 配置数据库密码（不入库）

`src/main/resources/jdbc.properties` 已被 `.gitignore` 忽略，新克隆仓库后自己建一份：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/intelliedu?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的密码
```

仓库里提供模板 `jdbc.properties.example`，复制改名即可。

## 4. 在 IDEA 里打开与配置

1. **File → Open** 选择 `D:\111\IntelliEdu`（有 `pom.xml` 的目录），以 Maven 项目导入。
2. **File → Project Structure → Project**：SDK 选 JDK 17，Language level 17。
3. **Settings → Build Tools → Maven**：Maven home 指向 `D:\web-exp1\apache-maven-3.10.0`，JDK for importer 选 17，然后点右侧 Maven 面板的 **Reload All Maven Projects**。
4. **Run → Edit Configurations → + → Tomcat Server → Local**：
   - Application server：`D:\Develop\apache-tomcat-10.1.63`
   - **Deployment → + → Artifact → `IntelliEdu:war exploded`**
   - Application context：`/IntelliEdu`
   - On 'Update' action：Update classes and resources
   - HTTP port：8080
5. 启动该配置，浏览器打开 `http://localhost:8080/IntelliEdu/api/test`，看到
   `{"code":200,"message":"IntelliEdu 系统启动成功！","data":null}` 即后端通了。
6. 打开 `http://localhost:8080/IntelliEdu/login.html`，用演示账号登录：
   - `admin / admin123`（管理员）
   - `teacher01 / teacher123`（教师）
   - `20230001 / student123`（学生，关联学生 id=1）

> 只改 Java 代码时用 IDEA 的 **Update classes and resources** 即可热更新；改 `spring-mvc.xml`、`web.xml` 这类配置文件必须重启 Tomcat（会话会失效，需重新登录）。

## 5. 命令行打包部署（不依赖 IDEA）

```powershell
$env:JAVA_HOME = "D:\Develop\jdk-17"
$env:CATALINA_HOME = "D:\Develop\apache-tomcat-10.1.63"
& "$env:CATALINA_HOME\bin\shutdown.bat"
cd D:\111\IntelliEdu ; mvn -DskipTests clean package
Copy-Item target\IntelliEdu.war "$env:CATALINA_HOME\webapps\IntelliEdu.war" -Force
Start-Process "$env:CATALINA_HOME\bin\catalina.bat" -ArgumentList "run" -WindowStyle Hidden
```

## 6. 目录结构（谁的东西在哪）

```
IntelliEdu
├─ database/intelliedu.sql              # E：建表 + 演示数据（可重复执行）
├─ docs/                                # C/D/E：接口、测试、E-R、本文件、截图
├─ src/main/java/com/intelliedu
│   ├─ entity/                          # D：Student、Teacher、Course、Enrollment、Score、SysUser…
│   ├─ mapper/                          # E：MyBatis Mapper 接口
│   ├─ service/                         # D：业务校验（重复学号、满员、成绩范围、推荐算法）
│   ├─ controller/                      # D：REST 接口，统一返回 {code,message,data}
│   ├─ common/                          # D：ApiResult/PageResult/全局异常/密码/校验工具
│   └─ interceptor/AuthInterceptor      # D：登录拦截，未登录 401
├─ src/main/resources
│   ├─ applicationContext.xml           # E：数据源 + MyBatis + 事务
│   ├─ spring-mvc.xml                   # D：扫描、拦截器、静态资源映射
│   ├─ mapper/*.xml                     # E：SQL
│   └─ jdbc.properties(.example)        # 本机密码，不提交
└─ src/main/webapp
    ├─ student/teacher/course/enrollment/score.html   # C：五个管理页
    ├─ css/management.css、js/*.js                    # C：公共样式与页面逻辑
    └─ login.html                                     # B 负责，当前为空壳
```

## 7. 提交与分支建议

按 README 的分工，一个功能一个分支，避免直接推 main：

```bash
git checkout -b feature/database-mapper     # E：sql + mapper + applicationContext
git add database src/main/resources/mapper src/main/resources/applicationContext.xml
git commit -m "feat(db): 建表脚本、演示数据与 MyBatis 映射"

git checkout main && git checkout -b feature/student-api    # D
git add src/main/java/com/intelliedu src/main/resources/spring-mvc.xml src/main/webapp/WEB-INF/web.xml
git commit -m "feat(api): 五个业务模块接口、登录会话与统一异常"

git checkout main && git checkout -b feature/student-page   # C
git add src/main/webapp
git commit -m "feat(ui): 五个管理页 CRUD、搜索、分页与表单校验"
```

注意：`jdbc.properties`、`target/`、`.idea/` 不要提交；`docs/screenshots/*.png` 体积不大可以提交，用于 README 引用。

## 8. 常见问题

| 现象 | 原因与处理 |
| --- | --- |
| 页面中文变「鐧诲綍」等乱码 | Tomcat 在中文 Windows 用 GBK 读静态文件。本项目已用 `<mvc:resources mapping="/**" location="/"/>` 解决，**不要**改回 `<mvc:default-servlet-handler/>` |
| 改了 css/js 浏览器没变化 | 静态资源缓存。页面已加 `Cache-Control: no-cache`，脚本样式带 `?v=6`；再改前端记得把版本号加 1 |
| 所有接口 401 | 会话在 Tomcat 重启后失效，重新登录即可 |
| 启动报 `ClassNotFoundException: jakarta.servlet...` | 用了 Tomcat 9，换成 Tomcat 10.1 |
| 启动报数据库连接失败 | `jdbc.properties` 密码不对或 MySQL80 服务没启动 |
| 成绩录入一直提示「已录入」 | 历史缺陷，已修：判断依据改为查 `score` 表而不是 `LEFT JOIN enrollment` |
