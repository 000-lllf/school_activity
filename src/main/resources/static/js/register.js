// register.js
document.addEventListener('DOMContentLoaded', function() {
    // 获取DOM元素
    const elements = {
        form: document.getElementById('registerForm'),
        studentId: document.getElementById('studentId'),
        name: document.getElementById('name'),
        password: document.getElementById('password'),
        confirmPassword: document.getElementById('confirmPassword'),
        phone: document.getElementById('phone'),
        email: document.getElementById('email'),
        college: document.getElementById('college'),
        major: document.getElementById('major'),
        togglePassword: document.getElementById('togglePassword'),
        toggleConfirmPassword: document.getElementById('toggleConfirmPassword'),
        strengthBar: document.getElementById('passwordStrength')
    };

    // 1. 初始化密码显示/隐藏功能
    function initPasswordToggle() {
        // 密码显示/隐藏
        if (elements.togglePassword && elements.password) {
            elements.togglePassword.addEventListener('click', function() {
                const type = elements.password.type === 'password' ? 'text' : 'password';
                elements.password.type = type;
                this.querySelector('i').classList.toggle('fa-eye');
                this.querySelector('i').classList.toggle('fa-eye-slash');
            });
        }

        // 确认密码显示/隐藏
        if (elements.toggleConfirmPassword && elements.confirmPassword) {
            elements.toggleConfirmPassword.addEventListener('click', function() {
                const type = elements.confirmPassword.type === 'password' ? 'text' : 'password';
                elements.confirmPassword.type = type;
                this.querySelector('i').classList.toggle('fa-eye');
                this.querySelector('i').classList.toggle('fa-eye-slash');
            });
        }
    }

    // 2. 密码强度检测
    function initPasswordStrength() {
        if (!elements.password || !elements.strengthBar) return;

        elements.password.addEventListener('input', function() {
            const password = this.value;
            let strength = 0;

            // 重置强度条
            elements.strengthBar.style.width = '0%';
            elements.strengthBar.className = 'strength-bar';

            if (!password) return;

            // 长度检查
            if (password.length >= 6) strength++;
            if (password.length >= 10) strength++;

            // 复杂度检查
            if (/[a-z]/.test(password)) strength++;
            if (/[A-Z]/.test(password)) strength++;
            if (/[0-9]/.test(password)) strength++;

            // 更新强度条
            if (strength < 3) {
                elements.strengthBar.classList.add('strength-weak');
                elements.strengthBar.style.width = '33%';
            } else if (strength < 5) {
                elements.strengthBar.classList.add('strength-medium');
                elements.strengthBar.style.width = '66%';
            } else {
                elements.strengthBar.classList.add('strength-strong');
                elements.strengthBar.style.width = '100%';
            }
        });
    }

    // 3. 密码一致性验证
    function initPasswordValidation() {
        if (!elements.password || !elements.confirmPassword) return;

        const validatePasswords = () => {
            if (!elements.confirmPassword.value) {
                elements.confirmPassword.classList.remove('is-invalid', 'is-valid');
                return true;
            }

            const isValid = elements.password.value === elements.confirmPassword.value;
            elements.confirmPassword.classList.toggle('is-invalid', !isValid);
            elements.confirmPassword.classList.toggle('is-valid', isValid);
            return isValid;
        };

        elements.password.addEventListener('input', validatePasswords);
        elements.confirmPassword.addEventListener('input', validatePasswords);
    }

    // 4. 表单验证规则
    const validators = {
        phone: (value) => {
            if (!value) return true; // 可选字段
            return /^1[3-9]\d{9}$/.test(value);
        },
        email: (value) => {
            if (!value) return true; // 可选字段
            return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
        }
    };

    // 5. 表单提交验证
    function initFormValidation() {
        if (!elements.form) return;

        elements.form.addEventListener('submit', function(e) {
            // 检查所有必填字段
            const requiredFields = this.querySelectorAll('[required]');
            let isValid = true;

            requiredFields.forEach(field => {
                if (!field.value.trim()) {
                    field.classList.add('is-invalid');
                    isValid = false;
                } else {
                    field.classList.remove('is-invalid');
                }
            });

            // 验证密码一致性
            if (elements.password.value !== elements.confirmPassword.value) {
                elements.confirmPassword.classList.add('is-invalid');
                isValid = false;
            }

            // 验证手机号格式
            if (elements.phone.value && !validators.phone(elements.phone.value)) {
                elements.phone.classList.add('is-invalid');
                isValid = false;
            }

            // 验证邮箱格式
            if (elements.email.value && !validators.email(elements.email.value)) {
                elements.email.classList.add('is-invalid');
                isValid = false;
            }

            if (!isValid) {
                e.preventDefault();
                // 滚动到第一个错误字段
                const firstError = this.querySelector('.is-invalid');
                if (firstError) {
                    firstError.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
            }
        });

        // 输入时清除错误状态
        const allInputs = elements.form.querySelectorAll('input');
        allInputs.forEach(input => {
            input.addEventListener('input', function() {
                this.classList.remove('is-invalid');
                // 如果是可选字段且有值，进行实时验证
                if (this.id === 'phone' && this.value) {
                    this.classList.toggle('is-valid', validators.phone(this.value));
                }
                if (this.id === 'email' && this.value) {
                    this.classList.toggle('is-valid', validators.email(this.value));
                }
            });
        });
    }

    // 6. 实时验证可选字段
    function initOptionalFieldValidation() {
        // 手机号实时验证
        if (elements.phone) {
            elements.phone.addEventListener('blur', function() {
                if (this.value && !validators.phone(this.value)) {
                    this.classList.add('is-invalid');
                    this.classList.remove('is-valid');
                } else if (this.value) {
                    this.classList.add('is-valid');
                    this.classList.remove('is-invalid');
                }
            });
        }

        // 邮箱实时验证
        if (elements.email) {
            elements.email.addEventListener('blur', function() {
                if (this.value && !validators.email(this.value)) {
                    this.classList.add('is-invalid');
                    this.classList.remove('is-valid');
                } else if (this.value) {
                    this.classList.add('is-valid');
                    this.classList.remove('is-invalid');
                }
            });
        }
    }

    // 7. 初始化所有功能
    function init() {
        initPasswordToggle();
        initPasswordStrength();
        initPasswordValidation();
        initOptionalFieldValidation();
        initFormValidation();

        // 初始密码强度显示
        if (elements.password && elements.password.value && elements.strengthBar) {
            elements.password.dispatchEvent(new Event('input'));
        }
    }

    // 启动初始化
    init();
});