// activity-review.js
document.addEventListener('DOMContentLoaded', function() {
    // 处理消息提示自动关闭
    setTimeout(function() {
        const alerts = document.querySelectorAll('.alert');
        alerts.forEach(alert => {
            const bsAlert = new bootstrap.Alert(alert);
            setTimeout(() => bsAlert.close(), 5000);
        });
    }, 3000);

    // 表格行点击效果
    const tableRows = document.querySelectorAll('tbody tr');
    tableRows.forEach(row => {
        row.addEventListener('click', function(e) {
            // 如果不是点击在按钮上
            if (!e.target.closest('a, button')) {
                const activityId = this.querySelector('a.btn').getAttribute('href').split('/').pop();
                window.location.href = `/admin/activity/review/${activityId}`;
            }
        });

        // 鼠标悬停效果
        row.addEventListener('mouseenter', function() {
            this.style.backgroundColor = '#f8f9fa';
            this.style.cursor = 'pointer';
        });

        row.addEventListener('mouseleave', function() {
            this.style.backgroundColor = '';
        });
    });

    // 统计信息更新
    updateStatistics();

    // 刷新按钮（如果需要）
    const refreshBtn = document.createElement('button');
    refreshBtn.className = 'btn btn-outline-secondary btn-sm ms-2';
    refreshBtn.innerHTML = '<i class="fas fa-sync-alt"></i> 刷新';
    refreshBtn.addEventListener('click', function() {
        location.reload();
    });

    const pageTitle = document.querySelector('.page-title');
    pageTitle.appendChild(refreshBtn);
});

// 更新统计信息
function updateStatistics() {
    const pendingCount = document.querySelectorAll('tbody tr').length;
    const statValue = document.querySelector('.stat-value');
    if (statValue) {
        statValue.textContent = pendingCount;
    }

    // 更新页面标题
    if (pendingCount > 0) {
        document.title = `待审核(${pendingCount}) - 校园活动管理系统`;
    }
}

// 审核状态标记
function markAsReviewed(activityId) {
    const row = document.querySelector(`tr[data-activity-id="${activityId}"]`);
    if (row) {
        row.classList.add('table-success');
        row.style.opacity = '0.6';
        updateStatistics();
    }
}