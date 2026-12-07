<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - HardwareHub</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="admin-navbar">
    <a href="${pageContext.request.contextPath}/admin.jsp">Admin Home</a>
    <a href="${pageContext.request.contextPath}/additem.jsp">Add Item</a>
    <a href="${pageContext.request.contextPath}/updateitem.jsp">Update Item</a>
    <a href="${pageContext.request.contextPath}/reports.jsp">Reports</a>
</nav>
<div class="admin-content">
    <h2>Admin Dashboard <span class="admin-badge">ADMIN</span></h2>
    <p>Welcome, <strong id="wn"></strong>.</p>
    <br>
    <div id="summary" style="font-size:14px;"></div>
    <br>
    <button class="logout-btn" onclick="logout()">Logout</button>
</div>
<script>
    const APP    = '${pageContext.request.contextPath}';
    const userId = sessionStorage.getItem('userId');
    const role   = sessionStorage.getItem('userRole');
    if (!userId || role !== 'admin') {
        window.location.href = APP + '/login.jsp';
    }
    document.getElementById('wn').textContent =
        sessionStorage.getItem('userName') || '';
    async function loadSummary() {
        try {
            const res  = await fetch(APP + '/webresources/reports/summary');
            const data = await res.json();
            document.getElementById('summary').innerHTML =
                '<table style="width:320px;border:none;background:transparent;' +
                'box-shadow:none;font-size:13px;">' +
                '<tr><td><b>Total Items:</b></td>' +
                '<td>' + data.totalItems + '</td></tr>' +
                '<tr><td><b>Available Items:</b></td>' +
                '<td>' + data.availableItems + '</td></tr>' +
                '<tr><td><b>Total Customers:</b></td>' +
                '<td>' + data.totalCustomers + '</td></tr>' +
                '<tr><td><b>Items in all Carts:</b></td>' +
                '<td>' + data.cartItems + '</td></tr>' +
                '<tr><td><b>Total Cart Value:</b></td>' +
                '<td>R' + parseFloat(data.totalRevenue).toFixed(0) + '</td></tr>' +
                '</table>';
        } catch(err) { console.error(err); }
    }
    async function logout() {
        await fetch(APP + '/webresources/auth/logout', { method: 'POST' });
        sessionStorage.clear();
        window.location.href = APP + '/login.jsp';
    }
    loadSummary();
</script>
</body>
</html>