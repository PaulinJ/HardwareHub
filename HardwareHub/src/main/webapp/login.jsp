<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>HardwareHub - Login</title>
    <meta charset="UTF-8">
    <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>  
<div class="hero">
    <h1>HARDWAREHUB</h1>
    <div class="card">
        <div id="error" class="error" style="display:none;"></div>
        <%-- Form fields, NOT a standard HTML form submit.
             The button calls doLogin() which uses fetch() to POST
             to the JAX-RS endpoint and reads the JSON response. --%>
        <label>Username</label>
        <input type="text" id="username" placeholder="Enter your email">
        <label>Password</label>
        <input type="password" id="password" placeholder="Enter your password">
        <button class="btn-login" onclick="doLogin()">Login</button>
        <p style="margin-top:14px;font-size:13px;text-align:center;">
            Not registered?
            <a href="${pageContext.request.contextPath}/register.jsp">
                Register here
            </a>
        </p>
    </div>
</div>
<script>
    // Context root, should matches the project artifactId amd version
    const APP = '${pageContext.request.contextPath}';
    async function doLogin() {
        const username = document.getElementById('username').value.trim();
        const password = document.getElementById('password').value;
        if (!username || !password) {
            showError('Username and password are required.');
            return;
        }
        try {
            const response = await fetch(APP + '/webresources/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: new URLSearchParams({ username, password }).toString()
            });
            const data = await response.json();
            if (data.success) {
                // Store auth data in sessionStorage
                // This persists across JSP pages within the same tab
                sessionStorage.setItem('userId',   data.userId);
                sessionStorage.setItem('userName', data.name);
                sessionStorage.setItem('userRole', data.role);
                // Route based on role
                if (data.role === 'admin') {
                    window.location.href = APP + '/admin.jsp';
                } else {
                    window.location.href = APP + '/main.jsp';
                }
            } else {
                showError(data.message);
            }
        } catch (err) {
            showError('Connection error. Is GlassFish running?');
        }
    }
    function showError(msg) {
        const el = document.getElementById('error');
        el.textContent = msg;
        el.style.display = 'block';
    }
</script>
</body>
</html>