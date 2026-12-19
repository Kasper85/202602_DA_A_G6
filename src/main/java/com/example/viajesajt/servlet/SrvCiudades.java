package com.example.viajesajt.servlet;

import com.example.viajesajt.dao.CiudadDAO;
import com.example.viajesajt.entity.Ciudad;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

/**
 * Servlet MVC (Sesión 10) que consulta ciudades vía CiudadDAO (JDBC) y hace forward a ciudades.jsp.
 */
@WebServlet(name = "SrvCiudades", urlPatterns = "/jsp/ciudades")
public class SrvCiudades extends HttpServlet {

    @Autowired
    private CiudadDAO ciudadDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Ciudad> ciudades = ciudadDAO.listarTodas();
        req.setAttribute("ciudades", ciudades);
        req.setAttribute("total", ciudades.size());
        req.getRequestDispatcher("/WEB-INF/jsp/ciudades.jsp").forward(req, resp);
    }
}
