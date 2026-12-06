const API_BASE = "http://localhost:8083";

let bstCounter = 0;
let productsCache = [];

document.addEventListener("DOMContentLoaded", async () => {
    await initializeDashboard();

    document
        .getElementById("productSearch")
        .addEventListener("keyup", searchProducts);
});

async function initializeDashboard() {
    await loadProducts();
    await loadCustomers();
    await loadOrders();
    await loadDashboardStats();
}

function showLoading() {
    document
        .getElementById("loadingOverlay")
        .classList.remove("d-none");
}

function hideLoading() {
    document
        .getElementById("loadingOverlay")
        .classList.add("d-none");
}

function showToast(message) {

    document.getElementById("toastMessage").innerText = message;

    const toastElement = document.getElementById("mainToast");

    const toast = new bootstrap.Toast(toastElement);

    toast.show();
}

async function apiGet(url) {

    const response = await fetch(url);

    if (!response.ok) {
        throw new Error("Request failed");
    }

    return await response.json();
}

async function apiPost(url, payload = null) {

    const options = {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (payload) {
        options.body = JSON.stringify(payload);
    }

    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error("Request failed");
    }

    return await response.json();
}

/* =======================================================
   PRODUCTS
======================================================= */

async function loadProducts() {

    try {

        showLoading();

        productsCache = await apiGet(
            `${API_BASE}/products`
        );

        document.getElementById("productsCount")
            .innerText = productsCache.length;

        renderProducts(productsCache);

    } catch (e) {

        showToast("Failed loading products");

    } finally {

        hideLoading();
    }
}

function renderProducts(products) {

    const tbody =
        document.getElementById("productsTableBody");

    tbody.innerHTML = "";

    products.forEach(product => {

        tbody.innerHTML += `
            <tr>
                <td>${product.id}</td>
                <td>${product.name}</td>
                <td>$${product.price}</td>
                <td>${product.stock}</td>
            </tr>
        `;
    });
}

async function sortProductsByPrice() {

    const products =
        await apiGet(
            `${API_BASE}/products/sorted?by=price`
        );

    renderProducts(products);
}

async function sortProductsByStock() {

    const products =
        await apiGet(
            `${API_BASE}/products/sorted?by=stock`
        );

    renderProducts(products);
}

async function createProduct() {

    try {

        const payload = {
            name: document.getElementById("productName").value,
            price: Number(
                document.getElementById("productPrice").value
            ),
            stock: Number(
                document.getElementById("productStock").value
            )
        };

        await apiPost(
            `${API_BASE}/products`,
            payload
        );

        showToast("Product created successfully");

        await loadProducts();
        await loadDashboardStats();

    } catch {

        showToast("Failed creating product");
    }
}

/* =======================================================
   CUSTOMERS
======================================================= */

async function loadCustomers() {

    try {

        const customers =
            await apiGet(`${API_BASE}/customers`);

        document.getElementById("customersCount")
            .innerText = customers.length;

        const tbody =
            document.getElementById("customersTableBody");

        tbody.innerHTML = "";

        customers.forEach(customer => {

            tbody.innerHTML += `
            <tr>
                <td>${customer.id}</td>
                <td>${customer.name}</td>
                <td>${customer.email}</td>
            </tr>
            `;
        });

    } catch {

        showToast("Failed loading customers");
    }
}

async function createCustomer() {

    try {

        const payload = {
            name:
                document.getElementById("customerName").value,
            email:
                document.getElementById("customerEmail").value
        };

        await apiPost(
            `${API_BASE}/customers`,
            payload
        );

        showToast("Customer created successfully");

        await loadCustomers();
        await loadDashboardStats();

    } catch {

        showToast("Failed creating customer");
    }
}

/* =======================================================
   ORDERS
======================================================= */

async function loadOrders() {

    try {

        const orders =
            await apiGet(`${API_BASE}/orders`);

        document.getElementById("ordersCount")
            .innerText = orders.length;

        const tbody =
            document.getElementById("ordersTableBody");

        tbody.innerHTML = "";

        orders.forEach(order => {

            tbody.innerHTML += `
            <tr>
                <td>${order.id}</td>
                <td>${order.orderDate}</td>
                <td>${order.priorityLevel}</td>
            </tr>
            `;
        });

    } catch {

        showToast("Failed loading orders");
    }
}

async function createOrder() {

    try {

        const payload = {
            customerId: Number(
                document.getElementById("customerId").value
            ),
            priorityLevel: Number(
                document.getElementById("priorityLevel").value
            )
        };

        await apiPost(
            `${API_BASE}/orders`,
            payload
        );

        showToast("Order created successfully");

        await loadOrders();
        await loadDashboardStats();

    } catch {

        showToast("Failed creating order");
    }
}

/* =======================================================
   BST
======================================================= */

async function addOrderToBST() {

    try {

        const orderId =
            document.getElementById("bstOrderId").value;

        await fetch(
            `${API_BASE}/orders/add-to-priority-tree?orderId=${orderId}`,
            { method: "POST" }
        );

        bstCounter++;

        document.getElementById("bstCount")
            .innerText = bstCounter;

        showToast("Order added to BST");

    } catch {

        showToast("Failed adding to BST");
    }
}

async function loadInorderTraversal() {

    try {

        const data =
            await apiGet(
                `${API_BASE}/orders/priority/inorder`
            );

        document.getElementById("bstResults")
            .textContent =
            JSON.stringify(data, null, 2);

    } catch {

        showToast("Failed loading inorder");
    }
}

async function loadHighestPriority() {

    try {

        const data =
            await apiGet(
                `${API_BASE}/orders/priority/highest`
            );

        document.getElementById("bstResults")
            .textContent =
            JSON.stringify(data, null, 2);

    } catch {

        showToast("Failed loading highest priority");
    }
}

async function loadLowestPriority() {

    try {

        const data =
            await apiGet(
                `${API_BASE}/orders/priority/lowest`
            );

        document.getElementById("bstResults")
            .textContent =
            JSON.stringify(data, null, 2);

    } catch {

        showToast("Failed loading lowest priority");
    }
}

/* =======================================================
   DASHBOARD
======================================================= */

async function loadDashboardStats() {

    try {

        const products =
            await apiGet(`${API_BASE}/products`);

        const customers =
            await apiGet(`${API_BASE}/customers`);

        const orders =
            await apiGet(`${API_BASE}/orders`);

        document.getElementById("productsCount")
            .innerText = products.length;

        document.getElementById("customersCount")
            .innerText = customers.length;

        document.getElementById("ordersCount")
            .innerText = orders.length;

        document.getElementById("bstCount")
            .innerText = bstCounter;

    } catch {

        console.error("Stats failed");
    }
}

/* =======================================================
   SEARCH
======================================================= */

function searchProducts() {

    const keyword =
        document.getElementById("productSearch")
            .value
            .toLowerCase();

    const filtered =
        productsCache.filter(product =>
            product.name.toLowerCase()
                .includes(keyword)
        );

    renderProducts(filtered);
}

/* =======================================================
   DARK MODE
======================================================= */

function toggleDarkMode() {

    document.body.classList.toggle(
        "dark-mode"
    );
}

/* =======================================================
   CSV EXPORT
======================================================= */

function exportProductsToCSV() {

    if (!productsCache.length) return;

    let csv =
        "ID,Name,Price,Stock\n";

    productsCache.forEach(product => {

        csv +=
            `${product.id},${product.name},${product.price},${product.stock}\n`;
    });

    const blob =
        new Blob([csv], {
            type: "text/csv"
        });

    const url =
        URL.createObjectURL(blob);

    const a =
        document.createElement("a");

    a.href = url;

    a.download = "products.csv";

    a.click();

    URL.revokeObjectURL(url);
}
