/**
 * Recruiter Portal & ATS Logic
 */

let currentUser = null;
let recruiterJobs = [];
let allApplicants = [];

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await initUserNav();
    if (!currentUser) {
        window.location.href = '/login.html?role=RECRUITER&redirect=/recruiter-dashboard.html';
        return;
    }

    if (currentUser.role !== 'RECRUITER' && currentUser.role !== 'ADMIN') {
        window.location.href = '/seeker-dashboard.html';
        return;
    }

    // Company banner info
    const banner = document.getElementById('recruiter-company-banner');
    if (currentUser.companyName) {
        banner.textContent = `Hiring on behalf of ${currentUser.companyName} | ${currentUser.headline || 'Talent Lead'}`;
    }

    // Pre-fill company profile
    populateRecruiterProfileForm();

    // Load initial data
    await Promise.all([
        loadRecruiterStats(),
        loadRecruiterJobs(),
        loadRecruiterApplicants()
    ]);
});

// Switch Tabs
function switchRecruiterTab(tabName, btn) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

    btn.classList.add('active');
    document.getElementById(`tab-${tabName}`).classList.add('active');
}

// Load KPI Stats
async function loadRecruiterStats() {
    try {
        const res = await fetch('/api/dashboard/stats');
        const data = await res.json();
        if (data.success && data.data) {
            const stats = data.data;
            document.getElementById('stat-total-jobs').textContent = stats.totalJobs || 0;
            document.getElementById('stat-active-jobs').textContent = stats.activeJobs || 0;
            document.getElementById('stat-total-applicants').textContent = stats.totalApplications || 0;
            
            const inProgress = (stats.shortlistedCount || 0) + (stats.interviewingCount || 0);
            document.getElementById('stat-shortlisted-candidates').textContent = inProgress;
        }
    } catch (e) {
        console.error("Error loading recruiter stats", e);
    }
}

// Load Recruiter's Jobs
async function loadRecruiterJobs() {
    const tbody = document.getElementById('recruiter-jobs-body');
    const badge = document.getElementById('badge-jobs-count');

    try {
        const res = await fetch('/api/jobs/my-jobs');
        const data = await res.json();
        if (data.success) {
            recruiterJobs = data.data;
            badge.textContent = recruiterJobs.length;

            // Also populate the filter dropdown in ATS tab
            populateAtsJobFilter(recruiterJobs);

            if (recruiterJobs.length === 0) {
                tbody.innerHTML = `
                    <tr>
                        <td colspan="7" style="text-align: center; padding: 3rem;">
                            <div class="empty-state">
                                <div class="empty-state-icon">💼</div>
                                <h3>No job openings created yet</h3>
                                <p>Post your first job opening to start receiving qualified applicants!</p>
                                <button class="btn btn-primary" onclick="openCreateJobModal()" style="margin-top: 1rem;">
                                    ➕ Post Your First Job
                                </button>
                            </div>
                        </td>
                    </tr>
                `;
                return;
            }

            tbody.innerHTML = recruiterJobs.map(job => {
                const isActive = Boolean(job.isActive);
                const statusBadge = isActive 
                    ? '<span class="badge badge-success">Active</span>' 
                    : '<span class="badge badge-secondary">Closed</span>';

                return `
                    <tr>
                        <td>
                            <strong style="font-size: 0.95rem; color: var(--text-main);">${escapeHtml(job.title)}</strong>
                            <div style="font-size: 0.8rem; color: var(--text-muted);">${escapeHtml(job.category)}</div>
                        </td>
                        <td>
                            <div>📍 ${escapeHtml(job.location)}</div>
                            <span class="tag tag-accent" style="margin-top: 0.2rem;">${formatWorkplace(job.workplaceType)}</span>
                        </td>
                        <td>${formatSalaryRange(job.minSalary, job.maxSalary, job.currency)}</td>
                        <td>${statusBadge}</td>
                        <td>
                            <button class="btn btn-sm btn-outline-primary" onclick="filterAtsByJob(${job.id})" title="View candidates for this job">
                                👥 View
                            </button>
                        </td>
                        <td>${formatDate(job.postedAt)}</td>
                        <td style="text-align: right;">
                            <div style="display: flex; gap: 0.35rem; justify-content: flex-end;">
                                <button class="btn btn-sm btn-secondary" onclick="openEditJobModal(${job.id})" title="Edit Job Details">
                                    ✏️ Edit
                                </button>
                                <button class="btn btn-sm ${isActive ? 'btn-secondary' : 'btn-success'}" onclick="toggleJobStatus(${job.id})" title="Toggle Active / Closed">
                                    ${isActive ? '⏸️ Close' : '▶️ Reopen'}
                                </button>
                                <button class="btn btn-sm btn-danger" onclick="deleteJob(${job.id})" title="Delete Posting">
                                    🗑️
                                </button>
                            </div>
                        </td>
                    </tr>
                `;
            }).join('');
        }
    } catch (e) {
        showToast('Failed to load recruiter jobs', 'error');
    }
}

// Populate ATS job filter
function populateAtsJobFilter(jobs) {
    const select = document.getElementById('ats-filter-job');
    const currentVal = select.value;
    select.innerHTML = '<option value="">All Jobs</option>';
    jobs.forEach(j => {
        const opt = document.createElement('option');
        opt.value = j.id;
        opt.textContent = `${j.title} (${j.location})`;
        select.appendChild(opt);
    });
    select.value = currentVal;
}

function filterAtsByJob(jobId) {
    // Switch to ATS tab and set dropdown
    const atsTabBtn = document.querySelectorAll('.tabs-nav .tab-btn')[1];
    switchRecruiterTab('ats', atsTabBtn);

    document.getElementById('ats-filter-job').value = jobId;
    loadRecruiterApplicants();
}

// Toggle Job Status
async function toggleJobStatus(jobId) {
    try {
        const res = await fetch(`/api/jobs/${jobId}/toggle-status`, { method: 'PUT' });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast(data.message, 'success');
            await loadRecruiterJobs();
            await loadRecruiterStats();
        } else {
            showToast(data.message || 'Failed to update job status', 'error');
        }
    } catch (e) {
        showToast('Network error updating job status', 'error');
    }
}

// Delete Job
async function deleteJob(jobId) {
    if (!confirm('Are you sure you want to delete this job posting? All corresponding applications will also be deleted.')) {
        return;
    }

    try {
        const res = await fetch(`/api/jobs/${jobId}`, { method: 'DELETE' });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast('Job listing deleted successfully', 'success');
            await loadRecruiterJobs();
            await loadRecruiterStats();
            await loadRecruiterApplicants();
        } else {
            showToast(data.message || 'Failed to delete job', 'error');
        }
    } catch (e) {
        showToast('Network error deleting job', 'error');
    }
}

// Job Form (Create / Edit)
function openCreateJobModal() {
    document.getElementById('job-id').value = '';
    document.getElementById('job-modal-title').textContent = 'Post New Job Opening';
    document.getElementById('job-title').value = '';
    document.getElementById('job-company').value = currentUser.companyName || '';
    document.getElementById('job-location').value = '';
    document.getElementById('job-category').value = 'Software Engineering';
    document.getElementById('job-experience-level').value = 'Mid Level';
    document.getElementById('job-workplace-type').value = 'HYBRID';
    document.getElementById('job-type').value = 'FULL_TIME';
    document.getElementById('job-min-salary').value = '';
    document.getElementById('job-max-salary').value = '';
    document.getElementById('job-deadline').value = '';
    document.getElementById('job-description').value = '';
    document.getElementById('job-requirements').value = '';
    document.getElementById('job-benefits').value = '';
    openModal('job-modal');
}

function openEditJobModal(jobId) {
    const job = recruiterJobs.find(j => j.id === jobId);
    if (!job) return;

    document.getElementById('job-id').value = job.id;
    document.getElementById('job-modal-title').textContent = 'Edit Job Posting';
    document.getElementById('job-title').value = job.title;
    document.getElementById('job-company').value = job.companyName;
    document.getElementById('job-location').value = job.location;
    document.getElementById('job-category').value = job.category;
    document.getElementById('job-experience-level').value = job.experienceLevel;
    document.getElementById('job-workplace-type').value = job.workplaceType;
    document.getElementById('job-type').value = job.jobType;
    document.getElementById('job-min-salary').value = job.minSalary || '';
    document.getElementById('job-max-salary').value = job.maxSalary || '';
    document.getElementById('job-deadline').value = job.deadline || '';
    document.getElementById('job-description').value = job.description;
    document.getElementById('job-requirements').value = job.requirements;
    document.getElementById('job-benefits').value = job.benefits || '';
    openModal('job-modal');
}

async function handleJobFormSubmit(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-save-job');
    const jobId = document.getElementById('job-id').value;

    const payload = {
        title: document.getElementById('job-title').value.trim(),
        companyName: document.getElementById('job-company').value.trim(),
        location: document.getElementById('job-location').value.trim(),
        category: document.getElementById('job-category').value.trim(),
        experienceLevel: document.getElementById('job-experience-level').value,
        workplaceType: document.getElementById('job-workplace-type').value,
        jobType: document.getElementById('job-type').value,
        minSalary: document.getElementById('job-min-salary').value ? parseFloat(document.getElementById('job-min-salary').value) : null,
        maxSalary: document.getElementById('job-max-salary').value ? parseFloat(document.getElementById('job-max-salary').value) : null,
        deadline: document.getElementById('job-deadline').value || null,
        description: document.getElementById('job-description').value.trim(),
        requirements: document.getElementById('job-requirements').value.trim(),
        benefits: document.getElementById('job-benefits').value.trim()
    };

    btn.disabled = true;
    btn.textContent = 'Saving...';

    const isEdit = Boolean(jobId);
    const url = isEdit ? `/api/jobs/${jobId}` : '/api/jobs';
    const method = isEdit ? 'PUT' : 'POST';

    try {
        const res = await fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        const data = await res.json();
        if (res.ok && data.success) {
            showToast(isEdit ? 'Job posting updated!' : '🎉 New job posted successfully!', 'success');
            closeModal('job-modal');
            await loadRecruiterJobs();
            await loadRecruiterStats();
        } else {
            showToast(data.message || 'Failed to save job posting', 'error');
        }
    } catch (e) {
        showToast('Network error while saving job', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Save Job Posting';
    }
}

// Load Applicants in ATS
async function loadRecruiterApplicants() {
    const tbody = document.getElementById('ats-applicants-body');
    const badge = document.getElementById('badge-applicants-count');
    const countLabel = document.getElementById('ats-count-label');

    const jobId = document.getElementById('ats-filter-job').value;
    const status = document.getElementById('ats-filter-status').value;

    const params = new URLSearchParams();
    if (jobId) params.append('jobId', jobId);
    if (status) params.append('status', status);

    try {
        const res = await fetch(`/api/applications/recruiter/all?${params.toString()}`);
        const data = await res.json();
        if (data.success) {
            allApplicants = data.data;
            badge.textContent = allApplicants.length;
            countLabel.textContent = `Showing ${allApplicants.length} candidate${allApplicants.length === 1 ? '' : 's'}`;

            if (allApplicants.length === 0) {
                tbody.innerHTML = `
                    <tr>
                        <td colspan="7" style="text-align: center; padding: 3rem;">
                            <div class="empty-state">
                                <div class="empty-state-icon">👥</div>
                                <h3>No candidates found</h3>
                                <p>No applications match the selected job and status filters.</p>
                            </div>
                        </td>
                    </tr>
                `;
                return;
            }

            tbody.innerHTML = allApplicants.map(app => {
                const applicant = app.applicant;
                const job = app.job;
                const hasResume = app.resumeFileName != null;

                return `
                    <tr>
                        <td>
                            <strong style="font-size: 0.95rem; color: var(--text-main);">${escapeHtml(applicant.fullName)}</strong>
                            <div style="font-size: 0.85rem; color: var(--primary);">${escapeHtml(applicant.headline || 'Job Candidate')}</div>
                            <div style="font-size: 0.8rem; color: var(--text-muted);">
                                ✉️ ${escapeHtml(applicant.email)} ${applicant.phone ? ' | 📞 ' + escapeHtml(applicant.phone) : ''}
                            </div>
                            ${applicant.skills ? `<div style="font-size: 0.75rem; color: var(--secondary); margin-top: 0.2rem;">💡 ${escapeHtml(applicant.skills)}</div>` : ''}
                        </td>
                        <td>
                            <strong style="color: var(--text-main); font-size: 0.9rem;">${escapeHtml(job.title)}</strong>
                            <div style="font-size: 0.8rem; color: var(--text-muted);">${escapeHtml(job.location)}</div>
                        </td>
                        <td>${formatDate(app.appliedAt)}</td>
                        <td>
                            ${hasResume ? `
                                <a href="/api/applications/${app.id}/resume" class="btn btn-sm btn-secondary" title="Download candidate resume">
                                    📥 Resume
                                </a>
                            ` : '<span style="color: var(--text-light); font-size: 0.85rem;">None</span>'}
                        </td>
                        <td>
                            ${app.coverLetter ? `
                                <button class="btn btn-sm btn-secondary" onclick="viewCandidateNote('${escapeHtml(applicant.fullName)}', \`${escapeHtml(app.coverLetter)}\`)">
                                    👁️ View Note
                                </button>
                            ` : '<span style="color: var(--text-light); font-size: 0.85rem;">None</span>'}
                        </td>
                        <td>
                            ${getStatusBadge(app.status)}
                            ${app.recruiterNotes ? `<div style="font-size: 0.75rem; color: var(--text-muted); margin-top: 0.25rem;">Note: ${escapeHtml(app.recruiterNotes)}</div>` : ''}
                        </td>
                        <td style="text-align: right;">
                            <button class="btn btn-sm btn-outline-primary" onclick="openStatusModal(${app.id}, '${escapeHtml(applicant.fullName)}', '${app.status}', \`${escapeHtml(app.recruiterNotes || '')}\`)">
                                ⚙️ Update
                            </button>
                        </td>
                    </tr>
                `;
            }).join('');
        }
    } catch (e) {
        showToast('Failed to load candidate applications', 'error');
    }
}

function viewCandidateNote(name, note) {
    document.getElementById('note-modal-candidate-name').textContent = `Note from ${name}`;
    document.getElementById('note-modal-text').textContent = note;
    openModal('candidate-note-modal');
}

function openStatusModal(appId, candidateName, currentStatus, currentNotes) {
    document.getElementById('status-app-id').value = appId;
    document.getElementById('status-candidate-name').value = candidateName;
    document.getElementById('status-select-stage').value = currentStatus;
    document.getElementById('status-notes').value = currentNotes || '';
    openModal('status-update-modal');
}

async function handleStatusSubmit(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-submit-status');
    const appId = document.getElementById('status-app-id').value;
    const status = document.getElementById('status-select-stage').value;
    const recruiterNotes = document.getElementById('status-notes').value.trim();

    btn.disabled = true;
    btn.textContent = 'Updating...';

    try {
        const res = await fetch(`/api/applications/${appId}/status`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ status, recruiterNotes })
        });

        const data = await res.json();
        if (res.ok && data.success) {
            showToast('Candidate status updated successfully!', 'success');
            closeModal('status-update-modal');
            await loadRecruiterApplicants();
            await loadRecruiterStats();
        } else {
            showToast(data.message || 'Failed to update candidate status', 'error');
        }
    } catch (e) {
        showToast('Network error while updating status', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Save Status';
    }
}

// Company Profile
function populateRecruiterProfileForm() {
    if (!currentUser) return;
    document.getElementById('rec-profile-name').value = currentUser.fullName || '';
    document.getElementById('rec-profile-phone').value = currentUser.phone || '';
    document.getElementById('rec-profile-email').value = currentUser.email || '';
    document.getElementById('rec-profile-company').value = currentUser.companyName || '';
    document.getElementById('rec-profile-website').value = currentUser.companyWebsite || '';
    document.getElementById('rec-profile-headline').value = currentUser.headline || '';
}

async function saveRecruiterProfile(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-save-rec-profile');

    const payload = {
        fullName: document.getElementById('rec-profile-name').value.trim(),
        phone: document.getElementById('rec-profile-phone').value.trim(),
        companyName: document.getElementById('rec-profile-company').value.trim(),
        companyWebsite: document.getElementById('rec-profile-website').value.trim(),
        headline: document.getElementById('rec-profile-headline').value.trim()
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
            showToast('Company profile updated successfully!', 'success');
            currentUser = data.data;
            document.getElementById('recruiter-company-banner').textContent = 
                `Hiring on behalf of ${currentUser.companyName} | ${currentUser.headline || 'Talent Lead'}`;
        } else {
            showToast(data.message || 'Failed to update profile', 'error');
        }
    } catch (e) {
        showToast('Network error updating company profile', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Save Company Profile';
    }
}

function formatWorkplace(val) {
    if (val === 'ON_SITE') return 'On-site';
    if (val === 'REMOTE') return 'Remote';
    if (val === 'HYBRID') return 'Hybrid';
    return val;
}

function getStatusBadge(status) {
    switch (status) {
        case 'APPLIED': return '<span class="badge badge-primary">Applied</span>';
        case 'UNDER_REVIEW': return '<span class="badge badge-warning">Under Review</span>';
        case 'SHORTLISTED': return '<span class="badge badge-info">Shortlisted</span>';
        case 'INTERVIEWING': return '<span class="badge badge-purple">Interviewing</span>';
        case 'OFFERED': return '<span class="badge badge-success">Offer Extended</span>';
        case 'REJECTED': return '<span class="badge badge-danger">Rejected</span>';
        case 'WITHDRAWN': return '<span class="badge badge-secondary">Withdrawn</span>';
        default: return `<span class="badge badge-secondary">${status}</span>`;
    }
}
