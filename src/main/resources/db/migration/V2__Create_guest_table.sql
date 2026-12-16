create table guest (
    id bigint not null auto_increment,
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    email varchar(255) not null,
    phone varchar(30),
    primary key (id),
    constraint uk_guest_email unique (email)
) engine=InnoDB;
