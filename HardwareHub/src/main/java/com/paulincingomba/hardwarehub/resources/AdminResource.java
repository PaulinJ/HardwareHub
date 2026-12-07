package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;

import com.paulincingomba.hardwarehub.db.DBConnection;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/*
 POST   /webresources/admin/items :add new item
 PUT    /webresources/admin/items/{id}: update existing item
 DELETE /webresources/admin/items/{id}: remove item
 */
@Path("admin")
public class AdminResource {

    // POST Add new item 
    @POST
    @Path("items")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addItem(
            @Context HttpServletRequest req,
            @FormParam("name") String name,
            @FormParam("color") String color,
            @FormParam("description") String description,
            @FormParam("price") String price,
            @FormParam("available") String available) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        if (isBlank(name) || isBlank(price)) {
            return Response.status(400)
                    .entity("{\"message\":\"Name and price are required.\"}")
                    .build();
        }
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO items (name, color, description, price, available) "
                    + "VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name.trim());
            ps.setString(2, color != null ? color.trim() : "");
            ps.setString(3, description != null ? description.trim() : "");
            ps.setDouble(4, Double.parseDouble(price.trim()));
            ps.setBoolean(5, !"false".equalsIgnoreCase(available));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int newId = keys.next() ? keys.getInt(1) : -1;
            return Response.status(201)
                    .entity("{\"message\":\"Item added.\",\"itemId\":" + newId + "}")
                    .build();
        } catch (SQLException e) {
            return Response.status(500)
                    .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}").build();
        }
    }

    // PUT: Update existing item
    @PUT
    @Path("items/{id}")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateItem(
            @PathParam("id") int itemId,
            @Context HttpServletRequest req,
            @FormParam("name") String name,
            @FormParam("color") String color,
            @FormParam("description") String description,
            @FormParam("price") String price,
            @FormParam("available") String available) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement check = conn.prepareStatement(
                    "SELECT item_id FROM items WHERE item_id = ?");
            check.setInt(1, itemId);
            if (!check.executeQuery().next()) {
                return Response.status(404)
                        .entity("{\"message\":\"Item not found.\"}").build();
            }
            StringBuilder sql = new StringBuilder("UPDATE items SET ");
            List<Object> params = new ArrayList<>();
            if (!isBlank(name)) {
                sql.append("name=?,");
                params.add(name.trim());
            }
            if (color != null) {
                sql.append("color=?,");
                params.add(color.trim());
            }
            if (description != null) {
                sql.append("description=?,");
                params.add(description.trim());
            }
            if (!isBlank(price)) {
                sql.append("price=?,");
                params.add(Double.parseDouble(price.trim()));
            }
            if (available != null) {
                sql.append("available=?,");
                params.add(!"false".equalsIgnoreCase(available));
            }
            if (params.isEmpty()) {
                return Response.status(400)
                        .entity("{\"message\":\"No fields to update.\"}").build();
            }
            sql.setLength(sql.length() - 1);
            sql.append(" WHERE item_id = ?");
            params.add(itemId);
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof String) {
                    ps.setString(i + 1, (String) p);
                }
                if (p instanceof Double) {
                    ps.setDouble(i + 1, (Double) p);
                }
                if (p instanceof Boolean) {
                    ps.setBoolean(i + 1, (Boolean) p);
                }
                if (p instanceof Integer) {
                    ps.setInt(i + 1, (Integer) p);
                }
            }
            ps.executeUpdate();
            return Response.ok("{\"message\":\"Item updated.\"}").build();
        } catch (SQLException e) {
            return Response.status(500)
                    .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}").build();
        }
    }

    //  DELETE: Remove item
    @DELETE
    @Path("items/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteItem(
            @PathParam("id") int itemId,
            @Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM items WHERE item_id = ?");
            ps.setInt(1, itemId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                return Response.status(404)
                        .entity("{\"message\":\"Item not found.\"}").build();
            }
            return Response.ok("{\"message\":\"Item deleted.\"}").build();
        } catch (SQLException e) {
            return Response.status(500)
                    .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}").build();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Response unauth() {
        return Response.status(401).entity("{\"message\":\"Not logged in.\"}").build();
    }

    private Response forbidden() {
        return Response.status(403).entity("{\"message\":\"Admin access required.\"}").build();
    }
}
