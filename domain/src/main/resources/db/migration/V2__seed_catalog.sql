INSERT INTO cars (plate, make, model, owner_name) VALUES
    ('А123ВС63', 'Lada', 'Vesta', 'Ирина Соколова'),
    ('К456МН63', 'Skoda', 'Octavia', 'Илья Морозов');

INSERT INTO repairs (car_id, title, description, status)
SELECT id, 'Замена масла', 'Заменить масло и масляный фильтр', 'NEW'
FROM cars WHERE plate = 'А123ВС63';

INSERT INTO repairs (car_id, title, description, status)
SELECT id, 'Диагностика тормозов', 'Проверить колодки и диски', 'IN_PROGRESS'
FROM cars WHERE plate = 'К456МН63';
