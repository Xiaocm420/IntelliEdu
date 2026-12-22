# IntelliEdu 前端页面说明（C 部分）

适用版本：`main` 分支｜编写日期：2026-12-22｜技术栈：原生 HTML + CSS + ES6 Fetch（无框架，无构建步骤）

**林宝儿 C**：学生、教师、课程、选课、成绩五个管理页面及其公共脚本与样式。

---

## 1. 交付文件清单

| 文件 | 行数量级 | 作用 |
| --- | --- | --- |
| `src/main/webapp/student.html` | 约 190 行 | 学生管理页结构（表格 + 搜索栏 + 弹窗） |
| `src/main/webapp/teacher.html` | 约 180 行 | 教师管理页结构 |
| `src/main/webapp/course.html` | 约 190 行 | 课程管理页结构 |
| `src/main/webapp/enrollment.html` | 约 160 行 | 选课管理页结构 |
| `src/main/webapp/score.html` | 约 155 行 | 成绩管理页结构 |
| `src/main/webapp/css/management.css` | 约 570 行 | 五个页面共用的布局、表格、表单、弹窗、Toast 样式 |
| `src/main/webapp/js/common.js` | 约 310 行 | 公共脚本 `App`：Fetch 封装、登录守卫、Toast、确认框、分页条、表单校验 |
| `src/main/webapp/js/student.js` | 约 250 行 | 学生页业务逻辑 |
| `src/main/webapp/js/teacher.js` | 约 245 行 | 教师页业务逻辑 |
| `src/main/webapp/js/course.js` | 约 270 行 | 课程页业务逻辑 |
| `src/main/webapp/js/enrollment.js` | 约 215 行 | 选课页业务逻辑 |
| `src/main/webapp/js/score.js` | 约 225 行 | 成绩页业务逻辑 |

页面加载顺序：`management.css` → 页面静态结构 → `js/common.js` → `js/<页面>.js`。
所有静态资源统一带版本号 `?v=6`（如 `js/common.js?v=6`），用于规避浏览器强缓存。

## 2. 页面统一结构

五个页面共用一套骨架，只是数据与字段不同：

```
+-----------------------------------------------------------+
| sidebar（固定侧边栏） | 当前用户 · 角色    [退出登录]      |
| 学生管理 ★            |------------------------------------|
| 教师管理              | 页面标题 + 说明                     |
| 课程管理              |------------------------------------|
| 选课管理              | 工具栏：搜索框 [搜索] [重置] 下拉筛选 |  [+ 新增] |
| 成绩管理              | 数据表格（thead + tbody）           |
|                       | 分页条：共 N 条 上一页 第 x/y 页 下一页 |
+-----------------------------------------------------------+
弹窗（默认隐藏）：表单字段 + 红字错误提示 + [取消] [保存]
```

- 侧边栏用 `data-page` 标记当前页，`App.markActive('student')` 高亮并改写标题。
- 表格空数据时渲染一行 `colspan=列数` 的「暂无数据」，不出现空白表格。
- 所有用户输入渲染前经 `App.escapeHtml()`，防止 XSS。

## 3. 五个页面明细

### 3.1 学生管理（student.html）

- 表格列（7 列）：学号、姓名、性别、专业、班级、联系方式（手机 / 邮箱）、操作
- 搜索：关键字（学号 / 姓名 / 班级），下拉「全部专业」；专业选项由 `GET /api/students/majors` 动态填充
- 新增 / 编辑弹窗字段：学号\*、姓名\*、性别（男 / 女）、专业\*、班级\*、手机号、邮箱
- 删除提示：明确告知「删除后该学生的选课与成绩也会一并删除」；后端若返回 409，直接弹出后端 message（形如「该学生还有 3 条选课记录，请先退课」）

### 3.2 教师管理（teacher.html）

- 表格列（7 列）：教师编号、姓名、职称、所属院系、联系方式、授课门数、操作
- 搜索：关键字（编号 / 姓名 / 院系），下拉「全部院系」（由 `GET /api/teachers/departments` 填充）
- 弹窗字段：教师编号\*、姓名\*、职称\*（教授 / 副教授 / 讲师 / 助教）、所属院系\*、手机号、邮箱

### 3.3 课程管理（course.html）

- 表格列（8 列）：课程编号、课程名称、学分、学时、授课教师、学期、选课 / 容量、操作
- 搜索：关键字（编号 / 名称 / 教师）、教师下拉「全部教师」（数据取 `GET /api/courses?page=1&size=200`）、学期输入框（精确匹配，如 `2026-2027-1`）
- 弹窗字段：课程编号\*、课程名称\*、学分\*、学时\*、授课教师\*（下拉）、开课学期\*、课程容量\*、课程简介
- 「选课 / 容量」列以 `已选/容量` 展示，满员时文字标红，便于教务判断能否继续选课

### 3.4 选课管理（enrollment.html）

- 表格列（8 列）：学号、姓名、专业 / 班级、课程编号、课程名称、学分、授课教师、操作
- 搜索：关键字（学号 / 姓名 / 课程编号 / 名称）、课程下拉「全部课程」
- 新增弹窗：学生\*（下拉，`GET /api/students?page=1&size=200`）、课程\*（下拉，同上课程接口）
- 冲突提示全部来自后端：重复选课「已选过《…》，不能重复选课」、满员「已满员（60/60）」

### 3.5 成绩管理（score.html）

- 表格列（8 列）：学号、姓名、课程编号、课程名称、学分、成绩、状态、操作
- 状态列：`score` 为 null 显示「待录入」（灰色标签），否则「已录入」（绿色标签）
- 操作按钮随状态切换：待录入 → 「录入」；已录入 → 「修改」「删除」
- 录入弹窗：学生与课程（只读展示，来自选课记录）、成绩\*

## 4. 前端校验规则

提交前在浏览器端先校验，不通过则不发请求，字段下方显示红字（`07-validation-errors.png`）：

| 字段 | 规则 | 提示文案 |
| --- | --- | --- |
| 学号 | `^[0-9A-Za-z]{4,20}$`，必填 | 学号需为 4-20 位字母或数字 |
| 教师编号 | `^[0-9A-Za-z]{3,20}$`，必填 | 教师编号需为 3-20 位字母或数字 |
| 课程编号 | `^[0-9A-Za-z-]{2,20}$`，必填 | 课程编号需为 2-20 位字母、数字或短横线 |
| 开课学期 | `^\d{4}-\d{4}-[12]$`，必填 | 学期格式应为 2026-2027-1 |
| 手机号 | `^1[3-9]\d{9}$`，选填 | 手机号应为 11 位，且以 1 开头 |
| 邮箱 | `^[^\s@]+@[^\s@]+\.[^\s@]+$`，选填 | 邮箱格式不正确，例如 name@example.edu |
| 姓名 / 专业 / 班级 / 院系 | 必填，长度上限 50 / 64 / 64 / 64 | ×××不能为空 |
| 学分 | 数字 0.5 – 20 | 学分需在 0.5 - 20 之间 |
| 学时 | 数字 1 – 300 | 学时为 1 - 300 的整数 |
| 课程容量 | 数字 1 – 500 | 容量为 1 - 500 的整数 |
| 成绩 | 数字 0 – 100 | 成绩需为 0 - 100 之间的数字 |

前端只做「明显错误拦截」，业务性校验（学号唯一、容量不小于已选人数、重复选课、已录入成绩等）以后端返回的 `message` 为准。

## 5. 公共脚本 API（js/common.js）

| 成员 | 说明 |
| --- | --- |
| `App.get / post / put / del(path, body)` | 统一请求，自动 `credentials: same-origin` 带 Cookie、JSON 序列化、解析 `{code,message,data}` |
| 401 处理 | 任何接口返回 401 → `location.href = 'login.html'`，并提示「登录状态已失效」 |
| `App.toast / success / error(msg)` | 右上角浮层提示，3.2 秒自动消失 |
| `App.confirm(msg, okText)` | 返回 Promise 的自定义确认框（替代浏览器原生 `confirm`） |
| `App.renderPagination(box, result, onChange)` | 渲染「共 N 条 / 上一页 / 第 x / y 页 / 下一页」，首末页自动禁用按钮 |
| `App.validateFields(form, rules)` | 按规则校验并渲染红字，返回 `{ok, data}` |
| `App.clearErrors(form)` | 打开弹窗前清除旧红字 |
| `App.requireLogin()` | 页面加载时调 `/api/auth/me`，填充「当前用户 · 角色」并绑定退出按钮 |
| `App.query(params)` | 拼查询串，自动忽略空值 |
| `App.openModal / closeModal(id)` | 弹窗开关（`.show` 类控制显隐） |
| `App.emptyRow(colspan, text)` | 空数据行 |
| `App.escapeHtml(v)` | 转义 `& < > " '` |

## 6. 页面与后端接口对应关系

前端只依赖 D 提供的 REST 接口，路径前缀为 `./api`（随部署上下文自动适配）：

| 页面 | 接口 |
| --- | --- |
| 公共 | `GET /api/auth/me`、`POST /api/auth/logout` |
| 学生页 | `GET/POST /api/students`、`GET/PUT/DELETE /api/students/{id}`、`GET /api/students/majors` |
| 教师页 | `GET/POST /api/teachers`、`GET/PUT/DELETE /api/teachers/{id}`、`GET /api/teachers/departments` |
| 课程页 | `GET/POST /api/courses`、`GET/PUT/DELETE /api/courses/{id}` |
| 选课页 | `GET/POST /api/enrollments`、`DELETE /api/enrollments/{id}` |
| 成绩页 | `GET /api/scores`、`POST /api/scores`、`PUT /api/scores/{id}`、`DELETE /api/scores/{id}` |

列表接口统一支持 `page`、`size` 与业务筛选参数（`keyword`、`major`、`department`、`teacherId`、`semester`、`courseId` 等），返回 `PageResult{list,total,page,size,totalPages}`。
注：课程 / 学生下拉数据用 `GET /api/courses?page=1&size=200`、`GET /api/students?page=1&size=200` 一次性取回，不使用 `/options` 路径（该路径会被 `/{id}` 路由捕获返回 400）。

## 7. 样式与适配

- 布局：`sidebar` 固定 220px + 内容区自适应；内容区最大宽度 1280px。
- 表格：`table-layout: fixed` + `td.wrap { white-space: normal; word-break: break-all }`，长专业名 / 课程名自动换行。
- 列数控制：学生 8→7、选课 9→8、成绩 9→8，保证 967×897 视口下**无横向滚动**。
- 媒体查询：`@media (max-width: 1200px)` 缩小字号与单元格内边距，`@media (max-width: 900px)` 侧边栏收起为图标条。
- 组件样式：卡片、按钮（主色 / 幽灵 / 危险）、输入框、`field.invalid` 红边、Toast、确认框、弹窗遮罩。

## 8. 本地查看方式

前端页面是纯静态文件，但数据来自后端，需先按 `RUN.md` 的传统方式把 war 部署到 Tomcat（D / E 部分），再访问：

| 页面 | 地址 |
| --- | --- |
| 学生管理 | `http://localhost:8080/IntelliEdu/student.html` |
| 教师管理 | `http://localhost:8080/IntelliEdu/teacher.html` |
| 课程管理 | `http://localhost:8080/IntelliEdu/course.html` |
| 选课管理 | `http://localhost:8080/IntelliEdu/enrollment.html` |
| 成绩管理 | `http://localhost:8080/IntelliEdu/score.html` |

必须先登录（登录页由 B 提供），否则任一页面打开后会被 401 守卫跳回 `login.html`。
演示账号：`admin / admin123`（ADMIN）、`teacher01 / teacher123`（TEACHER）、`20230001 / student123`（STUDENT）。

## 9. 与其他部分的衔接说明

- **与 A（首页）**：`index.html` 保持 A 的原始版本，本次未做修改；侧边栏五个入口指向上述页面即可。
- **与 B（登录）**：登录成功后跳转到 `student.html`（或 A 的首页）；C 的页面不判断角色权限，只要求已登录（权限细化留给后续迭代）。
- **与 D（后端）**：前端不硬编码状态码，一切错误提示透传后端 `message`，所以后端改文案前端无需改动。
- **与 E（数据库）**：字段长度上限（姓名 50、专业 64、课程名 80、简介 255）与建表语句保持一致，避免超长插入失败。
