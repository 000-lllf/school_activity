// profile.js - 简化版本

// 切换密码可见性
function togglePassword(inputId) {
    const input = document.getElementById(inputId);
    if (!input) return;

    const icon = input.parentElement.querySelector('.fa-eye, .fa-eye-slash');
    if (!icon) return;

    if (input.type === 'password') {
        input.type = 'text';
        icon.classList.remove('fa-eye');
        icon.classList.add('fa-eye-slash');
    } else {
        input.type = 'password';
        icon.classList.remove('fa-eye-slash');
        icon.classList.add('fa-eye');
    }
}

// 发送邮箱验证码
async function sendEmailCode() {
    const sendBtn = document.getElementById('sendCodeBtn');
    const statusDiv = document.getElementById('emailCodeStatus');

    // 获取用户邮箱
    const userEmail = document.getElementById('emailInput').value;

    if (!userEmail || userEmail === '未设置') {
        showStatus(statusDiv, '请先设置邮箱地址', 'danger');
        return;
    }

    // 禁用发送按钮
    sendBtn.disabled = true;
    sendBtn.innerHTML = '发送中...';
    showStatus(statusDiv, '正在发送验证码...', 'info');

    try {
        const response = await fetch('/profile/send-email-code', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({ email: userEmail })
        });

        const result = await response.text();

        if (result === 'success') {
            showStatus(statusDiv, '验证码已发送到您的邮箱', 'success');
            startCountdown(sendBtn, 60);
        } else {
            showStatus(statusDiv, '发送失败: ' + result, 'danger');
            sendBtn.disabled = false;
            sendBtn.innerHTML = '发送验证码';
        }
    } catch (error) {
        console.error('发送验证码失败:', error);
        showStatus(statusDiv, '网络错误，请稍后重试', 'danger');
        sendBtn.disabled = false;
        sendBtn.innerHTML = '发送验证码';
    }
}

// 验证邮箱验证码
async function verifyEmailCode() {
    const code = document.getElementById('emailCode').value.trim();
    const statusDiv = document.getElementById('codeVerifyStatus');

    // 获取用户邮箱
    const userEmail = document.getElementById('emailInput').value;

    if (!userEmail || userEmail === '未设置') {
        showStatus(statusDiv, '请先设置邮箱地址', 'danger');
        return;
    }

    if (!code) {
        showStatus(statusDiv, '请输入验证码', 'danger');
        return;
    }

    if (code.length !== 6) {
        showStatus(statusDiv, '验证码应为6位数字', 'danger');
        return;
    }

    showStatus(statusDiv, '正在验证...', 'info');

    try {
        const response = await fetch('/profile/verify-email-code', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                email: userEmail,
                code: code
            })
        });

        const result = await response.text();
        const isValid = result === 'true';

        if (isValid) {
            showStatus(statusDiv, '验证码验证成功', 'success');
            document.getElementById('emailCode').classList.add('is-valid');
            document.getElementById('emailCode').classList.remove('is-invalid');
        } else {
            showStatus(statusDiv, '验证码错误或已过期', 'danger');
            document.getElementById('emailCode').classList.add('is-invalid');
            document.getElementById('emailCode').classList.remove('is-valid');
        }
    } catch (error) {
        console.error('验证验证码失败:', error);
        showStatus(statusDiv, '验证失败，请重试', 'danger');
    }
}

// 保存学院专业信息
async function saveCollegeMajor() {
    const college = document.getElementById('collegeSelect').value;
    const major = document.getElementById('majorInput').value.trim();

    if (!college) {
        alert('请选择学院');
        return;
    }

    if (!major) {
        alert('请输入专业');
        return;
    }

    try {
        const saveBtn = document.querySelector('button[onclick="saveCollegeMajor()"]');
        const originalText = saveBtn.innerHTML;
        saveBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>保存中...';
        saveBtn.disabled = true;

        const response = await fetch('/profile/update-college-major', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                college: college,
                major: major
            })
        });

        const result = await response.text();

        if (result === 'success') {
            alert('学院专业信息保存成功！');
            // 可以刷新页面或更新显示
            location.reload();
        } else {
            alert('保存失败：' + result);
        }

        saveBtn.innerHTML = originalText;
        saveBtn.disabled = false;

    } catch (error) {
        console.error('保存失败:', error);
        alert('保存失败，请稍后重试');

        const saveBtn = document.querySelector('button[onclick="saveCollegeMajor()"]');
        saveBtn.innerHTML = '<i class="fas fa-save me-2"></i>保存学院专业信息';
        saveBtn.disabled = false;
    }
}

// 打开编辑模态框
function openEditModal(field, title, label, inputType = 'text') {
    const modalInput = document.getElementById('modalInput');
    const originalInput = document.getElementById(field + 'Input');

    // 设置模态框内容
    document.getElementById('modalTitle').textContent = `修改${title}`;
    document.getElementById('modalFieldLabel').textContent = label;
    modalInput.type = inputType;
    modalInput.value = originalInput.value || '';

    // 清除之前的状态
    document.getElementById('modalResult').style.display = 'none';
    document.getElementById('modalPassword').value = '';

    // 存储当前编辑的字段
    modalInput.dataset.field = field;

    // 显示模态框
    const editModal = new bootstrap.Modal(document.getElementById('editModal'));
    editModal.show();
}

// 保存编辑
document.getElementById('modalSaveBtn').addEventListener('click', async function() {
    const modalInput = document.getElementById('modalInput');
    const password = document.getElementById('modalPassword').value;
    const field = modalInput.dataset.field;
    const newValue = modalInput.value.trim();

    if (!newValue) {
        showModalResult('请输入新的值', 'danger');
        return;
    }

    if (!password) {
        showModalResult('请输入当前密码', 'danger');
        return;
    }

    let endpoint;
    if (field === 'email') {
        endpoint = '/profile/update-email';
    } else if (field === 'phone') {
        endpoint = '/profile/update-phone';
    } else {
        showModalResult('未知字段', 'danger');
        return;
    }

    try {
        const response = await fetch(endpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                [field]: newValue,
                password: password
            })
        });

        const result = await response.text();

        if (result === 'success') {
            // 更新页面显示
            document.getElementById(field + 'Input').value = newValue;
            showModalResult(`${field === 'email' ? '邮箱' : '手机号'}更新成功`, 'success');

            // 如果是邮箱更新，也更新验证邮箱的显示
            if (field === 'email') {
                document.querySelector('.form-control.bg-light span').textContent = newValue;
            }

            // 2秒后关闭模态框
            setTimeout(() => {
                bootstrap.Modal.getInstance(document.getElementById('editModal')).hide();
                location.reload(); // 重新加载页面以更新所有信息
            }, 2000);
        } else {
            showModalResult(result || '更新失败', 'danger');
        }
    } catch (error) {
        console.error('更新失败:', error);
        showModalResult('网络错误，请稍后重试', 'danger');
    }
});

// 账户注销确认
document.addEventListener('DOMContentLoaded', function() {
    const confirmDelete = document.getElementById('confirmDelete');
    if (confirmDelete) {
        confirmDelete.addEventListener('change', function() {
            document.getElementById('deleteAccountBtn').disabled = !this.checked;
        });
    }

    // 密码表单验证
    const passwordForm = document.getElementById('passwordForm');
    if (passwordForm) {
        passwordForm.addEventListener('submit', function(e) {
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;

            if (newPassword !== confirmPassword) {
                e.preventDefault();
                alert('新密码和确认密码不一致！');
                return false;
            }

            if (newPassword.length < 6) {
                e.preventDefault();
                alert('密码长度至少6个字符！');
                return false;
            }

            return true;
        });
    }

    // 账户注销确认
    const deleteForm = document.getElementById('deleteAccountForm');
    if (deleteForm) {
        deleteForm.addEventListener('submit', function(e) {
            if (!confirm('确定要注销账户吗？此操作不可撤销！')) {
                e.preventDefault();
                return false;
            }
            return true;
        });
    }

    // 自动关闭消息提示
    setTimeout(() => {
        const alerts = document.querySelectorAll('.alert');
        alerts.forEach(alert => {
            const bsAlert = new bootstrap.Alert(alert);
            setTimeout(() => bsAlert.close(), 5000);
        });
    }, 3000);
});

// 辅助函数：显示状态信息
function showStatus(element, message, type) {
    if (!element) return;
    const color = type === 'success' ? 'green' : type === 'danger' ? 'red' : 'blue';
    element.innerHTML = `<span style="color: ${color};">${message}</span>`;
    element.style.display = 'block';
}

// 辅助函数：显示模态框结果
function showModalResult(message, type) {
    const modalResult = document.getElementById('modalResult');
    modalResult.textContent = message;
    modalResult.className = `alert alert-${type}`;
    modalResult.style.display = 'block';
}

// 倒计时函数
function startCountdown(button, seconds) {
    let remaining = seconds;

    const timer = setInterval(() => {
        button.innerHTML = `${remaining}秒后重发`;
        remaining--;

        if (remaining < 0) {
            clearInterval(timer);
            button.disabled = false;
            button.innerHTML = '发送验证码';
        }
    }, 1000);
}

// 显示提示
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed top-0 end-0 m-3`;
    alertDiv.style.zIndex = '9999';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    document.body.appendChild(alertDiv);

    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}

// 全局错误处理
window.addEventListener('error', function(event) {
    console.error('JavaScript错误:', event.error);
});