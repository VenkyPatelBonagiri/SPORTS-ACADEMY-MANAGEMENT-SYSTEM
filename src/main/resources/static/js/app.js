/**
 * Main Application Logic for Sports Academy Management System
 */

// Global State
let currentPage = 'dashboard';
let appData = {
  students: [], coaches: [], sports: [],
  enrollments: [], sessions: [], payments: []
};
let editingItemId = null;
let deletingItemId = null;
let currentEntity = null; // 'students', 'coaches', etc.

// DOM Elements
const sidebar = document.getElementById('sidebar');
const topbarDate = document.getElementById('topbar-date');
const pageTitle = document.getElementById('page-title');
const pageSubtitle = document.getElementById('page-subtitle');
const topbarAddBtn = document.getElementById('topbar-add-btn');
const topbarAddLabel = document.getElementById('topbar-add-label');
const apiStatusText = document.getElementById('status-text');
const apiStatusDot = document.getElementById('status-dot');
const toastEl = document.getElementById('toast');
const toastMsg = document.getElementById('toast-msg');

// Initialize App
document.addEventListener('DOMContentLoaded', async () => {
  setupDate();
  setupNavigation();
  await checkApiStatus();
  if (apiStatusText.innerText === 'System Online') {
    checkAuthAndLoad();
  }
});

async function checkAuthAndLoad() {
    const adminId = localStorage.getItem('sams_admin_id');
    if (adminId) {
        document.getElementById('auth-screen').style.display = 'none';
        document.getElementById('app-wrapper').style.display = 'flex';
        await loadAllData();
    } else {
        document.getElementById('auth-screen').style.display = 'flex';
        document.getElementById('app-wrapper').style.display = 'none';
    }
}

// Authentication Logic
async function handleAuth(e, type) {
    e.preventDefault();
    const btn = e.target.querySelector('button[type="submit"]');
    const originalText = btn.innerText;
    btn.innerText = 'Please wait...';
    btn.disabled = true;

    try {
        if (type === 'login') {
            const email = document.getElementById('l_email').value;
            const password = document.getElementById('l_password').value;
            const res = await api.auth.login(email, password);
            localStorage.setItem('sams_admin_id', res.adminId);
            localStorage.setItem('sams_admin_name', res.name);
            showToast(res.message);
        } else {
            const name = document.getElementById('r_name').value;
            const email = document.getElementById('r_email').value;
            const password = document.getElementById('r_password').value;
            await api.auth.register(name, email, password);
            showToast('Registration successful! Please sign in.');
            toggleAuthView('login');
        }
        
        if (type === 'login') {
            await checkAuthAndLoad();
        }
    } catch (err) {
        showToast(err.message, 'error');
    } finally {
        btn.innerText = originalText;
        btn.disabled = false;
    }
}

function toggleAuthView(view) {
    if (view === 'login') {
        document.getElementById('register-form').style.display = 'none';
        document.getElementById('login-form').style.display = 'block';
    } else {
        document.getElementById('login-form').style.display = 'none';
        document.getElementById('register-form').style.display = 'block';
    }
}

function logoutAdmin() {
    localStorage.removeItem('sams_admin_id');
    localStorage.removeItem('sams_admin_name');
    appData = { students: [], coaches: [], sports: [], enrollments: [], sessions: [], payments: [] };
    document.getElementById('auth-screen').style.display = 'flex';
    document.getElementById('app-wrapper').style.display = 'none';
    showToast('Logged out successfully');
}

// Setup Current Date in Header
function setupDate() {
  const options = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
  topbarDate.innerText = new Date().toLocaleDateString('en-US', options);
}

// Side Navigation
function setupNavigation() {
  document.querySelectorAll('.nav-item').forEach(btn => {
    btn.addEventListener('click', (e) => {
      const pageId = e.currentTarget.getAttribute('data-page');
      goToPage(pageId);
      if (window.innerWidth <= 1024) toggleSidebar();
    });
  });
}

function goToPage(pageId) {
  // Update Nav Active State
  document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
  document.getElementById(`nav-${pageId}`).classList.add('active');

  // Update Sections
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.getElementById(`page-${pageId}`).classList.add('active');

  currentPage = pageId;

  // Update Header & Buttons
  const titles = {
    dashboard:   { t: 'Dashboard', s: 'Overview of the Sports Academy' },
    students:    { t: 'Students', s: 'Manage academy athletes and members', add: 'Student' },
    coaches:     { t: 'Coaches', s: 'Manage coaching staff and trainers', add: 'Coach' },
    sports:      { t: 'Sports Programs', s: 'Manage available sports and fees', add: 'Sport' },
    enrollments: { t: 'Enrollments', s: 'Manage student sport enrollments', add: 'Enrollment' },
    sessions:    { t: 'Training Sessions', s: 'Schedule and manage training classes', add: 'Session' },
    payments:    { t: 'Fee Payments', s: 'Track student fee transactions', add: 'Payment' }
  };

  const info = titles[pageId];
  pageTitle.innerText = info.t;
  pageSubtitle.innerText = info.s;

  if (pageId === 'dashboard') {
    topbarAddBtn.style.display = 'none';
  } else {
    topbarAddBtn.style.display = 'inline-flex';
    topbarAddLabel.innerText = `Add ${info.add}`;
    currentEntity = pageId;
  }
}

function toggleSidebar() {
  sidebar.classList.toggle('open');
}

// API Connection Status
async function checkApiStatus() {
  const isOnline = await api.checkHealth();
  if (isOnline) {
    apiStatusDot.className = 'status-dot online';
    apiStatusText.innerText = 'System Online';
  } else {
    apiStatusDot.className = 'status-dot offline';
    apiStatusText.innerText = 'System Offline';
    showToast('Cannot connect to backend server. Make sure Spring Boot is running.', 'error');
  }
}

// Load All Data
async function loadAllData() {
  try {
    const [st, co, sp, en, se, pa] = await Promise.all([
      api.students.getAll(), api.coaches.getAll(),  api.sports.getAll(),
      api.enrollments.getAll(), api.sessions.getAll(), api.payments.getAll()
    ]);
    
    appData = { students: st, coaches: co, sports: sp, enrollments: en, sessions: se, payments: pa };

    updateBadges();
    updateDashboardStats();
    
    renderStudentsTable();
    renderCoachesTable();
    renderSportsTable();
    renderEnrollmentsTable();
    renderSessionsTable();
    renderPaymentsTable();

  } catch (err) {
    showToast('Error loading data: ' + err.message, 'error');
  }
}

function updateBadges() {
  document.getElementById('badge-students').innerText = appData.students.length;
  document.getElementById('badge-coaches').innerText = appData.coaches.length;
  document.getElementById('badge-sports').innerText = appData.sports.length;
  document.getElementById('badge-enrollments').innerText = appData.enrollments.length;
  document.getElementById('badge-sessions').innerText = appData.sessions.length;
  document.getElementById('badge-payments').innerText = appData.payments.length;
}

function updateDashboardStats() {
  document.getElementById('stat-students').innerText = appData.students.length;
  document.getElementById('stat-coaches').innerText = appData.coaches.filter(c => c.status === 'ACTIVE').length;
  document.getElementById('stat-sports').innerText = appData.sports.length;
  document.getElementById('stat-enrollments').innerText = appData.enrollments.length;
  document.getElementById('stat-sessions').innerText = appData.sessions.filter(s => s.status === 'SCHEDULED' || s.status === 'ONGOING').length;
  document.getElementById('stat-payments').innerText = appData.payments.length;
}

// Toast Notifications
function showToast(msg, type = 'success') {
  toastMsg.innerText = msg;
  toastEl.className = `toast show ${type}`;
  const iconHtml = type === 'success' 
    ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="18" height="18"><polyline points="20 6 9 17 4 12"></polyline></svg>'
    : '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="18" height="18"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>';
  document.getElementById('toast-icon').innerHTML = iconHtml;
  
  setTimeout(() => { toastEl.classList.remove('show'); }, 4000);
}

// Table Filtering
function filterTable(tableId, query) {
  const term = query.toLowerCase();
  const rows = document.querySelectorAll(`#${tableId} tbody tr`);
  rows.forEach(row => {
    if (row.classList.contains('loading-row')) return;
    const text = row.innerText.toLowerCase();
    row.style.display = text.includes(term) ? '' : 'none';
  });
}

// Badges Html Generator
function getStatusBadge(status) {
  const safeStatus = (status || '').toLowerCase();
  return `<span class="status-badge badge-${safeStatus}">${status}</span>`;
}

// Action Buttons Generator
function getRowActions(id, entity) {
  return `
    <div class="actions-cell">
      <button class="btn-icon btn-edit" title="Edit" onclick="openEditModal('${entity}', ${id})">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
      </button>
      <button class="btn-icon btn-del" title="Delete" onclick="openConfirmDelete('${entity}', ${id})">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 6h18"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/><line x1="10" y1="11" x2="10" y2="17"/><line x1="14" y1="11" x2="14" y2="17"/></svg>
      </button>
    </div>
  `;
}

// ============================================
// TABLE RENDERING
// ============================================

function renderStudentsTable() {
  const tb = document.getElementById('students-tbody');
  if (appData.students.length === 0) { tb.innerHTML = `<tr><td colspan="8" class="loading-row">No students found.</td></tr>`; return; }
  
  tb.innerHTML = appData.students.map(s => `
    <tr>
      <td>#${s.id}</td>
      <td style="font-weight:600">${s.firstName} ${s.lastName}</td>
      <td>${s.email}</td>
      <td>${s.phone}</td>
      <td>${s.dateOfBirth}</td>
      <td>${s.gender}</td>
      <td>${getStatusBadge(s.status)}</td>
      <td>${getRowActions(s.id, 'students')}</td>
    </tr>
  `).join('');
}

function renderCoachesTable() {
  const tb = document.getElementById('coaches-tbody');
  if (appData.coaches.length === 0) { tb.innerHTML = `<tr><td colspan="8" class="loading-row">No coaches found.</td></tr>`; return; }
  
  tb.innerHTML = appData.coaches.map(c => `
    <tr>
      <td>#${c.id}</td>
      <td style="font-weight:600">${c.firstName} ${c.lastName}</td>
      <td>${c.email}</td>
      <td>${c.specialization}</td>
      <td>${c.experienceYears || 0} Yrs</td>
      <td>$${c.salary}</td>
      <td>${getStatusBadge(c.status)}</td>
      <td>${getRowActions(c.id, 'coaches')}</td>
    </tr>
  `).join('');
}

function renderSportsTable() {
  const tb = document.getElementById('sports-tbody');
  if (appData.sports.length === 0) { tb.innerHTML = `<tr><td colspan="8" class="loading-row">No sports found.</td></tr>`; return; }
  
  tb.innerHTML = appData.sports.map(s => `
    <tr>
      <td>#${s.id}</td>
      <td style="font-weight:600">${s.name}</td>
      <td>${s.category}</td>
      <td>$${s.monthlyFee}/mo</td>
      <td>${s.maxStudents} cap</td>
      <td>${s.venue || '-'}</td>
      <td>${getStatusBadge(s.status)}</td>
      <td>${getRowActions(s.id, 'sports')}</td>
    </tr>
  `).join('');
}

function renderEnrollmentsTable() {
  const tb = document.getElementById('enrollments-tbody');
  if (appData.enrollments.length === 0) { tb.innerHTML = `<tr><td colspan="8" class="loading-row">No enrollments found.</td></tr>`; return; }
  
  tb.innerHTML = appData.enrollments.map(e => `
    <tr>
      <td>#${e.id}</td>
      <td style="font-weight:600">${e.student.firstName} ${e.student.lastName}</td>
      <td>${e.sport.name}</td>
      <td>${e.coach ? e.coach.firstName : '-'}</td>
      <td>${e.enrollmentDate}</td>
      <td>${e.endDate || '-'}</td>
      <td>${getStatusBadge(e.status)}</td>
      <td>${getRowActions(e.id, 'enrollments')}</td>
    </tr>
  `).join('');
}

function renderSessionsTable() {
  const tb = document.getElementById('sessions-tbody');
  if (appData.sessions.length === 0) { tb.innerHTML = `<tr><td colspan="9" class="loading-row">No sessions found.</td></tr>`; return; }
  
  tb.innerHTML = appData.sessions.map(s => `
    <tr>
      <td>#${s.id}</td>
      <td style="font-weight:600">${s.title}</td>
      <td>${s.sport.name}</td>
      <td>${s.coach.firstName}</td>
      <td>${s.sessionDate}</td>
      <td>${s.startTime.substring(0,5)} - ${s.endTime.substring(0,5)}</td>
      <td>${s.venue || '-'}</td>
      <td>${getStatusBadge(s.status)}</td>
      <td>${getRowActions(s.id, 'sessions')}</td>
    </tr>
  `).join('');
}

function renderPaymentsTable() {
  const tb = document.getElementById('payments-tbody');
  if (appData.payments.length === 0) { tb.innerHTML = `<tr><td colspan="9" class="loading-row">No payments found.</td></tr>`; return; }
  
  tb.innerHTML = appData.payments.map(p => `
    <tr>
      <td>#${p.id}</td>
      <td style="font-weight:600">${p.student.firstName} ${p.student.lastName}</td>
      <td>${p.sport.name}</td>
      <td style="font-weight:700; color:var(--success)">$${p.amount}</td>
      <td>${p.paymentMethod}</td>
      <td>${p.monthYear || '-'}</td>
      <td>${p.paymentDate}</td>
      <td>${getStatusBadge(p.status)}</td>
      <td>${getRowActions(p.id, 'payments')}</td>
    </tr>
  `).join('');
}


// ============================================
// MODALS & FORMS
// ============================================

const modalOverlay = document.getElementById('modal-overlay');
const modalTitle = document.getElementById('modal-title');
const modalBody = document.getElementById('modal-body');

const confirmOverlay = document.getElementById('confirm-overlay');

function closeModalDirect() { modalOverlay.classList.remove('open'); editingItemId = null; }
function closeModal(e) { if (e.target === modalOverlay) closeModalDirect(); }

function closeConfirmDirect() { confirmOverlay.classList.remove('open'); deletingItemId = null; }
function closeConfirm(e) { if (e.target === confirmOverlay) closeConfirmDirect(); }

function openAddModal() {
  editingItemId = null;
  modalTitle.innerText = `Add New ${currentEntity.slice(0, -1).replace(/^\w/, c => c.toUpperCase())}`;
  buildForm(currentEntity, null);
  modalOverlay.classList.add('open');
}

function openEditModal(entity, id) {
  editingItemId = id;
  currentEntity = entity;
  modalTitle.innerText = `Edit ${currentEntity.slice(0, -1).replace(/^\w/, c => c.toUpperCase())}`;
  const item = appData[entity].find(x => x.id === id);
  buildForm(entity, item);
  modalOverlay.classList.add('open');
}

function openConfirmDelete(entity, id) {
  currentEntity = entity;
  deletingItemId = id;
  confirmOverlay.classList.add('open');
}

document.getElementById('confirm-delete-btn').addEventListener('click', async () => {
  if (!deletingItemId) return;
  try {
    await api[currentEntity].delete(deletingItemId);
    showToast('Record deleted successfully');
    closeConfirmDirect();
    await loadAllData();
  } catch(err) {
    showToast(err.message, 'error');
  }
});

// Form Builder HTML
function buildForm(entity, data = null) {
  const isEdit = !!data;
  let html = `<form id="entity-form" onsubmit="handleFormSubmit(event)">`;

  if (entity === 'students') {
    html += `
      <div class="form-grid">
        <div class="form-group"><label class="form-label">First Name <span class="required">*</span></label><input type="text" id="f_firstName" class="form-input" required value="${data?.firstName||''}"></div>
        <div class="form-group"><label class="form-label">Last Name <span class="required">*</span></label><input type="text" id="f_lastName" class="form-input" required value="${data?.lastName||''}"></div>
        <div class="form-group"><label class="form-label">Email <span class="required">*</span></label><input type="email" id="f_email" class="form-input" required value="${data?.email||''}"></div>
        <div class="form-group"><label class="form-label">Phone <span class="required">*</span></label><input type="text" id="f_phone" class="form-input" required pattern="^[6-9]\\d{9}$" value="${data?.phone||''}" placeholder="10-digit number"></div>
        <div class="form-group"><label class="form-label">Date of Birth <span class="required">*</span></label><input type="date" id="f_dob" class="form-input" required value="${data?.dateOfBirth||''}"></div>
        <div class="form-group"><label class="form-label">Gender <span class="required">*</span></label>
          <select id="f_gender" class="form-select" required>
            <option value="Male" ${data?.gender==='Male'?'selected':''}>Male</option>
            <option value="Female" ${data?.gender==='Female'?'selected':''}>Female</option>
            <option value="Other" ${data?.gender==='Other'?'selected':''}>Other</option>
          </select>
        </div>
        <div class="form-group full-span"><label class="form-label">Address <span class="required">*</span></label><input type="text" id="f_address" class="form-input" required value="${data?.address||''}"></div>
        <div class="form-group"><label class="form-label">Guardian Name</label><input type="text" id="f_gName" class="form-input" value="${data?.guardianName||''}"></div>
        <div class="form-group"><label class="form-label">Guardian Phone</label><input type="text" id="f_gPhone" class="form-input" value="${data?.guardianPhone||''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="ACTIVE" ${data?.status==='ACTIVE'?'selected':''}>Active</option>
            <option value="INACTIVE" ${data?.status==='INACTIVE'?'selected':''}>Inactive</option>
            <option value="SUSPENDED" ${data?.status==='SUSPENDED'?'selected':''}>Suspended</option>
          </select>
        </div>
      </div>
    `;
  } else if (entity === 'coaches') {
    html += `
      <div class="form-grid">
        <div class="form-group"><label class="form-label">First Name <span class="required">*</span></label><input type="text" id="f_firstName" class="form-input" required value="${data?.firstName||''}"></div>
        <div class="form-group"><label class="form-label">Last Name <span class="required">*</span></label><input type="text" id="f_lastName" class="form-input" required value="${data?.lastName||''}"></div>
        <div class="form-group"><label class="form-label">Email <span class="required">*</span></label><input type="email" id="f_email" class="form-input" required value="${data?.email||''}"></div>
        <div class="form-group"><label class="form-label">Phone <span class="required">*</span></label><input type="text" id="f_phone" class="form-input" required value="${data?.phone||''}"></div>
        <div class="form-group"><label class="form-label">Specialization <span class="required">*</span></label><input type="text" id="f_spec" class="form-input" required value="${data?.specialization||''}"></div>
        <div class="form-group"><label class="form-label">Experience (Years)</label><input type="number" id="f_exp" class="form-input" min="0" value="${data?.experienceYears||''}"></div>
        <div class="form-group"><label class="form-label">Salary <span class="required">*</span></label><input type="number" id="f_salary" class="form-input" step="0.01" min="1" required value="${data?.salary||''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="ACTIVE" ${data?.status==='ACTIVE'?'selected':''}>Active</option>
            <option value="INACTIVE" ${data?.status==='INACTIVE'?'selected':''}>Inactive</option>
            <option value="ON_LEAVE" ${data?.status==='ON_LEAVE'?'selected':''}>On Leave</option>
          </select>
        </div>
        <div class="form-group full-span"><label class="form-label">Qualification</label><input type="text" id="f_qual" class="form-input" value="${data?.qualification||''}"></div>
      </div>
    `;
  } else if (entity === 'sports') {
    html += `
      <div class="form-grid">
        <div class="form-group"><label class="form-label">Sport Name <span class="required">*</span></label><input type="text" id="f_name" class="form-input" required value="${data?.name||''}"></div>
        <div class="form-group"><label class="form-label">Category <span class="required">*</span></label><input type="text" id="f_cat" class="form-input" required value="${data?.category||''}" placeholder="e.g. Team, Individual"></div>
        <div class="form-group"><label class="form-label">Monthly Fee ($) <span class="required">*</span></label><input type="number" id="f_fee" class="form-input" step="0.01" min="0.1" required value="${data?.monthlyFee||''}"></div>
        <div class="form-group"><label class="form-label">Max Students</label><input type="number" id="f_cap" class="form-input" min="1" value="${data?.maxStudents||''}"></div>
        <div class="form-group"><label class="form-label">Duration (Weeks)</label><input type="number" id="f_dur" class="form-input" min="1" value="${data?.durationWeeks||''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="AVAILABLE" ${data?.status==='AVAILABLE'?'selected':''}>Available</option>
            <option value="FULL" ${data?.status==='FULL'?'selected':''}>Full</option>
            <option value="SUSPENDED" ${data?.status==='SUSPENDED'?'selected':''}>Suspended</option>
          </select>
        </div>
        <div class="form-group full-span"><label class="form-label">Description</label><input type="text" id="f_desc" class="form-input" value="${data?.description||''}"></div>
        <div class="form-group full-span"><label class="form-label">Venue</label><input type="text" id="f_venue" class="form-input" value="${data?.venue||''}"></div>
      </div>
    `;
  } else if (entity === 'enrollments') {
    const sOpts = appData.students.map(s => `<option value="${s.id}" ${data?.student?.id===s.id?'selected':''}>${s.firstName} ${s.lastName}</option>`).join('');
    const spOpts = appData.sports.map(s => `<option value="${s.id}" ${data?.sport?.id===s.id?'selected':''}>${s.name}</option>`).join('');
    const cOpts = appData.coaches.map(c => `<option value="${c.id}" ${data?.coach?.id===c.id?'selected':''}>${c.firstName} ${c.lastName}</option>`).join('');
    
    html += `
      <div class="form-grid">
        ${!isEdit ? `
        <div class="form-group"><label class="form-label">Student <span class="required">*</span></label>
          <select id="f_studentId" class="form-select" required><option value="">Select Student</option>${sOpts}</select>
        </div>
        <div class="form-group"><label class="form-label">Sport <span class="required">*</span></label>
          <select id="f_sportId" class="form-select" required><option value="">Select Sport</option>${spOpts}</select>
        </div>
        <div class="form-group full-span"><label class="form-label">Coach (Optional)</label>
          <select id="f_coachId" class="form-select"><option value="">Select Coach</option>${cOpts}</select>
        </div>` : ''}
        
        <div class="form-group"><label class="form-label">Enrollment Date <span class="required">*</span></label><input type="date" id="f_enrDate" class="form-input" required value="${data?.enrollmentDate||''}"></div>
        <div class="form-group"><label class="form-label">End Date</label><input type="date" id="f_endDate" class="form-input" value="${data?.endDate||''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="ACTIVE" ${data?.status==='ACTIVE'?'selected':''}>Active</option>
            <option value="COMPLETED" ${data?.status==='COMPLETED'?'selected':''}>Completed</option>
            <option value="CANCELLED" ${data?.status==='CANCELLED'?'selected':''}>Cancelled</option>
            <option value="SUSPENDED" ${data?.status==='SUSPENDED'?'selected':''}>Suspended</option>
          </select>
        </div>
        <div class="form-group full-span"><label class="form-label">Remarks</label><input type="text" id="f_remarks" class="form-input" value="${data?.remarks||''}"></div>
      </div>
    `;
  } else if (entity === 'sessions') {
    const spOpts = appData.sports.map(s => `<option value="${s.id}" ${data?.sport?.id===s.id?'selected':''}>${s.name}</option>`).join('');
    const cOpts = appData.coaches.map(c => `<option value="${c.id}" ${data?.coach?.id===c.id?'selected':''}>${c.firstName} ${c.lastName}</option>`).join('');
    
    html += `
      <div class="form-grid">
        <div class="form-group full-span"><label class="form-label">Session Title <span class="required">*</span></label><input type="text" id="f_title" class="form-input" required value="${data?.title||''}"></div>
        ${!isEdit ? `
        <div class="form-group"><label class="form-label">Sport <span class="required">*</span></label>
          <select id="f_sportId" class="form-select" required><option value="">Select Sport</option>${spOpts}</select>
        </div>
        <div class="form-group"><label class="form-label">Coach <span class="required">*</span></label>
          <select id="f_coachId" class="form-select" required><option value="">Select Coach</option>${cOpts}</select>
        </div>` : ''}
        <div class="form-group full-span"><label class="form-label">Date <span class="required">*</span></label><input type="date" id="f_date" class="form-input" required value="${data?.sessionDate||''}"></div>
        <div class="form-group"><label class="form-label">Start Time <span class="required">*</span></label><input type="time" id="f_start" class="form-input" required value="${data?.startTime || ''}"></div>
        <div class="form-group"><label class="form-label">End Time <span class="required">*</span></label><input type="time" id="f_end" class="form-input" required value="${data?.endTime || ''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="SCHEDULED" ${data?.status==='SCHEDULED'?'selected':''}>Scheduled</option>
            <option value="ONGOING" ${data?.status==='ONGOING'?'selected':''}>Ongoing</option>
            <option value="COMPLETED" ${data?.status==='COMPLETED'?'selected':''}>Completed</option>
            <option value="CANCELLED" ${data?.status==='CANCELLED'?'selected':''}>Cancelled</option>
          </select>
        </div>
        <div class="form-group full-span"><label class="form-label">Venue</label><input type="text" id="f_venue" class="form-input" value="${data?.venue||''}"></div>
      </div>
    `;
  } else if (entity === 'payments') {
    const sOpts = appData.students.map(s => `<option value="${s.id}" ${data?.student?.id===s.id?'selected':''}>${s.firstName} ${s.lastName}</option>`).join('');
    const spOpts = appData.sports.map(s => `<option value="${s.id}" ${data?.sport?.id===s.id?'selected':''}>${s.name}</option>`).join('');
    
    html += `
      <div class="form-grid">
        ${!isEdit ? `
        <div class="form-group"><label class="form-label">Student <span class="required">*</span></label>
          <select id="f_studentId" class="form-select" required><option value="">Select Student</option>${sOpts}</select>
        </div>
        <div class="form-group"><label class="form-label">Sport <span class="required">*</span></label>
          <select id="f_sportId" class="form-select" required><option value="">Select Sport</option>${spOpts}</select>
        </div>` : ''}
        <div class="form-group"><label class="form-label">Amount ($) <span class="required">*</span></label><input type="number" id="f_amt" class="form-input" step="0.01" min="1" required value="${data?.amount||''}"></div>
        <div class="form-group"><label class="form-label">Payment Date <span class="required">*</span></label><input type="date" id="f_date" class="form-input" required value="${data?.paymentDate||''}"></div>
        <div class="form-group"><label class="form-label">Method <span class="required">*</span></label>
          <select id="f_method" class="form-select" required>
            <option value="Card" ${data?.paymentMethod==='Card'?'selected':''}>Card</option>
            <option value="Cash" ${data?.paymentMethod==='Cash'?'selected':''}>Cash</option>
            <option value="UPI" ${data?.paymentMethod==='UPI'?'selected':''}>UPI</option>
            <option value="Bank Transfer" ${data?.paymentMethod==='Bank Transfer'?'selected':''}>Bank Transfer</option>
          </select>
        </div>
        <div class="form-group"><label class="form-label">Transaction ID</label><input type="text" id="f_txn" class="form-input" value="${data?.transactionId||''}"></div>
        <div class="form-group"><label class="form-label">Month/Year (e.g. March-2026)</label><input type="text" id="f_my" class="form-input" value="${data?.monthYear||''}"></div>
        <div class="form-group"><label class="form-label">Status <span class="required">*</span></label>
          <select id="f_status" class="form-select" required>
            <option value="PAID" ${data?.status==='PAID'?'selected':''}>Paid</option>
            <option value="PENDING" ${data?.status==='PENDING'?'selected':''}>Pending</option>
            <option value="OVERDUE" ${data?.status==='OVERDUE'?'selected':''}>Overdue</option>
            <option value="REFUNDED" ${data?.status==='REFUNDED'?'selected':''}>Refunded</option>
          </select>
        </div>
      </div>
    `;
  }

  html += `
      <div class="form-actions">
        <button type="button" class="btn btn-ghost" onclick="closeModalDirect()">Cancel</button>
        <button type="submit" class="btn btn-primary">Save Changes</button>
      </div>
    </form>`;
    
  modalBody.innerHTML = html;
}

// Form Submission
async function handleFormSubmit(e) {
  e.preventDefault();
  const btn = e.target.querySelector('button[type="submit"]');
  btn.innerText = 'Saving...'; btn.disabled = true;

  try {
    let payload = {};
    if (currentEntity === 'students') {
      payload = {
        firstName: document.getElementById('f_firstName').value, lastName: document.getElementById('f_lastName').value,
        email: document.getElementById('f_email').value, phone: document.getElementById('f_phone').value,
        dateOfBirth: document.getElementById('f_dob').value, gender: document.getElementById('f_gender').value,
        address: document.getElementById('f_address').value, guardianName: document.getElementById('f_gName').value,
        guardianPhone: document.getElementById('f_gPhone').value, status: document.getElementById('f_status').value
      };
    } else if (currentEntity === 'coaches') {
      payload = {
        firstName: document.getElementById('f_firstName').value, lastName: document.getElementById('f_lastName').value,
        email: document.getElementById('f_email').value, phone: document.getElementById('f_phone').value,
        specialization: document.getElementById('f_spec').value, experienceYears: document.getElementById('f_exp').value || 0,
        salary: document.getElementById('f_salary').value, qualification: document.getElementById('f_qual').value,
        status: document.getElementById('f_status').value
      };
    } else if (currentEntity === 'sports') {
      payload = {
        name: document.getElementById('f_name').value, category: document.getElementById('f_cat').value,
        monthlyFee: document.getElementById('f_fee').value, maxStudents: document.getElementById('f_cap').value,
        durationWeeks: document.getElementById('f_dur').value, venue: document.getElementById('f_venue').value,
        description: document.getElementById('f_desc').value, status: document.getElementById('f_status').value
      };
    } else if (currentEntity === 'enrollments') {
      payload = {
        enrollmentDate: document.getElementById('f_enrDate').value, endDate: document.getElementById('f_endDate').value,
        remarks: document.getElementById('f_remarks').value, status: document.getElementById('f_status').value
      };
    } else if (currentEntity === 'sessions') {
      payload = {
        title: document.getElementById('f_title').value, sessionDate: document.getElementById('f_date').value,
        startTime: document.getElementById('f_start').value.length === 5 ? document.getElementById('f_start').value + ':00' : document.getElementById('f_start').value, 
        endTime: document.getElementById('f_end').value.length === 5 ? document.getElementById('f_end').value + ':00' : document.getElementById('f_end').value,
        venue: document.getElementById('f_venue').value, status: document.getElementById('f_status').value
      };
    } else if (currentEntity === 'payments') {
      payload = {
        amount: document.getElementById('f_amt').value, paymentDate: document.getElementById('f_date').value,
        paymentMethod: document.getElementById('f_method').value, transactionId: document.getElementById('f_txn').value,
        monthYear: document.getElementById('f_my').value, status: document.getElementById('f_status').value
      };
    }

    // Call API
    if (editingItemId) {
      await api[currentEntity].update(editingItemId, payload);
      showToast('Record updated successfully');
    } else {
       if (currentEntity === 'enrollments') {
         await api.enrollments.create(document.getElementById('f_studentId').value, document.getElementById('f_sportId').value, document.getElementById('f_coachId').value, payload);
       } else if (currentEntity === 'sessions') {
         await api.sessions.create(document.getElementById('f_sportId').value, document.getElementById('f_coachId').value, payload);
       } else if (currentEntity === 'payments') {
         await api.payments.create(document.getElementById('f_studentId').value, document.getElementById('f_sportId').value, payload);
       } else {
         await api[currentEntity].create(payload);
       }
       showToast('Record created successfully');
    }

    closeModalDirect();
    await loadAllData();

  } catch (err) {
    showToast(err.message, 'error');
    btn.innerText = 'Save Changes'; btn.disabled = false;
  }
}
