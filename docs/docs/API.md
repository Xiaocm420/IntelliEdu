# IntelliEdu 接口文档（C/D/E 部分）

> 维护：D（后端业务接口）｜配合：C（前端调用）、E（数据表/查询）
> 技术栈：Spring MVC（注解式 Controller）+ MyBatis + MySQL 8
> 应用根路径：`http://localhost:8080/IntelliEdu`

---

## 1. 通用约定

### 1.1 统一返回结构

所有接口返回 JSON，固定三段式：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {}
}
```

| 字段 | 说明 |
| --- | --- |
| `code` | 业务码，与 HTTP 状态码保持一致（200 成功、400 参数错误、401 未登录、404 不存在、409 冲突、500 服务器异常） |
| `message` | 可直接展示给用户的中文提示 |
| `data` | 业务数据，无数据时为 `null` |

**HTTP 状态码与业务码一致**，前端 `App.get/post/put/del` 只判断 HTTP 状态，非 2xx 时直接抛出 `message`。

### 1.2 分页返回结构

列表接口的 `data` 统一为：

```json
{
  "list": [],
  "total": 12,
  "page": 1,
  "size": 10,
  "totalPages": 2
}
```

### 1.3 登录会话

- 登录成功后由 Tomcat 写入 `JSESSIONID`（HttpOnly，30 分钟超时）。
- 除 `/api/test`、`/api/auth/login` 外，所有 `/api/**` 都经过 `AuthInterceptor` 校验，未登录直接返回 `401`：

```json
{ "code": 401, "message": "登录状态已失效，请重新登录", "data": null }
```

- 前端 `common.js` 收到 401 后自动跳转 `login.html`。

### 1.4 错误码一览

| HTTP | 场景示例 | message 示例 |
| --- | --- | --- |
| 400 | 学号格式不合法、成绩超出 0-100、手机号格式错误 | `学号需为 4-20 位字母或数字` |
| 401 | 未登录 / 会话过期 | `登录状态已失效，请重新登录` |
| 404 | 按 id 查不到记录 | `学生不存在，可能已被删除` |
| 409 | 学号重复、重复选课、课程已满、教师仍有课程、学生仍有选课 | `学号 20230001 已存在` |
| 500 | 未预期异常 | `服务器开小差了，请稍后重试` |

### 1.5 校验规则（前后端同源）

| 字段 | 规则 |
| --- | --- |
| 学号 `studentNo` | `^[0-9A-Za-z]{4,20}$` |
| 教师编号 `teacherNo` | `^[0-9A-Za-z]{3,20}$` |
| 课程编号 `courseNo` | `^[0-9A-Za-z-]{2,20}$` |
| 学期 `semester` | `^\d{4}-\d{4}-[12]$`，如 `2026-2027-1` |
| 手机号 `phone` | `^1[3-9]\d{9}$`（可不填） |
| 邮箱 `email` | 常规邮箱格式（可不填） |
| 成绩 `score` | 0–100，最多 1 位小数 |
| 学分 `credit` | 0.5–20 |
| 学时 `hours` | 1–300 |
| 容量 `capacity` | 1–500，且不得小于已选人数 |

---

## 2. 认证接口 `/api/auth`

### 2.1 登录

`POST /api/auth/login`（放行，无需登录）

请求：

```json
{ "username": "admin", "password": "admin123" }
```

成功（200）：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": { "id": 1, "username": "admin", "role": "ADMIN", "displayName": "系统管理员", "studentId": null }
}
```

失败：400（用户名或密码为空）、401（用户名或密码错误）。

密码校验方式：`SHA-256(salt + 明文密码)` 与 `sys_user.password_hash` 比对，salt 存于 `sys_user.salt`，不保存明文。

### 2.2 当前登录用户

`GET /api/auth/me` → `data` 同上；未登录 401。

### 2.3 退出登录

`POST /api/auth/logout` → 销毁 session，返回 200；之后再访问业务接口返回 401。

---

## 3. 学生接口 `/api/students`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/students?page=1&size=10&keyword=&major=` | 分页 + 关键字（学号/姓名/班级）+ 专业筛选 |
| GET | `/api/students/{id}` | 详情，不存在返回 404 |
| POST | `/api/students` | 新增，学号重复 409 |
| PUT | `/api/students/{id}` | 修改 |
| DELETE | `/api/students/{id}` | 删除；仍有选课记录时 409 |
| GET | `/api/students/majors` | 返回去重专业列表，用于筛选下拉框 |
| GET | `/api/students/options` | 返回 `[{id, studentNo, name, major, className}]`，供选课页下拉 |

新增/修改请求体：

```json
{
  "studentNo": "20230013",
  "name": "周小满",
  "gender": "女",
  "major": "软件工程",
  "className": "软工2301",
  "phone": "13800000013",
  "email": "zhouxiaoman@example.edu"
}
```

冲突示例（409）：

```json
{ "code": 409, "message": "学号 20230001 已存在", "data": null }
```

有选课记录的删除（409）：

```json
{ "code": 409, "message": "该学生还有 3 条选课记录，请先在选课管理中退课", "data": null }
```

---

## 4. 教师接口 `/api/teachers`

与学生接口结构一致，额外提供 `GET /api/teachers/departments`、`GET /api/teachers/options`。

列表项额外返回 `courseCount`（授课门数），用于教师列表「授课门数」列。

删除冲突：`该教师还有 2 门课程，请先调整课程的授课教师`（409）。

---

## 5. 课程接口 `/api/courses`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/courses?page=1&size=10&keyword=&teacherId=&semester=` | 分页 + 关键字（编号/名称/教师名）+ 教师 + 学期 |
| GET | `/api/courses/{id}` | 详情 |
| POST | `/api/courses` | 新增 |
| PUT | `/api/courses/{id}` | 修改 |
| DELETE | `/api/courses/{id}` | 删除；已有选课记录时 409 |
| GET | `/api/courses/options` → 实际使用 `GET /api/courses?page=1&size=200` | 下拉框数据；列表项已含 `id/courseNo/name/credit/remaining` |

请求体：

```json
{
  "courseNo": "CS204",
  "name": "操作系统",
  "credit": 4,
  "hours": 64,
  "teacherId": 1,
  "semester": "2026-2027-1",
  "capacity": 50,
  "description": "进程、内存与文件系统"
}
```

列表项额外返回 `teacherName`、`enrolledCount`、`remaining`。

容量校验：`capacity` 小于已选人数时 409，`容量不能小于已选人数 6`。

---

## 6. 选课接口 `/api/enrollments`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/enrollments?page=1&size=10&keyword=&courseId=` | 分页 + 关键字（学号/姓名/课程编号/名称）+ 课程筛选 |
| POST | `/api/enrollments` | 办理选课 |
| DELETE | `/api/enrollments/{id}` | 退课（成绩随选课级联删除） |

选课请求体：

```json
{ "studentId": 1, "courseId": 1 }
```

业务校验：

| 场景 | 状态码 | message |
| --- | --- | --- |
| 学生/课程不存在 | 404 | `学生不存在，可能已被删除` |
| 重复选课 | 409 | `该学生已选过《程序设计基础》，不能重复选课` |
| 课程满员 | 409 | `《程序设计基础》已满员（60/60），无法选课` |

列表项返回 `studentNo / studentName / major / className / courseNo / courseName / credit / teacherName / semester`。

---

## 7. 成绩接口 `/api/scores`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/scores?page=1&size=10&keyword=&courseId=&studentId=` | 以选课记录为单位分页，未录入的成绩为 `null` |
| POST | `/api/scores` | 录入成绩 |
| PUT | `/api/scores/{id}` | 修改成绩 |
| DELETE | `/api/scores/{id}` | 删除成绩（选课记录保留，回到「待录入」） |

录入请求体：

```json
{ "enrollmentId": 27, "score": 88.5 }
```

列表项：

```json
{
  "id": 21,
  "enrollmentId": 27,
  "studentNo": "20230010",
  "studentName": "黄俊杰",
  "courseNo": "CS201",
  "courseName": "数据结构",
  "credit": 4.0,
  "score": null}
```

校验：成绩必须在 0–100（400 `成绩必须在 0-100 之间`）；`enrollment_id` 唯一，已录入再次 POST 时 409 `该选课已录入成绩，请使用修改功能`；改分数走 PUT。

---

## 8. 统计与推荐

### 8.1 首页统计 `GET /api/dashboard/statistics`

```json
{
  "studentCount": 12,
  "teacherCount": 6,
  "courseCount": 8,
  "enrollmentCount": 26,
  "scoreCount": 20,
  "averageScore": 78.5,
  "coursePopularity": [ { "courseNo": "CS101", "courseName": "程序设计基础", "enrolledCount": 6 } ],
  "scoreDistribution": [ { "range": "0-59", "count": 1 } ],
  "majorDistribution": [ { "major": "计算机科学与技术", "count": 4 } ]
}
```

`scoreDistribution` 固定 5 个区间（0-59 / 60-69 / 70-79 / 80-89 / 90-100），`coursePopularity` 按选课人数降序，供首页图表使用（图表由 A 负责渲染，数据接口已就绪）。

### 8.2 课程推荐 `GET /api/recommendations/{studentId}`

返回最多 5 条，满分 100，已排除该生已选课程：

```json
[
  {
    "courseId": 4,
    "courseNo": "CS203",
    "courseName": "计算机网络",
    "teacherName": "张浩",
    "credit": 3.0,
    "score": 55,
    "reason": "与你的专业方向匹配；选课热度排名第 3；开设班级余量充足"
  }
]
```

打分规则（`RecommendationService`）：

| 维度 | 分值 |
| --- | --- |
| 专业匹配（计算机→CS、软件→SE/CS、数据→DS/CS202、信息安全/网络→IS/CS203） | +30 |
| 选课热度排名前 3 | +25 / +20 / +15 |
| 与已选课程同一教师 | +15 |
| 余量 ≥ 30% | +10 |
| 学分 ≥ 4 | +5 |

---

## 9. 健康检查

`GET /api/test`（放行）：

```json
{ "code": 200, "message": "IntelliEdu 系统启动成功！", "data": null }
```

---

## 10. 页面与接口对应

| 页面 | 主要接口 |
| --- | --- |
| `student.html` | `/api/students`（增删改查、分页、专业筛选）、`/api/students/majors` |
| `teacher.html` | `/api/teachers`、`/api/teachers/departments` |
| `course.html` | `/api/courses`、`/api/teachers/options` |
| `enrollment.html` | `/api/enrollments`、`/api/students/options`、`/api/courses/options` |
| `score.html` | `/api/scores`、`/api/courses/options` |
| `login.html`（B 负责，当前为空壳；本地联调可用 `D:\111\登录页临时版（已从分支撤下，供B参考）.html` 临时替换，不要提交） | `/api/auth/login`、`/api/auth/logout`、`/api/auth/me` |

---

## 11. 用 curl 快速自测

```bash
# 登录并保存会话
curl -c cookie.txt -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}' \
     http://localhost:8080/IntelliEdu/api/auth/login

# 学生分页
curl -b cookie.txt "http://localhost:8080/IntelliEdu/api/students?page=1&size=10"

# 未登录访问（应返回 401）
curl -i "http://localhost:8080/IntelliEdu/api/students"
```
