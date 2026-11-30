package ru.autoservice.jakarta.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ru.autoservice.domain.*;
import ru.autoservice.jakarta.CatalogService;

@WebServlet("/repairs")
public class RepairServlet extends HttpServlet {
    @EJB
    private CatalogService service;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String action = request.getParameter("action");
            if ("new".equals(action) || "edit".equals(action)) {
                RepairData data = "new".equals(action) ? new RepairData()
                    : RepairData.from(service.repair(Long.parseLong(request.getParameter("id"))));
                request.setAttribute("item", data);
                request.setAttribute("cars", service.cars());
                request.setAttribute("statuses", RepairStatus.values());
                request.getRequestDispatcher("/WEB-INF/repair-form.jsp").forward(request, response);
                return;
            }
            request.setAttribute("items", service.repairs());
            request.getRequestDispatcher("/WEB-INF/repairs.jsp").forward(request, response);
        } catch (CatalogException ex) {
            response.sendError(CatalogHttpStatus.from(ex), ex.getMessage());
        } catch (IllegalArgumentException ex) {
            response.sendError(400, "Проверьте параметры запроса");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            String rawId = request.getParameter("id");
            Long id = rawId == null || rawId.isBlank() ? null : Long.valueOf(rawId);
            if ("delete".equals(request.getParameter("action"))) {
                if (id == null) {
                    response.sendError(400, "Укажите идентификатор");
                    return;
                }
                service.deleteRepair(id);
            } else {
                RepairData data = new RepairData();
                data.setCarId(Long.valueOf(request.getParameter("carId")));
                data.setTitle(request.getParameter("title"));
                data.setDescription(request.getParameter("description"));
                data.setStatus(RepairStatus.valueOf(request.getParameter("status") == null ? "" : request.getParameter("status")));
                service.saveRepair(id, data);
            }
            response.sendRedirect(request.getContextPath() + "/repairs");
        } catch (CatalogException ex) {
            response.sendError(CatalogHttpStatus.from(ex), ex.getMessage());
        } catch (IllegalArgumentException ex) {
            response.sendError(400, "Проверьте параметры формы");
        }
    }
}
