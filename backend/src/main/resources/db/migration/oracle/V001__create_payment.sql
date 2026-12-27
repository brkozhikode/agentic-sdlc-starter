create table payment (
  id               varchar2(36)     not null,
  debtor_account   varchar2(34)     not null,
  creditor_account varchar2(34)     not null,
  amount           number(19, 4) not null,
  currency         varchar2(3)      not null,
  status           varchar2(20)     not null,
  created_at       timestamp(6) with time zone not null,
  constraint pk_payment primary key (id),
  constraint ck_payment_amount check (amount > 0)
);
