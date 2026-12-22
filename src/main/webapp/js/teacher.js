/* ============================================================
   教师管理页面逻辑（C · 前端业务）
   对应接口：GET/POST /api/teachers、GET/PUT/DELETE /api/teachers/{id}
   ============================================================ */

(function () {
    const el = {
        tbody: document.getElementById('table-body'),
        pagination: document.getElementById('pagination'),
        keyword: document.getElementById('keyword'),
        departmentFilter: document.getElementById('department-filter'),
        departmentList: document.getElementById('department-list'),
        form: document.getElementById('teacher-form'),
        modalTitle: document.getElementById('modal-title'),
        saveBtn: document.getElementById('save-btn')
    };

    const state = { page: 1, size: 10, keyword: '', department: '' };

    const rules = {
        teacherNo: {
            label: '教师编号', required: true, maxLength: 20,
            pattern: /^[0-9A-Za-z]{3,20}$/,
            message: '教师编号需为 3-20 位字母或数字'
        },
        name: { label: '姓名', required: true, maxLength: 50 },
        title: { label: '职称', required: true },
        department: { label: '所属院系', required: true, maxLength: 64 },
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

    async function loadDepartments() {
        try {
            const departments = await App.get('/teachers/departments');
            el.departmentFilter.innerHTML = '<option value="">全部院系</option>'
                + (departments || []).map((d) => '<option value="' + App.escapeHtml(d) + '">' + App.escapeHtml(d) + '</option>').join('');
            if (el.departmentList) {
                el.departmentList.innerHTML = (departments || []).map((d) => '<option value="' + App.escapeHtml(d) + '"></option>').join('');
            }
        } catch (e) {
            App.error(e.message);
        }
    }

    async function load() {
        el.tbody.innerHTML = '<tr class="empty-row"><td colspan="7">正在加载…</td></tr>';
        try {
            const result = await App.get('/teachers' + App.query({
                page: state.page,
                size: state.size,
                keyword: state.keyword,
                department: state.department
            }));

            if (!result.list || result.list.length === 0) {
                el.tbody.innerHTML = App.emptyRow(7, '没有符合条件的教师');
            } else {
                el.tbody.innerHTML = result.list.map((t) => {
                    const contact = [t.phone, t.email].filter(Boolean).map(App.escapeHtml).join('<br>') || '<span class="muted">—</span>';
                    const count = t.courseCount ? '<span class="tag">' + t.courseCount + ' 门</span>' : '<span class="tag tag-muted">未排课</span>';
                    return '<tr>'
                        + '<td>' + App.escapeHtml(t.teacherNo) + '</td>'
                        + '<td>' + App.escapeHtml(t.name) + '</td>'
                        + '<td>' + App.escapeHtml(t.title) + '</td>'
                        + '<td>' + App.escapeHtml(t.department) + '</td>'
                        + '<td class="wrap">' + contact + '</td>'
                        + '<td>' + count + '</td>'
                        + '<td class="actions">'
                        + '<button type="button" class="btn btn-ghost btn-sm" data-action="edit" data-id="' + t.id + '">编辑</button>'
                        + '<button type="button" class="btn btn-danger btn-sm" data-action="delete" data-id="' + t.id + '" data-name="' + App.escapeHtml(t.name) + '" data-no="' + App.escapeHtml(t.teacherNo) + '">删除</button>'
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
        el.form.elements.title.value = '讲师';
        App.clearErrors(el.form);
        el.modalTitle.textContent = '新增教师';
        App.openModal('teacher-modal');
        el.form.elements.teacherNo.focus();
    }

    async function openEdit(id) {
        try {
            const teacher = await App.get('/teachers/' + id);
            App.clearErrors(el.form);
            el.form.elements.id.value = teacher.id;
            el.form.elements.teacherNo.value = teacher.teacherNo || '';
            el.form.elements.name.value = teacher.name || '';
            el.form.elements.title.value = teacher.title || '讲师';
            el.form.elements.department.value = teacher.department || '';
            el.form.elements.phone.value = teacher.phone || '';
            el.form.elements.email.value = teacher.email || '';
            el.modalTitle.textContent = '编辑教师 · ' + teacher.name;
            App.openModal('teacher-modal');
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
            teacherNo: check.data.teacherNo,
            name: check.data.name,
            title: check.data.title,
            department: check.data.department,
            phone: check.data.phone,
            email: check.data.email
        };

        el.saveBtn.disabled = true;
        try {
            if (id) {
                await App.put('/teachers/' + id, payload);
                App.success('教师信息已保存');
            } else {
                await App.post('/teachers', payload);
                App.success('新增教师成功');
                state.page = 1;
            }
            App.closeModal('teacher-modal');
            await loadDepartments();
            await load();
        } catch (e) {
            App.error(e.message);
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function remove(id, name, teacherNo) {
        const yes = await App.confirm('确定删除教师「' + name + '（' + teacherNo + '）」吗？', '删除');
        if (!yes) {
            return;
        }
        try {
            await App.del('/teachers/' + id);
            App.success('已删除教师');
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
            state.department = el.departmentFilter.value;
            state.page = 1;
            load();
        };

        el.keyword.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                document.getElementById('search-btn').click();
            }
        });

        el.departmentFilter.onchange = () => {
            state.department = el.departmentFilter.value;
            state.page = 1;
            load();
        };

        document.getElementById('reset-btn').onclick = () => {
            el.keyword.value = '';
            el.departmentFilter.value = '';
            state.keyword = '';
            state.department = '';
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
                remove(button.dataset.id, button.dataset.name, button.dataset.no);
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
        App.markActive('teacher');
        bind();
        try {
            await App.requireLogin();
        } catch (e) {
            return;
        }
        await loadDepartments();
        await load();
    }

    init();
})();
