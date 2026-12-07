CREATE TABLE vozilo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    registracija VARCHAR(20) NOT NULL,
    marka VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    kategorija VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    godina_proizvodnje INT NOT NULL,
    kilometraza INT NOT NULL,
    kilometraza_poslednjeg_servisa INT NOT NULL,
    dnevna_cena DECIMAL(10, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vozilo_registracija (registracija),
    KEY ix_vozilo_status_kategorija (status, kategorija)
);

CREATE TABLE rezervacija (
    id BIGINT NOT NULL AUTO_INCREMENT,
    vozilo_id BIGINT NOT NULL,
    korisnik VARCHAR(50) NOT NULL,
    datum_od DATE NOT NULL,
    datum_do DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    ukupna_cena DECIMAL(10, 2) NOT NULL,
    kreirana DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY ix_rezervacija_vozilo_termin (vozilo_id, datum_od, datum_do),
    KEY ix_rezervacija_korisnik_status (korisnik, status),
    CONSTRAINT fk_rezervacija_vozilo FOREIGN KEY (vozilo_id) REFERENCES vozilo (id)
);

CREATE TABLE servis (
    id BIGINT NOT NULL AUTO_INCREMENT,
    vozilo_id BIGINT NOT NULL,
    kilometraza INT NOT NULL,
    datum_pocetka DATE NOT NULL,
    datum_zavrsetka DATE NULL,
    opis VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_servis_vozilo FOREIGN KEY (vozilo_id) REFERENCES vozilo (id) ON DELETE CASCADE
);
