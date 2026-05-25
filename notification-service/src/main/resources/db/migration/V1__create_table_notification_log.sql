create schema if not exists notification;

create table if not exists notification.notification_log (
    id bigserial primary key,
    recipient varchar(255) not null,
    subject varchar(255) not null,
    message text not null,
    status varchar(20) not null,
    attempts integer not null default 0,
    created_at timestamp with time zone not null default current_timestamp,
    processed_at timestamp with time zone,
    error_message text,
    constraint ck_notification_log_status
        check (status in ('PENDING', 'PROCESSING', 'SENT', 'FAILED'))
);

create index if not exists idx_notification_log_status on notification.notification_log (status);
