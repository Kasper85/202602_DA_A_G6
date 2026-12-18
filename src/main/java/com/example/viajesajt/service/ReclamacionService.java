package com.example.viajesajt.service;

import com.example.viajesajt.dao.ReclamacionDAO;
import com.example.viajesajt.dto.ReclamacionDTO;
import com.example.viajesajt.entity.enums.EstadoReclamacion;
import com.example.viajesajt.entity.enums.TipoReclamacion;
import com.example.viajesajt.util.CodigoUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReclamacionService {

    private final ReclamacionDAO reclamacionDAO;
    private final EmailService emailService;

    public List<ReclamacionDTO> listarPorUsuario(Integer idUsuario) {
        return reclamacionDAO.listarPorUsuario(idUsuario);
    }

    public List<ReclamacionDTO> listarAdmin(String estado) {
        String estadoLimpio = (estado != null && !estado.isBlank()) ? estado.trim().toUpperCase() : null;
        return reclamacionDAO.listarAdmin(estadoLimpio);
    }

    public ReclamacionDTO registrar(Integer idUsuario, Integer idReserva, String tipo, String descripcion, String pedido) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del reclamo o queja es obligatoria.");
        }
        TipoReclamacion tipoEnum = TipoReclamacion.valueOf(tipo.toUpperCase());

        String codigo;
        do {
            codigo = CodigoUtil.generarCodigoReclamacion();
        } while (reclamacionDAO.existeCodigo(codigo));

        ReclamacionDTO dto = new ReclamacionDTO();
        dto.setIdUsuario(idUsuario);
        dto.setIdReserva(idReserva);
        dto.setCodigo(codigo);
        dto.setTipo(tipoEnum.name());
        dto.setDescripcion(descripcion.trim());
        dto.setPedido(pedido != null ? pedido.trim() : null);
        dto.setEstado(EstadoReclamacion.NUEVO.name());
        reclamacionDAO.insertar(dto);
        return dto;
    }

    public void responder(Integer idReclamacion, String estado, String respuesta, Integer idAdmin) {
        EstadoReclamacion estadoEnum = EstadoReclamacion.valueOf(estado.toUpperCase());
        if (estadoEnum == EstadoReclamacion.RESUELTO && (respuesta == null || respuesta.isBlank())) {
            throw new IllegalArgumentException("Para marcar como RESUELTO debes ingresar una respuesta.");
        }
        int filas = reclamacionDAO.actualizarRespuesta(idReclamacion, estadoEnum.name(), respuesta, idAdmin);
        if (filas == 0) {
            throw new IllegalArgumentException("Reclamación no encontrada.");
        }
        if (respuesta != null && !respuesta.isBlank()) {
            ReclamacionDTO actualizada = reclamacionDAO.buscarPorId(idReclamacion);
            if (actualizada != null && actualizada.getUsuarioEmail() != null) {
                emailService.enviarRespuestaReclamacion(
                        actualizada.getUsuarioEmail(),
                        actualizada.getUsuarioNombre(),
                        actualizada);
            }
        }
    }
}
