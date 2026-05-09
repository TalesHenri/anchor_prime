-- ===============================
-- TABELA DE USUÁRIOS DO SISTEMA
-- ===============================
create table usuarios (
                          id bigserial primary key,
                          nome varchar(120) not null,
                          email varchar(180) not null unique,
                          senha_hash varchar(255) not null,
                          role varchar(30) not null,
                          ativo boolean not null default true,
                          criado_em timestamp not null default now()
);

-- ===============================
-- TABELA DE CONVITES (CADASTRO APROVADO PELO ADMIN)
-- ===============================
create table convites (
                          id bigserial primary key,
                          email varchar(180) not null,
                          role varchar(30) not null,
                          token varchar(120) not null unique,
                          expira_em timestamp not null,
                          status varchar(20) not null,
                          criado_em timestamp not null default now()
);


