alter table pedidos_brinde
    add column if not exists data_status date;

update pedidos_brinde
set data_status = coalesce(data_entrega, solicitado_em::date)
where status_pedido = 'ENTREGUE'
  and data_status is null;

create table if not exists pedido_status_historico (
    id bigserial primary key,
    pedido_id bigint not null,
    status varchar(30) not null,
    data_status date not null,
    alterado_por varchar(120) not null,
    registrado_em timestamp not null default now()
);



