-- ===============================
-- TABELA DE PROPOSTAS / PEDIDOS
-- ===============================

create table proposta (
                          id bigserial primary key,
                          nome_cliente varchar(120) not null,
                          valor_total numeric(15,2),
                          descricao_pedido text,
                          status varchar(30) not null
);


