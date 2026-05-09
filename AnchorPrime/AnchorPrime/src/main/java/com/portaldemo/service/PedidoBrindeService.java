package com.portaldemo.service;

import com.portaldemo.dto.PedidoBrindeRequest;
import com.portaldemo.model.*;
import com.portaldemo.repository.PedidoBrindeRepository;
import com.portaldemo.repository.PedidoStatusHistoricoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoBrindeService {

    private final PedidoBrindeRepository pedidoRepository;
    private final PedidoStatusHistoricoRepository historicoRepository;
    private final AlertaService alertaService;

    public PedidoBrindeService(PedidoBrindeRepository pedidoRepository,
                               PedidoStatusHistoricoRepository historicoRepository,
                               AlertaService alertaService) {
        this.pedidoRepository = pedidoRepository;
        this.historicoRepository = historicoRepository;
        this.alertaService = alertaService;
    }

    public List<PedidoBrinde> listar() {
        return pedidoRepository.listarAtivos(LocalDate.now().minusDays(7));
    }

    public List<PedidoBrinde> listarHistorico(Integer ano) {
        int anoConsulta = ano != null ? ano : LocalDate.now().getYear();
        LocalDate inicio = LocalDate.of(anoConsulta, 1, 1);
        LocalDate fim = LocalDate.of(anoConsulta, 12, 31);
        return pedidoRepository.listarHistoricoAnual(LocalDate.now().minusDays(7), inicio, fim);
    }

    @Transactional
    public PedidoBrinde criar(PedidoBrindeRequest request, Usuario usuario) {
        exigirCliente(usuario);

        PedidoBrinde pedido = new PedidoBrinde();
        preencherCamposManuais(pedido, request);
        pedido.setSolicitante(usuario.getNome());
        pedido.setSolicitanteId(usuario.getId());
        pedido.setStatusPedido(StatusPedido.PENDENTE);
        pedido.setStatusPagamento(StatusPagamento.PENDENTE);

        PedidoBrinde salvo = pedidoRepository.save(pedido);
        alertaService.criar(salvo.getId(), "Novo pedido da Cliente Alpha: " + salvo.getItem());
        return salvo;
    }

    @Transactional
    public PedidoBrinde alterar(Long id, PedidoBrindeRequest request, Usuario usuario) {
        PedidoBrinde pedido = buscar(id);
        preencherCamposManuais(pedido, request);
        marcarAtualizacao(pedido, usuario);
        PedidoBrinde salvo = pedidoRepository.save(pedido);
        if (usuario.getRole() == Role.CLIENT) {
            alertaService.criar(salvo.getId(), "Pedido alterado pela Cliente Alpha: " + salvo.getItem());
        }
        return salvo;
    }

    @Transactional
    public PedidoBrinde alterarStatus(Long id, StatusPedido status, LocalDate dataStatus, Usuario usuario) {
        PedidoBrinde pedido = buscar(id);
        boolean fornecedor = usuario.getRole() == Role.SUPPLIER || usuario.getRole() == Role.SUPPLIER_ADMIN;
        if (fornecedor && dataStatus == null) {
            throw new RuntimeException("A Fornecedor Beta precisa informar a data da alteração de status");
        }
        if (usuario.getRole() == Role.CLIENT && status == StatusPedido.PRODUZINDO) {
            throw new RuntimeException("A Cliente Alpha pode usar apenas PENDENTE ou ENTREGUE");
        }
        if (usuario.getRole() == Role.CLIENT && status == StatusPedido.PENDENTE && pedido.getStatusPedido() == StatusPedido.PRODUZINDO) {
            throw new RuntimeException("Pedido em produção deve ser alterado pela Fornecedor Beta");
        }
        pedido.setStatusPedido(status);
        pedido.setDataStatus(dataStatus != null ? dataStatus : LocalDate.now());
        marcarAtualizacao(pedido, usuario);
        PedidoBrinde salvo = pedidoRepository.save(pedido);
        registrarHistoricoStatus(salvo, usuario);
        return salvo;
    }

    @Transactional
    public PedidoBrinde alterarPagamento(Long id, StatusPagamento status, Usuario usuario) {
        exigirFornecedor(usuario);
        PedidoBrinde pedido = buscar(id);
        pedido.setStatusPagamento(status);
        marcarAtualizacao(pedido, usuario);
        return pedidoRepository.save(pedido);
    }

    private PedidoBrinde buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }

    private void preencherCamposManuais(PedidoBrinde pedido, PedidoBrindeRequest request) {
        pedido.setProposito(request.getProposito());
        pedido.setMarca(request.getMarca());
        pedido.setItem(request.getItem());
        pedido.setCor(request.getCor());
        pedido.setQuantidade(request.getQuantidade());
        pedido.setValorUnitario(request.getValorUnitario());
        pedido.setDataEntrega(request.getDataEntrega());
        pedido.setDataEvento(request.getDataEvento());
        pedido.recalcularTotal();
    }

    private void marcarAtualizacao(PedidoBrinde pedido, Usuario usuario) {
        pedido.setAtualizadoPor(usuario.getNome());
        pedido.setAtualizadoEm(LocalDateTime.now());
    }

    private void registrarHistoricoStatus(PedidoBrinde pedido, Usuario usuario) {
        PedidoStatusHistorico historico = new PedidoStatusHistorico();
        historico.setPedidoId(pedido.getId());
        historico.setStatus(pedido.getStatusPedido());
        historico.setDataStatus(pedido.getDataStatus());
        historico.setAlteradoPor(usuario.getNome());
        historicoRepository.save(historico);
    }

    private void exigirCliente(Usuario usuario) {
        if (usuario.getRole() != Role.CLIENT) {
            throw new RuntimeException("Somente a Cliente Alpha pode criar pedidos");
        }
    }

    private void exigirFornecedor(Usuario usuario) {
        if (usuario.getRole() != Role.SUPPLIER && usuario.getRole() != Role.SUPPLIER_ADMIN) {
            throw new RuntimeException("Somente a Fornecedor Beta pode alterar pagamento");
        }
    }
}



