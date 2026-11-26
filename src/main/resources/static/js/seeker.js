/**
 * Job Seeker Dashboard Logic
 */

let currentUser = null;
let myApplications = [];
let availableJobs = [];

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await initUserNav();
    if (!currentUser) {
        window.location.href = '/login.html?redirect=/seeker-dashboard.html';
        return;
    }

    if (currentUser.role === 'RECRUITER') {
        window.location.href = '/recruiter-dashboard.html';
        return;
    }

    // Populate user greeting
    document.getElementById('user-display-name').textContent = currentUser.fullName;
    if (currentUser.headline) {
        document.getElementById('user-display-headline').textContent = currentUser.headline;
    }

    // Load initial data
    await Promise.all([
        loadStats(),
        loadMyApplications(),
        loadExploreJobs(),
        loadCategories()
    ]);

    populateProfileForm();
});

// Switch Dashboard Tab
function switchDashboardTab(tabName, btn) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

    btn.classList.add('active');
    document.getElementById(`tab-${tabName}`).classList.add('active');
}

// Load Dashboard Metrics
async function loadStats() {
    try {
        const res = await fetch('/api/dashboard/stats');
        const data = await res.json();
        if (data.success && data.data) {
            const stats = data.data;
            document.getElementById('stat-total-apps').textContent = stats.totalApplications || 0;
            
            const breakdown = stats.statusBreakdown || {};
            const underReview = (breakdown.UNDER_REVIEW || 0) + (breakdown.APPLIED || 0);
            const shortlisted = (breakdown.SHORTLISTED || 0) + (breakdown.INTERVIEWING || 0);
            const offered = breakdown.OFFERED || 0;

            document.getElementById('stat-under-review').textContent = underReview;
            document.getElementById('stat-shortlisted').textContent = shortlisted;
            document.getElementById('stat-offered').textContent = offered;
        }
    } catch (e) {
        console.error("Failed to load dashboard metrics", e);
    }
}

// Load My Applications
async function loadMyApplications() {
    const tbody = document.getElementById('my-applications-body');
    const badgeCount = document.getElementById('badge-app-count');

    try {
        const res = await fetch('/api/applications/my-applications');
        const data = await res.json();
        if (data.success) {
            myApplications = data.data;
            badgeCount.textContent = myApplications.length;

            if (myApplications.length === 0) {
                tbody.innerHTML = `
                    <tr>
                        <td colspan="6" style="text-align: center; padding: 3rem;">
                            <div class="empty-state">
                                <div class="empty-state-icon">📄</div>
                                <h3>No job applications yet</h3>
                                <p>Explore open positions and submit your first application!</p>
                            </div>
                        </td>
                    </tr>
                `;
                return;
            }

            tbody.innerHTML = myApplications.map(app => {
                const job = app.job;
                const statusBadge = getStatusBadge(app.status);
                const hasResume = app.resumeFileName != null;

                return `
                    <tr>
                        <td>
                            <strong style="color: var(--text-main); font-size: 0.95rem;">${escapeHtml(job.title)}</strong>
                            <div style="color: var(--primary); font-size: 0.85rem; font-weight: 600;">${escapeHtml(job.companyName)}</div>
                            <div style="color: var(--text-muted); font-size: 0.8rem;">📍 ${escapeHtml(job.location)}</div>
                        </td>
                        <td>${formatDate(app.appliedAt)}</td>
                        <td>${statusBadge}</td>
                        <td style="max-width: 250px;">
                            ${app.recruiterNotes ? `<span style="font-size: 0.85rem; color: var(--text-main);">💬 ${escapeHtml(app.recruiterNotes)}</span>` : '<span style="color: var(--text-light); font-size: 0.85rem;">No feedback yet</span>'}
                        </td>
                        <td>
                            ${hasResume ? `
                                <a href="/api/applications/${app.id}/resume" class="btn btn-sm btn-secondary" title="Download uploaded resume">
                                    📥 ${escapeHtml(app.resumeFileName)}
                                </a>
                            ` : '<span style="color: var(--text-light); font-size: 0.85rem;">None</span>'}
                        </td>
                        <td style="text-align: right;">
                            ${app.status !== 'WITHDRAWN' && app.status !== 'OFFERED' ? `
                                <button class="btn btn-sm btn-danger" onclick="withdrawApplication(${app.id})">
                                    Withdraw
                                </button>
                            ` : '<span style="color: var(--text-light); font-size: 0.8rem;">Closed</span>'}
                        </td>
                    </tr>
                `;
            }).join('');
        }
    } catch (e) {
        showToast('Failed to load applications', 'error');
    }
}

// Withdraw application
async function withdrawApplication(appId) {
    if (!confirm('Are you sure you want to withdraw this application? This action cannot be undone.')) {
        return;
    }

    try {
        const res = await fetch(`/api/applications/${appId}/withdraw`, { method: 'DELETE' });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast('Application withdrawn successfully', 'success');
            await loadMyApplications();
            await loadStats();
        } else {
            showToast(data.message || 'Failed to withdraw application', 'error');
        }
    } catch (e) {
        showToast('Network error while withdrawing', 'error');
    }
}

// Load Categories
async function loadCategories() {
    try {
        const res = await fetch('/api/jobs/categories');
        const data = await res.json();
        if (data.success && data.data) {
            const select = document.getElementById('seeker-filter-category');
            data.data.forEach(cat => {
                const opt = document.createElement('option');
                opt.value = cat;
                opt.textContent = cat;
                select.appendChild(opt);
            });
        }
    } catch (e) {}
}

// Load Explore Jobs
async function loadExploreJobs() {
    try {
        const res = await fetch('/api/jobs');
        const data = await res.json();
        if (data.success) {
            availableJobs = data.data;
            renderExploreJobs(availableJobs);
        }
    } catch (e) {
        showToast('Failed to load job listings', 'error');
    }
}

function filterExploreJobs() {
    const keyword = document.getElementById('seeker-search-keyword').value.toLowerCase().trim();
    const category = document.getElementById('seeker-filter-category').value.toLowerCase();

    const filtered = availableJobs.filter(job => {
        const matchesKeyword = !keyword || 
            job.title.toLowerCase().includes(keyword) || 
            job.companyName.toLowerCase().includes(keyword) ||
            job.description.toLowerCase().includes(keyword) ||
            job.requirements.toLowerCase().includes(keyword);

        const matchesCategory = !category || job.category.toLowerCase() === category;

        return matchesKeyword && matchesCategory;
    });

    renderExploreJobs(filtered);
}

function renderExploreJobs(jobs) {
    const container = document.getElementById('explore-jobs-container');
    const countLabel = document.getElementById('explore-count');
    countLabel.textContent = `Showing ${jobs.length} available position${jobs.length === 1 ? '' : 's'}`;

    if (jobs.length === 0) {
        container.innerHTML = `
            <div class="empty-state" style="grid-column: 1 / -1;">
                <div class="empty-state-icon">🔍</div>
                <h3>No jobs matching criteria</h3>
            </div>
        `;
        return;
    }

    // Check which jobs the seeker has already applied to
    const appliedJobIds = new Set(myApplications.map(a => a.job.id));

    container.innerHTML = jobs.map(job => {
        const alreadyApplied = appliedJobIds.has(job.id);

        return `
            <div class="job-card">
                <div>
                    <div class="job-card-top">
                        <div>
                            <div class="job-company-badge">${escapeHtml(job.companyName)}</div>
                            <h3 class="job-title" onclick="openSeekerJobDetails(${job.id})">${escapeHtml(job.title)}</h3>
                        </div>
                        <span class="badge badge-info">${job.workplaceType}</span>
                    </div>

                    <div class="job-tags">
                        <span class="tag tag-primary">📍 ${escapeHtml(job.location)}</span>
                        <span class="tag tag-accent">💼 ${job.jobType}</span>
                        <span class="tag">⚡ ${escapeHtml(job.experienceLevel)}</span>
                    </div>

                    <p class="job-description-preview">${escapeHtml(job.description)}</p>
                </div>

                <div class="job-card-footer">
                    <div>
                        <div class="job-salary">${formatSalaryRange(job.minSalary, job.maxSalary, job.currency)}</div>
                        <div class="job-date">Posted ${formatDate(job.postedAt)}</div>
                    </div>
                    <div style="display: flex; gap: 0.5rem;">
                        <button class="btn btn-sm btn-secondary" onclick="openSeekerJobDetails(${job.id})">Details</button>
                        ${alreadyApplied ? `
                            <button class="btn btn-sm btn-secondary" disabled style="opacity: 0.7;">Applied ✓</button>
                        ` : `
                            <button class="btn btn-sm btn-primary" onclick="openSeekerApplyModal(${job.id})">Apply</button>
                        `}
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function openSeekerJobDetails(jobId) {
    const job = availableJobs.find(j => j.id === jobId);
    if (!job) return;

    document.getElementById('det-title').textContent = job.title;
    document.getElementById('det-company').textContent = job.companyName;
    document.getElementById('det-salary').textContent = formatSalaryRange(job.minSalary, job.maxSalary, job.currency);
    document.getElementById('det-location').textContent = `${job.location} (${job.workplaceType})`;
    document.getElementById('det-experience').textContent = job.experienceLevel;
    document.getElementById('det-description').textContent = job.description;
    document.getElementById('det-requirements').textContent = job.requirements;
    document.getElementById('det-benefits').textContent = job.benefits || 'Standard competitive benefits.';

    const applied = myApplications.some(a => a.job.id === job.id);
    const applyBtn = document.getElementById('det-apply-btn');
    if (applied) {
        applyBtn.textContent = 'Already Applied ✓';
        applyBtn.disabled = true;
    } else {
        applyBtn.textContent = 'Apply Now';
        applyBtn.disabled = false;
        applyBtn.onclick = () => {
            closeModal('seeker-job-modal');
            openSeekerApplyModal(job.id);
        };
    }

    openModal('seeker-job-modal');
}

function openSeekerApplyModal(jobId) {
    const job = availableJobs.find(j => j.id === jobId);
    if (!job) return;

    document.getElementById('seeker-apply-job-id').value = job.id;
    document.getElementById('seeker-modal-job-title').textContent = `${job.title} at ${job.companyName}`;
    document.getElementById('seeker-apply-cover').value = '';
    document.getElementById('seeker-resume-file').value = '';
    document.getElementById('seeker-resume-label').textContent = 'Click to select your resume';
    openModal('seeker-apply-modal');
}

function handleSeekerResumeSelected(input) {
    if (input.files && input.files[0]) {
        const file = input.files[0];
        document.getElementById('seeker-resume-label').innerHTML = `<strong>Selected:</strong> ${escapeHtml(file.name)} (${(file.size / 1024 / 1024).toFixed(2)} MB)`;
    }
}

async function handleSeekerApplySubmit(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-seeker-submit');
    const jobId = document.getElementById('seeker-apply-job-id').value;
    const cover = document.getElementById('seeker-apply-cover').value;
    const file = document.getElementById('seeker-resume-file').files[0];

    if (!file) {
        showToast('Please select a resume file', 'error');
        return;
    }

    const formData = new FormData();
    formData.append('jobId', jobId);
    formData.append('coverLetter', cover);
    formData.append('resume', file);

    btn.disabled = true;
    btn.textContent = 'Submitting...';

    try {
        const res = await fetch('/api/applications/apply', {
            method: 'POST',
            body: formData
        });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast('🎉 Application submitted successfully!', 'success');
            closeModal('seeker-apply-modal');
            await loadMyApplications();
            await loadStats();
            renderExploreJobs(availableJobs);
            // Switch to applications tab
            document.querySelector('.tabs-nav .tab-btn').click();
        } else {
            showToast(data.message || 'Application submission failed', 'error');
        }
    } catch (e) {
        showToast('Network error submitting application', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Submit Application';
    }
}

// Populate and Save Profile
function populateProfileForm() {
    if (!currentUser) return;
    document.getElementById('profile-fullname').value = currentUser.fullName || '';
    document.getElementById('profile-phone').value = currentUser.phone || '';
    document.getElementById('profile-email').value = currentUser.email || '';
    document.getElementById('profile-headline').value = currentUser.headline || '';
    document.getElementById('profile-experience').value = currentUser.experienceYears || 0;
    document.getElementById('profile-education').value = currentUser.education || '';
    document.getElementById('profile-skills').value = currentUser.skills || '';
}

async function saveProfile(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-save-profile');

    const payload = {
        fullName: document.getElementById('profile-fullname').value.trim(),
        phone: document.getElementById('profile-phone').value.trim(),
        headline: document.getElementById('profile-headline').value.trim(),
        experienceYears: parseInt(document.getElementById('profile-experience').value) || 0,
        education: document.getElementById('profile-education').value.trim(),
        skills: document.getElementById('profile-skills').value.trim()
    };

    btn.disabled = true;
    btn.textContent = 'Saving...';

    try {
        const res = await fetch('/api/auth/profile', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast('Profile updated successfully!', 'success');
            currentUser = data.data;
            document.getElementById('user-display-name').textContent = currentUser.fullName;
            if (currentUser.headline) {
                document.getElementById('user-display-headline').textContent = currentUser.headline;
            }
        } else {
            showToast(data.message || 'Failed to update profile', 'error');
        }
    } catch (e) {
        showToast('Network error updating profile', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Save Profile Changes';
    }
}

function getStatusBadge(status) {
    switch (status) {
        case 'APPLIED': return '<span class="badge badge-primary">Applied</span>';
        case 'UNDER_REVIEW': return '<span class="badge badge-warning">Under Review</span>';
        case 'SHORTLISTED': return '<span class="badge badge-info">Shortlisted</span>';
        case 'INTERVIEWING': return '<span class="badge badge-purple">Interviewing</span>';
        case 'OFFERED': return '<span class="badge badge-success">Offer Extended</span>';
        case 'REJECTED': return '<span class="badge badge-danger">Not Selected</span>';
        case 'WITHDRAWN': return '<span class="badge badge-secondary">Withdrawn</span>';
        default: return `<span class="badge badge-secondary">${status}</span>`;
    }
}
