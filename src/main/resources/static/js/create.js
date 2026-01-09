// create.js
document.addEventListener('DOMContentLoaded', function() {
    const form = document.querySelector('form');
    const activityCodeInput = document.getElementById('activityCode');
    const activityStartTimeInput = document.getElementById('activityStartTime');
    const activityEndTimeInput = document.getElementById('activityEndTime');
    const registrationStartTimeInput = document.getElementById('registrationStartTime');
    const registrationEndTimeInput = document.getElementById('registrationEndTime');

    // 设置时间输入的默认值
    setDefaultTimes();

    // 表单验证
    form.addEventListener('submit', function(event) {
        if (!validateForm()) {
            event.preventDefault();
            return false;
        }
    });

    // 活动编码唯一性检查（实时检查）
    activityCodeInput.addEventListener('blur', function() {
        checkActivityCodeUnique(this.value);
    });

    // 时间验证
    activityStartTimeInput.addEventListener('change', validateActivityTime);
    activityEndTimeInput.addEventListener('change', validateActivityTime);
    registrationStartTimeInput.addEventListener('change', validateRegistrationTime);
    registrationEndTimeInput.addEventListener('change', validateRegistrationTime);
});

// 设置默认时间
function setDefaultTimes() {
    const now = new Date();
    const tomorrow = new Date(now.getTime() + 24 * 60 * 60 * 1000);

    // 格式化日期为 YYYY-MM-DDTHH:mm
    const formatDateTime = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        return `${year}-${month}-${day}T${hours}:${minutes}`;
    };

    const activityStart = document.getElementById('activityStartTime');
    const activityEnd = document.getElementById('activityEndTime');
    const registrationStart = document.getElementById('registrationStartTime');
    const registrationEnd = document.getElementById('registrationEndTime');

    if (activityStart && !activityStart.value) {
        activityStart.value = formatDateTime(tomorrow);
    }

    if (activityEnd && !activityEnd.value) {
        const endTime = new Date(tomorrow.getTime() + 2 * 60 * 60 * 1000); // 默认2小时后
        activityEnd.value = formatDateTime(endTime);
    }

    if (registrationStart && !registrationStart.value) {
        registrationStart.value = formatDateTime(now);
    }

    if (registrationEnd && !registrationEnd.value) {
        const regEndTime = new Date(tomorrow.getTime() - 1 * 60 * 60 * 1000); // 活动开始前1小时
        registrationEnd.value = formatDateTime(regEndTime);
    }
}

// 检查活动编码唯一性
async function checkActivityCodeUnique(code) {
    if (!code) return;

    try {
        const response = await fetch(`/api/activities/check-code?code=${encodeURIComponent(code)}`);
        const data = await response.json();

        const input = document.getElementById('activityCode');
        const feedback = document.getElementById('codeFeedback') || createFeedbackElement();

        if (data.exists) {
            input.classList.add('is-invalid');
            input.classList.remove('is-valid');
            feedback.className = 'invalid-feedback';
            feedback.textContent = '该活动编码已被使用，请重新输入';
        } else {
            input.classList.add('is-valid');
            input.classList.remove('is-invalid');
            feedback.className = 'valid-feedback';
            feedback.textContent = '该活动编码可用';
        }
    } catch (error) {
        console.error('检查活动编码失败:', error);
    }
}

// 创建反馈元素
function createFeedbackElement() {
    const input = document.getElementById('activityCode');
    const feedback = document.createElement('div');
    feedback.id = 'codeFeedback';
    input.parentNode.appendChild(feedback);
    return feedback;
}

// 验证表单
function validateForm() {
    let isValid = true;

    // 验证必填字段
    const requiredFields = document.querySelectorAll('[required]');
    requiredFields.forEach(field => {
        if (!field.value.trim()) {
            markFieldInvalid(field, '此字段为必填项');
            isValid = false;
        } else {
            markFieldValid(field);
        }
    });

    // 验证时间关系
    if (!validateAllTimes()) {
        isValid = false;
    }

    // 验证活动编码
    const activityCode = document.getElementById('activityCode').value;
    if (!activityCode) {
        markFieldInvalid(document.getElementById('activityCode'), '请填写活动编码');
        isValid = false;
    }

    return isValid;
}

// 验证所有时间关系
function validateAllTimes() {
    let isValid = true;

    // 验证活动时间
    if (!validateActivityTime()) {
        isValid = false;
    }

    // 验证报名时间
    if (!validateRegistrationTime()) {
        isValid = false;
    }

    // 验证报名时间在活动时间之前
    if (!validateRegistrationBeforeActivity()) {
        isValid = false;
    }

    return isValid;
}

// 验证活动时间
function validateActivityTime() {
    const startTime = new Date(document.getElementById('activityStartTime').value);
    const endTime = new Date(document.getElementById('activityEndTime').value);

    if (startTime >= endTime) {
        showTimeError('活动开始时间必须早于结束时间');
        return false;
    }

    clearTimeError();
    return true;
}

// 验证报名时间
function validateRegistrationTime() {
    const startTime = new Date(document.getElementById('registrationStartTime').value);
    const endTime = new Date(document.getElementById('registrationEndTime').value);

    if (startTime >= endTime) {
        showTimeError('报名开始时间必须早于结束时间');
        return false;
    }

    clearTimeError();
    return true;
}

// 验证报名时间在活动时间之前
function validateRegistrationBeforeActivity() {
    const regEndTime = new Date(document.getElementById('registrationEndTime').value);
    const activityStartTime = new Date(document.getElementById('activityStartTime').value);

    if (regEndTime >= activityStartTime) {
        showTimeError('报名结束时间必须在活动开始时间之前');
        return false;
    }

    clearTimeError();
    return true;
}

// 显示时间错误
function showTimeError(message) {
    let errorDiv = document.getElementById('timeError');
    if (!errorDiv) {
        errorDiv = document.createElement('div');
        errorDiv.id = 'timeError';
        errorDiv.className = 'alert alert-danger mt-3';
        document.querySelector('.form-card').insertBefore(errorDiv, document.querySelector('.alert-info'));
    }
    errorDiv.innerHTML = `<i class="fas fa-exclamation-circle me-2"></i>${message}`;
    errorDiv.style.display = 'block';
}

// 清除时间错误
function clearTimeError() {
    const errorDiv = document.getElementById('timeError');
    if (errorDiv) {
        errorDiv.style.display = 'none';
    }
}

// 标记字段为无效
function markFieldInvalid(field, message) {
    field.classList.add('is-invalid');
    field.classList.remove('is-valid');

    let feedback = field.nextElementSibling;
    if (!feedback || !feedback.classList.contains('invalid-feedback')) {
        feedback = document.createElement('div');
        feedback.className = 'invalid-feedback';
        field.parentNode.appendChild(feedback);
    }
    feedback.textContent = message;
}

// 标记字段为有效
function markFieldValid(field) {
    field.classList.add('is-valid');
    field.classList.remove('is-invalid');

    const feedback = field.nextElementSibling;
    if (feedback && feedback.classList.contains('invalid-feedback')) {
        feedback.remove();
    }
}

// 处理表单提交
function handleFormSubmit(event) {
    event.preventDefault();

    if (validateForm()) {
        // 显示加载状态
        const submitBtn = event.target.querySelector('button[type="submit"]');
        const originalText = submitBtn.innerHTML;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>提交中...';
        submitBtn.disabled = true;

        // 使用FormData提交表单
        const formData = new FormData(event.target);

        fetch(event.target.action, {
            method: 'POST',
            body: formData,
            headers: {
                'Accept': 'application/json',
            }
        })
            .then(response => {
                if (response.ok) {
                    window.location.href = '/organizer/manage';
                } else {
                    return response.json().then(data => {
                        throw new Error(data.message || '提交失败');
                    });
                }
            })
            .catch(error => {
                showError(error.message);
                submitBtn.innerHTML = originalText;
                submitBtn.disabled = false;
            });
    }
}

// 显示错误消息
function showError(message) {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger alert-dismissible fade show mt-3';
    alertDiv.innerHTML = `
        <i class="fas fa-exclamation-circle me-2"></i>
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    const formCard = document.querySelector('.form-card');
    formCard.insertBefore(alertDiv, formCard.firstChild);

    // 自动关闭
    setTimeout(() => {
        const bsAlert = new bootstrap.Alert(alertDiv);
        bsAlert.close();
    }, 5000);
}