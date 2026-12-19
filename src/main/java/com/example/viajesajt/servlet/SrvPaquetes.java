package com.example.viajesajt.servlet;

import com.example.viajesajt.dao.CiudadDAO;
import com.example.viajesajt.dao.PaqueteDAO;
import com.example.viajesajt.entity.Paquete;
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
 * Servlet MVC (Sesión 10) que consulta paquetes vía PaqueteDAO (JDBC) y hace forward a paquetes.jsp.
 */
@WebServlet(name = "SrvPaquetes", urlPatterns = "/jsp/paquetes")
public class SrvPaquetes extends HttpServlet {

    @Autowired
    private PaqueteDAO paqueteDAO;

    @Autowired
    private CiudadDAO ciudadDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idCiudad = null;
        String ciudadParam = req.getParameter("ciudad");
        if (ciudadParam != null && !ciudadParam.isBlank()) {
            try {
                idCiudad = Integer.valueOf(ciudadParam.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        String ambito = req.getParameter("ambito");
        if (ambito != null && ambito.isBlank()) {
            ambito = null;
        }

        List<Paquete> paquetes = paqueteDAO.listar(idCiudad, ambito);
        req.setAttribute("paquetes", paquetes);
        req.setAttribute("ciudades", ciudadDAO.listarTodas());
        req.setAttribute("ciudadSeleccionada", idCiudad);
        req.setAttribute("ambitoSeleccionado", ambito);
        req.setAttribute("total", paquetes.size());

        req.getRequestDispatcher("/WEB-INF/jsp/paquetes.jsp").forward(req, resp);
    }
}
