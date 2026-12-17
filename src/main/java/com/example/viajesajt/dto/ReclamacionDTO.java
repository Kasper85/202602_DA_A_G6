package com.example.viajesajt.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReclamacionDTO {

    private Integer idReclamacion;
    private Integer idUsuario;
    private String usuarioNombre;
    private String usuarioEmail;
    private Integer idReserva;
    private String reservaCodigo;
    private String codigo;
    private String tipo;
    private String descripcion;
    private String pedido;
    private String estado;
    private String respuesta;
    private Integer idUsuarioResponde;
    private String usuarioRespondeNombre;
    private LocalDateTime fechaRespuesta;
    private LocalDateTime createdAt;
}
