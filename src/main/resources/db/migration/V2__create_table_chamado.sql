create table chamado (
    id bigserial primary key,
    titulo varchar(255) not null,
    descricao text not null,
    status varchar(30) not null,
    prioridade varchar(20) not null,
    usuario_solicitante_id bigint not null,
    responsavel_id bigint,
    created_at timestamp with time zone not null default current_timestamp,
    updated_at timestamp with time zone not null default current_timestamp,
    data_conclusao timestamp with time zone,
    constraint fk_chamado_usuario_solicitante
        foreign key (usuario_solicitante_id) references usuario (id),
    constraint fk_chamado_responsavel
        foreign key (responsavel_id) references usuario (id),
    constraint ck_chamado_status
        check (status in ('ABERTO', 'EM_ANDAMENTO', 'AGUARDANDO_CLIENTE', 'RESOLVIDO', 'CANCELADO')),
    constraint ck_chamado_prioridade
        check (prioridade in ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA'))
);

create index idx_chamado_usuario_solicitante_id on chamado (usuario_solicitante_id);
create index idx_chamado_responsavel_id on chamado (responsavel_id);
