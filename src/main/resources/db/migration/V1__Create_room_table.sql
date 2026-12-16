create table room (
    id bigint not null auto_increment,
    room_number varchar(10) not null,
    name varchar(100) not null,
    capacity int not null,
    price_per_night decimal(10, 2) not null,
    description varchar(500),
    primary key (id),
    constraint uk_room_room_number unique (room_number)
) engine=InnoDB;
