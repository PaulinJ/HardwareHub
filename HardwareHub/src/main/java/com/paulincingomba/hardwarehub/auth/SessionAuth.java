package com.paulincingomba.hardwarehub.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/*
 SessionAuth: keeps the logged-in user in the server-side session.
 The browser only holds the session cookie, so it can't fake a user id or role.
 */
public final class SessionAuth {

    private static final String USER_ID = "userId";
    private static final String ROLE = "role";

    private SessionAuth() {
    }

    // start a fresh session after a good login
    public static void signIn(HttpServletRequest req, int userId, String role) {
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute(USER_ID, userId);
        session.setAttribute(ROLE, role);
    }

    public static void signOut(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    // the logged-in user's id, or null when nobody is logged in
    public static Integer userId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(USER_ID);
        return id instanceof Integer ? (Integer) id : null;
    }

    public static boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "admin".equalsIgnoreCase((String) session.getAttribute(ROLE));
    }
}
