package com.portaldemo.repository;

import com.portaldemo.model.PedidoStatusHistorico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoStatusHistoricoRepository extends JpaRepository<PedidoStatusHistorico, Long> {
    List<PedidoStatusHistorico> findByPedidoIdOrderByRegistradoEmAsc(Long pedidoId);
}



