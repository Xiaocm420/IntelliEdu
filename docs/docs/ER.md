# 数据库设计说明（E 部分）

数据库：`intelliedu`（MySQL 8.0，InnoDB，`utf8mb4_general_ci`）
脚本：`database/intelliedu.sql`（可重复执行，先 DROP 再建，附带演示数据与核对 SELECT）
图示：`docs/er-diagram.svg`（矢量图）、`docs/screenshots/08-er-diagram.png`（位图）

---

## 1. 六张表与关系

```
teacher 1 ──── N course            （一位教师可教多门课，course.teacher_id）
student 1 ──── N enrollment        （一名学生可多条选课）
course  1 ──── N enrollment        （一门课被多人选）
enrollment 1 ─── 1 score           （一条选课只保存一份最终成绩）
student 1 ──── 0..1 sys_user       （学生账号可选地绑定一名学生）
```

设计要点：

1. **选课表 `enrollment` 是学生与课程的多对多桥接表**，把「谁选了哪门课」独立成实体，成绩再挂在选课上——这样成绩天然对应「某学生某课程的最终成绩」，避免成绩直接挂学生+课程造成的口径不一致。
2. **不用 `student.course_id` 这类冗余字段**，选课关系只存在于 `enrollment`，符合第三范式。
3. **唯一约束放在数据库层**，不只靠代码：`student_no`、`teacher_no`、`course_no`、`username` 唯一；`(student_id, course_id)` 联合唯一防重复选课；`score.enrollment_id` 唯一保证一条选课一份成绩。
4. **CHECK 约束** `score >= 0 AND score <= 100`，与前端、后端的 0–100 校验形成三道防线。
5. 外键全部使用 InnoDB 物理外键，删除父记录前由业务层先统计子记录并返回 409，比直接抛数据库外键异常对用户更友好。

## 2. 字段说明

### 2.1 student 学生

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT UNSIGNED PK AI | 主键 |
| student_no | VARCHAR(20) UNIQUE | 学号，业务唯一标识 |
| name | VARCHAR(50) | 姓名 |
| gender | VARCHAR(4) | 男 / 女，默认男 |
| major | VARCHAR(64) | 专业（建索引，用于筛选下拉与统计） |
| class_name | VARCHAR(64) | 班级 |
| phone | VARCHAR(20) | 手机号，可空 |
| email | VARCHAR(100) | 邮箱，可空 |
| created_at | DATETIME | 默认 CURRENT_TIMESTAMP |

### 2.2 teacher 教师

`teacher_no` 唯一；`title` 职称（教授/副教授/讲师）；`department` 院系（建索引，用于院系筛选）。教师列表的「授课门数」由 `course` 聚合得到，不冗余存储。

### 2.3 course 课程

`course_no` 唯一；`credit DECIMAL(3,1)` 学分；`hours` 学时；`teacher_id` 外键；`semester` 形如 `2026-2027-1`；`capacity` 容量。列表的「已选人数 / 余量」由 `enrollment` 聚合，避免计数不一致。

### 2.4 enrollment 选课

`(student_id, course_id)` 联合唯一；`semester` 记录选课学期；`created_at` 即选课时间。成绩随选课级联（删除选课时先删成绩）。

### 2.5 score 成绩

`enrollment_id` 唯一外键；`score DECIMAL(5,1)`；`recorded_at` 录入时间。`score` 为 NULL 的行不存于本表——列表接口用 `enrollment LEFT JOIN score` 生成「待录入」行，因此「没有成绩记录」本身就是待录入状态，不需要额外状态字段。

### 2.6 sys_user 系统用户

`username` 唯一；密码只存 `SHA-256(salt + 明文)` 的 64 位十六进制哈希与 16 位盐；`role` 取值 `ADMIN / TEACHER / STUDENT`；`student_id` 仅在学生账号时非空，用于「只看自己的数据」这类扩展。

## 3. 演示数据

| 表 | 条数 | 说明 |
| --- | --- | --- |
| student | 12 | 覆盖 4 个专业（计算机/软件/数据/信安），每专业 3 人 |
| teacher | 6 | 覆盖 4 个院系，含教授/副教授/讲师 |
| course | 8 | CS101、CS201、CS202、CS203、DS301、IS301、MA101、SE201 |
| enrollment | 26 | CS101 最热（6 人），用于验证热度排序 |
| score | 20 | 6 条选课留作「待录入」，平均分 78.5 |
| sys_user | 3 | admin / teacher01 / 20230001 |

统计基线（`/api/dashboard/statistics` 实测）：学生 12、教师 6、课程 8、选课 26、成绩 20、平均分 78.5。

## 4. 统计与推荐的 SQL 落点

| 功能 | SQL 位置 |
| --- | --- |
| 学生/教师/课程计数 | `StatisticsMapper.xml` 的 `countXxx` |
| 课程热度（人数降序） | `selectCoursePopularity`：`enrollment` 按 `course_id` 分组计数，关联课程名 |
| 成绩分布 5 区间 | `selectScoreDistribution`：`CASE WHEN` 分桶后 `GROUP BY` |
| 专业分布 | `selectMajorDistribution`：`student.major` 分组计数 |
| 平均分 | `selectAverageScore`：`AVG(score)` |
| 推荐候选集 | `RecommendationService` 用课程 + 热度 + 学生已选课程在内存打分（+30/+25/+20/+15/+10/+5，满分 100） |

## 5. 索引与性能

- `student.major`、`course.teacher_id`、`enrollment.course_id` 建普通索引，覆盖筛选与关联查询。
- 列表分页统一 `LIMIT #{offset}, #{size}` + 单独 `COUNT(*)`，当前数据量下均为毫秒级。
- 数据源用 HikariCP（maximumPoolSize=10），事务通过 `@Transactional` 声明式管理，写操作失败整体回滚。
