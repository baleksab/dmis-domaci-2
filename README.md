# Vozni park – slojevita SOA aplikacija (indeks 395/2026)

Maven projekat sa dva modula:

- `deo-1` – ručna implementacija: JAX-RS (Jersey + Grizzly), JDBC, HikariCP, MySQL
- `deo-2` – Spring Boot 3.5 + Spring Data JPA (Hibernate)

Oba dela koriste istu šemu (`baza/01-sema.sql`), iste test podatke (`baza/02-podaci.sql`) i isti REST ugovor.
Dokumentacija je u [`dokumentacija/dokumentacija.md`](dokumentacija/dokumentacija.md).

## Pokretanje

Baza (MySQL 8.4 u Dockeru, šema i podaci se učitavaju automatski):

```
docker compose up -d
```

Ponovno kreiranje baze od nule:

```
docker compose down -v
docker compose up -d
```

Build:

```
./mvnw package -DskipTests
```

Deo 1 (port 8080), zaključavanje: `BEZ_ZASTITE`, `PESIMISTICKO` (podrazumevano) ili `OPTIMISTICKO`:

```
./mvnw -pl deo-1 exec:java -DZAKLJUCAVANJE=PESIMISTICKO
```

Deo 2 (port 8081, Swagger UI na http://localhost:8081/swagger-ui.html), zaključavanje: `PESIMISTICKO` ili `OPTIMISTICKO`:

```
./mvnw -pl deo-2 spring-boot:run -Dspring-boot.run.arguments=--app.zakljucavanje=OPTIMISTICKO
```

Testovi dela 2 (potreban je pokrenut Docker, Testcontainers podiže svoju bazu):

```
./mvnw -pl deo-2 test
```

## Klijent za opterećenje

Argumenti: adresa servisa, id vozila, datum početka termina, broj zahteva, oznaka testa.

```
./mvnw -q -pl deo-1 exec:java -Dexec.mainClass=rs.voznipark.klijent.KlijentOpterecenja -Dexec.args="http://localhost:8080 4 2027-01-10 50 deo1-bez-zastite"
./mvnw -q -pl deo-1 exec:java -Dexec.mainClass=rs.voznipark.klijent.KlijentOpterecenja -Dexec.args="http://localhost:8081 5 2027-01-10 50 deo2-pesimisticko"
```

Logovi testova su u `dokumentacija/logovi`.

## Zahtevi

`requests.http` (IntelliJ HTTP Client / VS Code REST Client) prolazi nad oba dela, samo se promeni `@host`
(`http://localhost:8080` za Deo 1, `http://localhost:8081` za Deo 2). Zahtevi su pisani za svežu bazu.
