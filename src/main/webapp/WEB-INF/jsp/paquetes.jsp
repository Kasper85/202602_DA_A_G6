<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="en_US" />
<%
  String fechaServidor = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date());
%>
<%@ include file="includes/header.jspf" %>

  <main class="container py-4 py-md-5 flex-grow-1">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
      <div>
        <h1 class="h3 fw-bold text-ajt-primary mb-1">Paquetes Turísticos (Vista JSP)</h1>
        <p class="text-muted small mb-0">
          Consulta mediante <code class="code-ajt">SrvPaquetes</code> + <code class="code-ajt">PaqueteDAO</code> (JDBC PreparedStatement)
        </p>
      </div>
      <span class="badge bg-primary bg-opacity-10 text-ajt-primary px-3 py-2 rounded-pill">
        <c:out value="${total}" /> paquete(s) encontrados
      </span>
    </div>

    <div class="card card-ajt border-0 p-3 p-md-4 mb-4 bg-white">
      <form action="${pageContext.request.contextPath}/jsp/paquetes" method="get" class="row g-3 align-items-end">
        <div class="col-md-5">
          <label for="ciudad" class="form-label small fw-bold text-muted mb-1">Ciudad de destino</label>
          <select id="ciudad" name="ciudad" class="form-select">
            <option value="">Todas las ciudades</option>
            <c:forEach var="c" items="${ciudades}">
              <option value="${c.idCiudad}" <c:if test="${ciudadSeleccionada == c.idCiudad}">selected</c:if>>
                <c:out value="${c.nombre}" /> (<c:out value="${c.pais}" />)
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-4">
          <label for="ambito" class="form-label small fw-bold text-muted mb-1">Ámbito</label>
          <select id="ambito" name="ambito" class="form-select">
            <option value="">Todos</option>
            <option value="NACIONAL" <c:if test="${ambitoSeleccionado == 'NACIONAL'}">selected</c:if>>Nacional</option>
            <option value="INTERNACIONAL" <c:if test="${ambitoSeleccionado == 'INTERNACIONAL'}">selected</c:if>>Internacional</option>
          </select>
        </div>
        <div class="col-md-3 d-flex gap-2">
          <button type="submit" class="btn btn-ajt-primary flex-fill">
            <i class="bi bi-funnel me-1"></i> Filtrar
          </button>
          <a href="${pageContext.request.contextPath}/jsp/paquetes" class="btn btn-outline-secondary">Limpiar</a>
        </div>
      </form>
    </div>

    <c:if test="${not empty paquetes}">
      <div class="row g-4">
        <c:forEach var="p" items="${paquetes}">
          <div class="col-md-6 col-lg-4">
            <div class="card card-ajt h-100 overflow-hidden bg-white">
              <div class="position-relative">
                <c:set var="imgPath" value="${not empty p.imagenUrl ? p.imagenUrl : 'assets/img/package-placeholder.svg'}" />
                <img src="${pageContext.request.contextPath}/${imgPath}" class="card-img-top"
                     alt="<c:out value='${p.nombre}' />" style="height: 200px; object-fit: cover;">
                <span class="position-absolute top-0 end-0 m-2 badge rounded-pill ${p.estado.name() == 'DISPONIBLE' and p.cuposDisponibles > 0 ? 'bg-success' : 'bg-danger'}">
                  <c:out value="${p.estado.name() == 'DISPONIBLE' and p.cuposDisponibles > 0 ? 'DISPONIBLE' : 'AGOTADO'}" />
                </span>
              </div>
              <div class="card-body d-flex flex-column">
                <div class="d-flex justify-content-between align-items-center mb-2 small">
                  <span class="badge bg-primary bg-opacity-10 text-ajt-primary"><c:out value="${p.ambito}" /></span>
                  <span class="text-muted"><i class="bi bi-geo-alt me-1"></i><c:out value="${p.ciudadDestino.nombre}" /></span>
                </div>
                <h2 class="h5 fw-bold mb-2"><c:out value="${p.nombre}" /></h2>
                <p class="text-muted small mb-3 flex-grow-1"><c:out value="${p.descripcion}" /></p>
                <div class="small text-muted mb-3">
                  <div>
                    <i class="bi bi-calendar-event me-1"></i> Salida:
                    <strong>
                      <fmt:parseDate value="${p.fechaSalida}" pattern="yyyy-MM-dd" var="parsedSalida" type="date" />
                      <fmt:formatDate value="${parsedSalida}" pattern="dd/MM/yyyy" />
                    </strong>
                  </div>
                  <div>
                    <i class="bi bi-people me-1"></i> Cupos disponibles:
                    <strong><c:out value="${p.cuposDisponibles}" /> / <c:out value="${p.cupoTotal}" /></strong>
                  </div>
                </div>
                <div class="d-flex justify-content-between align-items-center pt-3 border-top">
                  <div>
                    <span class="small text-muted d-block">Por adulto</span>
                    <strong class="fs-5 text-ajt-primary">
                      S/ <fmt:formatNumber value="${p.precio}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                    </strong>
                  </div>
                  <a href="${pageContext.request.contextPath}/paquetes/${p.idPaquete}" class="btn btn-ajt-accent rounded-pill px-3">
                    Ver Detalle
                  </a>
                </div>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>

    <c:if test="${empty paquetes}">
      <div class="card card-ajt p-5 text-center bg-white">
        <i class="bi bi-search display-4 text-muted mb-3"></i>
        <h5 class="fw-bold">No se encontraron paquetes</h5>
        <p class="text-muted mb-3">Prueba limpiando los filtros para ver todas las salidas disponibles.</p>
        <div><a href="${pageContext.request.contextPath}/jsp/paquetes" class="btn btn-outline-primary rounded-pill px-4">Ver todos</a></div>
      </div>
    </c:if>
  </main>

<%@ include file="includes/footer.jspf" %>
