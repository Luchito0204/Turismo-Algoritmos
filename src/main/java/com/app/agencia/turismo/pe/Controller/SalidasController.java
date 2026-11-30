package com.app.agencia.turismo.pe.Controller;

import com.app.agencia.turismo.pe.Model.MovimientoHistorial;
import com.app.agencia.turismo.pe.Model.Salidas;
import com.app.agencia.turismo.pe.Service.AgenciaService;
import com.app.agencia.turismo.pe.Service.EstadoSalidaDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/salidas")
@CrossOrigin(origins = "*")
public class SalidasController {

    private final AgenciaService agenciaService;

    public SalidasController(AgenciaService agenciaService) {
        this.agenciaService = agenciaService;
    }

    public record CrearSalidaRequest(
            Long experienciaId,
            LocalDateTime fechaSalida,
            Integer cupoMaximo
    ) {
    }

    public record ActualizarCupoRequest(
            Integer cupoMaximo
    ) {
    }

    @PostMapping
    public ResponseEntity<?> crearSalida(@RequestBody CrearSalidaRequest request) {
        try {
            Salidas creada = agenciaService.registrarSalida(
                    request.experienciaId(),
                    request.fechaSalida(),
                    request.cupoMaximo()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Salidas>> listarSalidas(
            @RequestParam(defaultValue = "catalogo") String orden) {
        if ("abb".equalsIgnoreCase(orden)) {
            return ResponseEntity.ok(agenciaService.listarSalidasOrdenadasABB());
        }
        return ResponseEntity.ok(agenciaService.listarSalidasCatalogo());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerSalidaPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(agenciaService.consultarSalidasPorIdABB(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/cupo")
    public ResponseEntity<?> modificarCupo(
            @PathVariable Long id,
            @RequestBody ActualizarCupoRequest request) {
        try {
            Salidas actualizada = agenciaService.modificarCupoMaximo(id, request.cupoMaximo());
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarSalida(@PathVariable Long id) {
        try {
            agenciaService.eliminarSalida(id);
            return ResponseEntity.ok(Map.of("mensaje", "Salida eliminada correctamente.", "id", id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/estado")
    public ResponseEntity<?> obtenerEstadoSalida(@PathVariable Long id) {
        try {
            EstadoSalidaDTO estado = agenciaService.obtenerEstadoSalida(id);
            return ResponseEntity.ok(estado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/movimientos")
    public ResponseEntity<List<MovimientoHistorial>> obtenerMovimientosSalida(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean recientesPrimero) {
        return ResponseEntity.ok(agenciaService.obtenerMovimientosSalida(id, recientesPrimero));
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<?> consultarDisponibilidadMatriz(
            @RequestParam Long experienciaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Integer disponible = agenciaService.consultarDisponibilidadMatriz(experienciaId, fecha);
        if (disponible == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No hay salida registrada para esa experiencia y fecha."));
        }
        return ResponseEntity.ok(Map.of(
                "experienciaId", experienciaId,
                "fecha", fecha,
                "plazasDisponibles", disponible
        ));
    }
}