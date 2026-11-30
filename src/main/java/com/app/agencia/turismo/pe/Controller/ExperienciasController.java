package com.app.agencia.turismo.pe.Controller;

import com.app.agencia.turismo.pe.Model.Experiencias;
import com.app.agencia.turismo.pe.Repository.ExperienciasRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/experiencias")
@CrossOrigin(origins = "*")
public class ExperienciasController {

    private final ExperienciasRepository experienciasRepository;

    public ExperienciasController(ExperienciasRepository experienciasRepository) {
        this.experienciasRepository = experienciasRepository;
    }

    @PostMapping
    public ResponseEntity<?> crearExperiencia(@RequestBody Experiencias request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El nombre de la experiencia es obligatorio."));
        }

        Experiencias nueva = new Experiencias(request.getNombre().trim());
        Experiencias guardada = experienciasRepository.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @GetMapping
    public ResponseEntity<List<Experiencias>> listarExperiencias() {
        return ResponseEntity.ok(experienciasRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerExperienciaPorId(@PathVariable Long id) {
        return experienciasRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Experiencia no encontrada con ID: " + id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarExperiencia(@PathVariable Long id, @RequestBody Experiencias request) {
        return experienciasRepository.findById(id)
                .<ResponseEntity<?>>map(exp -> {
                    if (request.getNombre() != null && !request.getNombre().isBlank()) {
                        exp.setNombre(request.getNombre().trim());
                    }
                    return ResponseEntity.ok(experienciasRepository.save(exp));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Experiencia no encontrada con ID: " + id)));
    }
}