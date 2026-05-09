package com.portaldemo.repository;

import com.portaldemo.model.PedidoBrinde;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface PedidoBrindeRepository extends JpaRepository<PedidoBrinde, Long> {
    @Query("""
            select p from PedidoBrinde p
            where (p.statusPedido <> com.portaldemo.model.StatusPedido.ENTREGUE
               or p.statusPagamento <> com.portaldemo.model.StatusPagamento.PAGO
               or p.dataStatus is null
               or p.dataStatus >= :limite)
            order by p.id asc
            """)
    List<PedidoBrinde> listarAtivos(@Param("limite") LocalDate limite);

    @Query("""
            select p from PedidoBrinde p
            where p.statusPedido = com.portaldemo.model.StatusPedido.ENTREGUE
              and p.statusPagamento = com.portaldemo.model.StatusPagamento.PAGO
              and p.dataStatus is not null
              and p.dataStatus < :limite
              and p.dataStatus between :inicio and :fim
            order by p.id asc
            """)
    List<PedidoBrinde> listarHistoricoAnual(@Param("limite") LocalDate limite,
                                            @Param("inicio") LocalDate inicio,
                                            @Param("fim") LocalDate fim);
}



