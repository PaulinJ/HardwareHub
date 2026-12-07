package com.paulincingomba.hardwarehub.resources;

import com.paulincingomba.hardwarehub.auth.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;
import com.paulincingomba.hardwarehub.db.DBConnection;
import com.paulincingomba.hardwarehub.model.CartItem;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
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
CartResource: manages the shopping cart.
 */
@Path("cart")
public class CartResource {
    // GET /webresources/cart 
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCart(
            @Context HttpServletRequest req) {
        Integer userId = SessionAuth.userId(req);
        if (userId == null) return unauth();
        List<CartItem> cartItems = new ArrayList<>();
        double total = 0.0;
        try (Connection conn = DBConnection.getConnection()) {
            // JOIN cart with items to get item details + quantity
            PreparedStatement ps = conn.prepareStatement(
                "SELECT i.item_id, i.name, i.color, i.description, " +
                "       i.price, c.quantity " +
                "FROM cart c " +
                "INNER JOIN items i ON c.item_id = i.item_id " +
                "WHERE c.user_id = ? " +
                "ORDER BY i.item_id ASC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double p = rs.getDouble("price");
                int    q = rs.getInt("quantity");
                cartItems.add(new CartItem(
                    rs.getInt("item_id"), rs.getString("name"),
                    rs.getString("color"), rs.getString("description"), p, q));
                total += p * q;
            }
        } catch (SQLException e) {
            return Response.status(500)
                .entity("{\"message\":\"DB error: " + e.getMessage() + "\"}")
                .build();
        }
        // Build JSON with items array and total field
        StringBuilder json = new StringBuilder("{\"items\":[");
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem c = cartItems.get(i);
            if (i > 0) json.append(",");
            json.append("{")
                .append("\"itemId\":").append(c.getItemId()).append(",")
                .append("\"name\":\"").append(c.getName()).append("\",")
                .append("\"color\":\"").append(c.getColor()).append("\",")
                .append("\"description\":\"").append(c.getDescription()).append("\",")
                .append("\"price\":").append(c.getPrice()).append(",")
                .append("\"quantity\":").append(c.getQuantity()).append(",")
                .append("\"subtotal\":").append(c.getSubtotal())
                .append("}");
        }
        json.append("],\"total\":").append(String.format("%.2f", total)).append("}");
        return Response.ok(json.toString()).build();
    }
    // POST /webresources/cart, Buy Item 
    @POST
 
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addToCart(
            @Context HttpServletRequest req,
            @FormParam("itemId")      int    itemId) {
        Integer userId = SessionAuth.userId(req);
        if (userId == null) return unauth();
        try (Connection conn = DBConnection.getConnection()) {
            // Check if item already in this user's cart
            PreparedStatement check = conn.prepareStatement(
                "SELECT cart_id, quantity FROM cart " +
                "WHERE user_id = ? AND item_id = ?");
            check.setInt(1, userId);
            check.setInt(2, itemId);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                // Already in cart increment quantity by 1
                PreparedStatement upd = conn.prepareStatement(
                    "UPDATE cart SET quantity = ? WHERE cart_id = ?");
                upd.setInt(1, rs.getInt("quantity") + 1);
                upd.setInt(2, rs.getInt("cart_id"));
                upd.executeUpdate();
            } else {
                // New item in cart insert with quantity=1 
                PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO cart (user_id, item_id, quantity) VALUES (?, ?, 1)");
                ins.setInt(1, userId);
                ins.setInt(2, itemId);
                ins.executeUpdate();
            }
            return Response.ok("{\"message\":\"Item added to cart.\"}").build();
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