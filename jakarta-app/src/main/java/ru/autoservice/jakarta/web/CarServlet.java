package ru.autoservice.jakarta.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ru.autoservice.domain.*;
import ru.autoservice.jakarta.CatalogService;

@WebServlet("/cars")
public class CarServlet extends HttpServlet {
    @EJB
    private CatalogService service;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String action = request.getParameter("action");
            if ("new".equals(action) || "edit".equals(action)) {
                CarData data = "new".equals(action) ? new CarData()
                    : CarData.from(service.car(Long.parseLong(request.getParameter("id"))));
                request.setAttribute("item", data);
                request.getRequestDispatcher("/WEB-INF/car-form.jsp").forward(request, response);
                return;
            }
            request.setAttribute("items", service.cars());
            request.getRequestDispatcher("/WEB-INF/cars.jsp").forward(request, response);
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
                service.deleteCar(id);
            } else {
                CarData data = new CarData();
                data.setPlate(request.getParameter("plate"));
                data.setMake(request.getParameter("make"));
                data.setModel(request.getParameter("model"));
                data.setOwnerName(request.getParameter("ownerName"));
                service.saveCar(id, data);
            }
            response.sendRedirect(request.getContextPath() + "/cars");
        } catch (CatalogException ex) {
            response.sendError(CatalogHttpStatus.from(ex), ex.getMessage());
        } catch (IllegalArgumentException ex) {
            response.sendError(400, "Проверьте параметры формы");
        }
    }
}
