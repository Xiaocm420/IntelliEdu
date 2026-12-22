/* ============================================================
   成绩管理页面逻辑（C · 前端业务）
   对应接口：GET/POST /api/scores、PUT/DELETE /api/scores/{id}
   列表以选课记录为主，未录入成绩的记录 score 为 null
   ============================================================ */

(function () {
    const el = {
        tbody: document.getElementById('table-body'),
        pagination: document.getElementById('pagination'),
        keyword: document.getElementById('keyword'),
        courseFilter: document.getElementById('course-filter'),
        summary: document.getElementById('summary'),
        form: document.getElementById('score-form'),
        modalTitle: document.getElementById('modal-title'),
        saveBtn: document.getElementById('save-btn')
    };

    const state = { page: 1, size: 10, keyword: '', courseId: '' };

    const rules = {
        score: {
            label: '成绩', required: true, type: 'number', min: 0, max: 100,
            message: '成绩需为 0 - 100 之间的数字'
        }
    };

    async function loadCourses() {
        try {
            const page = await App.get('/courses?page=1&size=200');
            const list = page.list || [];
            el.courseFilter.innerHTML = '<option value="">全部课程</option>'
                + list.map((c) => '<option value="' + c.id + '">'
                    + App.escapeHtml(c.courseNo + ' · ' + c.name) + '</option>').join('');
        } catch (e) {
            App.error(e.message);
        }
    }

    function scoreTag(score) {
        if (score === null || score === undefined) {
            return '<span class="tag tag-warning">待录入</span>';
        }
        const value = Number(score);
        let cls = 'tag-success';
        if (value < 60) {
            cls = 'tag-warning';
        }
        return '<span class="tag ' + cls + '">已录入</span>';
    }

    async function load() {
        el.tbody.innerHTML = '<tr class="empty-row"><td colspan="8">正在加载…</td></tr>';
        try {
            const result = await App.get('/scores' + App.query({
                page: state.page,
                size: state.size,
                keyword: state.keyword,
                courseId: state.courseId
            }));

            if (!result.list || result.list.length === 0) {
                el.tbody.innerHTML = App.emptyRow(8, '暂无选课记录，请先在选课管理中为学生选课');
            } else {
                el.tbody.innerHTML = result.list.map((s) => {
                    const hasScore = s.id !== null && s.id !== undefined;
                    const scoreText = hasScore ? App.escapeHtml(s.score) : '<span class="muted">—</span>';
                    const action = hasScore
                        ? '<button type="button" class="btn btn-ghost btn-sm" data-action="edit" data-enrollment="' + s.enrollmentId
                          + '" data-score-id="' + s.id + '" data-score="' + App.escapeHtml(s.score)
                          + '" data-target="' + App.escapeHtml(s.studentNo + ' ' + s.studentName + ' · ' + s.courseName) + '">修改</button>'
                          + '<button type="button" class="btn btn-danger btn-sm" data-action="delete" data-score-id="' + s.id
                          + '" data-target="' + App.escapeHtml(s.studentName + ' · ' + s.courseName) + '">删除</button>'
                        : '<button type="button" class="btn btn-primary btn-sm" data-action="edit" data-enrollment="' + s.enrollmentId
                          + '" data-score-id="" data-score="" data-target="' + App.escapeHtml(s.studentNo + ' ' + s.studentName + ' · ' + s.courseName) + '">录入</button>';
                    return '<tr>'
                        + '<td>' + App.escapeHtml(s.studentNo) + '</td>'
                        + '<td>' + App.escapeHtml(s.studentName) + '</td>'
                        + '<td>' + App.escapeHtml(s.courseNo) + '</td>'
                        + '<td>' + App.escapeHtml(s.courseName) + '</td>'
                        + '<td>' + App.escapeHtml(s.credit) + '</td>'
                        + '<td>' + (hasScore ? '<strong>' + scoreText + '</strong>' : scoreText) + '</td>'
                        + '<td>' + scoreTag(s.score) + '</td>'
                        + '<td class="actions">' + action + '</td>'
                        + '</tr>';
                }).join('');
            }

            el.summary.textContent = '本页 ' + (result.list ? result.list.length : 0) + ' 条，共 ' + result.total + ' 条选课记录';
            App.renderPagination(el.pagination, result, (page) => {
                state.page = page;
                load();
            });
        } catch (e) {
            el.tbody.innerHTML = App.emptyRow(8, e.message);
            App.error(e.message);
        }
    }

    function openForm(enrollmentId, scoreId, score, target) {
        App.clearErrors(el.form);
        el.form.elements.enrollmentId.value = enrollmentId || '';
        el.form.elements.scoreId.value = scoreId || '';
        el.form.elements.target.value = target || '';
        el.form.elements.score.value = score || '';
        el.modalTitle.textContent = scoreId ? '修改成绩' : '录入成绩';
        App.openModal('score-modal');
        el.form.elements.score.focus();
        el.form.elements.score.select();
    }

    async function save() {
        const check = App.validateFields(el.form, rules);
        if (!check.ok) {
            return;
        }

        const scoreId = el.form.elements.scoreId.value;
        const enrollmentId = el.form.elements.enrollmentId.value;
        const value = Number(check.data.score);

        el.saveBtn.disabled = true;
        try {
            if (scoreId) {
                await App.put('/scores/' + scoreId, { score: value });
                App.success('成绩已修改');
            } else {
                await App.post('/scores', { enrollmentId: Number(enrollmentId), score: value });
                App.success('成绩录入成功');
            }
            App.closeModal('score-modal');
            await load();
        } catch (e) {
            App.error(e.message);
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function remove(scoreId, target) {
        const yes = await App.confirm('确定删除「' + target + '」的成绩吗？删除后可重新录入。', '删除');
        if (!yes) {
            return;
        }
        try {
            await App.del('/scores/' + scoreId);
            App.success('成绩已删除');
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

        el.saveBtn.onclick = save;

        el.tbody.addEventListener('click', (event) => {
            const button = event.target.closest('button[data-action]');
            if (!button) {
                return;
            }
            if (button.dataset.action === 'edit') {
                openForm(button.dataset.enrollment, button.dataset.scoreId, button.dataset.score, button.dataset.target);
            } else if (button.dataset.action === 'delete') {
                remove(button.dataset.scoreId, button.dataset.target);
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
        App.markActive('score');
        bind();
        try {
            await App.requireLogin();
        } catch (e) {
            return;
        }
        await loadCourses();
        await load();
    }

    init();
})();
