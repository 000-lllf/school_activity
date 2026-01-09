// ==================== 活动列表页面 JavaScript ====================

// 等待DOM加载完成
document.addEventListener('DOMContentLoaded', function() {
    console.log('活动列表页面加载完成');

    // 初始化页面功能
    initializeActivityListPage();

    // 如果有搜索/筛选功能，初始化它们
    initializeSearchAndFilters();

    // 初始化活动卡片交互
    initializeActivityCardInteractions();

    // 检查并更新活动状态
    checkAndUpdateActivityStatuses();
});

/**
 * 初始化活动列表页面
 */
function initializeActivityListPage() {
    // 添加活动卡片点击事件
    document.querySelectorAll('.activity-card').forEach(card => {
        card.addEventListener('click', function(e) {
            // 如果点击的不是按钮，跳转到详情页
            if (!e.target.closest('button, a')) {
                const activityId = this.dataset.id;
                if (activityId) {
                    window.location.href = `/organizer/detail/${activityId}`;
                }
            }
        });
    });

    // 设置活动状态标签
    updateActivityStatusLabels();

    // 如果有分页，初始化分页事件
    initializePagination();
}

/**
 * 初始化搜索和筛选功能
 */
function initializeSearchAndFilters() {
    const searchInput = document.getElementById('searchInput');
    const categoryFilter = document.getElementById('categoryFilter');
    const statusFilter = document.getElementById('statusFilter');
    const sortSelect = document.getElementById('sortSelect');

    if (searchInput) {
        searchInput.addEventListener('input', debounce(searchActivities, 300));
    }

    if (categoryFilter) {
        categoryFilter.addEventListener('change', filterActivities);
    }

    if (statusFilter) {
        statusFilter.addEventListener('change', filterActivities);
    }

    if (sortSelect) {
        sortSelect.addEventListener('change', sortActivities);
    }
}

/**
 * 初始化活动卡片交互
 */
function initializeActivityCardInteractions() {
    // 报名按钮事件
    document.querySelectorAll('.btn-participate').forEach(btn => {
        btn.addEventListener('click', async function(e) {
            e.stopPropagation(); // 防止事件冒泡
            const activityId = this.dataset.id;
            if (activityId) {
                await participateActivity(activityId, this);
            }
        });
    });

    // 收藏按钮事件
    document.querySelectorAll('.btn-favorite').forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.stopPropagation();
            const activityId = this.dataset.id;
            if (activityId) {
                toggleFavorite(activityId, this);
            }
        });
    });
}

/**
 * 更新活动状态标签
 */
function updateActivityStatusLabels() {
    document.querySelectorAll('.activity-card').forEach(card => {
        const activityId = card.dataset.id;
        const status = card.dataset.status;
        const startTime = new Date(card.dataset.startTime);
        const endTime = new Date(card.dataset.endTime);
        const regStart = new Date(card.dataset.regStart);
        const regEnd = new Date(card.dataset.regEnd);
        const now = new Date();

        let newStatus = status;

        // 根据时间更新状态
        if (now < regStart) {
            newStatus = 'upcoming'; // 未开始报名
        } else if (now >= regStart && now <= regEnd) {
            newStatus = 'enrolling'; // 报名中
        } else if (now > regEnd && now < startTime) {
            newStatus = 'waiting'; // 报名结束，活动未开始
        } else if (now >= startTime && now <= endTime) {
            newStatus = 'active'; // 进行中
        } else if (now > endTime) {
            newStatus = 'ended'; // 已结束
        }

        // 更新卡片状态
        if (newStatus !== status) {
            card.dataset.status = newStatus;
            updateStatusBadge(card, newStatus);
        }
    });
}

/**
 * 更新状态徽章
 */
function updateStatusBadge(card, status) {
    const badge = card.querySelector('.status-badge');
    if (badge) {
        const statusTexts = {
            'upcoming': { text: '未开始', class: 'bg-secondary' },
            'enrolling': { text: '报名中', class: 'bg-success' },
            'waiting': { text: '等待开始', class: 'bg-info' },
            'active': { text: '进行中', class: 'bg-warning' },
            'ended': { text: '已结束', class: 'bg-dark' }
        };

        const statusInfo = statusTexts[status] || { text: '未知', class: 'bg-secondary' };
        badge.textContent = statusInfo.text;
        badge.className = `badge status-badge ${statusInfo.class}`;
    }
}

/**
 * 检查并更新活动状态
 */
function checkAndUpdateActivityStatuses() {
    // 每分钟检查一次状态更新
    setInterval(updateActivityStatusLabels, 60000);
}

/**
 * 报名参加活动
 */
async function participateActivity(activityId, button) {
    if (button.disabled) {
        return;
    }

    // 检查是否已登录
    const isLoggedIn = checkUserLogin();
    if (!isLoggedIn) {
        showLoginModal();
        return;
    }

    if (!confirm('确定要报名参加此活动吗？')) {
        return;
    }

    // 禁用按钮防止重复点击
    button.disabled = true;
    const originalText = button.innerHTML;
    button.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 报名中...';

    try {
        const response = await fetch(`/api/activities/${activityId}/participate`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': getCsrfToken()
            }
        });

        const data = await response.json();

        if (data.success) {
            showSuccess('报名成功！');

            // 更新按钮状态
            button.innerHTML = '<i class="fas fa-check"></i> 已报名';
            button.classList.remove('btn-primary');
            button.classList.add('btn-success');
            button.disabled = true;

            // 更新参与人数
            updateParticipantsCount(activityId, 1);

            // 如果有剩余名额显示，更新它
            updateRemainingSpots(activityId);

        } else {
            showError(data.message || '报名失败');
            button.disabled = false;
            button.innerHTML = originalText;
        }
    } catch (error) {
        console.error('报名失败:', error);
        showError('网络错误，请稍后重试');
        button.disabled = false;
        button.innerHTML = originalText;
    }
}

/**
 * 更新参与人数
 */
function updateParticipantsCount(activityId, increment = 1) {
    // 更新卡片上的参与人数
    const participantsElement = document.querySelector(`.activity-card[data-id="${activityId}"] .participants-count`);
    if (participantsElement) {
        const currentCount = parseInt(participantsElement.textContent) || 0;
        participantsElement.textContent = currentCount + increment;
    }

    // 更新进度条
    const progressBar = document.querySelector(`.activity-card[data-id="${activityId}"] .progress-bar`);
    if (progressBar) {
        const maxParticipants = parseInt(progressBar.dataset.max) || 0;
        if (maxParticipants > 0) {
            const newParticipants = parseInt(participantsElement.textContent) || 0;
            const percentage = Math.min((newParticipants / maxParticipants) * 100, 100);
            progressBar.style.width = `${percentage}%`;
        }
    }
}

/**
 * 更新剩余名额
 */
function updateRemainingSpots(activityId) {
    const spotsElement = document.querySelector(`.activity-card[data-id="${activityId}"] .remaining-spots`);
    if (spotsElement) {
        const maxSpots = parseInt(spotsElement.dataset.max) || 0;
        if (maxSpots > 0) {
            const participantsElement = document.querySelector(`.activity-card[data-id="${activityId}"] .participants-count`);
            const currentParticipants = parseInt(participantsElement.textContent) || 0;
            const remaining = maxSpots - currentParticipants;

            if (remaining <= 0) {
                spotsElement.textContent = '名额已满';
                spotsElement.classList.remove('text-success');
                spotsElement.classList.add('text-danger');

                // 禁用所有报名按钮
                document.querySelectorAll(`.activity-card[data-id="${activityId}"] .btn-participate`).forEach(btn => {
                    btn.disabled = true;
                    btn.innerHTML = '<i class="fas fa-ban"></i> 名额已满';
                    btn.classList.remove('btn-primary');
                    btn.classList.add('btn-secondary');
                });
            } else {
                spotsElement.textContent = `剩余 ${remaining} 个名额`;
            }
        }
    }
}

/**
 * 搜索活动
 */
function searchActivities() {
    const searchTerm = document.getElementById('searchInput').value.toLowerCase().trim();
    const activityCards = document.querySelectorAll('.activity-card');

    let visibleCount = 0;

    activityCards.forEach(card => {
        const activityName = card.dataset.name?.toLowerCase() || '';
        const activityCategory = card.dataset.category?.toLowerCase() || '';
        const activityInfo = card.dataset.info?.toLowerCase() || '';
        const organizerName = card.dataset.organizer?.toLowerCase() || '';

        const matchesSearch = searchTerm === '' ||
            activityName.includes(searchTerm) ||
            activityCategory.includes(searchTerm) ||
            activityInfo.includes(searchTerm) ||
            organizerName.includes(searchTerm);

        if (matchesSearch) {
            card.style.display = '';
            visibleCount++;
        } else {
            card.style.display = 'none';
        }
    });

    updateVisibleCount(visibleCount);
}

/**
 * 筛选活动
 */
function filterActivities() {
    const category = document.getElementById('categoryFilter')?.value || 'all';
    const status = document.getElementById('statusFilter')?.value || 'all';
    const activityCards = document.querySelectorAll('.activity-card');

    let visibleCount = 0;

    activityCards.forEach(card => {
        const cardCategory = card.dataset.category || '';
        const cardStatus = card.dataset.status || '';

        const matchesCategory = category === 'all' || cardCategory === category;
        const matchesStatus = status === 'all' || cardStatus === status;

        if (matchesCategory && matchesStatus) {
            card.style.display = '';
            visibleCount++;
        } else {
            card.style.display = 'none';
        }
    });

    updateVisibleCount(visibleCount);
}

/**
 * 排序活动
 */
function sortActivities() {
    const sortBy = document.getElementById('sortSelect')?.value || 'startTime';
    const activityContainer = document.getElementById('activitiesContainer');
    const activityCards = Array.from(document.querySelectorAll('.activity-card'));

    activityCards.sort((a, b) => {
        switch (sortBy) {
            case 'name':
                const nameA = a.dataset.name?.toLowerCase() || '';
                const nameB = b.dataset.name?.toLowerCase() || '';
                return nameA.localeCompare(nameB);

            case 'participants':
                const participantsA = parseInt(a.dataset.participants) || 0;
                const participantsB = parseInt(b.dataset.participants) || 0;
                return participantsB - participantsA;

            case 'startTime':
                const startTimeA = new Date(a.dataset.startTime).getTime();
                const startTimeB = new Date(b.dataset.startTime).getTime();
                return startTimeA - startTimeB;

            case 'createTime':
                const createTimeA = new Date(a.dataset.createTime).getTime();
                const createTimeB = new Date(b.dataset.createTime).getTime();
                return createTimeB - createTimeA;

            default:
                return 0;
        }
    });

    // 重新排列DOM元素
    activityCards.forEach(card => {
        activityContainer.appendChild(card);
    });
}

/**
 * 切换收藏状态
 */
async function toggleFavorite(activityId, button) {
    try {
        const response = await fetch(`/api/activities/${activityId}/favorite`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': getCsrfToken()
            }
        });

        const data = await response.json();

        if (data.success) {
            const isFavorited = data.favorited;
            const icon = button.querySelector('i');

            if (isFavorited) {
                icon.className = 'fas fa-heart';
                button.classList.add('text-danger');
                showSuccess('已添加到收藏');
            } else {
                icon.className = 'far fa-heart';
                button.classList.remove('text-danger');
                showInfo('已取消收藏');
            }
        } else {
            showError(data.message || '操作失败');
        }
    } catch (error) {
        console.error('收藏操作失败:', error);
        showError('网络错误，请稍后重试');
    }
}

/**
 * 检查用户是否登录
 */
function checkUserLogin() {
    // 这里可以根据您的认证方式调整
    // 例如检查是否有用户信息在页面上
    const userElement = document.querySelector('[data-user-id]');
    return userElement !== null;
}

/**
 * 显示登录模态框
 */
function showLoginModal() {
    const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
    loginModal.show();
}

/**
 * 更新可见活动数量
 */
function updateVisibleCount(count) {
    const countElement = document.getElementById('visibleCount');
    if (countElement) {
        countElement.textContent = count;
    }

    // 显示/隐藏无结果提示
    const emptyState = document.getElementById('emptySearchState');
    if (emptyState) {
        emptyState.style.display = count === 0 ? 'block' : 'none';
    }
}

/**
 * 初始化分页
 */
function initializePagination() {
    const pageLinks = document.querySelectorAll('.page-link');
    pageLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            if (this.getAttribute('href') === '#') {
                e.preventDefault();
                const page = this.dataset.page;
                loadPage(page);
            }
        });
    });
}

/**
 * 加载特定页面
 */
async function loadPage(page) {
    try {
        const response = await fetch(`/organizer/activities?page=${page}`, {
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            }
        });

        if (response.ok) {
            const html = await response.text();
            document.getElementById('activitiesContainer').innerHTML = html;

            // 重新初始化页面功能
            initializeActivityCardInteractions();
            updateActivityStatusLabels();
        }
    } catch (error) {
        console.error('加载页面失败:', error);
        showError('加载失败，请刷新页面');
    }
}

/**
 * 获取CSRF Token
 */
function getCsrfToken() {
    const meta = document.querySelector('meta[name="_csrf"]');
    if (meta) {
        return meta.getAttribute('content');
    }

    const input = document.querySelector('input[name="_csrf"]');
    if (input) {
        return input.value;
    }

    return '';
}

/**
 * 防抖函数
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * 显示成功消息
 */
function showSuccess(message) {
    showMessage(message, 'success');
}

/**
 * 显示错误消息
 */
function showError(message) {
    showMessage(message, 'danger');
}

/**
 * 显示信息消息
 */
function showInfo(message) {
    showMessage(message, 'info');
}

/**
 * 显示消息
 */
function showMessage(message, type = 'info') {
    // 创建消息元素
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = `
        top: 80px;
        right: 20px;
        z-index: 9999;
        min-width: 300px;
    `;
    alertDiv.innerHTML = `
        <div class="d-flex align-items-center">
            <i class="fas ${type === 'success' ? 'fa-check-circle' : type === 'danger' ? 'fa-exclamation-circle' : 'fa-info-circle'} me-2"></i>
            <span>${message}</span>
        </div>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;

    // 添加到页面
    document.body.appendChild(alertDiv);

    // 自动消失
    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.classList.remove('show');
            setTimeout(() => alertDiv.remove(), 150);
        }
    }, 3000);
}

// ==================== 工具函数 ====================

/**
 * 格式化日期时间
 */
function formatDateTime(dateTimeStr) {
    const date = new Date(dateTimeStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * 计算剩余时间
 */
function getTimeRemaining(endTime) {
    const end = new Date(endTime);
    const now = new Date();
    const diff = end - now;

    if (diff <= 0) return '已结束';

    const days = Math.floor(diff / (1000 * 60 * 60 * 24));
    const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
    const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));

    if (days > 0) return `${days}天${hours}小时`;
    if (hours > 0) return `${hours}小时${minutes}分钟`;
    return `${minutes}分钟`;
}

/**
 * 检查活动是否可报名
 */
function canEnroll(activity) {
    const now = new Date();
    const regStart = new Date(activity.registrationStartTime);
    const regEnd = new Date(activity.registrationEndTime);
    const maxParticipants = activity.maxParticipants || 0;
    const currentParticipants = activity.currentParticipants || 0;

    return now >= regStart && now <= regEnd && (maxParticipants === 0 || currentParticipants < maxParticipants);
}