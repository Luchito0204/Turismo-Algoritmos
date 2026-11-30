package com.app.agencia.turismo.pe.Controller;

import com.app.agencia.turismo.pe.Model.MovimientoHistorial;
import com.app.agencia.turismo.pe.Model.Salidas;
import com.app.agencia.turismo.pe.Service.AgenciaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agencia")
@CrossOrigin(origins = "*")
public class AgenciaController {

    private final AgenciaService agenciaService;

    public AgenciaController(AgenciaService agenciaService) {
        this.agenciaService = agenciaService;
    }

    @PostMapping("/salidas")
    public ResponseEntity<?> registrarSalida(
            @RequestParam Long experienciaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaSalida,
            @RequestParam Integer cupoMaximo) {
        try {
            Salidas creada = agenciaService.registrarSalida(experienciaId, fechaSalida, cupoMaximo);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/salidas/abb")
    public List<Salidas> listarSalidasAbb() {
        return agenciaService.listarSalidasOrdenadasABB();
    }

    @GetMapping("/salidas/abb/{id}")
    public ResponseEntity<?> buscarSalidaAbb(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(agenciaService.consultarSalidasPorIdABB(id));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/salidas/catalogo")
    public List<Salidas> listarSalidasCatalogo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        if (fecha != null) {
            return agenciaService.filtrarSalidasPorFecha(fecha);
        }
        return agenciaService.listarSalidasCatalogo();
    }

    @GetMapping("/salidas/{id}/estado")
    public ResponseEntity<?> obtenerEstadoSalida(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(agenciaService.obtenerEstadoSalida(id));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/salidas/{id}/cupo")
    public ResponseEntity<?> modificarCupo(
            @PathVariable Long id,
            @RequestParam Integer nuevoCupoMaximo) {
        try {
            return ResponseEntity.ok(agenciaService.modificarCupoMaximo(id, nuevoCupoMaximo));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/salidas/{id}")
    public ResponseEntity<?> eliminarSalida(@PathVariable Long id) {
        try {
            agenciaService.eliminarSalida(id);
            return ResponseEntity.ok(Map.of("mensaje", "Salida eliminada correctamente", "id", id));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/reservas")
    public ResponseEntity<?> procesarReserva(
            @RequestParam Long usuarioId,
            @RequestParam Long salidaId) {
        try {
            Map<String, Object> resultado = agenciaService.procesarSolicitudReserva(usuarioId, salidaId);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/reservas/{reservaId}/cancelar")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long reservaId) {
        try {
            Map<String, Object> resultado = agenciaService.cancelarReserva(reservaId);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/movimientos")
    public List<MovimientoHistorial> listarMovimientos(
            @RequestParam(defaultValue = "true") boolean recientesPrimero) {
        return agenciaService.obtenerTodosLosMovimientos(recientesPrimero);
    }
}