package com.app.agencia.turismo.pe.Repository;
import com.app.agencia.turismo.pe.Model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    boolean existsByUsuarioIdAndSalidasIdAndEstado(Long usuarioId, Long salidasId, Reserva.EstadoReserva estado);

    List<Reserva> findBySalidasIdAndEstado(Long salidasId, Reserva.EstadoReserva estado);

    List<Reserva> findByEstado(Reserva.EstadoReserva estado);

    long countBySalidasIdAndEstado(Long salidasId, Reserva.EstadoReserva estado);
}
