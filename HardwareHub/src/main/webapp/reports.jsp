<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Reports - Admin</title>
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
    <h2>Reports <span class="admin-badge">ADMIN</span></h2>
    <div style="display:flex;gap:12px;margin-bottom:20px;">
        <button class="submit-btn admin"
                onclick="loadReport('inventory')">
            Inventory Report
        </button>
        <button class="submit-btn admin"
                onclick="loadReport('sales')">
            Sales Report
        </button>
    </div>
    <div id="reportArea"></div>
</div>
<script>
    const APP    = '${pageContext.request.contextPath}';
    const userId = sessionStorage.getItem('userId');
    const role   = sessionStorage.getItem('userRole');
    if (!userId || role !== 'admin') {
        window.location.href = APP + '/login.jsp';
    }
    async function loadReport(type) {
        try {
            const res  = await fetch(
                APP + '/webresources/reports/' + type);
            const data = await res.json();
            const area = document.getElementById('reportArea');
            if (type === 'inventory') {
                let html = '<h3 style="color:#7f1d1d;margin-bottom:8px;">' +
                    'Inventory Report</h3><table>' +
                    '<thead><tr>' +
                    '<th class="admin">ITEM#</th>' +
                    '<th class="admin">NAME</th>' +
                    '<th class="admin">COLOR</th>' +
                    '<th class="admin">DESCRIPTION</th>' +
                    '<th class="admin">PRICE</th>' +
                    '<th class="admin">AVAILABLE</th>' +
                    '</tr></thead><tbody>';
                data.forEach(item => {
                    html += '<tr>' +
                        '<td>' + item.itemId + '</td>' +
                        '<td>' + item.name + '</td>' +
                        '<td>' + item.color + '</td>' +
                        '<td>' + item.description + '</td>' +
                        '<td>R' + item.price.toFixed(0) + '</td>' +
                        '<td>' + (item.available ? 'Yes' : 'No') + '</td>' +
                        '</tr>';
                });
                html += '</tbody></table>';
                area.innerHTML = html;
            } else {
                let html = '<h3 style="color:#7f1d1d;margin-bottom:8px;">' +
                    'Sales Report</h3><table>' +
                    '<thead><tr>' +
                    '<th class="admin">ITEM#</th>' +
                    '<th class="admin">NAME</th>' +
                    '<th class="admin">PRICE</th>' +
                    '<th class="admin">QTY SOLD</th>' +
                    '<th class="admin">REVENUE</th>' +
                    '</tr></thead><tbody>';
                data.items.forEach(item => {
                    html += '<tr>' +
                        '<td>' + item.itemId + '</td>' +
                        '<td>' + item.name + '</td>' +
                        '<td>R' + item.price.toFixed(0) + '</td>' +
                        '<td>' + item.totalSold + '</td>' +
                        '<td>R' + parseFloat(item.revenue).toFixed(0) + '</td>' +
                        '</tr>';
                });
                html += '</tbody>' +
                    '<tfoot><tr style="font-weight:bold;background:#fed7aa;">' +
                    '<td colspan="4" style="text-align:right;' +
                    'padding-right:12px;">Grand Total</td>' +
                    '<td>R' + parseFloat(data.grandTotal).toFixed(0) + '</td>' +
                    '</tr></tfoot></table>';
                area.innerHTML = html;
            }
        } catch (err) {
            console.error('Report failed:', err);
        }
    }
    // Load inventory report by default
    loadReport('inventory');
</script>
</body>
</html>
