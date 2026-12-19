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
            String ctx = req.getContextPath();
            out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Listado de Ciudades (Servlet + DAO JDBC) — Viajes AJT</title>");
            out.println("<link rel='preconnect' href='https://fonts.googleapis.com'>");
            out.println("<link href='https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap' rel='stylesheet'>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css'>");
            out.println("<style>:root{--ajt-primary:#1b2c8a;--ajt-primary-dark:#0b1450;--ajt-accent:#ffd60a;}body{font-family:'Plus Jakarta Sans',sans-serif;background:#f6f8fc;color:#1e293b;min-height:100vh;display:flex;flex-direction:column;}.bg-ajt-primary{background:#1b2c8a!important;}.bg-ajt-dark{background:#0b1450!important;}.text-ajt-primary{color:#1b2c8a!important;}</style>");
            out.println("</head><body>");
            out.println("<header class='sticky-top shadow-sm'><nav class='navbar navbar-expand-lg navbar-dark bg-ajt-primary py-2'><div class='container'>");
            out.println("<a class='navbar-brand d-flex align-items-center gap-2 fw-bold' href='" + ctx + "/'>");
            out.println("<img src='" + ctx + "/assets/img/logo/AJT.png' alt='Viajes AJT' style='width:36px;height:36px;object-fit:contain;' class='bg-white rounded-circle p-1'>");
            out.println("<span>Viajes <span class='text-warning'>AJT</span></span></a>");
            out.println("<ul class='navbar-nav me-auto ms-3 d-none d-lg-flex flex-row gap-3'>");
            out.println("<li class='nav-item'><a class='nav-link' href='" + ctx + "/'>Inicio</a></li>");
            out.println("<li class='nav-item'><a class='nav-link' href='" + ctx + "/paquetes'>Catálogo</a></li>");
            out.println("<li class='nav-item'><a class='nav-link' href='" + ctx + "/jsp/paquetes'>Paquetes (JSP)</a></li>");
            out.println("<li class='nav-item'><a class='nav-link active fw-semibold text-warning' href='" + ctx + "/servlet/ciudades'>Ciudades (Servlet)</a></li>");
            out.println("</ul>");
            out.println("<span class='badge bg-warning text-dark rounded-pill px-3 py-2'><i class='bi bi-filetype-html me-1'></i> Servlet + DAO JDBC</span>");
            out.println("</div></nav></header>");
            out.println("<main class='container py-4 py-md-5 flex-grow-1'>");
            out.println("<div class='d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4'>");
            out.println("<div><h1 class='h3 fw-bold text-ajt-primary mb-1'>Listado de Ciudades (Servlet + DAO JDBC)</h1>");
            out.println("<p class='text-muted small mb-0'>Renderizado directo desde <code style='color:#334155;background:#f1f5f9;padding:2px 6px;border-radius:4px;'>CiudadServlet</code> mediante <code style='color:#334155;background:#f1f5f9;padding:2px 6px;border-radius:4px;'>CiudadDAO</code></p></div>");
            out.println("<a href='" + ctx + "/jsp/ciudades' class='btn btn-sm btn-outline-primary rounded-pill px-3'>Ver en JSP</a></div>");
            out.println("<div class='card border-0 shadow-sm rounded-4 overflow-hidden'><div class='table-responsive'><table class='table table-hover align-middle mb-0'>");
            out.println("<thead class='table-light'><tr><th class='ps-3'>ID</th><th>Ciudad</th><th>País</th></tr></thead><tbody>");
            for (Ciudad c : ciudades) {
                out.println("<tr><td class='ps-3 text-muted'>#" + c.getIdCiudad() + "</td><td class='fw-semibold'>" + escaparHtml(c.getNombre()) + "</td><td>" + escaparHtml(c.getPais()) + "</td></tr>");
            }
            out.println("</tbody></table></div></div></main>");
            out.println("<footer class='mt-auto bg-ajt-dark text-white pt-4 pb-3'><div class='container d-flex flex-column flex-md-row justify-content-between align-items-center gap-2 small text-light opacity-75'>");
            out.println("<div>&copy; 2026 <strong>Viajes AJT S.A.C.</strong> — Vista generada con HttpServlet + PrintWriter + JDBC</div>");
            out.println("<div><a href='" + ctx + "/paquetes' class='text-warning text-decoration-none'>Catálogo principal</a></div>");
            out.println("</div></footer></body></html>");
        }
    }

    private String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
