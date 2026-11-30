package ru.autoservice.jakarta.messaging;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

@WebServlet("/audit")
public class AuditServlet extends HttpServlet {
    @Resource(lookup = "java:jboss/datasources/AutoServiceDS")
    private DataSource dataSource;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sql = """
            SELECT occurred_at, operation, entity_type, entity_id, details
            FROM change_log ORDER BY occurred_at DESC, event_id DESC LIMIT 100
            """;
        List<Map<String, String>> events = new ArrayList<>();
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                events.add(Map.of("at", rows.getString(1), "operation", rows.getString(2),
                    "type", rows.getString(3), "id", rows.getString(4), "details", rows.getString(5)));
            }
        } catch (SQLException ex) {
            throw new ServletException("Cannot read the catalog audit", ex);
        }
        request.setAttribute("events", events);
        request.getRequestDispatcher("/WEB-INF/audit.jsp").forward(request, response);
    }
}
