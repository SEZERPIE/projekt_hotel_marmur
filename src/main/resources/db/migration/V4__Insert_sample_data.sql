insert into room (room_number, name, capacity, price_per_night, description) values
    ('101', 'Pokój jednoosobowy', 1, 180.00, 'Kameralny pokój z biurkiem do pracy'),
    ('102', 'Pokój jednoosobowy', 1, 180.00, 'Kameralny pokój z widokiem na dziedziniec'),
    ('103', 'Pokój dwuosobowy', 2, 260.00, 'Pokój z łóżkiem małżeńskim'),
    ('104', 'Pokój dwuosobowy', 2, 260.00, 'Pokój z dwoma pojedynczymi łóżkami'),
    ('201', 'Pokój dwuosobowy z balkonem', 2, 300.00, 'Pokój z balkonem od strony miasta'),
    ('202', 'Pokój dwuosobowy z balkonem', 2, 300.00, 'Pokój z balkonem od strony parku'),
    ('203', 'Pokój trzyosobowy', 3, 360.00, 'Pokój z łóżkiem małżeńskim i dostawką'),
    ('301', 'Pokój rodzinny', 4, 450.00, 'Dwa połączone pomieszczenia dla rodziny'),
    ('302', 'Apartament', 2, 550.00, 'Apartament z salonem i aneksem kuchennym'),
    ('515', 'Apartament prezydencki', 4, 1200.00, 'Najlepszy apartament w hotelu - marmurowa łazienka i widok na całe miasto');

insert into guest (first_name, last_name, email, phone) values
    ('Filip', 'Szcześniak', 'filip.szczesniak@merito.pl', '500 100 200'),
    ('Kuba', 'Grabowski', 'kuba.grabowski@merito.pl', '500 200 300'),
    ('Maciej', 'Ruszecki', 'maciej.ruszecki@merito.pl', null),
    ('Oliwia', 'Kiszczak', 'oliwia.kiszczak@merito.pl', null),
    ('Artur', 'Rojek', 'artur.rojek@merito.pl', null),
    ('Dawid', 'Podsiadło', 'dawid.podsiadlo@merito.pl', null),
    ('Daria', 'Zawiałow', 'daria.zawialow@merito.pl', null),
    ('Piotr', 'Łotr', 'piotr.lotr@merito.pl', null);

insert into reservation (room_id, guest_id, check_in, check_out, guests_count, total_price, created) values
    ((select id from room where room_number = '515'), (select id from guest where email = 'filip.szczesniak@merito.pl'),
        '2027-01-10', '2027-01-20', 1, 12000.00, now(6)),
    ((select id from room where room_number = '301'), (select id from guest where email = 'kuba.grabowski@merito.pl'),
        '2027-02-12', '2027-02-15', 2, 1350.00, now(6)),
    ((select id from room where room_number = '103'), (select id from guest where email = 'artur.rojek@merito.pl'),
        '2027-03-01', '2027-03-03', 2, 520.00, now(6)),
    ((select id from room where room_number = '201'), (select id from guest where email = 'maciej.ruszecki@merito.pl'),
        '2027-03-01', '2027-03-04', 1, 900.00, now(6)),
    ((select id from room where room_number = '302'), (select id from guest where email = 'oliwia.kiszczak@merito.pl'),
        '2027-04-10', '2027-04-12', 2, 1100.00, now(6));
