package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;

import com.paulincingomba.hardwarehub.db.DBConnection;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 MainResource: the home/dashboard page after login.
 Equivalent to MainServlet in a servlet project.
 */
@Path("main")
public class MainResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMainData(
            @Context HttpServletRequest req) {
        Integer userId = SessionAuth.userId(req);
        if (userId == null) {
            return Response.status(401)
                    .entity("{\"message\":\"Not logged in. Please login first.\"}")
                    .build();
        }
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT name, role FROM users WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                String userRole = rs.getString("role");
                String json = "{"
                        + "\"name\":\"" + name + "\","
                        + "\"role\":\"" + userRole + "\","
                        + "\"userId\":" + userId
                        + "}";
                return Response.ok(json).build();
            } else {
                return Response.status(404)
                        .entity("{\"message\":\"User not found.\"}")
                        .build();
            }
        } catch (SQLException e) {
            return Response.status(500)
                    .entity("{\"message\":\"Database error: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
