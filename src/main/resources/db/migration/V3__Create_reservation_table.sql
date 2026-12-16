create table reservation (
    id bigint not null auto_increment,
    room_id bigint not null,
    guest_id bigint not null,
    check_in date not null,
    check_out date not null,
    guests_count int not null,
    total_price decimal(10, 2) not null,
    created datetime(6) not null,
    primary key (id),
    constraint fk_reservation_room foreign key (room_id) references room (id),
    constraint fk_reservation_guest foreign key (guest_id) references guest (id),
    index idx_reservation_room_dates (room_id, check_in, check_out)
) engine=InnoDB;
