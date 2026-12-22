/* ============================================================
   学生管理页面逻辑（C · 前端业务）
   对应接口：GET/POST /api/students、GET/PUT/DELETE /api/students/{id}
   ============================================================ */

(function () {
    const el = {
        tbody: document.getElementById('table-body'),
        pagination: document.getElementById('pagination'),
        keyword: document.getElementById('keyword'),
        majorFilter: document.getElementById('major-filter'),
        majorList: document.getElementById('major-list'),
        modal: document.getElementById('student-modal'),
        modalTitle: document.getElementById('modal-title'),
        form: document.getElementById('student-form'),
        saveBtn: document.getElementById('save-btn')
    };

    const state = { page: 1, size: 10, keyword: '', major: '' };

    const rules = {
        studentNo: {
            label: '学号', required: true, maxLength: 20,
            pattern: /^[0-9A-Za-z]{4,20}$/,
            message: '学号需为 4-20 位字母或数字'
        },
        name: { label: '姓名', required: true, maxLength: 50 },
        gender: { label: '性别' },
        major: { label: '专业', required: true, maxLength: 64 },
        className: { label: '班级', required: true, maxLength: 64 },
        phone: {
            label: '手机号',
            pattern: /^1[3-9]\d{9}$/,
            message: '手机号应为 11 位，且以 1 开头'
        },
        email: {
            label: '邮箱',
            pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
            message: '邮箱格式不正确，例如 name@example.edu'
        }
    };

    async function loadMajors() {
        try {
            const majors = await App.get('/students/majors');
            el.majorFilter.innerHTML = '<option value="">全部专业</option>'
                + (majors || []).map((m) => '<option value="' + App.escapeHtml(m) + '">' + App.escapeHtml(m) + '</option>').join('');
            if (el.majorList) {
                el.majorList.innerHTML = (majors || []).map((m) => '<option value="' + App.escapeHtml(m) + '"></option>').join('');
            }
        } catch (e) {
            App.error(e.message);
        }
    }

    async function load() {
        el.tbody.innerHTML = '<tr class="empty-row"><td colspan="7">正在加载…</td></tr>';
        try {
            const result = await App.get('/students' + App.query({
                page: state.page,
                size: state.size,
                keyword: state.keyword,
                major: state.major
            }));

            if (!result.list || result.list.length === 0) {
                el.tbody.innerHTML = App.emptyRow(7, '没有符合条件的学生，可尝试清空搜索条件或新增学生');
            } else {
                el.tbody.innerHTML = result.list.map((s) => {
                    const contact = [s.phone, s.email].filter(Boolean).map(App.escapeHtml).join('<br>') || '<span class="muted">—</span>';
                    return '<tr>'
                        + '<td>' + App.escapeHtml(s.studentNo) + '</td>'
                        + '<td>' + App.escapeHtml(s.name) + '</td>'
                        + '<td>' + App.escapeHtml(s.gender) + '</td>'
                        + '<td class="wrap">' + App.escapeHtml(s.major) + '</td>'
                        + '<td>' + App.escapeHtml(s.className) + '</td>'
                        + '<td class="wrap">' + contact + '</td>'
                        + '<td class="actions">'
                        + '<button type="button" class="btn btn-ghost btn-sm" data-action="edit" data-id="' + s.id + '">编辑</button>'
                        + '<button type="button" class="btn btn-danger btn-sm" data-action="delete" data-id="' + s.id + '" data-name="' + App.escapeHtml(s.name) + '" data-no="' + App.escapeHtml(s.studentNo) + '">删除</button>'
                        + '</td>'
                        + '</tr>';
                }).join('');
            }

            App.renderPagination(el.pagination, result, (page) => {
                state.page = page;
                load();
            });
        } catch (e) {
            el.tbody.innerHTML = App.emptyRow(7, e.message);
            App.error(e.message);
        }
    }

    function openCreate() {
        el.form.reset();
        el.form.elements.id.value = '';
        App.clearErrors(el.form);
        el.modalTitle.textContent = '新增学生';
        App.openModal('student-modal');
        el.form.elements.studentNo.focus();
    }

    async function openEdit(id) {
        try {
            const student = await App.get('/students/' + id);
            App.clearErrors(el.form);
            el.form.elements.id.value = student.id;
            el.form.elements.studentNo.value = student.studentNo || '';
            el.form.elements.name.value = student.name || '';
            el.form.elements.gender.value = student.gender || '男';
            el.form.elements.major.value = student.major || '';
            el.form.elements.className.value = student.className || '';
            el.form.elements.phone.value = student.phone || '';
            el.form.elements.email.value = student.email || '';
            el.modalTitle.textContent = '编辑学生 · ' + student.studentNo;
            App.openModal('student-modal');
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
            studentNo: check.data.studentNo,
            name: check.data.name,
            gender: check.data.gender,
            major: check.data.major,
            className: check.data.className,
            phone: check.data.phone,
            email: check.data.email
        };

        el.saveBtn.disabled = true;
        try {
            if (id) {
                await App.put('/students/' + id, payload);
                App.success('学生信息已保存');
            } else {
                await App.post('/students', payload);
                App.success('新增学生成功');
                state.page = 1;
            }
            App.closeModal('student-modal');
            await loadMajors();
            await load();
        } catch (e) {
            App.error(e.message);
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function remove(id, name, studentNo) {
        const yes = await App.confirm('确定删除学生「' + name + '（' + studentNo + '）」吗？删除后该学生的选课与成绩也会一并删除。', '删除');
        if (!yes) {
            return;
        }
        try {
            await App.del('/students/' + id);
            App.success('已删除学生');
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
            state.major = el.majorFilter.value;
            state.page = 1;
            load();
        };

        el.keyword.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                document.getElementById('search-btn').click();
            }
        });

        el.majorFilter.onchange = () => {
            state.major = el.majorFilter.value;
            state.page = 1;
            load();
        };

        document.getElementById('reset-btn').onclick = () => {
            el.keyword.value = '';
            el.majorFilter.value = '';
            state.keyword = '';
            state.major = '';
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
            const id = button.dataset.id;
            if (button.dataset.action === 'edit') {
                openEdit(id);
            } else if (button.dataset.action === 'delete') {
                remove(id, button.dataset.name, button.dataset.no);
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
        App.markActive('student');
        bind();
        try {
            await App.requireLogin();
        } catch (e) {
            return;
        }
        await loadMajors();
        await load();
    }

    init();
})();
