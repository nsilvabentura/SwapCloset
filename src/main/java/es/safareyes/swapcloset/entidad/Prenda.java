package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prenda")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prenda")
    private Long idPrenda;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "marca", length = 100)
    private String marca;

    @Column(name = "talla", length = 20)
    private String talla;

    @Column(name = "estadouso", length = 50)
    private String estadoUso;

    @Column(name = "modalidad", length = 50)
    private String modalidad;

    @Column(name = "estadopublicacion", length = 50)
    private String estadoPublicacion;

    @Column(name = "fechapublicacion", nullable = false, updatable = false)
    private LocalDateTime fechaPublicacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil", nullable = false)
    private Perfil perfil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @PrePersist
    public void prePersist() {
        this.fechaPublicacion = LocalDateTime.now();
        if (this.estadoPublicacion == null) {
            this.estadoPublicacion = "DISPONIBLE";
        }
    }
}