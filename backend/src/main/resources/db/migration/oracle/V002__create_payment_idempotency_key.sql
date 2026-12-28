create table payment_idempotency_key (
  idempotency_key varchar2(255) not null,
  payment_id      varchar2(36) not null,
  constraint pk_payment_idempotency_key primary key (idempotency_key),
  constraint uq_payment_idempotency_payment unique (payment_id),
  constraint fk_payment_idempotency_payment foreign key (payment_id) references payment (id)
);
