// ─────────────────────────────────────────────────────────────────────────
// STATE MANAGEMENT & CONFIG
// ─────────────────────────────────────────────────────────────────────────
const state = {
    token: localStorage.getItem('stay_ease_token') || null,
    role: localStorage.getItem('stay_ease_role') || null,
    username: localStorage.getItem('stay_ease_username') || null,
    customerId: null, // If customer logged in
    currentTab: 'admin-overview'
};

// API Request Helper
async function apiRequest(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };

    if (state.token) {
        headers['Authorization'] = `Bearer ${state.token}`;
    }

    const config = {
        ...options,
        headers
    };

    try {
        const response = await fetch(url, config);
        
        // Handle 401 Unauthorized (Session Expired)
        if (response.status === 401) {
            showToast('Session expired. Please login again.', 'danger');
            logout();
            throw new Error('Unauthorized');
        }

        const data = await response.json();
        
        if (!response.ok) {
            throw new Error(data.message || 'Something went wrong');
        }
        
        return data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ─────────────────────────────────────────────────────────────────────────
// TOAST NOTIFICATIONS
// ─────────────────────────────────────────────────────────────────────────
function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    let icon = 'fa-circle-info';
    if (type === 'success') icon = 'fa-circle-check';
    if (type === 'danger') icon = 'fa-circle-exclamation';
    if (type === 'warning') icon = 'fa-triangle-exclamation';

    toast.innerHTML = `
        <i class="fa-solid ${icon} toast-icon"></i>
        <span>${message}</span>
        <button class="toast-close">&times;</button>
    `;

    container.appendChild(toast);

    // Auto-remove toast after 4 seconds
    const timer = setTimeout(() => {
        toast.style.animation = 'fadeIn 0.3s reverse forwards';
        setTimeout(() => toast.remove(), 300);
    }, 4000);

    toast.querySelector('.toast-close').addEventListener('click', () => {
        clearTimeout(timer);
        toast.remove();
    });
}

// ─────────────────────────────────────────────────────────────────────────
// AUTHENTICATION LOGIC
// ─────────────────────────────────────────────────────────────────────────
document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    const btn = e.target.querySelector('button[type="submit"]');
    const originalText = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i> Authenticating...';

    try {
        const response = await apiRequest('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });

        const authData = response.data;
        state.token = authData.token;
        state.role = authData.role;
        state.username = authData.username;

        localStorage.setItem('stay_ease_token', state.token);
        localStorage.setItem('stay_ease_role', state.role);
        localStorage.setItem('stay_ease_username', state.username);

        showToast(`Welcome back, ${state.username}!`, 'success');
        initDashboard();
        
        // Clear login fields
        document.getElementById('username').value = '';
        document.getElementById('password').value = '';
    } catch (error) {
        showToast(error.message || 'Login failed. Please check credentials.', 'danger');
    } finally {
        btn.disabled = false;
        btn.innerHTML = originalText;
    }
});

function logout() {
    state.token = null;
    state.role = null;
    state.username = null;
    state.customerId = null;
    localStorage.removeItem('stay_ease_token');
    localStorage.removeItem('stay_ease_role');
    localStorage.removeItem('stay_ease_username');

    // Toggle views
    document.getElementById('login-container').classList.add('active');
    document.getElementById('admin-dashboard').classList.remove('active');
    document.getElementById('customer-dashboard').classList.remove('active');
}

// Attach logout to all logout buttons
document.querySelectorAll('.logout-btn').forEach(btn => {
    btn.addEventListener('click', logout);
});

// ─────────────────────────────────────────────────────────────────────────
// NAVIGATION & VIEW SWITCHING
// ─────────────────────────────────────────────────────────────────────────
function setupNavigation() {
    // Admin Navigation
    const adminNavs = document.querySelectorAll('#admin-dashboard .nav-item');
    adminNavs.forEach(nav => {
        nav.addEventListener('click', (e) => {
            e.preventDefault();
            const tabId = nav.getAttribute('data-tab');
            switchAdminTab(tabId);
        });
    });

    // Customer Navigation
    const customerNavs = document.querySelectorAll('#customer-dashboard .nav-item');
    customerNavs.forEach(nav => {
        nav.addEventListener('click', (e) => {
            e.preventDefault();
            const tabId = nav.getAttribute('data-tab');
            switchCustomerTab(tabId);
        });
    });
}

function switchAdminTab(tabId) {
    document.querySelectorAll('#admin-dashboard .nav-item').forEach(nav => {
        nav.classList.toggle('active', nav.getAttribute('data-tab') === tabId);
    });
    document.querySelectorAll('#admin-dashboard .tab-content').forEach(tab => {
        tab.classList.toggle('active', tab.id === tabId);
    });

    // Set Header Title
    const titleText = tabId.replace('admin-', '').toUpperCase();
    document.getElementById('admin-title').innerText = titleText.charAt(0) + titleText.slice(1).toLowerCase();

    // Trigger tab data fetch
    if (tabId === 'admin-overview') fetchOverviewStats();
    else if (tabId === 'admin-rooms') fetchRooms();
    else if (tabId === 'admin-residents') fetchResidents();
    else if (tabId === 'admin-allocations') fetchAllocations();
    else if (tabId === 'admin-payments') fetchPayments();
    else if (tabId === 'admin-complaints') fetchComplaints();
}

function switchCustomerTab(tabId) {
    document.querySelectorAll('#customer-dashboard .nav-item').forEach(nav => {
        nav.classList.toggle('active', nav.getAttribute('data-tab') === tabId);
    });
    document.querySelectorAll('#customer-dashboard .tab-content').forEach(tab => {
        tab.classList.toggle('active', tab.id === tabId);
    });

    // Set Header Title
    const titleText = tabId.replace('customer-', '').toUpperCase();
    document.getElementById('customer-title').innerText = titleText === 'ROOM' ? 'My Room' : titleText.charAt(0) + titleText.slice(1).toLowerCase();

    // Trigger tab data fetch
    if (tabId === 'customer-room') fetchCustomerProfileAndRoom();
    else if (tabId === 'customer-payments') fetchMyPayments();
    else if (tabId === 'customer-complaints') fetchMyComplaints();
}

// Initialize Dashboards depending on role
async function initDashboard() {
    // Update date displays
    const dateOptions = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
    const dateStr = new Date().toLocaleDateString('en-US', dateOptions);
    document.getElementById('current-date').innerText = dateStr;
    document.getElementById('customer-current-date').innerText = dateStr;

    if (state.role === 'ADMIN') {
        document.getElementById('login-container').classList.remove('active');
        document.getElementById('admin-dashboard').classList.add('active');
        document.getElementById('customer-dashboard').classList.remove('active');
        
        switchAdminTab('admin-overview');
    } else if (state.role === 'CUSTOMER') {
        document.getElementById('login-container').classList.remove('active');
        document.getElementById('admin-dashboard').classList.remove('active');
        document.getElementById('customer-dashboard').classList.add('active');

        // Fetch profile detail to set customer name in sidebar
        await fetchCustomerProfileAndRoom();
        
        switchCustomerTab('customer-room');
    } else {
        logout();
    }
}

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: OVERVIEW & STATISTICS
// ─────────────────────────────────────────────────────────────────────────
async function fetchOverviewStats() {
    try {
        // Fetch raw lists to calculate statistics
        const [roomsRes, complaintsRes, paymentsRes] = await Promise.all([
            apiRequest('/api/admin/rooms?size=100'),
            apiRequest('/api/admin/complaints?size=100'),
            apiRequest('/api/admin/payments?size=100')
        ]);

        const rooms = roomsRes.data.content;
        const complaints = complaintsRes.data.content;
        const payments = paymentsRes.data.content;

        // Stat 1: Total Rooms
        document.getElementById('stat-total-rooms').innerText = rooms.length;

        // Stat 2: Occupancy Rate
        let totalBeds = 0;
        let occupiedBeds = 0;
        rooms.forEach(r => {
            let bedsCount = 1;
            if (r.sharingType === 'DOUBLE') bedsCount = 2;
            else if (r.sharingType === 'TRIPLE') bedsCount = 3;
            else if (r.sharingType === 'FOUR_SHARING') bedsCount = 4;
            
            totalBeds += bedsCount;
            // Occupied status means it has allocations
            if (r.status === 'OCCUPIED') {
                // Approximate occupied beds since some beds in occupied room could be free.
                // We'll calculate occupancy based on active allocations instead below.
            }
        });

        // Let's get active allocations to be precise
        const allocsRes = await apiRequest('/api/admin/allocations?status=ACTIVE&size=100');
        const activeAllocsCount = allocsRes.data.content.length;
        
        const occupancyRate = totalBeds > 0 ? Math.round((activeAllocsCount / totalBeds) * 100) : 0;
        document.getElementById('stat-occupancy-rate').innerText = `${occupancyRate}%`;

        // Stat 3: Pending Payments
        const pendingPaymentsCount = payments.filter(p => p.paymentStatus === 'PENDING' || p.paymentStatus === 'OVERDUE').length;
        document.getElementById('stat-pending-payments').innerText = pendingPaymentsCount;

        // Stat 4: Active Complaints (PENDING / IN_PROGRESS)
        const activeComplaintsCount = complaints.filter(c => c.status !== 'RESOLVED').length;
        document.getElementById('stat-active-complaints').innerText = activeComplaintsCount;
        
        // Show counter badge in sidebar
        const badge = document.getElementById('complaints-count-badge');
        if (activeComplaintsCount > 0) {
            badge.innerText = activeComplaintsCount;
            badge.style.display = 'inline-flex';
        } else {
            badge.style.display = 'none';
        }

        // Render Recent Complaints table (limit to 5)
        const recentComplaints = complaints.slice(0, 5);
        const tbody = document.getElementById('recent-complaints-tbody');
        if (recentComplaints.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-secondary">No complaints registered</td></tr>';
        } else {
            tbody.innerHTML = recentComplaints.map(c => `
                <tr>
                    <td><strong>${escapeHtml(c.customerName)}</strong></td>
                    <td>${escapeHtml(c.category)}</td>
                    <td class="text-secondary">${escapeHtml(truncateText(c.description, 40))}</td>
                    <td>${getStatusBadge(c.status)}</td>
                </tr>
            `).join('');
        }

    } catch (error) {
        showToast('Error loading overview data', 'danger');
    }
}

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: ROOM MANAGEMENT
// ─────────────────────────────────────────────────────────────────────────
async function fetchRooms() {
    const search = document.getElementById('rooms-search').value.trim();
    const status = document.getElementById('rooms-filter-status').value;
    const sharing = document.getElementById('rooms-filter-sharing').value;

    let url = `/api/admin/rooms?size=50`;
    if (search) url += `&search=${encodeURIComponent(search)}`;
    if (status) url += `&status=${status}`;
    if (sharing) url += `&sharingType=${sharing}`;

    try {
        const response = await apiRequest(url);
        const rooms = response.data.content;
        const container = document.getElementById('rooms-grid-container');

        if (rooms.length === 0) {
            container.innerHTML = '<div class="glass-panel col-span-2 p-6 text-center text-secondary"><i class="fa-solid fa-circle-info large-icon"></i><p>No rooms found matching filters</p></div>';
            return;
        }

        // We need active allocations to draw occupancy graphics per room
        const allocsRes = await apiRequest('/api/admin/allocations?status=ACTIVE&size=100');
        const activeAllocs = allocsRes.data.content;

        container.innerHTML = rooms.map(room => {
            // Count occupied beds for this specific room
            const occupiedCount = activeAllocs.filter(a => a.roomId === room.roomId).length;
            const totalBeds = getBedsCount(room.sharingType);
            
            // Build beds icons visualization
            let bedsHtml = '';
            for (let i = 0; i < totalBeds; i++) {
                if (i < occupiedCount) {
                    bedsHtml += '<i class="fa-solid fa-bed bed-icon occupied" title="Occupied Bed"></i>';
                } else {
                    bedsHtml += `<i class="fa-solid fa-bed bed-icon ${room.status === 'MAINTENANCE' ? 'maintenance' : 'available'}" title="Available Bed"></i>`;
                }
            }

            return `
                <div class="room-card glass-panel status-${room.status.toLowerCase()}">
                    <div class="room-card-header">
                        <div class="room-number-display">Room ${escapeHtml(room.roomNumber)}</div>
                        <span class="badge ${getRoomStatusClass(room.status)}">${room.status}</span>
                    </div>
                    <div class="room-sharing-display">${escapeHtml(formatSharing(room.sharingType))}</div>
                    
                    <div class="room-beds-viz">
                        ${bedsHtml}
                        <span style="font-size: 0.8rem; color: var(--text-secondary); margin-left: 8px;">(${occupiedCount}/${totalBeds} filled)</span>
                    </div>

                    <div class="room-meta-details">
                        <div>
                            <span class="text-muted block" style="font-size:0.75rem;">RENT</span>
                            <strong>Rs. ${room.monthlyRent}/mo</strong>
                        </div>
                        <div>
                            <span class="text-muted block" style="font-size:0.75rem;">FLOOR</span>
                            <strong>Floor ${room.floor}</strong>
                        </div>
                    </div>

                    <div class="room-actions">
                        <button class="btn-icon" title="Edit Room" onclick="openEditRoomModal(${room.roomId}, '${escapeJs(room.roomNumber)}', ${room.floor}, '${room.sharingType}', ${room.totalBeds}, ${room.monthlyRent}, '${room.status}')">
                            <i class="fa-solid fa-pen-to-square"></i>
                        </button>
                        <button class="btn-icon btn-icon-danger" title="Delete Room" onclick="deleteRoom(${room.roomId})">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </div>
            `;
        }).join('');

    } catch (error) {
        showToast('Failed to retrieve rooms list', 'danger');
    }
}

function openAddRoomModal() {
    document.getElementById('room-modal-title').innerText = 'Add Room';
    document.getElementById('room-id-field').value = '';
    document.getElementById('room-form').reset();
    openModal('room-modal');
}

function openEditRoomModal(id, number, floor, sharing, totalBeds, rent, status) {
    document.getElementById('room-modal-title').innerText = 'Edit Room';
    document.getElementById('room-id-field').value = id;
    document.getElementById('room-number').value = number;
    document.getElementById('room-floor').value = floor;
    document.getElementById('room-sharing').value = sharing;
    document.getElementById('room-beds').value = totalBeds;
    document.getElementById('room-rent').value = rent;
    document.getElementById('room-status').value = status;
    openModal('room-modal');
}

document.getElementById('room-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('room-id-field').value;
    const roomNumber = document.getElementById('room-number').value.trim();
    const floor = parseInt(document.getElementById('room-floor').value);
    const sharingType = document.getElementById('room-sharing').value;
    const totalBeds = parseInt(document.getElementById('room-beds').value);
    const monthlyRent = parseFloat(document.getElementById('room-rent').value);
    const status = document.getElementById('room-status').value;

    const payload = { roomNumber, floor, sharingType, totalBeds, monthlyRent, status };

    try {
        if (id) {
            // Update
            await apiRequest(`/api/admin/rooms/${id}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showToast('Room details updated successfully', 'success');
        } else {
            // Create
            await apiRequest('/api/admin/rooms', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showToast('Room created successfully', 'success');
        }
        closeModal('room-modal');
        fetchRooms();
    } catch (error) {
        showToast(error.message || 'Failed to save room details', 'danger');
    }
});

async function deleteRoom(id) {
    if (!confirm('Are you sure you want to delete this room? This action cannot be undone.')) return;
    try {
        await apiRequest(`/api/admin/rooms/${id}`, { method: 'DELETE' });
        showToast('Room deleted successfully', 'success');
        fetchRooms();
    } catch (error) {
        showToast(error.message || 'Failed to delete room. Check if it has active allocations.', 'danger');
    }
}

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: RESIDENT MANAGEMENT
// ─────────────────────────────────────────────────────────────────────────
async function fetchResidents() {
    const search = document.getElementById('residents-search').value.trim();
    const status = document.getElementById('residents-filter-status').value;

    let url = `/api/admin/customers?size=50`;
    if (search) url += `&search=${encodeURIComponent(search)}`;
    if (status) url += `&status=${status}`;

    try {
        const response = await apiRequest(url);
        const customers = response.data.content;
        const tbody = document.getElementById('residents-tbody');

        if (customers.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-secondary">No residents registered</td></tr>';
            return;
        }

        tbody.innerHTML = customers.map(res => `
            <tr>
                <td><strong>${escapeHtml(res.fullName)}</strong><br><span class="text-muted" style="font-size:0.75rem;">Username: ${escapeHtml(res.username)}</span></td>
                <td>${escapeHtml(res.phone)}</td>
                <td><a href="mailto:${escapeHtml(res.email)}" class="btn-text" style="padding:0;">${escapeHtml(res.email)}</a></td>
                <td class="text-secondary">${escapeHtml(res.address || 'N/A')}</td>
                <td>${res.joinDate}</td>
                <td>${getCustomerStatusBadge(res.status)}</td>
                <td>
                    <div style="display:flex; gap:6px;">
                        <button class="btn-icon" title="Edit Profile" onclick="openEditResidentModal(${res.customerId}, '${escapeJs(res.fullName)}', '${escapeJs(res.phone)}', '${escapeJs(res.email)}', '${escapeJs(res.address)}', '${res.joinDate}', '${res.status}', '${escapeJs(res.username)}')">
                            <i class="fa-solid fa-user-pen"></i>
                        </button>
                        <button class="btn-icon btn-icon-danger" title="Delete Resident" onclick="deleteResident(${res.customerId})">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve residents list', 'danger');
    }
}

function openAddResidentModal() {
    document.getElementById('resident-modal-title').innerText = 'Register Resident';
    document.getElementById('resident-id-field').value = '';
    document.getElementById('resident-form').reset();
    document.getElementById('login-fields-container').style.display = 'block';
    
    // Set default join date to today
    document.getElementById('resident-joindate').value = new Date().toISOString().split('T')[0];
    document.getElementById('resident-status').value = 'PENDING';

    document.getElementById('resident-username').required = true;
    document.getElementById('resident-password').required = true;
    
    openModal('resident-modal');
}

function openEditResidentModal(id, name, phone, email, address, joinDate, status, username) {
    document.getElementById('resident-modal-title').innerText = 'Edit Resident Details';
    document.getElementById('resident-id-field').value = id;
    document.getElementById('resident-name').value = name;
    document.getElementById('resident-phone').value = phone;
    document.getElementById('resident-email').value = email;
    document.getElementById('resident-address').value = address === 'N/A' ? '' : address;
    document.getElementById('resident-joindate').value = joinDate;
    document.getElementById('resident-status').value = status;
    
    // Login details are managed internally or password can be optional on edit
    document.getElementById('login-fields-container').style.display = 'block';
    document.getElementById('resident-username').value = username;
    document.getElementById('resident-password').value = '';
    document.getElementById('resident-password').placeholder = 'Leave blank to keep current';

    document.getElementById('resident-username').required = false;
    document.getElementById('resident-password').required = false;

    openModal('resident-modal');
}

document.getElementById('resident-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('resident-id-field').value;
    const fullName = document.getElementById('resident-name').value.trim();
    const phone = document.getElementById('resident-phone').value.trim();
    const email = document.getElementById('resident-email').value.trim();
    const address = document.getElementById('resident-address').value.trim();
    const joinDate = document.getElementById('resident-joindate').value;
    const status = document.getElementById('resident-status').value;
    
    const username = document.getElementById('resident-username').value.trim();
    const password = document.getElementById('resident-password').value;

    const payload = { fullName, phone, email, address, joinDate, status, username };
    if (password) {
        payload.password = password;
    }

    try {
        if (id) {
            // Update
            await apiRequest(`/api/admin/customers/${id}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showToast('Resident profile updated', 'success');
        } else {
            // Create
            if (!password) {
                showToast('Password is required to create a new user profile', 'warning');
                return;
            }
            await apiRequest('/api/admin/customers', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showToast('Resident registered successfully', 'success');
        }
        closeModal('resident-modal');
        fetchResidents();
    } catch (error) {
        showToast(error.message || 'Failed to save resident details', 'danger');
    }
});

async function deleteResident(id) {
    if (!confirm('Are you sure you want to delete this resident profile and their associated login account? This will also affect allocations.')) return;
    try {
        await apiRequest(`/api/admin/customers/${id}`, { method: 'DELETE' });
        showToast('Resident deleted successfully', 'success');
        fetchResidents();
    } catch (error) {
        showToast(error.message || 'Failed to delete customer profile', 'danger');
    }
}

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: ROOM ALLOCATIONS
// ─────────────────────────────────────────────────────────────────────────
async function fetchAllocations() {
    const search = document.getElementById('allocations-search').value.trim();
    const status = document.getElementById('allocations-filter-status').value;

    let url = `/api/admin/allocations?size=50`;
    if (search) url += `&search=${encodeURIComponent(search)}`;
    if (status) url += `&status=${status}`;

    try {
        const response = await apiRequest(url);
        const allocs = response.data.content;
        const tbody = document.getElementById('allocations-tbody');

        if (allocs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center text-secondary">No allocations recorded</td></tr>';
            return;
        }

        tbody.innerHTML = allocs.map(alloc => `
            <tr>
                <td><strong>${escapeHtml(alloc.customerName)}</strong></td>
                <td>Room <strong>${escapeHtml(alloc.roomNumber)}</strong></td>
                <td>${alloc.checkInDate}</td>
                <td>Rs. ${alloc.agreedRent}</td>
                <td>Rs. ${alloc.depositAmount}</td>
                <td>${getAllocationStatusBadge(alloc.allocationStatus)}</td>
                <td>${alloc.checkOutDate || '—'}</td>
                <td>
                    ${alloc.allocationStatus === 'ACTIVE' ? `
                        <button class="btn btn-secondary btn-icon" title="Check Out Resident" onclick="checkoutAllocation(${alloc.allocationId})">
                            <i class="fa-solid fa-right-from-bracket"></i>
                        </button>
                    ` : '—'}
                </td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve room allocations', 'danger');
    }
}

async function openAllocateRoomModal() {
    // 1. Fetch all residents and filter ones with PENDING status or we'll load all to choose
    // 2. Fetch all available rooms
    try {
        const [residentsRes, roomsRes] = await Promise.all([
            apiRequest('/api/admin/customers?size=100'),
            apiRequest('/api/admin/rooms?status=AVAILABLE&size=100')
        ]);

        const residents = residentsRes.data.content;
        const rooms = roomsRes.data.content;

        // Load residents dropdown (show name and status)
        const custSelect = document.getElementById('allocation-customer');
        custSelect.innerHTML = '<option value="">Choose resident...</option>' + 
            residents.map(c => `<option value="${c.customerId}">${escapeHtml(c.fullName)} (${c.status})</option>`).join('');

        // Load rooms dropdown
        const roomSelect = document.getElementById('allocation-room');
        roomSelect.innerHTML = '<option value="">Choose room...</option>' +
            rooms.map(r => `<option value="${r.roomId}" data-rent="${r.pricePerMonth}">Room ${escapeHtml(r.roomNumber)} - Floor ${r.floor} (Rs. ${r.pricePerMonth}/mo)</option>`).join('');

        // Auto-set checkin date to today
        document.getElementById('allocation-checkin').value = new Date().toISOString().split('T')[0];
        document.getElementById('allocation-deposit').value = '5000';

        // Auto populate rent field when room selected
        roomSelect.addEventListener('change', (e) => {
            const selectedOption = e.target.options[e.target.selectedIndex];
            if (selectedOption && selectedOption.value) {
                document.getElementById('allocation-rent').value = selectedOption.getAttribute('data-rent');
            }
        });

        openModal('allocation-modal');

    } catch (error) {
        showToast('Error preparing allocation fields', 'danger');
    }
}

document.getElementById('allocation-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const customerId = parseInt(document.getElementById('allocation-customer').value);
    const roomId = parseInt(document.getElementById('allocation-room').value);
    const agreedRent = parseFloat(document.getElementById('allocation-rent').value);
    const depositAmount = parseFloat(document.getElementById('allocation-deposit').value);
    const checkInDate = document.getElementById('allocation-checkin').value;

    const payload = { customerId, roomId, agreedRent, depositAmount, checkInDate };

    try {
        await apiRequest('/api/admin/allocations', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        showToast('Room allocated successfully', 'success');
        closeModal('allocation-modal');
        fetchAllocations();
    } catch (error) {
        showToast(error.message || 'Failed to allocate room. Ensure room has capacity.', 'danger');
    }
});

async function checkoutAllocation(id) {
    if (!confirm('Are you sure you want to check out this resident? This will free up their bed.')) return;
    try {
        await apiRequest(`/api/admin/allocations/${id}/checkout`, { method: 'PATCH' });
        showToast('Resident checked out successfully', 'success');
        fetchAllocations();
    } catch (error) {
        showToast(error.message || 'Checkout failed', 'danger');
    }
}

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: PAYMENTS (RENT INVOICES)
// ─────────────────────────────────────────────────────────────────────────
async function fetchPayments() {
    const search = document.getElementById('payments-search').value.trim();
    const status = document.getElementById('payments-filter-status').value;

    let url = `/api/admin/payments?size=50`;
    if (search) url += `&search=${encodeURIComponent(search)}`;
    if (status) url += `&status=${status}`;

    try {
        const response = await apiRequest(url);
        const payments = response.data.content;
        const tbody = document.getElementById('payments-tbody');

        if (payments.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-secondary">No payment invoices found</td></tr>';
            return;
        }

        tbody.innerHTML = payments.map(p => `
            <tr>
                <td><strong>${escapeHtml(p.customerName)}</strong></td>
                <td>${escapeHtml(p.paymentMonth)} ${p.paymentYear}</td>
                <td><strong>Rs. ${p.amount}</strong></td>
                <td>${getPaymentStatusBadge(p.paymentStatus)}</td>
                <td>${p.paymentDate || '—'}</td>
                <td>${p.paymentMethod || '—'}</td>
                <td>
                    ${p.paymentStatus === 'PENDING' || p.paymentStatus === 'OVERDUE' ? `
                        <button class="btn btn-success btn-icon" title="Mark as Paid" onclick="openMarkPaidModal(${p.paymentId}, '${escapeJs(p.customerName)}', '${escapeJs(p.paymentMonth)}', ${p.paymentYear}, ${p.amount})">
                            <i class="fa-solid fa-cash-register"></i>
                        </button>
                    ` : '—'}
                </td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve payments list', 'danger');
    }
}

async function openAddBillModal() {
    try {
        const residentsRes = await apiRequest('/api/admin/customers?status=ACTIVE&size=100');
        const residents = residentsRes.data.content;

        const custSelect = document.getElementById('bill-customer');
        custSelect.innerHTML = '<option value="">Choose resident...</option>' + 
            residents.map(c => `<option value="${c.customerId}">${escapeHtml(c.fullName)}</option>`).join('');

        // Prepopulate month & year to current
        const months = ["January","February","March","April","May","June","July","August","September","October","November","December"];
        const d = new Date();
        document.getElementById('bill-month').value = months[d.getMonth()];
        document.getElementById('bill-year').value = d.getFullYear();

        // Listen for change to auto-set amount from agreed rent allocation
        custSelect.addEventListener('change', async (e) => {
            const cid = e.target.value;
            if (cid) {
                try {
                    const allocRes = await apiRequest(`/api/admin/allocations?customerId=${cid}&status=ACTIVE`);
                    const activeAlloc = allocRes.data.content[0];
                    if (activeAlloc) {
                        document.getElementById('bill-amount').value = activeAlloc.agreedRent;
                    } else {
                        document.getElementById('bill-amount').value = '';
                    }
                } catch (err) {
                    document.getElementById('bill-amount').value = '';
                }
            }
        });

        // Toggle payment fields based on initial status choice
        const statusSelect = document.getElementById('bill-status');
        const payFields = document.getElementById('bill-payment-fields');
        statusSelect.addEventListener('change', (e) => {
            if (e.target.value === 'PAID') {
                payFields.style.display = 'block';
                document.getElementById('bill-date').value = new Date().toISOString().split('T')[0];
                document.getElementById('bill-date').required = true;
            } else {
                payFields.style.display = 'none';
                document.getElementById('bill-date').value = '';
                document.getElementById('bill-date').required = false;
            }
        });

        openModal('bill-modal');

    } catch (error) {
        showToast('Error preparing billing fields', 'danger');
    }
}

document.getElementById('bill-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const customerId = parseInt(document.getElementById('bill-customer').value);
    const paymentMonth = document.getElementById('bill-month').value;
    const paymentYear = parseInt(document.getElementById('bill-year').value);
    const amount = parseFloat(document.getElementById('bill-amount').value);
    const paymentStatus = document.getElementById('bill-status').value;

    const payload = { customerId, paymentMonth, paymentYear, amount, paymentStatus };

    if (paymentStatus === 'PAID') {
        payload.paymentMethod = document.getElementById('bill-method').value;
        payload.paymentDate = document.getElementById('bill-date').value;
    }

    try {
        await apiRequest('/api/admin/payments', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        showToast('Rent bill created successfully', 'success');
        closeModal('bill-modal');
        fetchPayments();
    } catch (error) {
        showToast(error.message || 'Failed to generate rent bill. A bill might already exist for this month.', 'danger');
    }
});

function openMarkPaidModal(id, name, month, year, amount) {
    document.getElementById('pay-id-field').value = id;
    document.getElementById('pay-resident-name').innerText = name;
    document.getElementById('pay-bill-period').innerText = `${month} ${year}`;
    document.getElementById('pay-bill-amount').innerText = `Rs. ${amount}`;
    
    // Set payment date to today
    document.getElementById('pay-date').value = new Date().toISOString().split('T')[0];
    
    openModal('pay-modal');
}

document.getElementById('pay-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('pay-id-field').value;
    const method = document.getElementById('pay-method').value;
    const date = document.getElementById('pay-date').value;

    try {
        await apiRequest(`/api/admin/payments/${id}/status?status=PAID&method=${method}&date=${date}`, {
            method: 'PUT'
        });
        showToast('Invoice marked as PAID', 'success');
        closeModal('pay-modal');
        fetchPayments();
    } catch (error) {
        showToast(error.message || 'Failed to update payment status', 'danger');
    }
});

// ─────────────────────────────────────────────────────────────────────────
// ADMIN: COMPLAINT RESOLUTION
// ─────────────────────────────────────────────────────────────────────────
async function fetchComplaints() {
    const search = document.getElementById('complaints-search').value.trim();
    const status = document.getElementById('complaints-filter-status').value;
    const category = document.getElementById('complaints-filter-category').value;

    let url = `/api/admin/complaints?size=50`;
    if (search) url += `&search=${encodeURIComponent(search)}`;
    if (status) url += `&status=${status}`;
    if (category) url += `&category=${category}`;

    try {
        const response = await apiRequest(url);
        const complaints = response.data.content;
        const tbody = document.getElementById('complaints-tbody');

        if (complaints.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-secondary">No complaints found</td></tr>';
            return;
        }

        tbody.innerHTML = complaints.map(c => `
            <tr>
                <td><strong>${escapeHtml(c.customerName)}</strong></td>
                <td><span class="badge badge-info">${escapeHtml(c.category)}</span></td>
                <td><div style="max-width:300px; overflow-wrap:break-word;">${escapeHtml(c.description)}</div></td>
                <td>${c.createdDate}</td>
                <td>${getStatusBadge(c.status)}</td>
                <td class="text-secondary">${c.status === 'RESOLVED' ? `<strong>Resolved on ${c.resolvedDate}:</strong><br>${escapeHtml(c.resolutionNotes)}` : '—'}</td>
                <td>
                    <div style="display:flex; gap:6px;">
                        ${c.status !== 'RESOLVED' ? `
                            <button class="btn btn-primary btn-icon" title="Mark In Progress" onclick="updateComplaintStatus(${c.complaintId}, 'IN_PROGRESS')">
                                <i class="fa-solid fa-spinner fa-spin-hover"></i>
                            </button>
                            <button class="btn btn-success btn-icon" title="Resolve Issue" onclick="openResolveModal(${c.complaintId}, '${escapeJs(c.customerName)}', '${escapeJs(c.category)}', '${escapeJs(c.description)}')">
                                <i class="fa-solid fa-check"></i>
                            </button>
                        ` : '—'}
                    </div>
                </td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve complaints list', 'danger');
    }
}

async function updateComplaintStatus(id, status) {
    try {
        await apiRequest(`/api/admin/complaints/${id}/status?status=${status}`, { method: 'PATCH' });
        showToast(`Complaint status updated to ${status}`, 'success');
        fetchComplaints();
    } catch (error) {
        showToast(error.message || 'Failed to update complaint status', 'danger');
    }
}

function openResolveModal(id, name, category, desc) {
    document.getElementById('resolve-id-field').value = id;
    document.getElementById('resolve-resident-name').innerText = name;
    document.getElementById('resolve-complaint-category').innerText = category;
    document.getElementById('resolve-complaint-desc').innerText = desc;
    document.getElementById('resolve-notes').value = '';
    openModal('resolve-modal');
}

document.getElementById('resolve-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('resolve-id-field').value;
    const resolutionNotes = document.getElementById('resolve-notes').value.trim();

    try {
        await apiRequest(`/api/admin/complaints/${id}/resolve`, {
            method: 'PUT',
            body: JSON.stringify({ resolutionNotes })
        });
        showToast('Complaint marked as resolved', 'success');
        closeModal('resolve-modal');
        fetchComplaints();
    } catch (error) {
        showToast(error.message || 'Failed to resolve complaint', 'danger');
    }
});

// ─────────────────────────────────────────────────────────────────────────
// RESIDENT (CUSTOMER) DASHBOARD
// ─────────────────────────────────────────────────────────────────────────
async function fetchCustomerProfileAndRoom() {
    try {
        // Fetch details from local customer endpoint
        // Since we only have /api/admin/customers to list customers, we can search by our logged in username!
        // Wait, let's see if customer has profile endpoint. In CustomerController, getCustomerById requires customerId and hasPreAuthorize("hasRole('ADMIN')").
        // Wait, does Customer controller allow customer roles to access profile?
        // Let's check SecurityConfig again:
        // .requestMatchers("/api/admin/**").hasRole("ADMIN")
        // .requestMatchers("/api/customer/**").hasRole("CUSTOMER")
        // Wait! In the controller folder, is there any Customer controller mapped to /api/customer?
        // Let's search if there is any controller with requestMapping starts with `/api/customer`.
        // Let's see what is in our controller list:
        // - AuthController (/api/auth)
        // - CustomerController (/api/admin/customers)
        // - RoomController (/api/admin/rooms)
        // - AllocationController (/api/admin/allocations)
        // Ah! No customer-specific profile controller exists!
        // But wait! A Customer needs to see their own room details! How do they get their profile?
        // Wait! We can check if CustomerController has a method or if we should add a customer endpoint in CustomerController.
        // Let's see CustomerController.java again:
        // It has `@RequestMapping("/api/admin/customers")` and `@PreAuthorize("hasRole('ADMIN')")` at the class level!
        // So a resident CANNOT access `/api/admin/customers`.
        // We need a way for customers to query their own profile details!
        // Let's check if there is another controller or if we need to add a customer profile endpoint.
        // Yes, let's look at what endpoints are exposed to CUSTOMER role.
        // Currently, only `/api/customer/payments` and `/api/customer/complaints` exist, which we created.
        // What about their profile and room details?
        // Let's add a CustomerProfileController mapped to `/api/customer/profile` (CUSTOMER role only)
        // that returns the logged-in customer's details and active room allocation!
        // This is super clean and solves the customer view perfectly.
        // Let's design a `CustomerProfileController.java` to do this. We will create it on the backend shortly.
        // For now, in JS, let's fetch from `/api/customer/profile`.

        const response = await apiRequest('/api/customer/profile');
        const customer = response.data;
        state.customerId = customer.customerId;

        // Render customer header info
        document.getElementById('customer-profile-name').innerText = customer.fullName;
        document.getElementById('customer-profile-username').innerText = `Room No: ${customer.roomNumber || 'None'}`;

        // Render profile card
        const profileContainer = document.getElementById('my-profile-container');
        profileContainer.innerHTML = `
            <div class="info-item">
                <label>Full Name</label>
                <p>${escapeHtml(customer.fullName)}</p>
            </div>
            <div class="info-item">
                <label>Email Address</label>
                <p>${escapeHtml(customer.email)}</p>
            </div>
            <div class="info-item">
                <label>Phone Number</label>
                <p>${escapeHtml(customer.phone)}</p>
            </div>
            <div class="info-item">
                <label>Join Date</label>
                <p>${customer.joinDate}</p>
            </div>
            <div class="info-item">
                <label>Permanent Address</label>
                <p>${escapeHtml(customer.address || 'N/A')}</p>
            </div>
        `;

        // Render Room Allocation card
        const roomContainer = document.getElementById('my-room-details-container');
        if (customer.roomId) {
            roomContainer.innerHTML = `
                <div class="room-status-highlight allocated">
                    <i class="fa-solid fa-bed large-icon"></i>
                    <p>Allocated Room ${escapeHtml(customer.roomNumber)}</p>
                    <span>Active Resident since ${customer.checkInDate}</span>
                </div>
                <div class="room-meta-grid">
                    <div class="meta-item">
                        <div class="meta-item-icon"><i class="fa-solid fa-users"></i></div>
                        <div class="meta-item-info">
                            <p>Sharing Type</p>
                            <h4>${escapeHtml(formatSharing(customer.sharingType))}</h4>
                        </div>
                    </div>
                    <div class="meta-item">
                        <div class="meta-item-icon"><i class="fa-solid fa-layer-group"></i></div>
                        <div class="meta-item-info">
                            <p>Floor Location</p>
                            <h4>Floor ${customer.floor}</h4>
                        </div>
                    </div>
                    <div class="meta-item">
                        <div class="meta-item-icon"><i class="fa-solid fa-tag"></i></div>
                        <div class="meta-item-info">
                            <p>Agreed Rent</p>
                            <h4>Rs. ${customer.agreedRent} / month</h4>
                        </div>
                    </div>
                    <div class="meta-item">
                        <div class="meta-item-icon"><i class="fa-solid fa-vault"></i></div>
                        <div class="meta-item-info">
                            <p>Security Deposit</p>
                            <h4>Rs. ${customer.depositAmount}</h4>
                        </div>
                    </div>
                </div>
            `;
        } else {
            roomContainer.innerHTML = `
                <div class="room-status-highlight unavailable">
                    <i class="fa-solid fa-hotel large-icon"></i>
                    <p>Pending Room Allocation</p>
                    <span>Please contact PG Administrator to allocate a room.</span>
                </div>
            `;
        }

    } catch (error) {
        showToast('Failed to load resident profile', 'danger');
    }
}

async function fetchMyPayments() {
    try {
        const response = await apiRequest('/api/customer/payments/my');
        const payments = response.data.content;
        const tbody = document.getElementById('my-payments-tbody');

        if (payments.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-secondary">No payment history found</td></tr>';
            return;
        }

        tbody.innerHTML = payments.map(p => `
            <tr>
                <td><strong>${escapeHtml(p.paymentMonth)} ${p.paymentYear}</strong></td>
                <td><strong>Rs. ${p.amount}</strong></td>
                <td>${getPaymentStatusBadge(p.paymentStatus)}</td>
                <td>${p.paymentDate || '—'}</td>
                <td>${p.paymentMethod || '—'}</td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve payment history', 'danger');
    }
}

async function fetchMyComplaints() {
    try {
        const response = await apiRequest('/api/customer/complaints/my');
        const complaints = response.data.content;
        const tbody = document.getElementById('my-complaints-tbody');

        if (complaints.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-secondary">No complaints registered</td></tr>';
            return;
        }

        tbody.innerHTML = complaints.map(c => `
            <tr>
                <td><span class="badge badge-info">${escapeHtml(c.category)}</span></td>
                <td><div style="max-width:240px; overflow-wrap:break-word;">${escapeHtml(c.description)}</div></td>
                <td>${c.createdDate}</td>
                <td>${getStatusBadge(c.status)}</td>
                <td class="text-secondary">
                    ${c.status === 'RESOLVED' ? `
                        <strong>Resolved on ${c.resolvedDate}:</strong><br>
                        ${escapeHtml(c.resolutionNotes)}
                    ` : '—'}
                </td>
            </tr>
        `).join('');

    } catch (error) {
        showToast('Failed to retrieve complaints history', 'danger');
    }
}

document.getElementById('lodge-complaint-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const category = document.getElementById('complaint-category').value;
    const description = document.getElementById('complaint-description').value.trim();

    try {
        await apiRequest('/api/customer/complaints', {
            method: 'POST',
            body: JSON.stringify({ category, description })
        });
        showToast('Complaint submitted successfully', 'success');
        document.getElementById('lodge-complaint-form').reset();
        fetchMyComplaints();
    } catch (error) {
        showToast(error.message || 'Failed to submit complaint', 'danger');
    }
});

// ─────────────────────────────────────────────────────────────────────────
// UTILITY / DISPLAY FORMATTING HELPERS
// ─────────────────────────────────────────────────────────────────────────
function openModal(id) {
    const m = document.getElementById(id);
    m.classList.add('active');
}

function closeModal(id) {
    const m = document.getElementById(id);
    m.classList.remove('active');
}

function getBedsCount(sharing) {
    if (sharing === 'SINGLE') return 1;
    if (sharing === 'DOUBLE') return 2;
    if (sharing === 'TRIPLE') return 3;
    if (sharing === 'FOUR_SHARING') return 4;
    return 1;
}

function formatSharing(sharing) {
    return sharing.replace('_', ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase());
}

function getRoomStatusClass(status) {
    if (status === 'AVAILABLE') return 'badge-success';
    if (status === 'OCCUPIED') return 'badge-info';
    if (status === 'MAINTENANCE') return 'badge-warning';
    return '';
}

function getCustomerStatusBadge(status) {
    if (status === 'ACTIVE') return '<span class="badge badge-success">Active</span>';
    if (status === 'PENDING') return '<span class="badge badge-warning">Pending</span>';
    if (status === 'CHECKED_OUT') return '<span class="badge badge-danger">Checked Out</span>';
    return status;
}

function getAllocationStatusBadge(status) {
    if (status === 'ACTIVE') return '<span class="badge badge-success">Active</span>';
    if (status === 'CHECKED_OUT') return '<span class="badge badge-danger">Checked Out</span>';
    return status;
}

function getPaymentStatusBadge(status) {
    if (status === 'PAID') return '<span class="badge badge-success">Paid</span>';
    if (status === 'PENDING') return '<span class="badge badge-warning">Pending</span>';
    if (status === 'OVERDUE') return '<span class="badge badge-danger">Overdue</span>';
    return status;
}

function getStatusBadge(status) {
    if (status === 'RESOLVED') return '<span class="badge badge-success">Resolved</span>';
    if (status === 'PENDING') return '<span class="badge badge-danger">Pending</span>';
    if (status === 'IN_PROGRESS') return '<span class="badge badge-warning">In Progress</span>';
    return status;
}

function truncateText(str, n) {
    return (str.length > n) ? str.substr(0, n - 1) + '...' : str;
}

function escapeHtml(unsafe) {
    if (!unsafe) return '';
    return unsafe
         .replace(/&/g, "&amp;")
         .replace(/</g, "&lt;")
         .replace(/>/g, "&gt;")
         .replace(/"/g, "&quot;")
         .replace(/'/g, "&#039;");
}

function escapeJs(str) {
    if (!str) return '';
    return str.replace(/'/g, "\\'").replace(/"/g, '\\"');
}

// ─────────────────────────────────────────────────────────────────────────
// INITIAL BOOTSTRAPPING
// ─────────────────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    setupNavigation();
    
    if (state.token) {
        initDashboard();
    } else {
        logout();
    }
});
