package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;
import com.paulincingomba.hardwarehub.db.DBConnection;
import com.paulincingomba.hardwarehub.model.Item;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/*
 ItemsResource: retrieves hardware items from the database.
 The viewall.jsp page calls GET /webresources/items and renders
 the returned JSON array as an HTML table using JavaScript.
 */
@Path("items")
public class ItemsResource {
    //GET all items 
    @GET 
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllItems(
            @Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) return unauth();
        List<Item> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT item_id, name, color, description, price, available " +
                "FROM items ORDER BY item_id ASC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new Item(
                    rs.getInt("item_id"),
                    rs.getString("name"),
                    rs.getString("color"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getBoolean("available")
                ));
            }
            // JSON Binding converts List<Item> to JSON array automatically
            return Response.ok(items).build();
        } catch (SQLException e) {
            return Response.status(500)
                .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}")
                .build();
        }
    }
    // GET single item by ID 
    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItem(
            @PathParam("id")          int    itemId,
            @Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) return unauth();
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM items WHERE item_id = ?");
            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Item item = new Item(
                    rs.getInt("item_id"),    rs.getString("name"),
                    rs.getString("color"),   rs.getString("description"),
                    rs.getDouble("price"),   rs.getBoolean("available"));
                return Response.ok(item).build();
            }
            return Response.status(404)
                .entity("{\"message\":\"Item not found.\"}").build();
        } catch (SQLException e) {
            return Response.status(500)
                .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}")
                .build();
        }
    }
    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private Response unauth() {
        return Response.status(401)
                .entity("{\"message\":\"Not logged in.\"}").build();
    }
    
}