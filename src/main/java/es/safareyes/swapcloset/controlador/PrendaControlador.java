package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.PrendaDTO;
import es.safareyes.swapcloset.servicio.PrendaServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prendas")
@RequiredArgsConstructor
public class PrendaControlador {

    private final PrendaServicio prendaServicio;

    @GetMapping
    public ResponseEntity<List<PrendaDTO>> obtenerTodas() {
        return ResponseEntity.ok(prendaServicio.obtenerTodas());
    }

    @GetMapping("/ciudad/{ciudad}")
    public ResponseEntity<List<PrendaDTO>> buscarPorCiudad(@PathVariable String ciudad) {
        return ResponseEntity.ok(prendaServicio.buscarPorCiudad(ciudad));
    }

    @PostMapping
    public ResponseEntity<PrendaDTO> crearPrenda(@Valid @RequestBody PrendaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prendaServicio.crearPrenda(dto));
    }
}