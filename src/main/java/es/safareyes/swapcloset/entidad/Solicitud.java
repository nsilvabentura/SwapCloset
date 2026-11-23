// Solicitud.java
package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoSolicitud tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_solicitante", nullable = false)
    private Usuario solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_prenda_solicitada", nullable = false)
    private Prenda prendaSolicitada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_prenda_ofrecida")
    private Prenda prendaOfrecida;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "aviso_vencimiento_enviado", nullable = false)
    private Boolean avisoVencimientoEnviado = false;

    @Column(name = "aviso_retraso_enviado", nullable = false)
    private Boolean avisoRetrasoEnviado = false;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn;

    @Column(name = "actualizada_en", nullable = false)
    private LocalDateTime actualizadaEn;

    @PrePersist
    public void alCrear() {
        this.creadaEn = LocalDateTime.now();
        this.actualizadaEn = LocalDateTime.now();
    }

    @PreUpdate
    public void alActualizar() {
        this.actualizadaEn = LocalDateTime.now();
    }
}