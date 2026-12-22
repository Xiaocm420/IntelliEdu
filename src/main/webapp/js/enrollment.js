/* ============================================================
   选课管理页面逻辑（C · 前端业务）
   对应接口：GET/POST /api/enrollments、DELETE /api/enrollments/{id}
   依赖：GET /api/students/options、GET /api/courses
   ============================================================ */

(function () {
    const el = {
        tbody: document.getElementById('table-body'),
        pagination: document.getElementById('pagination'),
        keyword: document.getElementById('keyword'),
        courseFilter: document.getElementById('course-filter'),
        form: document.getElementById('enrollment-form'),
        saveBtn: document.getElementById('save-btn'),
        studentSelect: document.querySelector('#enrollment-form select[name="studentId"]'),
        courseSelect: document.querySelector('#enrollment-form select[name="courseId"]'),
        courseHint: document.getElementById('course-hint')
    };

    const state = { page: 1, size: 10, keyword: '', courseId: '' };
    let courses = [];

    const rules = {
        studentId: { label: '学生', required: true },
        courseId: { label: '课程', required: true }
    };

    async function loadOptions() {
        try {
            const [students, coursePage] = await Promise.all([
                App.get('/students/options'),
                App.get('/courses?page=1&size=200')
            ]);

            courses = coursePage.list || [];

            el.studentSelect.innerHTML = '<option value="">请选择学生</option>'
                + (students || []).map((s) => '<option value="' + s.id + '">'
                    + App.escapeHtml(s.studentNo + ' · ' + s.name + '（' + s.className + '）') + '</option>').join('');

            const courseOptions = courses.map((c) => '<option value="' + c.id + '">'
                + App.escapeHtml(c.courseNo + ' · ' + c.name + '（余 ' + (c.remaining === null ? '—' : c.remaining) + '）')
                + '</option>').join('');

            el.courseFilter.innerHTML = '<option value="">全部课程</option>' + courseOptions;
            el.courseSelect.innerHTML = '<option value="">请选择课程</option>' + courseOptions;
        } catch (e) {
            App.error(e.message);
        }
    }

    async function load() {
        el.tbody.innerHTML = '<tr class="empty-row"><td colspan="8">正在加载…</td></tr>';
        try {
            const result = await App.get('/enrollments' + App.query({
                page: state.page,
                size: state.size,
                keyword: state.keyword,
                courseId: state.courseId
            }));

            if (!result.list || result.list.length === 0) {
                el.tbody.innerHTML = App.emptyRow(8, '暂无选课记录，可点击「办理选课」新增');
            } else {
                el.tbody.innerHTML = result.list.map((e) => {
                    return '<tr>'
                        + '<td>' + App.escapeHtml(e.studentNo) + '</td>'
                        + '<td>' + App.escapeHtml(e.studentName) + '</td>'
                        + '<td class="wrap">' + App.escapeHtml(e.major) + '<br><span class="muted">' + App.escapeHtml(e.className) + '</span></td>'
                        + '<td>' + App.escapeHtml(e.courseNo) + '</td>'
                        + '<td>' + App.escapeHtml(e.courseName) + '</td>'
                        + '<td>' + App.escapeHtml(e.credit) + '</td>'
                        + '<td>' + App.escapeHtml(e.teacherName) + '</td>'
                        + '<td class="actions">'
                        + '<button type="button" class="btn btn-danger btn-sm" data-action="delete" data-id="' + e.id
                        + '" data-name="' + App.escapeHtml(e.studentName) + '" data-course="' + App.escapeHtml(e.courseName) + '">退课</button>'
                        + '</td>'
                        + '</tr>';
                }).join('');
            }

            App.renderPagination(el.pagination, result, (page) => {
                state.page = page;
                load();
            });
        } catch (e) {
            el.tbody.innerHTML = App.emptyRow(8, e.message);
            App.error(e.message);
        }
    }

    function openCreate() {
        el.form.reset();
        App.clearErrors(el.form);
        el.courseHint.textContent = '';
        App.openModal('enrollment-modal');
    }

    function updateCourseHint() {
        const course = courses.find((c) => String(c.id) === el.courseSelect.value);
        if (!course) {
            el.courseHint.textContent = '';
            return;
        }
        el.courseHint.textContent = '已选 ' + (course.enrolledCount || 0) + ' / ' + course.capacity
            + ' 人，剩余 ' + (course.remaining === null ? '—' : course.remaining) + ' 个名额';
    }

    async function save() {
        const check = App.validateFields(el.form, rules);
        if (!check.ok) {
            return;
        }

        el.saveBtn.disabled = true;
        try {
            await App.post('/enrollments', {
                studentId: Number(check.data.studentId),
                courseId: Number(check.data.courseId)
            });
            App.success('选课成功');
            App.closeModal('enrollment-modal');
            await loadOptions();
            await load();
        } catch (e) {
            App.error(e.message);
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function remove(id, studentName, courseName) {
        const yes = await App.confirm('确定为学生「' + studentName + '」退选《' + courseName + '》吗？该课程已录入的成绩会一并删除。', '退课');
        if (!yes) {
            return;
        }
        try {
            await App.del('/enrollments/' + id);
            App.success('退课成功');
            if (state.page > 1) {
                state.page -= 1;
            }
            await loadOptions();
            await load();
        } catch (e) {
            App.error(e.message);
        }
    }

    function bind() {
        document.getElementById('search-btn').onclick = () => {
            state.keyword = el.keyword.value.trim();
            state.courseId = el.courseFilter.value;
            state.page = 1;
            load();
        };

        el.keyword.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                document.getElementById('search-btn').click();
            }
        });

        el.courseFilter.onchange = () => {
            state.courseId = el.courseFilter.value;
            state.page = 1;
            load();
        };

        document.getElementById('reset-btn').onclick = () => {
            el.keyword.value = '';
            el.courseFilter.value = '';
            state.keyword = '';
            state.courseId = '';
            state.page = 1;
            load();
        };

        document.getElementById('add-btn').onclick = openCreate;
        el.saveBtn.onclick = save;
        el.courseSelect.onchange = updateCourseHint;

        el.tbody.addEventListener('click', (event) => {
            const button = event.target.closest('button[data-action="delete"]');
            if (button) {
                remove(button.dataset.id, button.dataset.name, button.dataset.course);
            }
        });

        document.querySelectorAll('[data-close]').forEach((button) => {
            button.onclick = () => App.closeModal(button.dataset.close);
        });

        document.querySelectorAll('.modal-mask').forEach((mask) => {
            mask.addEventListener('click', (event) => {
                if (event.target === mask) {
                    mask.classList.remove('show');
                }
            });
        });
    }

    async function init() {
        App.markActive('enrollment');
        bind();
        try {
            await App.requireLogin();
        } catch (e) {
            return;
        }
        await loadOptions();
        await load();
    }

    init();
})();
