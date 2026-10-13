package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "perfil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil")
    private Long idPerfil;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "ciudad", length = 100)
    private String ciudad;

    @Column(name = "fechanacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "tallacamiseta", length = 20)
    private String tallaCamiseta;

    @Column(name = "tallapantalon", length = 20)
    private String tallaPantalon;

    @Column(name = "tallazapato", length = 20)
    private String tallaZapato;

    @Column(name = "biografia", columnDefinition = "TEXT")
    private String biografia;
}