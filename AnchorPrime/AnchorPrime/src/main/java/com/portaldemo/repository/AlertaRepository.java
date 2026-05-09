package com.portaldemo.repository;

import com.portaldemo.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findByVistoFalseOrderByCriadoEmDesc();
    long countByVistoFalse();
}



