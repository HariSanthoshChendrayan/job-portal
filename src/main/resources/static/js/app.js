/**
 * JobPortal Pro - Common Utilities & App Engine
 */

// Toast notification helper
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    let icon = 'ℹ️';
    if (type === 'success') icon = '✅';
    if (type === 'error') icon = '⚠️';

    toast.innerHTML = `<span>${icon}</span> <span>${escapeHtml(message)}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// Modal helper
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = '';
    }
}

// Formatters
function formatCurrency(amount, currency = 'USD') {
    if (amount == null) return '';
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: currency,
        maximumFractionDigits: 0
    }).format(amount);
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

function formatSalaryRange(min, max, currency = 'USD') {
    if (!min && !max) return 'Salary Negotiable';
    if (min && !max) return `From ${formatCurrency(min, currency)}`;
    if (!min && max) return `Up to ${formatCurrency(max, currency)}`;
    return `${formatCurrency(min, currency)} - ${formatCurrency(max, currency)}`;
}

function escapeHtml(str) {
    if (str == null) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

// Fetch current user and initialize navbar
async function initUserNav() {
    const navAuth = document.getElementById('nav-auth');
    if (!navAuth) return null;

    try {
        const res = await fetch('/api/auth/me');
        if (res.ok) {
            const data = await res.json();
            if (data.success && data.data) {
                const user = data.data;
                const dashboardLink = user.role === 'RECRUITER' ? '/recruiter-dashboard.html' : '/seeker-dashboard.html';
                
                navAuth.innerHTML = `
                    <a href="${dashboardLink}" class="btn btn-sm btn-outline-primary">Dashboard</a>
                    <div class="user-badge">
                        <div class="user-avatar">${user.fullName ? user.fullName.charAt(0).toUpperCase() : 'U'}</div>
                        <div class="user-info">
                            <span class="user-name">${escapeHtml(user.fullName)}</span>
                            <span class="user-role">${user.role === 'RECRUITER' ? 'Recruiter' : 'Job Seeker'}</span>
                        </div>
                    </div>
                    <button class="btn btn-sm btn-secondary" onclick="handleLogout()">Logout</button>
                `;
                return user;
            }
        }
    } catch (e) {
        console.warn("User not logged in or error checking session", e);
    }

    // Default unauthenticated nav
    navAuth.innerHTML = `
        <a href="/login.html" class="btn btn-sm btn-secondary">Sign In</a>
        <a href="/login.html?tab=register" class="btn btn-sm btn-primary">Create Account</a>
    `;
    return null;
}

// Handle Logout
async function handleLogout() {
    try {
        await fetch('/api/auth/logout', { method: 'POST' });
        showToast('Logged out successfully', 'success');
        setTimeout(() => {
            window.location.href = '/index.html';
        }, 600);
    } catch (e) {
        window.location.href = '/index.html';
    }
}
