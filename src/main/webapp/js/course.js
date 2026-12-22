/* ============================================================
   课程管理页面逻辑（C · 前端业务）
   对应接口：GET/POST /api/courses、GET/PUT/DELETE /api/courses/{id}
   教师下拉：GET /api/teachers/options
   ============================================================ */

(function () {
    const el = {
        tbody: document.getElementById('table-body'),
        pagination: document.getElementById('pagination'),
        keyword: document.getElementById('keyword'),
        teacherFilter: document.getElementById('teacher-filter'),
        semesterFilter: document.getElementById('semester-filter'),
        form: document.getElementById('course-form'),
        modalTitle: document.getElementById('modal-title'),
        saveBtn: document.getElementById('save-btn'),
        teacherSelect: document.querySelector('#course-form select[name="teacherId"]')
    };

    const state = { page: 1, size: 10, keyword: '', teacherId: '', semester: '' };

    const rules = {
        courseNo: {
            label: '课程编号', required: true, maxLength: 20,
            pattern: /^[0-9A-Za-z-]{2,20}$/,
            message: '课程编号需为 2-20 位字母、数字或短横线'
        },
        name: { label: '课程名称', required: true, maxLength: 80 },
        credit: {
            label: '学分', required: true, type: 'number', min: 0.5, max: 20,
            message: '学分需在 0.5 - 20 之间'
        },
        hours: {
            label: '学时', required: true, type: 'number', min: 1, max: 300,
            message: '学时为 1 - 300 的整数'
        },
        teacherId: { label: '授课教师', required: true },
        semester: {
            label: '开课学期', required: true, maxLength: 20,
            pattern: /^\d{4}-\d{4}-[12]$/,
            message: '学期格式应为 2026-2027-1'
        },
        capacity: {
            label: '课程容量', required: true, type: 'number', min: 1, max: 500,
            message: '容量为 1 - 500 的整数'
        },
        description: { label: '课程简介', maxLength: 255 }
    };

    async function loadTeachers() {
        try {
            const teachers = await App.get('/teachers/options');
            el.teacherFilter.innerHTML = '<option value="">全部教师</option>'
                + (teachers || []).map((t) => '<option value="' + t.id + '">'
                    + App.escapeHtml(t.name + '（' + t.teacherNo + '）') + '</option>').join('');
            el.teacherSelect.innerHTML = '<option value="">请选择教师</option>'
                + (teachers || []).map((t) => '<option value="' + t.id + '">'
                    + App.escapeHtml(t.name + ' · ' + t.department) + '</option>').join('');
        } catch (e) {
            App.error(e.message);
        }
    }

    async function load() {
        el.tbody.innerHTML = '<tr class="empty-row"><td colspan="8">正在加载…</td></tr>';
        try {
            const result = await App.get('/courses' + App.query({
                page: state.page,
                size: state.size,
                keyword: state.keyword,
                teacherId: state.teacherId,
                semester: state.semester
            }));

            if (!result.list || result.list.length === 0) {
                el.tbody.innerHTML = App.emptyRow(8, '没有符合条件的课程');
            } else {
                el.tbody.innerHTML = result.list.map((c) => {
                    const used = c.enrolledCount || 0;
                    const full = c.remaining !== null && c.remaining <= 0;
                    const ratioTag = full
                        ? '<span class="tag tag-warning">已满 ' + used + ' / ' + c.capacity + '</span>'
                        : '<span class="tag tag-success">' + used + ' / ' + c.capacity + '</span>';
                    return '<tr>'
                        + '<td>' + App.escapeHtml(c.courseNo) + '</td>'
                        + '<td>' + App.escapeHtml(c.name) + '</td>'
                        + '<td>' + App.escapeHtml(c.credit) + '</td>'
                        + '<td>' + App.escapeHtml(c.hours) + '</td>'
                        + '<td>' + App.escapeHtml(c.teacherName) + '</td>'
                        + '<td>' + App.escapeHtml(c.semester) + '</td>'
                        + '<td>' + ratioTag + '</td>'
                        + '<td class="actions">'
                        + '<button type="button" class="btn btn-ghost btn-sm" data-action="edit" data-id="' + c.id + '">编辑</button>'
                        + '<button type="button" class="btn btn-danger btn-sm" data-action="delete" data-id="' + c.id + '" data-name="' + App.escapeHtml(c.name) + '">删除</button>'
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
        el.form.elements.id.value = '';
        el.form.elements.semester.value = '2026-2027-1';
        App.clearErrors(el.form);
        el.modalTitle.textContent = '新增课程';
        App.openModal('course-modal');
        el.form.elements.courseNo.focus();
    }

    async function openEdit(id) {
        try {
            const course = await App.get('/courses/' + id);
            App.clearErrors(el.form);
            el.form.elements.id.value = course.id;
            el.form.elements.courseNo.value = course.courseNo || '';
            el.form.elements.name.value = course.name || '';
            el.form.elements.credit.value = course.credit;
            el.form.elements.hours.value = course.hours;
            el.form.elements.teacherId.value = course.teacherId || '';
            el.form.elements.semester.value = course.semester || '';
            el.form.elements.capacity.value = course.capacity;
            el.form.elements.description.value = course.description || '';
            el.modalTitle.textContent = '编辑课程 · ' + course.name;
            App.openModal('course-modal');
        } catch (e) {
            App.error(e.message);
        }
    }

    async function save() {
        const check = App.validateFields(el.form, rules);
        if (!check.ok) {
            return;
        }

        const id = check.data.id;
        const payload = {
            courseNo: check.data.courseNo,
            name: check.data.name,
            credit: Number(check.data.credit),
            hours: Number(check.data.hours),
            teacherId: Number(check.data.teacherId),
            semester: check.data.semester,
            capacity: Number(check.data.capacity),
            description: check.data.description
        };

        el.saveBtn.disabled = true;
        try {
            if (id) {
                await App.put('/courses/' + id, payload);
                App.success('课程信息已保存');
            } else {
                await App.post('/courses', payload);
                App.success('新增课程成功');
                state.page = 1;
            }
            App.closeModal('course-modal');
            await load();
        } catch (e) {
            App.error(e.message);
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function remove(id, name) {
        const yes = await App.confirm('确定删除课程「' + name + '」吗？已有选课记录的课程不能删除。', '删除');
        if (!yes) {
            return;
        }
        try {
            await App.del('/courses/' + id);
            App.success('已删除课程');
            if (state.page > 1) {
                state.page -= 1;
            }
            await load();
        } catch (e) {
            App.error(e.message);
        }
    }

    function bind() {
        document.getElementById('search-btn').onclick = () => {
            state.keyword = el.keyword.value.trim();
            state.teacherId = el.teacherFilter.value;
            state.semester = el.semesterFilter.value.trim();
            state.page = 1;
            load();
        };

        [el.keyword, el.semesterFilter].forEach((input) => {
            input.addEventListener('keydown', (event) => {
                if (event.key === 'Enter') {
                    document.getElementById('search-btn').click();
                }
            });
        });

        el.teacherFilter.onchange = () => {
            state.teacherId = el.teacherFilter.value;
            state.page = 1;
            load();
        };

        document.getElementById('reset-btn').onclick = () => {
            el.keyword.value = '';
            el.teacherFilter.value = '';
            el.semesterFilter.value = '';
            state.keyword = '';
            state.teacherId = '';
            state.semester = '';
            state.page = 1;
            load();
        };

        document.getElementById('add-btn').onclick = openCreate;
        el.saveBtn.onclick = save;

        el.tbody.addEventListener('click', (event) => {
            const button = event.target.closest('button[data-action]');
            if (!button) {
                return;
            }
            if (button.dataset.action === 'edit') {
                openEdit(button.dataset.id);
            } else if (button.dataset.action === 'delete') {
                remove(button.dataset.id, button.dataset.name);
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
        App.markActive('course');
        bind();
        try {
            await App.requireLogin();
        } catch (e) {
            return;
        }
        await loadTeachers();
        await load();
    }

    init();
})();
