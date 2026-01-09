 // 密码显示/隐藏切换
    document.getElementById('togglePassword').addEventListener('click', function() {
    const passwordInput = document.getElementById('password');
    const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
    passwordInput.setAttribute('type', type);
    this.classList.toggle('fa-eye');
    this.classList.toggle('fa-eye-slash');
});

    // 表单验证
    document.querySelector('form').addEventListener('submit', function(e) {
    const username = document.querySelector('input[name="username"]');
    const password = document.getElementById('password');

    if (!username.value.trim()) {
    e.preventDefault();
    showError(username, '请输入学号');
    return;
}

    if (!password.value.trim()) {
    e.preventDefault();
    showError(password, '请输入密码');
    return;
}
});

    function showError(input, message) {
    // 移除之前的错误提示
    const existingError = input.parentElement.parentElement.querySelector('.error-message');
    if (existingError) {
    existingError.remove();
}

    // 添加新的错误提示
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.innerHTML = `<i class="fas fa-exclamation-circle"></i> ${message}`;
    input.parentElement.parentElement.appendChild(errorDiv);

    // 添加错误样式
    input.classList.add('error');
    input.focus();

    // 3秒后移除错误提示
    setTimeout(() => {
    if (errorDiv.parentElement) {
    errorDiv.remove();
    input.classList.remove('error');
}
}, 3000);
}