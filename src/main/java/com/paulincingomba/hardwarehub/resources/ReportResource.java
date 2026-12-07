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
import java.sql.ResultSet;
import java.sql.SQLException;

/*
ReportResource: generates admin reports.
 GET /webresources/reports/inventory: all items with stock status
 GET /webresources/reports/sales: qty sold and revenue per item
 GET /webresources/reports/summary: system-wide totals
 */
@Path("reports")
public class ReportResource {

    @GET
    @Path("inventory")
    @Produces(MediaType.APPLICATION_JSON)
    public Response inventory(@Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.prepareStatement(
                    "SELECT item_id,name,color,description,price,available "
                    + "FROM items ORDER BY item_id ASC").executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                json.append("{\"itemId\":").append(rs.getInt("item_id"))
                        .append(",\"name\":\"").append(rs.getString("name"))
                        .append("\",\"color\":\"").append(rs.getString("color"))
                        .append("\",\"description\":\"").append(rs.getString("description"))
                        .append("\",\"price\":").append(rs.getDouble("price"))
                        .append(",\"available\":").append(rs.getBoolean("available"))
                        .append("}");
                first = false;
            }
            json.append("]");
            return Response.ok(json.toString()).build();
        } catch (SQLException e) {
            return Response.status(500).entity("{\"message\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("sales")
    @Produces(MediaType.APPLICATION_JSON)
    public Response sales(@Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.prepareStatement(
                    "SELECT i.item_id,i.name,i.price,"
                    + "COALESCE(SUM(c.quantity),0) AS total_sold,"
                    + "COALESCE(SUM(c.quantity*i.price),0) AS revenue "
                    + "FROM items i LEFT JOIN cart c ON i.item_id=c.item_id "
                    + "GROUP BY i.item_id,i.name,i.price ORDER BY revenue DESC").executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            double grand = 0;
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                double rev = rs.getDouble("revenue");
                grand += rev;
                json.append("{\"itemId\":").append(rs.getInt("item_id"))
                        .append(",\"name\":\"").append(rs.getString("name"))
                        .append("\",\"price\":").append(rs.getDouble("price"))
                        .append(",\"totalSold\":").append(rs.getInt("total_sold"))
                        .append(",\"revenue\":").append(String.format("%.2f", rev))
                        .append("}");
                first = false;
            }
            json.append("]");
            return Response.ok("{\"items\":" + json + ",\"grandTotal\":"
                    + String.format("%.2f", grand) + "}").build();
        } catch (SQLException e) {
            return Response.status(500).entity("{\"message\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("summary")
    @Produces(MediaType.APPLICATION_JSON)
    public Response summary(@Context HttpServletRequest req) {
        if (SessionAuth.userId(req) == null) {
            return unauth();
        }
        if (!SessionAuth.isAdmin(req)) {
            return forbidden();
        }
        try (Connection conn = DBConnection.getConnection()) {
            int items = scalar(conn, "SELECT COUNT(*) FROM items");
            int avail = scalar(conn, "SELECT COUNT(*) FROM items WHERE available=TRUE");
            int users = scalar(conn, "SELECT COUNT(*) FROM users WHERE role='customer'");
            int cartQty = scalar(conn, "SELECT COALESCE(SUM(quantity),0) FROM cart");
            ResultSet r = conn.prepareStatement(
                    "SELECT COALESCE(SUM(c.quantity*i.price),0) AS t FROM cart c "
                    + "JOIN items i ON c.item_id=i.item_id").executeQuery();
            double revenue = r.next() ? r.getDouble("t") : 0;
            return Response.ok("{\"totalItems\":" + items + ",\"availableItems\":" + avail
                    + ",\"totalCustomers\":" + users + ",\"cartItems\":" + cartQty
                    + ",\"totalRevenue\":" + String.format("%.2f", revenue) + "}").build();
        } catch (SQLException e) {
            return Response.status(500).entity("{\"message\":\"" + e.getMessage() + "\"}").build();
        }
    }

    private int scalar(Connection conn, String sql) throws SQLException {
        ResultSet rs = conn.prepareStatement(sql).executeQuery();
        return rs.next() ? rs.getInt(1) : 0;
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
