// my-activities.js
document.addEventListener('DOMContentLoaded', function() {
    // 初始化数据表格
    initActivityTable();

    // 刷新按钮
    initRefreshButton();

    // 统计信息
    updateStatistics();

    // 活动状态更新
    initActivityStatusUpdates();
});

// 初始化活动表格
function initActivityTable() {
    const table = document.querySelector('table');
    if (!table) return;

    // 表格行点击效果
    const rows = table.querySelectorAll('tbody tr');
    rows.forEach(row => {
        row.addEventListener('click', function(e) {
            // 如果不是点击在按钮上
            if (!e.target.closest('a, button')) {
                const viewBtn = this.querySelector('a.btn-outline-info');
                if (viewBtn) {
                    window.location.href = viewBtn.href;
                }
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

    // 操作按钮组
    const actionGroups = document.querySelectorAll('.action-buttons-group');
    actionGroups.forEach(group => {
        group.addEventListener('click', function(e) {
            e.stopPropagation(); // 防止触发行点击
        });
    });
}

// 初始化刷新按钮
function initRefreshButton() {
    const refreshBtn = document.createElement('button');
    refreshBtn.className = 'btn btn-outline-secondary btn-sm ms-2';
    refreshBtn.innerHTML = '<i class="fas fa-sync-alt"></i> 刷新';
    refreshBtn.addEventListener('click', function() {
        refreshBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>刷新中...';
        refreshBtn.disabled = true;

        setTimeout(() => {
            location.reload();
        }, 500);
    });

    const pageTitle = document.querySelector('.page-title');
    if (pageTitle) {
        pageTitle.appendChild(refreshBtn);
    }
}

// 更新统计信息
function updateStatistics() {
    const rows = document.querySelectorAll('tbody tr');
    const totalCount = rows.length;
    const pendingCount = Array.from(rows).filter(row =>
        row.querySelector('.badge-warning')
    ).length;
    const approvedCount = Array.from(rows).filter(row =>
        row.querySelector('.badge-success')
    ).length;

    // 更新页面显示
    const statsText = document.querySelector('.text-muted small p');
    if (statsText) {
        statsText.innerHTML = `
            <i class="fas fa-info-circle me-2"></i>
            共 <strong>${totalCount}</strong> 个活动
            <span>| 待审核: <span class="text-warning">${pendingCount}</span></span>
            <span>| 已通过: <span class="text-success">${approvedCount}</span></span>
        `;
    }

    // 更新页面标题
    if (pendingCount > 0) {
        document.title = `我的活动(${pendingCount}待审) - 校园活动管理系统`;
    }
}

// 初始化活动状态更新
function initActivityStatusUpdates() {
    // 每30秒检查一次活动状态
    setInterval(updateActivityStatuses, 30000);

    // 页面可见时更新
    document.addEventListener('visibilitychange', function() {
        if (!document.hidden) {
            updateActivityStatuses();
        }
    });
}

// 更新活动状态
async function updateActivityStatuses() {
    try {
        const response = await fetch('/api/activities/my/status-updates');
        const updates = await response.json();

        updates.forEach(update => {
            updateActivityRow(update);
        });

        updateStatistics();
    } catch (error) {
        console.error('更新活动状态失败:', error);
    }
}

// 更新活动行
function updateActivityRow(update) {
    const row = document.querySelector(`tr[data-activity-id="${update.id}"]`);
    if (!row) return;

    // 更新审核状态
    if (update.reviewStatus !== undefined) {
        const reviewCell = row.cells[4];
        if (reviewCell) {
            if (update.reviewStatus === 0) {
                reviewCell.innerHTML = '<span class="badge badge-warning">待审核</span>';
            } else if (update.reviewStatus === 1) {
                reviewCell.innerHTML = '<span class="badge badge-success">审核通过</span>';
                // 移除编辑按钮
                const editBtn = row.querySelector('a.btn-outline-warning');
                if (editBtn) {
                    editBtn.remove();
                }
            }
        }
    }

    // 更新活动状态
    if (update.activityStatus !== undefined) {
        const statusCell = row.cells[5];
        if (statusCell) {
            let badgeClass = 'badge-secondary';
            let statusText = '未知状态';

            switch (update.activityStatus) {
                case 2:
                    badgeClass = 'badge-primary';
                    statusText = '报名中';
                    break;
                case 3:
                    badgeClass = 'badge-info';
                    statusText = '未开始';
                    break;
                case 4:
                    badgeClass = 'badge-success';
                    statusText = '活动中';
                    break;
                case 5:
                    badgeClass = 'badge-secondary';
                    statusText = '已结束';
                    break;
            }

            statusCell.innerHTML = `<span class="badge ${badgeClass}">${statusText}</span>`;
        }
    }

    // 添加更新标记
    row.classList.add('updated');
    setTimeout(() => row.classList.remove('updated'), 1000);
}

// 添加CSS样式
const style = document.createElement('style');
style.textContent = `
    .updated {
        animation: highlight 1s;
    }
    
    @keyframes highlight {
        0% { background-color: #fffbeb; }
        100% { background-color: transparent; }
    }
    
    .table-hover tbody tr:hover {
        transform: translateY(-1px);
        box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        transition: all 0.2s ease;
    }
    
    .action-buttons-group {
        display: flex;
        gap: 5px;
    }
`;
document.head.appendChild(style);