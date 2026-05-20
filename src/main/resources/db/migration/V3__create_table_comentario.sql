create table comentario (
    id bigserial primary key,
    chamado_id bigint not null,
    autor_id bigint not null,
    mensagem text not null,
    created_at timestamp with time zone not null default current_timestamp,
    constraint fk_comentario_chamado
        foreign key (chamado_id) references chamado (id),
    constraint fk_comentario_autor
        foreign key (autor_id) references usuario (id)
);

create index idx_comentario_chamado_id on comentario (chamado_id);
create index idx_comentario_autor_id on comentario (autor_id);
