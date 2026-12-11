create table proprietario
(
    id       serial,
    nome     varchar(50) not null,
    cognome  varchar(50) not null,
    telefono varchar(20),
    email    varchar(100),

    constraint pk_proprietario primary key (id)
);

create table veicolo
(
    id              serial,
    targa           varchar(10) not null,
    marca           varchar(50) not null,
    modello         varchar(50) not null,

    proprietario_id int         not null,

    constraint pk_veicolo primary key (id),
    constraint uq_veicolo_targa unique (targa),
    constraint fk_veicolo_proprietario foreign key (proprietario_id) references proprietario (id)
);

create table ingresso
(
    id                      serial,
    veicolo_id              int         not null,
    stato                   varchar(20) not null default 'ARRIVATO',

    data_arrivo             timestamp   not null default now(),
    data_accettazione       timestamp,
    data_inizio_lavorazione timestamp,
    data_fine_lavorazione   timestamp,
    data_ritiro             timestamp,

    constraint pk_ingresso primary key (id),
    constraint fk_ingresso_veicolo foreign key (veicolo_id) references veicolo (id),
    constraint ck_ingresso_stato check (stato in ('ARRIVATO', 'ACCETTATO', 'IN_LAVORAZIONE', 'PRONTO', 'RITIRATO'))
);

create unique index uq_ingresso_veicolo_aperto on ingresso (veicolo_id) where stato <> 'RITIRATO';

insert into proprietario (nome, cognome, telefono, email)
values ('Mario', 'Rossi', '3331234567', 'mario.rossi@email.it'),
       ('Laura', 'Bianchi', '3407654321', 'laura.bianchi@email.it'),
       ('Giuseppe', 'Verdi', '3289998877', null);

insert into veicolo (targa, marca, modello, proprietario_id)
values ('AB123CD', 'Fiat', 'Panda', 1),
       ('EF456GH', 'Volkswagen', 'Golf', 2),
       ('IL789MN', 'Toyota', 'Yaris', 3);

insert into ingresso (veicolo_id, stato, data_arrivo, data_accettazione, data_inizio_lavorazione, data_fine_lavorazione, data_ritiro)
values (1, 'RITIRATO', '2026-10-01 08:30', '2026-10-01 09:00', '2026-10-02 08:00', '2026-10-03 17:00', '2026-10-04 10:00'),
       (1, 'IN_LAVORAZIONE', '2026-11-10 08:15', '2026-11-10 09:00', '2026-11-11 08:30', null, null);

insert into ingresso (veicolo_id, stato, data_arrivo, data_accettazione, data_inizio_lavorazione, data_fine_lavorazione, data_ritiro)
values (2, 'PRONTO', '2026-11-12 14:00', '2026-11-12 14:30', '2026-11-13 08:00', '2026-11-14 16:00', null);

insert into ingresso (veicolo_id, stato, data_arrivo)
values (3, 'ARRIVATO', '2026-11-16 08:00');
