<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
  String fechaServidor = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date());
%>
<%@ include file="includes/header.jspf" %>

  <main class="container py-4 py-md-5 flex-grow-1">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
      <div>
        <h1 class="h3 fw-bold text-ajt-primary mb-1">Ciudades Registradas (Vista JSP)</h1>
        <p class="text-muted small mb-0">
          Consulta mediante <code class="code-ajt">SrvCiudades</code> + <code class="code-ajt">CiudadDAO</code> (JDBC PreparedStatement)
        </p>
      </div>
      <div class="d-flex gap-2 align-items-center">
        <span class="badge bg-primary bg-opacity-10 text-ajt-primary px-3 py-2 rounded-pill">
          <c:out value="${total}" /> ciudad(es)
        </span>
        <a href="${pageContext.request.contextPath}/admin/ciudades" class="btn btn-sm btn-outline-primary rounded-pill px-3">
          <i class="bi bi-gear me-1"></i> Gestionar en Admin
        </a>
      </div>
    </div>

    <div class="card card-ajt border-0 bg-white overflow-hidden">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light">
            <tr>
              <th class="ps-3">ID</th>
              <th>Ciudad</th>
              <th>País</th>
              <th class="text-end pe-3">Paquetes</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="c" items="${ciudades}">
              <tr>
                <td class="ps-3 text-muted">#<c:out value="${c.idCiudad}" /></td>
                <td class="fw-semibold"><c:out value="${c.nombre}" /></td>
                <td><c:out value="${c.pais}" /></td>
                <td class="text-end pe-3">
                  <a href="${pageContext.request.contextPath}/jsp/paquetes?ciudad=${c.idCiudad}" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                    Ver paquetes
                  </a>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty ciudades}">
              <tr>
                <td colspan="4" class="text-center text-muted py-4">No hay ciudades registradas.</td>
              </tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </main>

<%@ include file="includes/footer.jspf" %>
