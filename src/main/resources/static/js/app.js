const API_BASE = window.location.origin;
let productsCache = [];
const pendingCreates = new Set();
const modalFields = {
    product: ['productName', 'productPrice', 'productStock'],
    customer: ['customerName', 'customerEmail'],
    order: ['customerId', 'priorityLevel']
};

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('productSearch').addEventListener('input', searchProducts);
    document.addEventListener('keydown', event => {
        if (event.key !== 'Escape') return;
        const modal = document.querySelector('.modal.show');
        if (modal) {
            event.preventDefault();
            bootstrap.Modal.getOrCreateInstance(modal).hide();
        }
    });
    for (const [kind, fields] of Object.entries(modalFields)) {
        const modal = document.getElementById(`${kind}Modal`);
        const reset = () => fields.forEach(id => {
            const input = document.getElementById(id);
            input.value = '';
            input.setCustomValidity('');
        });
        modal.addEventListener('show.bs.modal', reset);
        modal.addEventListener('hidden.bs.modal', reset);
        modal.addEventListener('shown.bs.modal', () => document.getElementById(fields[0]).focus());
        modal.addEventListener('keydown', event => {
            if (event.key === 'Escape') {
                event.preventDefault();
                event.stopPropagation();
                bootstrap.Modal.getOrCreateInstance(modal).hide();
                return;
            }
            if (event.key === 'Enter' && event.target.matches('input')) {
                event.preventDefault();
                modal.querySelector('.modal-footer button').click();
            }
        });
    }
    initializeDashboard();
});

function showLoading() { document.getElementById('loadingOverlay').classList.remove('d-none'); }
function hideLoading() { document.getElementById('loadingOverlay').classList.add('d-none'); }
function showToast(message) {
    document.getElementById('toastMessage').textContent = message;
    bootstrap.Toast.getOrCreateInstance(document.getElementById('mainToast')).show();
}

async function apiRequest(url, options) {
    let response;
    try { response = await fetch(url, options); }
    catch { throw new Error('Cannot reach the server. Check that the application is running.'); }
    const text = await response.text();
    let data;
    try { data = text ? JSON.parse(text) : null; } catch { data = null; }
    if (!response.ok) {
        const details = data?.validationErrors && Object.values(data.validationErrors).join('; ');
        throw new Error(details || data?.message || `Request failed (HTTP ${response.status}).`);
    }
    return data;
}
function apiGet(url) { return apiRequest(url); }
function apiPost(url, payload) {
    return apiRequest(url, {method: 'POST', headers: {'Content-Type': 'application/json'},
        ...(payload === undefined ? {} : {body: JSON.stringify(payload)})});
}

async function initializeDashboard() {
    showLoading();
    try { await Promise.all([loadProducts(), loadCustomers(), loadOrders(), refreshBSTCount()]); }
    finally { hideLoading(); }
}
function renderRows(id, rows) {
    const body = document.getElementById(id);
    body.replaceChildren();
    for (const values of rows) {
        const row = document.createElement('tr');
        for (const value of values) {
            const cell = document.createElement('td');
            cell.textContent = value ?? '';
            row.appendChild(cell);
        }
        body.appendChild(row);
    }
}
function renderProducts(products) {
    renderRows('productsTableBody', products.map(p => [p.id, p.name, `$${Number(p.price).toFixed(2)}`, p.stock]));
}
function searchProducts() {
    const keyword = document.getElementById('productSearch').value.trim().toLowerCase();
    renderProducts(productsCache.filter(p => String(p.name).toLowerCase().includes(keyword)));
}
async function loadProducts() {
    try {
        productsCache = await apiGet(`${API_BASE}/products`);
        document.getElementById('productsCount').textContent = productsCache.length;
        searchProducts();
    } catch (error) { showToast(error.message); }
}
async function sortProducts(by) {
    try {
        productsCache = await apiGet(`${API_BASE}/products/sorted?by=${by}`);
        searchProducts();
    } catch (error) { showToast(error.message); }
}
function sortProductsByPrice() { return sortProducts('price'); }
function sortProductsByStock() { return sortProducts('stock'); }
async function loadCustomers() {
    try {
        const customers = await apiGet(`${API_BASE}/customers`);
        document.getElementById('customersCount').textContent = customers.length;
        renderRows('customersTableBody', customers.map(c => [c.id, c.name, c.email]));
    } catch (error) { showToast(error.message); }
}
async function loadOrders() {
    try {
        const orders = await apiGet(`${API_BASE}/orders`);
        document.getElementById('ordersCount').textContent = orders.length;
        renderRows('ordersTableBody', orders.map(o => [o.id, o.orderDate, o.priorityLevel]));
    } catch (error) { showToast(error.message); }
}
function validFields(kind) {
    for (const id of modalFields[kind]) {
        const input = document.getElementById(id);
        input.setCustomValidity(input.required && !input.value.trim() ? 'Please fill out this field.' : '');
        if (!input.reportValidity()) return false;
    }
    return true;
}
async function createRecord(kind, path, payload, reload) {
    if (pendingCreates.has(kind) || !validFields(kind)) return;
    const modal = document.getElementById(`${kind}Modal`);
    const button = modal.querySelector('.modal-footer button');
    pendingCreates.add(kind);
    button.disabled = true;
    try {
        await apiPost(`${API_BASE}/${path}`, payload);
        bootstrap.Modal.getOrCreateInstance(modal).hide();
        showToast(`${kind[0].toUpperCase() + kind.slice(1)} created successfully`);
        await reload();
    } catch (error) {
        // Keep input values after a failed save so they can be corrected.
        showToast(error.message);
    } finally { pendingCreates.delete(kind); button.disabled = false; }
}
function createProduct() {
    return createRecord('product', 'products', {
        name: document.getElementById('productName').value.trim(),
        price: Number(document.getElementById('productPrice').value),
        stock: Number(document.getElementById('productStock').value)
    }, loadProducts);
}
function createCustomer() {
    return createRecord('customer', 'customers', {
        name: document.getElementById('customerName').value.trim(),
        email: document.getElementById('customerEmail').value.trim()
    }, loadCustomers);
}
function createOrder() {
    return createRecord('order', 'orders', {
        customerId: Number(document.getElementById('customerId').value),
        priorityLevel: Number(document.getElementById('priorityLevel').value)
    }, loadOrders);
}
async function refreshBSTCount() {
    try {
        const data = await apiGet(`${API_BASE}/orders/priority/inorder`);
        document.getElementById('bstCount').textContent = data.length;
        return data;
    } catch (error) {
        document.getElementById('bstCount').textContent = '—';
        showToast(error.message);
    }
}
async function addOrderToBST() {
    const input = document.getElementById('bstOrderId');
    if (!input.reportValidity()) return;
    const button = document.querySelector('[onclick="addOrderToBST()"]');
    if (button.disabled) return;
    button.disabled = true;
    try {
        await apiPost(`${API_BASE}/orders/add-to-priority-tree?orderId=${encodeURIComponent(input.value)}`);
        await refreshBSTCount();
        input.value = '';
        showToast('Order added to BST');
    } catch (error) { showToast(error.message); }
    finally { button.disabled = false; }
}
async function loadInorderTraversal() {
    const data = await refreshBSTCount();
    if (data) document.getElementById('bstResults').textContent = JSON.stringify(data, null, 2);
}
async function loadPriority(which) {
    try {
        const data = await apiGet(`${API_BASE}/orders/priority/${which}`);
        document.getElementById('bstResults').textContent = JSON.stringify(data, null, 2);
    } catch (error) { showToast(error.message); }
}
function loadHighestPriority() { return loadPriority('highest'); }
function loadLowestPriority() { return loadPriority('lowest'); }
function loadDashboardStats() { return initializeDashboard(); }
function toggleDarkMode() {
    const dark = document.body.classList.toggle('dark-mode');
    const button = document.querySelector('[onclick="toggleDarkMode()"]');
    button.textContent = dark ? 'Light Mode' : 'Dark Mode';
    button.setAttribute('aria-pressed', String(dark));
}
function exportProductsToCSV() {
    if (!productsCache.length) return;
    const quote = value => `"${String(value ?? '').replaceAll('"', '""')}"`;
    const rows = [['ID', 'Name', 'Price', 'Stock'], ...productsCache.map(p => [p.id, p.name, p.price, p.stock])];
    const csv = rows.map(row => row.map(quote).join(',')).join('\r\n');
    const url = URL.createObjectURL(new Blob([csv], {type: 'text/csv;charset=utf-8'}));
    const link = document.createElement('a');
    link.href = url; link.download = 'products.csv'; link.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
}
