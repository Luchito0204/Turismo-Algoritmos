package com.app.agencia.turismo.pe.Controller;

import com.app.agencia.turismo.pe.Model.Usuario;
import com.app.agencia.turismo.pe.Repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {
    private final UsuarioRepository usuarioRepository;

    public UsuarioController (UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@RequestBody Usuario request) {
        if (request.getNombre() == null || request.getNombre().isBlank()
                || request.getApellido() == null || request.getApellido().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El nombre y el apellido son obligatorios."));
        }

        Usuario nuevo = new Usuario(request.getNombre().trim(), request.getApellido().trim());
        Usuario guardado = usuarioRepository.save(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuarioPorId(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Usuario no encontrado con ID: " + id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario request) {
        return usuarioRepository.findById(id)
                .<ResponseEntity<?>>map(usuario -> {
                    if (request.getNombre() != null && !request.getNombre().isBlank()) {
                        usuario.setNombre(request.getNombre().trim());
                    }
                    if (request.getApellido() != null && !request.getApellido().isBlank()) {
                        usuario.setApellido(request.getApellido().trim());
                    }
                    return ResponseEntity.ok(usuarioRepository.save(usuario));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Usuario no encontrado con ID: " + id)));
    }
}

