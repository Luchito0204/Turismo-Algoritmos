package com.app.agencia.turismo.pe.Repository;
import com.app.agencia.turismo.pe.Model.SolicitudEspera;
import com.app.agencia.turismo.pe.Model.SolicitudEspera.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SolicitudEsperaRepository extends JpaRepository<SolicitudEspera, Long>{

    List<SolicitudEspera> findBySalidasIdAndEstadoOrderBySecuenciaAsc(Long salidasId, EstadoSolicitud estado);

    List<SolicitudEspera> findByEstadoOrderBySecuenciaAsc(EstadoSolicitud estado);

    boolean existsByUsuarioIdAndSalidasIdAndEstado(Long usuarioId, Long salidasId, EstadoSolicitud estado);

    @Query("SELECT COALESCE(MAX(s.secuencia), 0) FROM SolicitudEspera s")
    Long obtenerUltimaSecuencia();

}
