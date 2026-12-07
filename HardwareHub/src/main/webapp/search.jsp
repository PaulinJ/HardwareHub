<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Search - HardwareHub</title>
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
    <h2>Search results</h2>
    <p><a href="${pageContext.request.contextPath}/main.jsp">Results</a></p>
    <table>
        <thead>
            <tr>
                <th>ITEM#</th><th>NAME</th><th>COLOR</th>
                <th>DESCRIPTION</th><th>PRICE</th><th>AVAILABLE</th><th>ACTION</th>
            </tr>
        </thead>
        <tbody id="resultsBody"></tbody>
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
    const params = new URLSearchParams(window.location.search);
    const q      = params.get('q') || '';
    document.getElementById('sq').value = q;
    async function loadResults() {
        if (!q) return;
        try {
            const res   = await fetch(
                APP + '/webresources/search?q=' + encodeURIComponent(q)
            );
            const items = await res.json();
            const tbody = document.getElementById('resultsBody');
            if (items.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7" ' +
                    'style="text-align:center;padding:20px;color:#64748b;">' +
                    'No items found matching "' + q + '"</td></tr>';
                return;
            }
            items.forEach(item => {
                const row = document.createElement('tr');
                row.innerHTML =
                    '<td>' + item.itemId + '</td>' +
                    '<td>' + item.name + '</td>' +
                    '<td>' + item.color + '</td>' +
                    '<td>' + item.description + '</td>' +
                    '<td>R' + item.price.toFixed(0) + '</td>' +
                    '<td>' + (item.available ? 'Yes' : 'No') + '</td>' +
                    '<td><button class="buy-btn" onclick="buyItem(' + item.itemId + ')">Buy this item</button></td>';
                tbody.appendChild(row);
            });
        } catch (err) {
            console.error('Search failed:', err);
        }
    }
    async function buyItem(itemId) {
        try {
            const res  = await fetch(APP + '/webresources/cart', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: new URLSearchParams({ itemId }).toString()
            });
            const data = await res.json();
            alert(data.message);
            window.location.href = APP + '/cart.jsp';
        } catch (err) {
            alert('Failed to add item. Please try again.');
        }
    }
    function doSearch(e) {
        e.preventDefault();
        const nq = document.getElementById('sq').value.trim();
        if (nq) window.location.href =
            APP + '/search.jsp?q=' + encodeURIComponent(nq);
    }
    loadResults();
</script>
</body>
</html>