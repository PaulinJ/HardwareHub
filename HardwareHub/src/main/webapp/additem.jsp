<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Add Item - Admin</title>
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
    <h2>Add New Item <span class="admin-badge">ADMIN</span></h2>
    <div id="msg" class="error" style="display:none;"></div>
    <div style="max-width:520px;">
        <div class="form-group">
            <label>Item Name *</label>
            <input type="text" id="name" placeholder="e.g. PPC Cement">
        </div>
        <div class="form-group">
            <label>Color</label>
            <input type="text" id="color" placeholder="e.g. White">
        </div>
        <div class="form-group">
            <label>Description</label>
            <input type="text" id="description"
                   placeholder="e.g. 50 KG CEMENT BAG">
        </div>
        <div class="form-group">
            <label>Price (R) *</label>
            <input type="number" id="price" placeholder="e.g. 110">
        </div>
        <div class="form-group">
            <label>Available</label>
            <select id="available">
                <option value="true">Yes</option>
                <option value="false">No</option>
            </select>
        </div>
        <button class="submit-btn admin" onclick="addItem()">
            Add Item
        </button>
        &nbsp;
        <a href="${pageContext.request.contextPath}/admin.jsp">Cancel</a>
    </div>
</div>
<script>
    const APP    = '${pageContext.request.contextPath}';
    const userId = sessionStorage.getItem('userId');
    const role   = sessionStorage.getItem('userRole');
    if (!userId || role !== 'admin') {
        window.location.href = APP + '/login.jsp';
    }
    async function addItem() {
        const name        = document.getElementById('name').value.trim();
        const color       = document.getElementById('color').value.trim();
        const description = document.getElementById('description').value.trim();
        const price       = document.getElementById('price').value.trim();
        const available   = document.getElementById('available').value;
        if (!name || !price) {
            showMsg('Name and price are required.', false);
            return;
        }
        try {
            const res  = await fetch(APP + '/webresources/admin/items', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: new URLSearchParams(
                    {name, color, description, price, available}).toString()
            });
            const data = await res.json();
            showMsg(data.message, res.status === 201);
            if (res.status === 201) {
                setTimeout(() => {
                    window.location.href = APP + '/admin.jsp';
                }, 1500);
            }
        } catch (err) {
            showMsg('Error: ' + err.message, false);
        }
    }
    function showMsg(msg, ok) {
        const el = document.getElementById('msg');
        el.textContent   = msg;
        el.className     = ok ? 'success' : 'error';
        el.style.display = 'block';
    }
</script>
</body>
</html>