package com.softcorp.incidencias.model.auditoria;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

// Evento de auditoría (una fila por operación HTTP/BD).
// Versión MySQL: MySQL no maneja esquemas como PostgreSQL, por eso la tabla es "auditoria_evento"
// (en ms-acceso, que usa PostgreSQL, es "auditoria.evento").
@Entity
@Table(name = "auditoria_evento")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long idEvento;

    @Column(name = "nombre_esquema", nullable = false, length = 100)
    private String nombreEsquema;

    @Column(name = "nombre_tabla", nullable = false, length = 100)
    private String nombreTabla;

    @Column(name = "id_registro", nullable = false, length = 150)
    private String idRegistro;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "modulo", length = 100)
    private String modulo;

    @Column(name = "operacion", nullable = false, length = 30)
    private String operacion;

    @Column(name = "fecha_evento", nullable = false)
    @Builder.Default
    private OffsetDateTime fechaEvento = OffsetDateTime.now();

    // MySQL no tiene el tipo INET de PostgreSQL: la IP se guarda como texto (45 caracteres alcanzan para IPv6)
    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;

    @Column(name = "metodo_http", length = 10)
    private String metodoHttp;

    @Column(name = "endpoint", length = 500)
    private String endpoint;

    @Column(name = "codigo_http")
    private Integer codigoHttp;

    @Column(name = "resultado", nullable = false, length = 30)
    private String resultado;

    @Column(name = "motivo", length = 500)
    private String motivo;

    // MySQL no tiene tipo UUID: en Java sigue siendo UUID, pero se guarda como texto de 36 caracteres
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_interaccion", length = 36)
    private UUID idInteraccion;

    @Column(name = "version_aplicacion", length = 50)
    private String versionAplicacion;
}
