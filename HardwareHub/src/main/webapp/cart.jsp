<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>View Cart - HardwareHub</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/main.jsp">Home</a>
    <a href="${pageContext.request.contextPath}/viewall.jsp">View All Items</a>
    <a href="${pageContext.request.contextPath}/viewall.jsp">Buy an Item</a>
    <a href="${pageContext.request.contextPath}/cart.jsp">View Cart</a>
    <form class="search-form" onsubmit="doSearch(event)">
        <input type="text" id="sq" placeholder="Search Items">
        <button type="submit">&#128269;</button>
    </form>
</nav>
<div class="content">
    <h2>View Cart</h2>
    <p>Below is the list of items in your cart</p>
    <table>
        <thead>
            <tr>
                <th>ITEM#</th><th>NAME</th><th>COLOR</th>
                <th>DESCRIPTION</th><th>PRICE</th>
                <th>QTY</th><th>SUBTOTAL</th>
            </tr>
        </thead>
        <tbody id="cartBody"></tbody>
    </table>
    <a class="back-link"
       href="${pageContext.request.contextPath}/main.jsp">
        Go back to Main Menu
    </a>
</div>
<script>
    const APP    = '${pageContext.request.contextPath}';
    const userId = sessionStorage.getItem('userId');
    if (!userId) { window.location.href = APP + '/login.jsp'; }
    async function loadCart() {
        try {
            const res  = await fetch(APP + '/webresources/cart');
            const data = await res.json();
            const tbody = document.getElementById('cartBody');
            if (!data.items || data.items.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7" ' +
                    'style="text-align:center;padding:20px;color:#64748b;">' +
                    'Your cart is empty.</td></tr>';
                return;
            }
            data.items.forEach(item => {
                const row = document.createElement('tr');
                row.innerHTML =
                    '<td>' + item.itemId + '</td>' +
                    '<td>' + item.name + '</td>' +
                    '<td>' + item.color + '</td>' +
                    '<td>' + item.description + '</td>' +
                    '<td>R' + item.price.toFixed(0) + '</td>' +
                    '<td>' + item.quantity + '</td>' +
                    '<td>R' + item.subtotal.toFixed(0) + '</td>';
                tbody.appendChild(row);
            });
            const totalRow = document.createElement('tr');
            totalRow.style.cssText = 'font-weight:bold;background:#dbeafe;';
            totalRow.innerHTML =
                '<td colspan="6" style="text-align:right;padding-right:14px;">TOTAL</td>' +
                '<td>R' + parseFloat(data.total).toFixed(0) + '</td>';
            tbody.appendChild(totalRow);
        } catch (err) {
            console.error('Failed to load cart:', err);
        }
    }
    function doSearch(e) {
        e.preventDefault();
        const q = document.getElementById('sq').value.trim();
        if (q) window.location.href =
            APP + '/search.jsp?q=' + encodeURIComponent(q);
    }
    loadCart();
</script>
</body>
</html>