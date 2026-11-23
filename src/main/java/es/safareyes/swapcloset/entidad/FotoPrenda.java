// FotoPrenda.java
package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotos_prendas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FotoPrenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_foto")
    private Long id;

    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    @Column(name = "clave_disco", nullable = false, unique = true)
    private String claveDisco;

    @Column(name = "tipo_mime", nullable = false, length = 50)
    private String tipoMime;

    @Column(name = "tamano_bytes", nullable = false)
    private Long tamanoBytes;

    @Column(nullable = false)
    private Integer orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_prenda", nullable = false)
    private Prenda prenda;

    @Column(name = "subida_en", nullable = false, updatable = false)
    private LocalDateTime subidaEn;

    @PrePersist
    public void alCrear() {
        this.subidaEn = LocalDateTime.now();
    }
}