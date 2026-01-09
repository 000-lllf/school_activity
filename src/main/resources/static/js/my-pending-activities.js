// my-pending-activities.js
document.addEventListener('DOMContentLoaded', function() {
    // 初始化表格
    initPendingTable();

    // 加载活动数据
    loadPendingActivities();

    // 自动刷新
    initAutoRefresh();

    // 操作按钮
    initActionButtons();
});

// 初始化待审核表格
function initPendingTable() {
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
            this.style.backgroundColor = '#fff9e6';
            this.style.cursor = 'pointer';
        });

        row.addEventListener('mouseleave', function() {
            this.style.backgroundColor = '';
        });
    });
}

// 加载待审核活动
async function loadPendingActivities() {
    try {
        const response = await fetch('/api/activities/my/pending');
        const activities = await response.json();

        updateTable(activities);
        updateStatistics(activities);
    } catch (error) {
        console.error('加载待审核活动失败:', error);
        showError('无法加载待审核活动，请刷新页面重试');
    }
}

// 更新表格
function updateTable(activities) {
    const tbody = document.querySelector('tbody');
    if (!tbody) return;

    if (activities.length === 0) {
        // 显示空状态
        tbody.innerHTML = '';
        return;
    }

    // 清空现有行
    tbody.innerHTML = '';

    // 添加新行
    activities.forEach(activity => {
        const row = createActivityRow(activity);
        tbody.appendChild(row);
    });

    // 重新初始化表格事件
    initPendingTable();
}

// 创建活动行
function createActivityRow(activity) {
    const row = document.createElement('tr');
    row.dataset.activityId = activity.id;

    // 格式化时间
    const formatTime = (dateString) => {
        const date = new Date(dateString);
        return `${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
    };

    row.innerHTML = `
        <td>
            <strong>${escapeHtml(activity.activityName)}</strong>
        </td>
        <td>
            <code>${escapeHtml(activity.activityCode)}</code>
        </td>
        <td>${escapeHtml(activity.activityVenue)}</td>
        <td>
            <span class="badge" style="background: #e0f2fe; color: #0c4a6e;">
                ${escapeHtml(activity.activityCategory)}
            </span>
        </td>
        <td>
            <div class="time-info">
                <div>
                    <i class="fas fa-play me-1"></i>
                    <span>${formatTime(activity.activityStartTime)}</span>
                </div>
                <div>
                    <i class="fas fa-stop me-1"></i>
                    <span>${formatTime(activity.activityEndTime)}</span>
                </div>
            </div>
        </td>
        <td>
            <div class="time-info">
                <div>
                    <i class="fas fa-user-plus me-1"></i>
                    <span>${formatTime(activity.registrationStartTime)}</span>
                </div>
                <div>
                    <i class="fas fa-user-minus me-1"></i>
                    <span>${formatTime(activity.registrationEndTime)}</span>
                </div>
            </div>
        </td>
        <td>
            ${activity.maxParticipants === 0 ?
        '<span class="text-muted">无限制</span>' :
        activity.maxParticipants
    }
        </td>
        <td>${new Date(activity.activityCreateTime).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    })}</td>
        <td>
            <div class="action-buttons-group">
                <a href="/organizer/edit/${activity.id}" class="btn btn-warning btn-sm">
                    <i class="fas fa-edit me-1"></i>编辑
                </a>
                <a href="/organizer/detail/${activity.id}" class="btn btn-outline-info btn-sm">
                    <i class="fas fa-eye me-1"></i>查看
                </a>
            </div>
        </td>
    `;

    return row;
}

// 更新统计信息
function updateStatistics(activities) {
    const count = activities.length;

    // 更新统计卡片
    const statValue = document.querySelector('.stat-value');
    if (statValue) {
        statValue.textContent = count;
    }

    // 更新页面标题
    if (count > 0) {
        document.title = `待审核(${count}) - 校园活动管理系统`;
    } else {
        document.title = '待审核活动 - 校园活动管理系统';
    }
}

// 初始化自动刷新
function initAutoRefresh() {
    // 每60秒刷新一次
    setInterval(() => {
        if (!document.hidden) {
            loadPendingActivities();
        }
    }, 60000);

    // 页面可见时刷新
    document.addEventListener('visibilitychange', function() {
        if (!document.hidden) {
            loadPendingActivities();
        }
    });
}

// 初始化操作按钮
function initActionButtons() {
    // 创建新活动按钮
    const createBtn = document.querySelector('a[href*="/organizer/create"]');
    if (createBtn) {
        createBtn.addEventListener('click', function(e) {
            // 可以在这里添加一些预检查
            console.log('导航到创建活动页面');
        });
    }

    // 返回列表按钮
    const backBtn = document.querySelector('a[href*="/organizer/manage"]');
    if (backBtn) {
        backBtn.addEventListener('click', function(e) {
            // 可以在这里添加返回确认
            console.log('返回我的活动列表');
        });
    }
}

// 显示错误消息
function showError(message) {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger alert-dismissible fade show mt-3';
    alertDiv.innerHTML = `
        <i class="fas fa-exclamation-circle me-2"></i>
        ${escapeHtml(message)}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    const container = document.querySelector('.main-container');
    if (container) {
        container.insertBefore(alertDiv, container.firstChild);
    }
}

// HTML转义
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// 活动状态检查
function checkActivityStatus() {
    const rows = document.querySelectorAll('tbody tr');
    const now = new Date();

    rows.forEach(row => {
        const activityId = row.dataset.activityId;
        const activityStartTime = row.querySelector('.fa-play').nextSibling.textContent;
        const activityEndTime = row.querySelector('.fa-stop').nextSibling.textContent;

        // 这里可以添加状态检查逻辑
        // 例如：如果活动时间已过，可以标记为需要更新
    });
}

// 添加CSS样式
const style = document.createElement('style');
style.textContent = `
    .time-info {
        font-size: 0.9em;
    }
    
    .time-info div {
        display: flex;
        align-items: center;
        margin-bottom: 2px;
    }
    
    .time-info i {
        width: 16px;
        color: #6c757d;
    }
    
    .table-hover tbody tr:hover {
        background-color: #fff9e6;
        transition: background-color 0.2s ease;
    }
    
    .action-buttons-group {
        display: flex;
        gap: 5px;
    }
    
    .badge {
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 0.85em;
    }
`;
document.head.appendChild(style);