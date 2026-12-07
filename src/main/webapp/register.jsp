<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>HardwareHub - Register</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="hero">
    <h1>HARDWAREHUB</h1>
    <div class="card">
        <div id="msg" class="error" style="display:none;"></div>
        <label>Full Name</label>
        <input type="text" id="name" placeholder="Enter your full name">
        <label>Username (Email)</label>
        <input type="email" id="username" placeholder="Enter your email">
        <label>Password</label>
        <input type="password" id="password" placeholder="Enter your password">
        <button class="btn-login" onclick="doRegister()">Register</button>
        <p style="margin-top:14px;font-size:13px;text-align:center;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login.jsp">Login here</a>
        </p>
    </div>
</div>
<script>
    const APP = '${pageContext.request.contextPath}';
    async function doRegister() {
        const name     = document.getElementById('name').value.trim();
        const username = document.getElementById('username').value.trim();
        const password = document.getElementById('password').value;
        if (!name || !username || !password) {
            showMsg('All fields are required.', false);
            return;
        }
        try {
            const response = await fetch(APP + '/webresources/auth/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: new URLSearchParams({name, username, password}).toString()
            });
            const data = await response.json();
            showMsg(data.message, data.success);
            if (data.success) {
                // Redirect to login after 1.5 seconds
                setTimeout(() => {
                    window.location.href = APP + '/login.jsp';
                }, 1500);
            }
        } catch (err) {
            showMsg('Connection error.', false);
        }
    }
    function showMsg(msg, ok) {
        const el = document.getElementById('msg');
        el.textContent = msg;
        el.className   = ok ? 'success' : 'error';
        el.style.display = 'block';
    }
</script>
</body>
</html>
