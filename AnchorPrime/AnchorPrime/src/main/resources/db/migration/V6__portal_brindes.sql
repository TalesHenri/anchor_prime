alter table usuarios
    add column if not exists telefone varchar(30) unique,
    add column if not exists cpf varchar(20) unique,
    add column if not exists empresa varchar(80) not null default 'Cliente Alpha';

create table if not exists pedidos_brinde (
    id bigserial primary key,
    proposito varchar(180) not null,
    solicitante varchar(120) not null,
    solicitante_id bigint not null,
    solicitado_em timestamp not null,
    mes_solicitado varchar(30) not null,
    marca varchar(120) not null,
    item varchar(160) not null,
    cor varchar(80),
    quantidade integer not null,
    valor_unitario numeric(15,2) not null,
    valor_total numeric(15,2) not null,
    data_entrega date,
    data_evento date,
    status_pedido varchar(30) not null,
    status_pagamento varchar(30) not null,
    atualizado_por varchar(120),
    atualizado_em timestamp
);

create table if not exists alertas (
    id bigserial primary key,
    pedido_id bigint not null,
    mensagem varchar(180) not null,
    visto boolean not null default false,
    criado_em timestamp not null default now()
);



