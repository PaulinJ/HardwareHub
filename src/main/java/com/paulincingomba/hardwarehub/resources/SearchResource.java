package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;

import com.paulincingomba.hardwarehub.db.DBConnection;
import com.paulincingomba.hardwarehub.model.Item;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
 SearchResource: searches items by name or description.
 The search.jsp page calls this endpoint when the search
 */
@Path("search")
public class SearchResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response search(
            @QueryParam("q") String query,
            @Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        // Return empty array if no search term provided
        if (isBlank(query)) {
            return Response.ok("[]").build();
        }
        List<Item> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            // % wildcard before and after the search term
            // matches anything containing that term
            String pattern = "%" + query.trim() + "%";
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM items "
                    + "WHERE name LIKE ? OR description LIKE ? "
                    + "ORDER BY item_id ASC");
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                results.add(new Item(
                        rs.getInt("item_id"), rs.getString("name"),
                        rs.getString("color"), rs.getString("description"),
                        rs.getDouble("price"), rs.getBoolean("available")));
            }
            // Returns [] if no results
            return Response.ok(results).build();
        } catch (SQLException e) {
            return Response.status(500)
                    .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Response unauth() {
        return Response.status(401)
                .entity("{\"message\":\"Not logged in.\"}").build();
    }
}
