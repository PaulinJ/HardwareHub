package com.paulincingomba.hardwarehub.response;

/*
LoginResponse: for the JSON object returned after every login attempt.
 On success: { "success": true, "message": "Login successful", "userId": 1,
 "name": "Paulin Admin", "role": "admin" }
 The JSP page reads success to decide whether to redirect. userId is stored in
 the session for subsequent requests. role determines whether to show admin or
 customer dashboard.
 */
public class LoginResponse {

    private boolean success;
    private String message;
    private int userId;
    private String name;
    private String role;

    public LoginResponse() {
    }

    public LoginResponse(boolean success, String message,
            int userId, String name, String role) {
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public void setSuccess(boolean v) {
        this.success = v;
    }

    public void setMessage(String v) {
        this.message = v;
    }

    public void setUserId(int v) {
        this.userId = v;
    }

    public void setName(String v) {
        this.name = v;
    }

    public void setRole(String v) {
        this.role = v;
    }
}
