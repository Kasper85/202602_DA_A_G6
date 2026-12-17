package com.example.viajesajt.servlet;

import com.example.viajesajt.dao.CiudadDAO;
import com.example.viajesajt.entity.Ciudad;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

/**
 * Servlet de demostración (Sesión 7) que genera tabla HTML con PrintWriter usando CiudadDAO (JDBC).
 */
@WebServlet(name = "CiudadServlet", urlPatterns = "/servlet/ciudades")
public class CiudadServlet extends HttpServlet {

    @Autowired
    private CiudadDAO ciudadDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html; charset=UTF-8");
        List<Ciudad> ciudades = ciudadDAO.listarTodas();

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
            out.println("<title>Servlet Ciudades (Sesión 7) — Viajes AJT</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("</head><body class='bg-light p-4'><div class='container'>");
            out.println("<div class='d-flex justify-content-between align-items-center mb-3'>");
            out.println("<h1 class='h4 fw-bold text-primary mb-0'>Listado de Ciudades — Servlet (Sesión 7 + DAO JDBC)</h1>");
            out.println("<a href='" + req.getContextPath() + "/admin/ciudades' class='btn btn-sm btn-outline-primary'>Volver a Admin Ciudades</a>");
            out.println("</div>");
            out.println("<div class='card shadow-sm'><div class='table-responsive'><table class='table table-striped mb-0'>");
            out.println("<thead class='table-dark'><tr><th>ID</th><th>Ciudad</th><th>País</th></tr></thead><tbody>");
            for (Ciudad c : ciudades) {
                out.println("<tr><td>" + c.getIdCiudad() + "</td><td>" + escaparHtml(c.getNombre()) + "</td><td>" + escaparHtml(c.getPais()) + "</td></tr>");
            }
            out.println("</tbody></table></div></div></div></body></html>");
        }
    }

    private String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
