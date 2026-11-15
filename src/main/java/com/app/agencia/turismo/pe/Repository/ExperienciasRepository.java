package com.app.agencia.turismo.pe.Repository;
import com.app.agencia.turismo.pe.Model.Experiencias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExperienciasRepository extends JpaRepository<Experiencias, Long> {
}
