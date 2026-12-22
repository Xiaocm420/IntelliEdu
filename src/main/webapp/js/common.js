/* ============================================================
   IntelliEdu 公共脚本（C · 前端业务）
   职责：Fetch 封装、登录守卫、提示、确认框、分页、表单校验
   使用方式：页面引入 <script src="js/common.js"></script>
   ============================================================ */

const App = (function () {
    const API_BASE = './api';

    /* ---------------- Fetch 封装 ---------------- */

    /**
     * 统一请求：自动带 Cookie、序列化 JSON、解析 {code,message,data}
     * 401 时跳转登录页，其它失败抛出带后端 message 的错误
     */
    async function request(path, options) {
        const config = Object.assign({ method: 'GET', credentials: 'same-origin', headers: {} }, options || {});

        if (config.body !== undefined && config.body !== null && typeof config.body !== 'string') {
            config.body = JSON.stringify(config.body);
        }
        if (config.body) {
            config.headers['Content-Type'] = 'application/json;charset=UTF-8';
        }

        let response;
        try {
            response = await fetch(API_BASE + path, config);
        } catch (networkError) {
            throw new Error('无法连接服务器，请确认 Tomcat 已启动并访问 8080 端口');
        }

        if (response.status === 401) {
            window.location.href = 'login.html';
            throw new Error('登录状态已失效，正在跳转登录页');
        }

        const text = await response.text();
        let payload = null;
        if (text) {
            try {
                payload = JSON.parse(text);
            } catch (parseError) {
                throw new Error('服务器返回内容无法解析，请查看 Tomcat 日志');
            }
        }

        if (!response.ok || (payload && payload.code !== 200)) {
            const message = (payload && payload.message) || ('请求失败：HTTP ' + response.status);
            throw new Error(message);
        }
        return payload ? payload.data : null;
    }

    const get = (path) => request(path);
    const post = (path, body) => request(path, { method: 'POST', body: body });
    const put = (path, body) => request(path, { method: 'PUT', body: body });
    const del = (path) => request(path, { method: 'DELETE' });

    /* ---------------- 提示消息 ---------------- */

    function toast(message, type) {
        let area = document.querySelector('.toast-area');
        if (!area) {
            area = document.createElement('div');
            area.className = 'toast-area';
            document.body.appendChild(area);
        }
        const item = document.createElement('div');
        item.className = 'toast' + (type ? ' ' + type : '');
        item.textContent = message;
        area.appendChild(item);
        window.setTimeout(() => item.remove(), 3200);
    }

    const success = (message) => toast(message, 'success');
    const error = (message) => toast(message, 'error');

    /* ---------------- 确认框 ---------------- */

    function confirmDialog(message, confirmText) {
        return new Promise((resolve) => {
            let mask = document.querySelector('.confirm-mask');
            if (!mask) {
                mask = document.createElement('div');
                mask.className = 'confirm-mask';
                mask.innerHTML = '<div class="confirm-box"><p></p><div class="confirm-actions">'
                    + '<button type="button" class="btn btn-ghost" data-role="cancel">取消</button>'
                    + '<button type="button" class="btn btn-danger" data-role="ok">确定</button>'
                    + '</div></div>';
                document.body.appendChild(mask);
            }
            mask.querySelector('p').textContent = message;
            mask.querySelector('[data-role="ok"]').textContent = confirmText || '确定';
            mask.classList.add('show');

            function close(result) {
                mask.classList.remove('show');
                mask.querySelector('[data-role="ok"]').onclick = null;
                mask.querySelector('[data-role="cancel"]').onclick = null;
                resolve(result);
            }

            mask.querySelector('[data-role="ok"]').onclick = () => close(true);
            mask.querySelector('[data-role="cancel"]').onclick = () => close(false);
        });
    }

    /* ---------------- 分页 ---------------- */

    /**
     * 渲染分页条：共 N 条、上一页、第 x / y 页、下一页
     * onChange(page) 由页面负责重新加载数据
     */
    function renderPagination(container, result, onChange) {
        if (!container) {
            return;
        }
        const page = result.page || 1;
        const totalPages = Math.max(result.totalPages || 1, 1);

        container.innerHTML = '';
        const summary = document.createElement('span');
        summary.textContent = '共 ' + result.total + ' 条';
        container.appendChild(summary);

        const prev = document.createElement('button');
        prev.type = 'button';
        prev.textContent = '上一页';
        prev.disabled = page <= 1;
        prev.onclick = () => onChange(page - 1);
        container.appendChild(prev);

        const info = document.createElement('span');
        info.className = 'page-info';
        info.textContent = '第 ' + page + ' / ' + totalPages + ' 页';
        container.appendChild(info);

        const next = document.createElement('button');
        next.type = 'button';
        next.textContent = '下一页';
        next.disabled = page >= totalPages;
        next.onclick = () => onChange(page + 1);
        container.appendChild(next);
    }

    /* ---------------- 表单校验 ---------------- */

    /**
     * rules 示例：
     * studentNo: { label: '学号', required: true, pattern: /^[0-9A-Za-z]{4,20}$/, message: '学号需为 4-20 位字母或数字' }
     * score:     { label: '成绩', required: true, type: 'number', min: 0, max: 100 }
     */
    function validateFields(form, rules) {
        let ok = true;
        const data = {};

        Object.keys(rules).forEach((name) => {
            const rule = rules[name];
            const input = form.elements[name];
            const value = input ? String(input.value || '').trim() : '';
            let message = '';

            if (rule.required && !value) {
                message = (rule.label || name) + '不能为空';
            } else if (value && rule.pattern && !rule.pattern.test(value)) {
                message = rule.message || ((rule.label || name) + '格式不正确');
            } else if (value && rule.type === 'number') {
                const num = Number(value);
                if (Number.isNaN(num)) {
                    message = (rule.label || name) + '必须是数字';
                } else if ((rule.min !== undefined && num < rule.min) || (rule.max !== undefined && num > rule.max)) {
                    message = rule.message || ((rule.label || name) + '超出允许范围');
                }
            } else if (value && rule.maxLength && value.length > rule.maxLength) {
                message = (rule.label || name) + '不能超过 ' + rule.maxLength + ' 个字符';
            }

            if (input) {
                const field = input.closest('.field');
                if (field) {
                    field.classList.toggle('invalid', !!message);
                    const errorEl = field.querySelector('.error');
                    if (errorEl) {
                        errorEl.textContent = message;
                    }
                }
            }
            if (message) {
                ok = false;
            }
            data[name] = value;
        });

        return { ok: ok, data: data };
    }

    function clearErrors(form) {
        form.querySelectorAll('.field.invalid').forEach((field) => field.classList.remove('invalid'));
    }

    /* ---------------- 页面初始化 ---------------- */

    /** 登录守卫：页面加载时校验会话，填充当前用户，绑定退出按钮 */
    async function requireLogin() {
        try {
            const user = await get('/auth/me');
            const nameEl = document.getElementById('current-user');
            if (nameEl) {
                nameEl.textContent = (user.displayName || user.username) + '（' + roleText(user.role) + '）';
            }
            const logoutBtn = document.getElementById('logout-btn');
            if (logoutBtn) {
                logoutBtn.onclick = async () => {
                    const yes = await confirmDialog('确定退出登录吗？', '退出');
                    if (!yes) {
                        return;
                    }
                    try {
                        await post('/auth/logout');
                    } catch (e) {
                        // 会话已失效时同样跳转登录页
                    }
                    window.location.href = 'login.html';
                };
            }
            return user;
        } catch (e) {
            error(e.message);
            throw e;
        }
    }

    /** 高亮当前菜单，供五个页面统一调用 */
    function markActive(page) {
        document.querySelectorAll('.sidebar nav a').forEach((link) => {
            link.classList.toggle('active', link.dataset.page === page);
        });
        document.title = (document.body.dataset.title || '管理后台') + ' · IntelliEdu';
    }

    /* ---------------- 小工具 ---------------- */

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function roleText(role) {
        return { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[role] || role;
    }

    /** 拼接查询字符串，自动忽略空值 */
    function query(params) {
        const parts = [];
        Object.keys(params).forEach((key) => {
            const value = params[key];
            if (value !== undefined && value !== null && String(value).trim() !== '') {
                parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(value));
            }
        });
        return parts.length ? '?' + parts.join('&') : '';
    }

    /** 弹窗开关 */
    function openModal(id) {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.add('show');
        }
    }

    function closeModal(id) {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.remove('show');
        }
    }

    /** 表格空数据行 */
    function emptyRow(colspan, text) {
        return '<tr class="empty-row"><td colspan="' + colspan + '">' + escapeHtml(text || '暂无数据') + '</td></tr>';
    }

    return {
        get: get,
        post: post,
        put: put,
        del: del,
        toast: toast,
        success: success,
        error: error,
        confirm: confirmDialog,
        renderPagination: renderPagination,
        validateFields: validateFields,
        clearErrors: clearErrors,
        requireLogin: requireLogin,
        markActive: markActive,
        escapeHtml: escapeHtml,
        roleText: roleText,
        query: query,
        openModal: openModal,
        closeModal: closeModal,
        emptyRow: emptyRow
    };
})();
