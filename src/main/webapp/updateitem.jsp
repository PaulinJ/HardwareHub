<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Update Item - Admin</title>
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
    <h2>Update / Delete Item <span class="admin-badge">ADMIN</span></h2>
    <div id="msg" class="error" style="display:none;"></div>
    <!-- Load item by ID -->
    <div style="display:flex;gap:10px;align-items:flex-end;max-width:360px;">
        <div class="form-group" style="flex:1;margin-bottom:0;">
            <label>Item ID</label>
            <input type="number" id="itemId" placeholder="e.g. 1111">
        </div>
        <button class="submit-btn" onclick="loadItem()"
                style="margin-bottom:0;">Load Item</button>
    </div>
    <!-- Edit form, hidden until item is loaded -->
    <div id="editForm" style="display:none;max-width:520px;margin-top:20px;">
        <div class="form-group">
            <label>Name</label>
            <input type="text" id="name">
        </div>
        <div class="form-group">
            <label>Color</label>
            <input type="text" id="color">
        </div>
        <div class="form-group">
            <label>Description</label>
            <input type="text" id="description">
        </div>
        <div class="form-group">
            <label>Price (R)</label>
            <input type="number" id="price">
        </div>
        <div class="form-group">
            <label>Available</label>
            <select id="available">
                <option value="true">Yes</option>
                <option value="false">No</option>
            </select>
        </div>
        <button class="submit-btn admin"
                onclick="updateItem()">Save Changes</button>
        &nbsp;
        <button class="danger-btn"
                onclick="deleteItem()">Delete Item</button>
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
    async function loadItem() {
        const id = document.getElementById('itemId').value;
        if (!id) { showMsg('Enter an item ID.', false); return; }
        try {
            const res  = await fetch(
                APP + '/webresources/items/' + id
            );
            if (res.status === 404) {
                showMsg('Item not found.', false); return;
            }
            const item = await res.json();
            document.getElementById('name').value        = item.name;
            document.getElementById('color').value       = item.color;
            document.getElementById('description').value = item.description;
            document.getElementById('price').value       = item.price;
            document.getElementById('available').value   =
                item.available ? 'true' : 'false';
            document.getElementById('editForm').style.display = 'block';
        } catch (err) {
            showMsg('Error loading item.', false);
        }
    }
    async function updateItem() {
        const id          = document.getElementById('itemId').value;
        const name        = document.getElementById('name').value.trim();
        const color       = document.getElementById('color').value.trim();
        const description = document.getElementById('description').value.trim();
        const price       = document.getElementById('price').value.trim();
        const available   = document.getElementById('available').value;
        try {
            const res  = await fetch(
                APP + '/webresources/admin/items/' + id, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: new URLSearchParams(
                    {name, color, description, price, available}).toString()
            });
            const data = await res.json();
            showMsg(data.message, res.ok);
        } catch (err) {
            showMsg('Error updating item.', false);
        }
    }
    async function deleteItem() {
        if (!confirm('Delete this item? This cannot be undone.')) return;
        const id = document.getElementById('itemId').value;
        try {
            const res  = await fetch(
                APP + '/webresources/admin/items/' + id, {
                method: 'DELETE'
            });
            const data = await res.json();
            showMsg(data.message, res.ok);
            if (res.ok) {
                setTimeout(() => {
                    window.location.href = APP + '/admin.jsp';
                }, 1500);
            }
        } catch (err) {
            showMsg('Error deleting item.', false);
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