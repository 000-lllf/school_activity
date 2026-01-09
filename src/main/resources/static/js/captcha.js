// static/js/captcha.js
// 校园自习室预约系统 - 验证码功能模块

/**
 * 刷新验证码图片
 * @returns {boolean} 是否成功刷新
 */
function refreshCaptcha() {
    const captchaImage = document.getElementById('captchaImage');
    if (!captchaImage) return false;

    // 添加时间戳防止缓存
    const timestamp = new Date().getTime();
    captchaImage.src = '/captcha?t=' + timestamp;

    // 清空验证码输入框
    const captchaInput = document.getElementById('captcha');
    if (captchaInput) {
        captchaInput.value = '';
        captchaInput.classList.remove('is-invalid');
    }

    return true;
}

/**
 * 验证验证码输入
 * @returns {boolean} 验证码是否有效
 */
function validateCaptcha() {
    const captchaInput = document.getElementById('captcha');
    if (!captchaInput) return true;

    const captchaValue = captchaInput.value.trim();

    if (!captchaValue) {
        showCaptchaError('请输入验证码');
        return false;
    }

    if (captchaValue.length !== 4) {
        showCaptchaError('验证码应为4位字符');
        return false;
    }

    clearCaptchaError();
    return true;
}

/**
 * 显示验证码错误提示
 * @param {string} message 错误信息
 */
function showCaptchaError(message) {
    const captchaInput = document.getElementById('captcha');
    if (!captchaInput) return;

    captchaInput.classList.add('is-invalid');

    let errorDiv = captchaInput.parentNode.querySelector('.invalid-feedback');
    if (!errorDiv) {
        errorDiv = document.createElement('div');
        errorDiv.className = 'invalid-feedback';
        captchaInput.parentNode.appendChild(errorDiv);
    }
    errorDiv.textContent = message;
}

/**
 * 清除验证码错误状态
 */
function clearCaptchaError() {
    const captchaInput = document.getElementById('captcha');
    if (!captchaInput) return;

    captchaInput.classList.remove('is-invalid');

    const errorDiv = captchaInput.parentNode.querySelector('.invalid-feedback');
    if (errorDiv) {
        errorDiv.textContent = '';
    }
}

/**
 * 初始化验证码事件监听
 */
function setupCaptchaEvents() {
    // 验证码输入框事件
    const captchaInput = document.getElementById('captcha');
    if (captchaInput) {
        captchaInput.addEventListener('input', function() {
            if (this.classList.contains('is-invalid')) {
                clearCaptchaError();
            }
        });

        captchaInput.addEventListener('blur', function() {
            if (this.value.trim()) {
                validateCaptcha();
            }
        });
    }

    // 验证码图片点击事件
    const captchaImage = document.getElementById('captchaImage');
    if (captchaImage) {
        captchaImage.addEventListener('click', function() {
            refreshCaptcha();
        });

        captchaImage.addEventListener('error', function() {
            console.error('验证码图片加载失败');
            this.src = '/captcha?t=' + new Date().getTime();
        });
    }

    // 刷新按钮事件
    const refreshButton = document.querySelector('.captcha-refresh');
    if (refreshButton) {
        refreshButton.addEventListener('click', function() {
            refreshCaptcha();
        });
    }
}

/**
 * 设置表单验证码验证
 */
function setupFormCaptchaValidation() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    form.addEventListener('submit', function(e) {
        const captchaInput = document.getElementById('captcha');
        if (captchaInput && !validateCaptcha()) {
            e.preventDefault();

            const captchaInput = document.getElementById('captcha');
            if (captchaInput) {
                captchaInput.scrollIntoView({ behavior: 'smooth', block: 'center' });
                captchaInput.focus();
            }

            return false;
        }
        return true;
    });
}

/**
 * 检查页面是否有验证码组件
 * @returns {boolean} 是否有验证码
 */
function hasCaptcha() {
    return !!document.getElementById('captcha');
}

// 页面加载完成后初始化验证码
document.addEventListener('DOMContentLoaded', function() {
    if (hasCaptcha()) {
        setupCaptchaEvents();
        setupFormCaptchaValidation();
    }
});