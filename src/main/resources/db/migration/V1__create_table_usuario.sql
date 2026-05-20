create table usuario (
    id bigserial primary key,
    nome varchar(255) not null,
    email varchar(255) not null,
    senha varchar(255) not null,
    perfil varchar(20) not null,
    ativo boolean not null default true,
    created_at timestamp with time zone not null default current_timestamp,
    updated_at timestamp with time zone not null default current_timestamp,
    constraint uk_usuario_email unique (email),
    constraint ck_usuario_perfil check (perfil in ('ADMIN', 'ATENDENTE', 'CLIENTE'))
);
