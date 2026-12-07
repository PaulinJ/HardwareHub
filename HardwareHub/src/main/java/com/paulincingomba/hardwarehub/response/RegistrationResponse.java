package com.paulincingomba.hardwarehub.response;
/*
 RegistrationResponse: the JSON object returned after a registration attempt.
 The JSP page reads success to decide whether to redirect to login
 or display the error message to the user.
 */
public class RegistrationResponse {
    private boolean success;
    private String  message;
    public RegistrationResponse() {}
    public RegistrationResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    public boolean isSuccess() { return success; }
    public String  getMessage(){ return message; }
    public void setSuccess(boolean v){ this.success = v; }
    public void setMessage(String v) { this.message = v; }
}
