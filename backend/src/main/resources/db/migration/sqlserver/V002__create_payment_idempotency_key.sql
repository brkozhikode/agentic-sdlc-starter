-- Keys are case-sensitive. The default collation of SQL Server is not.
create table payment_idempotency_key (
  idempotency_key varchar(255) collate Latin1_General_BIN2 not null,
  payment_id      varchar(36) not null,
  constraint pk_payment_idempotency_key primary key (idempotency_key),
  constraint uq_payment_idempotency_payment unique (payment_id),
  constraint fk_payment_idempotency_payment foreign key (payment_id) references payment (id)
);
