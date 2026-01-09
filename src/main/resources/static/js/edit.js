// edit.js
document.addEventListener('DOMContentLoaded', function() {
    const form = document.querySelector('form');
    const activityId = document.querySelector('input[name="activityId"]').value;

    // 加载活动数据
    loadActivityData(activityId);

    // 表单验证
    form.addEventListener('submit', function(event) {
        if (!validateForm()) {
            event.preventDefault();
            return false;
        }
    });

    // 时间验证
    const timeInputs = document.querySelectorAll('input[type="datetime-local"]');
    timeInputs.forEach(input => {
        input.addEventListener('change', validateAllTimes);
    });

    // 取消按钮确认
    const cancelBtn = document.querySelector('a.btn-secondary');
    if (cancelBtn) {
        cancelBtn.addEventListener('click', function(event) {
            if (formHasChanges()) {
                event.preventDefault();
                if (confirm('您有未保存的修改，确定要取消吗？')) {
                    window.location.href = this.href;
                }
            }
        });
    }

    // 监听表单变化
    form.addEventListener('input', function() {
        updateSaveButtonState();
    });
});

// 加载活动数据
async function loadActivityData(activityId) {
    try {
        const response = await fetch(`/api/activities/${activityId}`);
        const activity = await response.json();

        // 更新表单字段（如果需要）
        updateFormFields(activity);
    } catch (error) {
        console.error('加载活动数据失败:', error);
        showError('无法加载活动数据，请刷新页面重试');
    }
}

// 更新表单字段
function updateFormFields(activity) {
    // 这里可以根据需要更新表单字段
    console.log('活动数据已加载:', activity);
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

    return isValid;
}

// 验证所有时间关系
function validateAllTimes() {
    let isValid = true;

    try {
        const startTime = new Date(document.getElementById('activityStartTime').value);
        const endTime = new Date(document.getElementById('activityEndTime').value);
        const regStartTime = new Date(document.getElementById('registrationStartTime').value);
        const regEndTime = new Date(document.getElementById('registrationEndTime').value);

        // 验证活动时间
        if (startTime >= endTime) {
            showTimeError('活动开始时间必须早于结束时间');
            isValid = false;
        }

        // 验证报名时间
        if (regStartTime >= regEndTime) {
            showTimeError('报名开始时间必须早于结束时间');
            isValid = false;
        }

        // 验证报名时间在活动时间之前
        if (regEndTime >= startTime) {
            showTimeError('报名结束时间必须在活动开始时间之前');
            isValid = false;
        }

        if (isValid) {
            clearTimeError();
        }

    } catch (error) {
        showTimeError('时间格式不正确');
        isValid = false;
    }

    return isValid;
}

// 显示时间错误
function showTimeError(message) {
    let errorDiv = document.getElementById('timeError');
    if (!errorDiv) {
        errorDiv = document.createElement('div');
        errorDiv.id = 'timeError';
        errorDiv.className = 'alert alert-danger mt-3';
        const warningAlert = document.querySelector('.alert-warning');
        if (warningAlert) {
            warningAlert.parentNode.insertBefore(errorDiv, warningAlert.nextSibling);
        }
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

// 检查表单是否有更改
function formHasChanges() {
    const form = document.querySelector('form');
    const originalData = getFormData();
    const currentData = new FormData(form);

    // 比较表单数据
    for (let [key, value] of currentData.entries()) {
        if (originalData[key] !== value) {
            return true;
        }
    }

    return false;
}

// 获取表单原始数据
function getFormData() {
    const form = document.querySelector('form');
    const formData = new FormData(form);
    const data = {};

    for (let [key, value] of formData.entries()) {
        data[key] = value;
    }

    return data;
}

// 更新保存按钮状态
function updateSaveButtonState() {
    const saveBtn = document.querySelector('button[type="submit"]');
    const hasChanges = formHasChanges();

    if (hasChanges) {
        saveBtn.classList.remove('btn-primary');
        saveBtn.classList.add('btn-warning');
        saveBtn.innerHTML = '<i class="fas fa-save me-2"></i>保存修改（有更改）';
    } else {
        saveBtn.classList.remove('btn-warning');
        saveBtn.classList.add('btn-primary');
        saveBtn.innerHTML = '<i class="fas fa-save me-2"></i>保存修改';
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
}

// 处理表单提交
function handleFormSubmit(event) {
    event.preventDefault();

    if (validateForm()) {
        // 显示加载状态
        const submitBtn = event.target.querySelector('button[type="submit"]');
        const originalText = submitBtn.innerHTML;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>保存中...';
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
                        throw new Error(data.message || '保存失败');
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