<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>HardwareHub - Home</title>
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
    <h2>HardwareHub</h2>
    <p>Welcome, <strong id="wn"></strong>.
       Please select one of the options below:</p>
    <br>
    <table style="width:auto;border:none;background:transparent;
                  box-shadow:none;font-size:14px;">
        <tr>
            <td><a href="${pageContext.request.contextPath}/main.jsp">
                Main Menu</a></td>
            <td style="padding-left:40px;">
                <a href="${pageContext.request.contextPath}/viewall.jsp">
                View all Items</a></td>
        </tr>
        <tr>
            <td><a href="${pageContext.request.contextPath}/viewall.jsp">
                Buy an Item</a></td>
            <td style="padding-left:40px;">
                <a href="${pageContext.request.contextPath}/cart.jsp">
                View Cart</a></td>
        </tr>
    </table>
    <br>
    <button class="logout-btn" onclick="logout()">Logout</button>
</div>
<script>
    const APP    = '${pageContext.request.contextPath}';
    const userId = sessionStorage.getItem('userId');
    const role   = sessionStorage.getItem('userRole');
    // Auth guard, redirect to login if not logged in
    if (!userId) { window.location.href = APP + '/login.jsp'; }
    // Display the user's name from sessionStorage
    document.getElementById('wn').textContent =
        sessionStorage.getItem('userName') || '';
    async function logout() {
        await fetch(APP + '/webresources/auth/logout', { method: 'POST' });
        sessionStorage.clear();
        window.location.href = APP + '/login.jsp';
    }
    function doSearch(e) {
        e.preventDefault();
        const q = document.getElementById('sq').value.trim();
        if (q) {
            window.location.href =
                APP + '/search.jsp?q=' + encodeURIComponent(q);
        }
    }
</script>
</body>
</html>