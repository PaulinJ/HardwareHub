package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import com.paulincingomba.hardwarehub.db.DBConnection;
import com.paulincingomba.hardwarehub.response.LoginResponse;
import com.paulincingomba.hardwarehub.response.RegistrationResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

/*
 AuthResource — handles login and registration.
 Equivalent to LoginServlet and RegistrationServlet .
 */
@Path("auth")
public class AuthResource {

    //GET /webresources/auth/login 
    //Shows the login JSP page
    @GET
    @Path("login")
    @Produces(MediaType.TEXT_HTML)
    public Response showLogin() {
        // Forward to the login JSP page
        // The JSP is in WEB-INF/views/ so it cannot be accessed directly
        return Response.ok()
                .header("X-Forward-To", "/login.jsp")
                .build();
    }

    // POST /webresources/auth/login 
    // Processes login form submission
    // Called by the login.jsp form with action pointing to this endpoint
    @POST
    @Path("login")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(
            @Context HttpServletRequest req,
            @FormParam("username") String username,
            @FormParam("password") String password) {
        // Validate that neither field is empty
        if (isBlank(username) || isBlank(password)) {
            LoginResponse r = new LoginResponse(
                    false, "Username and password are required.", 0, null, null);
            return Response.status(400).entity(r).build();
        }
        try (Connection conn = DBConnection.getConnection()) {
            // look the user up by username only, then check the BCrypt hash
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT user_id, name, role, password FROM users WHERE username = ?");
            ps.setString(1, username.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next() && passwordMatches(password, rs.getString("password"))) {
                // remember the user on the server, not in the browser
                SessionAuth.signIn(req, rs.getInt("user_id"), rs.getString("role"));
                LoginResponse r = new LoginResponse(
                        true,
                        "Login successful",
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("role")
                );
                return Response.ok(r).build();
            } else {
                // No matching user found
                LoginResponse r = new LoginResponse(
                        false, "Invalid username or password.", 0, null, null);
                return Response.status(401).entity(r).build();  // 401 Unauthorized
            }
        } catch (SQLException e) {
            LoginResponse r = new LoginResponse(
                    false, "Database error: " + e.getMessage(), 0, null, null);
            return Response.status(500).entity(r).build();
        }
    }

    // GET /webresources/auth/register 
    // Shows the registration JSP page
    @GET
    @Path("register")
    @Produces(MediaType.TEXT_HTML)
    public Response showRegister() {
        return Response.ok().build();
    }

    // POST /webresources/auth/register 
    // Processes registration form submission
    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(
            @FormParam("name") String name,
            @FormParam("username") String username,
            @FormParam("password") String password) {
        // All three fields are required
        if (isBlank(name) || isBlank(username) || isBlank(password)) {
            return Response.status(400)
                    .entity(new RegistrationResponse(false, "All fields are required."))
                    .build();
        }
        if (password.length() < 8) {
            return Response.status(400)
                    .entity(new RegistrationResponse(false, "Password must be at least 8 characters."))
                    .build();
        }
        try (Connection conn = DBConnection.getConnection()) {
            // Check if username already exists in the database
            PreparedStatement check = conn.prepareStatement(
                    "SELECT user_id FROM users WHERE username = ?");
            check.setString(1, username.trim());
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                // Username is taken
                return Response.status(409)
                        .entity(new RegistrationResponse(
                                false, "Username already registered. Please login."))
                        .build();
            }
            // Insert new user with role defaulting to 'customer'
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (name, username, password, role) "
                    + "VALUES (?, ?, ?, 'customer')");
            ps.setString(1, name.trim());
            ps.setString(2, username.trim());
            // store only the BCrypt hash, never the password itself
            ps.setString(3, BCrypt.hashpw(password, BCrypt.gensalt(12)));
            ps.executeUpdate();
            return Response.status(201)
                    .entity(new RegistrationResponse(
                            true, "Account created successfully. Please login."))
                    .build();
        } catch (SQLException e) {
            return Response.status(500)
                    .entity(new RegistrationResponse(
                            false, "Database error: " + e.getMessage()))
                    .build();
        }
    }

    // POST /webresources/auth/logout
    @POST
    @Path("logout")
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout(@Context HttpServletRequest req) {
        SessionAuth.signOut(req);
        return Response.ok("{\"message\":\"Logged out.\"}").build();
    }

    // false for a missing or badly formed hash instead of throwing
    private boolean passwordMatches(String password, String hash) {
        if (hash == null || !hash.startsWith("$2")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
