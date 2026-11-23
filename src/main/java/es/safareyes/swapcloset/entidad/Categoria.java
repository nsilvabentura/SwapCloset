// Categoria.java
package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categorias")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    private String descripcion;

    @Column(nullable = false, length = 50)
    private String icono;

    @Column(nullable = false, length = 20)
    private String color;
}