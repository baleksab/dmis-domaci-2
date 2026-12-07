INSERT INTO vozilo (registracija, marka, model, kategorija, status, godina_proizvodnje, kilometraza, kilometraza_poslednjeg_servisa, dnevna_cena) VALUES
('BG-395-01', 'Skoda', 'Fabia 395', 'MALO', 'DOSTUPNO', 2021, 41200, 40000, 3500.00),
('BG-395-02', 'Skoda', 'Octavia 395', 'SREDNJE', 'DOSTUPNO', 2022, 30500, 30000, 4500.00),
('BG-395-03', 'Toyota', 'Corolla 395', 'SREDNJE', 'DOSTUPNO', 2023, 12000, 10000, 4800.00),
('BG-395-04', 'Dacia', 'Duster 395', 'SUV', 'DOSTUPNO', 2020, 88000, 80000, 5200.00),
('BG-395-05', 'Kia', 'Sportage 395', 'SUV', 'DOSTUPNO', 2024, 9000, 0, 6500.00),
('BG-395-06', 'Renault', 'Clio 395', 'MALO', 'DOSTUPNO', 2019, 120500, 120000, 3000.00),
('BG-395-07', 'Fiat', 'Ducato 395', 'KOMBI', 'DOSTUPNO', 2021, 75000, 70000, 7500.00),
('BG-395-08', 'Volkswagen', 'Transporter 395', 'KOMBI', 'NA_SERVISU', 2018, 150000, 140000, 8000.00),
('BG-395-09', 'Peugeot', '208 395', 'MALO', 'VAN_UPOTREBE', 2015, 210000, 200000, 2500.00),
('BG-395-10', 'Hyundai', 'Tucson 395', 'SUV', 'DOSTUPNO', 2022, 59500, 50000, 6000.00);

INSERT INTO rezervacija (vozilo_id, korisnik, datum_od, datum_do, status, ukupna_cena, kreirana) VALUES
(10, 'korisnik395_1', '2026-11-27', '2026-11-30', 'AKTIVNA', 18000.00, '2026-11-20 10:00:00'),
(1, 'korisnik395_1', '2026-12-10', '2026-12-12', 'AKTIVNA', 7000.00, '2026-11-21 11:00:00'),
(2, 'korisnik395_2', '2026-12-05', '2026-12-08', 'AKTIVNA', 13500.00, '2026-11-22 12:00:00'),
(3, 'korisnik395_3', '2026-11-01', '2026-11-03', 'ZAVRSENA', 9600.00, '2026-10-25 09:00:00'),
(4, 'korisnik395_2', '2026-12-01', '2026-12-03', 'OTKAZANA', 10400.00, '2026-11-23 15:30:00');

INSERT INTO servis (vozilo_id, kilometraza, datum_pocetka, datum_zavrsetka, opis) VALUES
(3, 10000, '2026-06-01', '2026-06-02', 'Redovan servis 395'),
(8, 150000, '2026-11-25', NULL, 'Automatski servis posle 10000 km');
