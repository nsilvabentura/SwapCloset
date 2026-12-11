package es.safareyes.swapcloset.entidad;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    private String biografia;

    @Column(name = "talla_camiseta", length = 5)
    private String tallaCamiseta;

    @Column(name = "talla_pantalon")
    private Integer tallaPantalon;

    @Column(name = "talla_calzado")
    private Integer tallaCalzado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.USUARIO;

    // Borrado lógico: si un moderador lo desactiva, se queda en la BD pero no puede entrar
    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    // Relación N:M con estilos (tabla intermedia usuarios_estilos)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuarios_estilos",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_estilo")
    )
    private Set<Estilo> estilos = new HashSet<>();

    // Auditoría: se rellenan solas al guardar y al actualizar
    @PrePersist
    public void alCrear() {
        this.creadoEn = LocalDateTime.now();
        this.actualizadoEn = LocalDateTime.now();
    }

    @PreUpdate
    public void alActualizar() {
        this.actualizadoEn = LocalDateTime.now();
    }

    // ---------- Métodos que necesita Spring Security (UserDetails) ----------

    // Los permisos del usuario: su rol (ADMIN, MODERADOR o USUARIO)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(rol.name()));
    }

    // Si está desactivado, Spring Security no le deja entrar
    @Override
    public boolean isEnabled() {
        return activo;
    }
}