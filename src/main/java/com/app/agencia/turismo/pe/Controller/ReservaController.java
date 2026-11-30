package com.app.agencia.turismo.pe.Controller;

import com.app.agencia.turismo.pe.Model.Reserva;
import com.app.agencia.turismo.pe.Repository.ReservaRepository;
import com.app.agencia.turismo.pe.Service.AgenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    private final AgenciaService agenciaService;
    private final ReservaRepository reservaRepository;

    public ReservaController(AgenciaService agenciaService, ReservaRepository reservaRepository) {
        this.agenciaService = agenciaService;
        this.reservaRepository = reservaRepository;
    }

    public record CrearReservaRequest(
            Long usuarioId,
            Long salidaId
    ) {
    }

    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody CrearReservaRequest request) {
        if (request.usuarioId() == null || request.salidaId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "usuarioId y salidaId son obligatorios."));
        }

        try {
            Map<String, Object> resultado = agenciaService.procesarSolicitudReserva(
                    request.usuarioId(),
                    request.salidaId()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancelacion")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id) {
        try {
            Map<String, Object> resultado = agenciaService.cancelarReserva(id);
            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Reserva>> listarReservas() {
        return ResponseEntity.ok(reservaRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerReservaPorId(@PathVariable Long id) {
        return reservaRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Reserva no encontrada con ID: " + id)));
    }
}