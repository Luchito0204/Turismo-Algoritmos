package com.app.agencia.turismo.pe.Service;

import com.app.agencia.turismo.pe.Model.*;
import com.app.agencia.turismo.pe.Model.ABB.ArbolBinarioBusqueda;
import com.app.agencia.turismo.pe.Model.Arreglos.CatalogoSalidas;
import com.app.agencia.turismo.pe.Model.Colas.ColaEspera;
import com.app.agencia.turismo.pe.Model.ListaDobleEnlazada.ListaDobleMovimientos;
import com.app.agencia.turismo.pe.Model.Matriz.MatrizDisponibilidad;
import com.app.agencia.turismo.pe.Model.MovimientoHistorial.TipoMovimiento;
import com.app.agencia.turismo.pe.Model.Reserva.EstadoReserva;
import com.app.agencia.turismo.pe.Model.SolicitudEspera.EstadoSolicitud;
import com.app.agencia.turismo.pe.Repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AgenciaService {

    private final ExperienciasRepository experienciasRepository;
    private final UsuarioRepository usuarioRepository;
    private final SalidasRepository salidasRepository;
    private final ReservaRepository reservaRepository;
    private final SolicitudEsperaRepository solicitudEsperaRepository;
    private final MovimientoHistorialRepository movimientoHistorialRepository;

    private final CatalogoSalidas catalogoSalidas = new CatalogoSalidas();
    private final MatrizDisponibilidad matrizDisponibilidad = new MatrizDisponibilidad();
    private final ArbolBinarioBusqueda abbSalidas = new ArbolBinarioBusqueda();
    private final Map<Long, ColaEspera> colasPorSalida = new ConcurrentHashMap<>();
    private final ListaDobleMovimientos historialDoble = new ListaDobleMovimientos();

    private final AtomicLong secuenciaEspera = new AtomicLong(0);
    private final AtomicLong secuenciaMovimientos = new AtomicLong(0);

    public AgenciaService(
            ExperienciasRepository experienciasRepository,
            UsuarioRepository usuarioRepository,
            SalidasRepository salidasRepository,
            ReservaRepository reservaRepository,
            SolicitudEsperaRepository solicitudEsperaRepository,
            MovimientoHistorialRepository movimientoHistorialRepository
    ) {
        this.experienciasRepository = experienciasRepository;
        this.usuarioRepository = usuarioRepository;
        this.salidasRepository = salidasRepository;
        this.reservaRepository = reservaRepository;
        this.solicitudEsperaRepository = solicitudEsperaRepository;
        this.movimientoHistorialRepository = movimientoHistorialRepository;
    }

    @PostConstruct
    @Transactional
    public void recontruirEstructurasAlIniciar() {
        catalogoSalidas.limpiar();
        matrizDisponibilidad.limpiar();
        abbSalidas.limpiar();
        colasPorSalida.clear();
        historialDoble.limpiar();

        List<Salidas> salidas = salidasRepository.findAll();
        for (Salidas salida : salidas) {
            int ocupadaReales = (int) reservaRepository.countBySalidasIdAndEstado(salida.getId(), EstadoReserva.ACTIVA);
            salida.setCupoOcupado(ocupadaReales);
            if (salida.getCupoMaximo() == null) {
                salida.setCupoMaximo(Math.max(1, ocupadaReales));
            }
            salidasRepository.save(salida);

            catalogoSalidas.agregarOActualizar(salida);
            matrizDisponibilidad.registrarOActualizarSalida(salida);
            abbSalidas.insertar(salida);
            colasPorSalida.put(salida.getId(), new ColaEspera());
        }

        Set<Long> solicitudesCargadas = new HashSet<>();
        List<SolicitudEspera> pendientes = solicitudEsperaRepository.findByEstadoOrderBySecuenciaAsc(EstadoSolicitud.PENDIENTE);
        for (SolicitudEspera sol : pendientes) {
            if (solicitudesCargadas.add(sol.getId())) {
                Long salidaId = sol.getSalidas().getId();
                ColaEspera cola = colasPorSalida.computeIfAbsent(salidaId, id -> new ColaEspera());
                if (!cola.contieneUsuario(sol.getUsuario().getId())) {
                    cola.encolar(sol);
                }
            }
        }

        Set<Long> movimientosCargados = new HashSet<>();
        List<MovimientoHistorial> movimientos = movimientoHistorialRepository.findAllByOrderBySecuenciaAsc();
        for (MovimientoHistorial mov : movimientos) {
            if (movimientosCargados.add(mov.getId())) {
                historialDoble.agregarMovimiento(mov);
            }
        }

        secuenciaEspera.set(solicitudEsperaRepository.obtenerUltimaSecuencia());
        secuenciaMovimientos.set(movimientoHistorialRepository.obtenerUltimaSecuencia());
    }

    @Transactional
    public Salidas registrarSalida(Long experienciaId, LocalDateTime fechaSalida, Integer cupoMaximo) {
        if (experienciaId == null) {
            throw new IllegalArgumentException("El ID de la experiencia es obligatorio");
        }
        if (fechaSalida == null) {
            throw new IllegalArgumentException("La fecha de salida es obligatoria");
        }
        if (cupoMaximo == null || cupoMaximo <= 0) {
            throw new IllegalStateException("El cupo maximo debe de ser positivo");
        }

        Experiencias experiencia = experienciasRepository.findById(experienciaId)
                .orElseThrow(() -> new IllegalArgumentException("Experiencia no encontrada"));

        Salidas nueva = new Salidas();
        nueva.setExperiencias(experiencia);
        nueva.setFechaSalida(fechaSalida);
        nueva.setCupoMaximo(cupoMaximo);
        nueva.setCupoOcupado(0);

        Salidas guardada = salidasRepository.save(nueva);

        catalogoSalidas.agregarOActualizar(guardada);
        matrizDisponibilidad.registrarOActualizarSalida(guardada);
        abbSalidas.insertar(guardada);
        colasPorSalida.putIfAbsent(guardada.getId(), new ColaEspera());

        return guardada;
    }

    public Salidas consultarSalidasPorIdABB(Long salidaId) {
        Salidas salida = abbSalidas.buscar(salidaId);
        if (salida == null) {
            throw new IllegalStateException("No existe la salida en el ABB con Id");
        }
        return salida;
    }

    public List<Salidas> listarSalidasOrdenadasABB() {
        return abbSalidas.listarInOrden();
    }

    public List<Salidas> listarSalidasCatalogo() {
        return catalogoSalidas.listarTodas();
    }

    public List<Salidas> filtrarSalidasPorFecha(LocalDate fecha) {
        if (fecha == null) {
            return listarSalidasCatalogo();
        }
        return catalogoSalidas.filtrarPorFecha(fecha);
    }

    @Transactional
    public void eliminarSalida(Long salidaId) {
        Salidas salida = consultarSalidasPorIdABB(salidaId);

        long reservasActivas = reservaRepository.countBySalidasIdAndEstado(salidaId, EstadoReserva.ACTIVA);
        ColaEspera cola = colasPorSalida.getOrDefault(salidaId, new ColaEspera());

        if (reservasActivas > 0 || !cola.estaVacia()) {
            throw new IllegalStateException("No se puede eliminar la salida porque tiene reservas activas o solicitudes en espera");
        }

        movimientoHistorialRepository.deleteAll(
                movimientoHistorialRepository.findAll().stream()
                        .filter(m -> m.getSalidas() != null && salidaId.equals(m.getSalidas().getId()))
                        .toList()
        );
        solicitudEsperaRepository.deleteAll(
                solicitudEsperaRepository.findAll().stream()
                        .filter(s -> s.getSalidas() != null && salidaId.equals(s.getSalidas().getId()))
                        .toList()
        );
        reservaRepository.deleteAll(
                reservaRepository.findAll().stream()
                        .filter(r -> r.getSalidas() != null && salidaId.equals(r.getSalidas().getId()))
                        .toList()
        );

        abbSalidas.eliminar(salidaId);
        catalogoSalidas.eliminarPorId(salidaId);

        if (salida.getExperiencias() != null && salida.getFechaSalida() != null) {
            matrizDisponibilidad.eliminarCelda(
                    salida.getExperiencias().getId(),
                    salida.getFechaSalida().toLocalDate()
            );
        }

        colasPorSalida.remove(salidaId);
        salidasRepository.delete(salida);
        salidasRepository.flush();
    }

    @Transactional
    public Salidas modificarCupoMaximo(Long salidaId, Integer nuevoCupoMaximo) {
        if (nuevoCupoMaximo == null || nuevoCupoMaximo <= 0) {
            throw new IllegalStateException("El nuevo cupo maximo debe de ser positivo");
        }
        Salidas salida = consultarSalidasPorIdABB(salidaId);

        if (nuevoCupoMaximo < salida.getCupoOcupado()) {
            throw new IllegalStateException(
                    "No se puede reducir el cupo maximo (" + nuevoCupoMaximo +
                            ") por debajo de las plazas ocupadas (" + salida.getCupoOcupado() + ")"
            );
        }

        salida.setCupoMaximo(nuevoCupoMaximo);
        Salidas actualizada = salidasRepository.save(salida);

        catalogoSalidas.agregarOActualizar(actualizada);
        abbSalidas.insertar(actualizada);
        matrizDisponibilidad.registrarOActualizarSalida(actualizada);

        return actualizada;
    }

    public EstadoSalidaDTO obtenerEstadoSalida(Long salidaId) {
        Salidas salida = consultarSalidasPorIdABB(salidaId);
        ColaEspera cola = colasPorSalida.getOrDefault(salidaId, new ColaEspera());
        int disponible = Math.max(0, salida.getCupoMaximo() - salida.getCupoOcupado());

        return new EstadoSalidaDTO(
                salida.getId(),
                salida.getExperiencias().getNombre(),
                salida.getFechaSalida(),
                salida.getCupoMaximo(),
                salida.getCupoOcupado(),
                disponible,
                cola.listarSolicitudes(),
                historialDoble.listarPorSalida(salidaId, true)
        );
    }

    @Transactional
    public Map<String, Object> procesarSolicitudReserva(Long usuarioId, Long salidaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        Salidas salida = consultarSalidasPorIdABB(salidaId);

        if (reservaRepository.existsByUsuarioIdAndSalidasIdAndEstado(usuarioId, salidaId, EstadoReserva.ACTIVA)) {
            throw new IllegalStateException("El cliente ya tiene una reserva activa");
        }

        int disponibles = salida.getCupoMaximo() - salida.getCupoOcupado();

        if (disponibles > 0) {
            Reserva reserva = new Reserva(usuario, EstadoReserva.ACTIVA, salida, LocalDateTime.now());
            Reserva guardada = reservaRepository.save(reserva);

            salida.setCupoOcupado(salida.getCupoOcupado() + 1);
            Salidas actualizada = salidasRepository.save(salida);

            catalogoSalidas.agregarOActualizar(actualizada);
            abbSalidas.insertar(actualizada);
            matrizDisponibilidad.registrarOActualizarSalida(actualizada);

            registrarMovimiento(
                    actualizada,
                    guardada,
                    TipoMovimiento.CONFIRMACION,
                    "Reserva confirmada para " + usuario.getNombre() + " " + usuario.getApellido()
            );

            return Map.of(
                    "resultado", "RESERVA_CONFIRMADA",
                    "reserva", guardada,
                    "disponibilidadRestante", actualizada.getCupoMaximo() - actualizada.getCupoOcupado()
            );
        }

        ColaEspera cola = colasPorSalida.computeIfAbsent(salidaId, id -> new ColaEspera());
        if (cola.contieneUsuario(usuarioId) || solicitudEsperaRepository.existsByUsuarioIdAndSalidasIdAndEstado(usuarioId, salidaId, EstadoSolicitud.PENDIENTE)) {
            throw new IllegalStateException("El cliente ya se encuentra en la cola de espera");
        }

        long seq = secuenciaEspera.incrementAndGet();
        SolicitudEspera solicitud = new SolicitudEspera(usuario, salida, seq, EstadoSolicitud.PENDIENTE, LocalDateTime.now());
        SolicitudEspera solicitudGuardada = solicitudEsperaRepository.save(solicitud);
        cola.encolar(solicitudGuardada);

        return Map.of(
                "resultado", "ENCOLADO_EN_ESPERA",
                "solicitudEspera", solicitudGuardada,
                "posicionCola", cola.tamanio()
        );
    }

    @Transactional
    public Map<String, Object> cancelarReserva(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada con ID: " + reservaId));

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("La reserva ya fue cancelada previamente.");
        }

        Salidas salida = consultarSalidasPorIdABB(reserva.getSalidas().getId());

        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        registrarMovimiento(
                salida,
                reserva,
                TipoMovimiento.CANCELACION,
                "Reserva cancelada de " + reserva.getUsuario().getNombre() + " " + reserva.getUsuario().getApellido()
        );

        ColaEspera cola = colasPorSalida.computeIfAbsent(salida.getId(), id -> new ColaEspera());
        SolicitudEspera siguienteEnCola = cola.desencolar();

        if (siguienteEnCola != null) {
            siguienteEnCola.setEstado(EstadoSolicitud.ATENDIDA);
            solicitudEsperaRepository.save(siguienteEnCola);

            Reserva nuevaReserva = new Reserva(
                    siguienteEnCola.getUsuario(),
                    EstadoReserva.ACTIVA,
                    salida,
                    LocalDateTime.now()
            );
            Reserva nuevaGuardada = reservaRepository.save(nuevaReserva);

            catalogoSalidas.agregarOActualizar(salida);
            abbSalidas.insertar(salida);
            matrizDisponibilidad.registrarOActualizarSalida(salida);

            registrarMovimiento(
                    salida,
                    nuevaGuardada,
                    TipoMovimiento.CONFIRMACION,
                    "Cupo reasignado desde espera a " + siguienteEnCola.getUsuario().getNombre()
                            + " " + siguienteEnCola.getUsuario().getApellido()
            );

            return Map.of(
                    "resultado", "CANCELADA_Y_REASIGNADA",
                    "reservaCanceladaId", reserva.getId(),
                    "nuevaReservaAsignada", nuevaGuardada
            );
        }

        salida.setCupoOcupado(Math.max(0, salida.getCupoOcupado() - 1));
        Salidas actualizada = salidasRepository.save(salida);

        catalogoSalidas.agregarOActualizar(actualizada);
        abbSalidas.insertar(actualizada);
        matrizDisponibilidad.registrarOActualizarSalida(actualizada);

        return Map.of(
                "resultado", "CANCELADA_CUPO_LIBERADO",
                "reservaCanceladaId", reserva.getId(),
                "disponibilidadActual", actualizada.getCupoMaximo() - actualizada.getCupoOcupado()
        );
    }

    public Integer consultarDisponibilidadMatriz(Long experienciaId, LocalDate fecha) {
        return matrizDisponibilidad.consultarDisponibilidad(experienciaId, fecha);
    }

    public List<MovimientoHistorial> obtenerMovimientosSalida(Long salidaId, boolean recientesPrimero) {
        return historialDoble.listarPorSalida(salidaId, recientesPrimero);
    }

    public List<MovimientoHistorial> obtenerTodosLosMovimientos(boolean recientesPrimero) {
        return recientesPrimero
                ? historialDoble.listarMasRecientesPrimero()
                : historialDoble.listarCronologico();
    }

    private void registrarMovimiento(Salidas salida, Reserva reserva, TipoMovimiento tipo, String detalle) {
        long seq = secuenciaMovimientos.incrementAndGet();
        MovimientoHistorial mov = new MovimientoHistorial(
                salida, reserva, tipo, seq, detalle, LocalDateTime.now()
        );
        MovimientoHistorial guardado = movimientoHistorialRepository.save(mov);
        historialDoble.agregarMovimiento(guardado);
    }

}