# Projekat 2 – Slojevita SOA aplikacija: Vozni park

Student: indeks **395/2026** (neparan indeks → domen *Vozni park*), poslednja cifra **c = 5**.

## 1. Parametri poslovnih pravila

| Parametar | Formula | Vrednost |
|---|---|---|
| Prag za servis | 5.000 + c × 1.000 km od poslednjeg servisa | **10.000 km** |
| Najduži termin | 3 + (c mod 4) dana | **4 dana** |
| Kapacitet | 10 + c vozila u voznom parku | **15 vozila** |
| Dodatno pravilo | c neparno | **korisnik najviše 2 aktivne rezervacije** |

Parametri su na jednom mestu u oba dela (`servis/Pravila.java`) i računaju se iz konstante `C`, pa se izmena pravila
na odbrani svodi na promenu jedne vrednosti.

Test podaci (`baza/02-podaci.sql`) sadrže broj indeksa u registracijama (`BG-395-01`…), nazivima modela
(`Fabia 395`…) i korisničkim imenima (`korisnik395_1`…). Klijent za opterećenje pravi korisnike
`korisnik395_<oznaka>_<i>`.

## 2. Arhitektura i REST ugovor

```
deo-1:  rest (JAX-RS resursi, ExceptionMapper) → servis (pravila, transakcija) → dao (JDBC) → MySQL
deo-2:  rest (@RestController, @RestControllerAdvice) → servis (@Transactional) → repozitorijum (Spring Data JPA) → MySQL
```

| Metod | Putanja | Opis | Statusi |
|---|---|---|---|
| GET | `/api/vozila?page=&size=&status=&kategorija=` | straničena lista sa filterom | 200, 400 |
| GET | `/api/vozila/{id}` | jedno vozilo | 200, 404 |
| POST | `/api/vozila` | novo vozilo | 201, 400, 409 |
| PUT | `/api/vozila/{id}` | izmena vozila | 200, 400, 404, 409 |
| DELETE | `/api/vozila/{id}` | brisanje vozila bez rezervacija | 204, 404, 409 |
| GET | `/api/vozila/{id}/servisi` | istorija servisa | 200, 404 |
| POST | `/api/vozila/{id}/servis/zavrsetak` | završetak servisa | 200, 404, 409 |
| GET | `/api/rezervacije?page=&size=&status=&voziloId=` | straničena lista rezervacija | 200, 400 |
| GET | `/api/rezervacije/{id}` | jedna rezervacija | 200, 404 |
| POST | `/api/rezervacije` | rezervacija vozila za termin | 201, 400, 404, 409 |
| POST | `/api/rezervacije/{id}/otkazivanje` | otkazivanje rezervacije | 200, 404, 409 |
| POST | `/api/rezervacije/{id}/vracanje` | vraćanje vozila sa kilometražom | 200, 400, 404, 409 |

Lista se vraća kao `{"sadrzaj":[...],"strana":0,"velicina":10,"ukupno":8,"ukupnoStrana":1}`, a greška kao
ProblemDetail (RFC 9457): `{"type":"about:blank","title":"Conflict","status":409,"detail":"...","instance":"/api/..."}`.

`requests.http` sadrži 22 zahteva (uspešni slučajevi, 400, 404 i 409). Puštena je nad oba dela, svaki put nad
svežom bazom. Svih 22 zahteva vraća isti status u oba dela, a JSON odgovori za liste, servise i greške su
identični bajt po bajt.

## 3. Odluke o specifikaciji (nedoslednosti i nepotpunosti)

1. **Termin od–do.** Termin je poluotvoren interval `[datumOd, datumDo)`, trajanje je `datumDo − datumOd` dana
   i mora biti od 1 do 4 dana. Dva termina se preklapaju ako `postojeci.od < novi.do && novi.od < postojeci.do`.
   Vozilo vraćeno na dan `datumDo` može od istog dana da se iznajmi ponovo. Početak u prošlosti daje 400.
2. **„Kapacitet 10 + c vozila u voznom parku"** je za Vozni park tumačen kao najveći broj vozila u bazi (15):
   dodavanje 16. vozila daje 409. Specifikacija ipak kaže da je ograničeni resurs *termin vozila*, pa test
   konkurentnosti gađa rezervaciju istog vozila u istom terminu.
3. **Korisnik** nije entitet u opisu domena (vozila, rezervacije, servisi, kilometraža), a pravilo „jedan korisnik
   najviše 2 aktivne rezervacije" ga traži. Korisnik je zato korisničko ime (`korisnik`) u rezervaciji.
   Aktivne su samo rezervacije sa statusom `AKTIVNA`. Otkazane i završene se ne broje.
4. **Format greške.** Deo A traži „jedinstven JSON format" preko `ExceptionMapper`-a, Deo B traži `ProblemDetail`, a
   ista Postman kolekcija mora da prođe nad oba dela. Zato i Deo A vraća ProblemDetail oblik
   (`application/problem+json`).
5. **Straničenje.** JSON koji Spring pravi od `Page` objekta nije stabilan ugovor i razlikuje se od onoga što
   Deo A može ručno da napravi. Oba dela zato vraćaju isti `StranaDto`. Parametri su `page` (od 0) i `size`
   (1–100). Pogrešna vrednost daje 400.
6. **Neispravan query parametar.** JAX-RS po specifikaciji vraća 404 za neispravan `@QueryParam` (npr. `status=XYZ`),
   a Spring vraća 400. Deo A mapira `ParamException` na 400, da bi ugovor bio isti.
7. **Kilometraža** se zadaje pri dodavanju vozila, a posle toga se menja samo vraćanjem vozila. PUT je ignoriše,
   jer bi se inače mogao zaobići prag za servis. Nova kilometraža ne sme biti manja od trenutne (400).
8. **Automatski servis.** Kada pri vraćanju `kilometraza − kilometrazaPoslednjegServisa ≥ 10.000`, vozilo prelazi u
   status `NA_SERVISU` i upisuje se red u tabelu `servis`. Specifikacija ne kaže kako se servis završava, pa je
   dodat `POST /api/vozila/{id}/servis/zavrsetak`: vozilo postaje `DOSTUPNO`, a brojač se resetuje.
   Vozilo koje nije `DOSTUPNO` ne može da se rezerviše (409). Postojeće buduće rezervacije vozila koje ode na
   servis se ne menjaju (svesno pojednostavljenje).
9. **Brisanje vozila** sa bilo kojom rezervacijom daje 409 (čuva se istorija). Servisi se brišu kaskadno.
10. **Novac i datumi.** Cena je `DECIMAL(10,2)` / `BigDecimal`: ukupna cena = dnevna cena × broj dana. Datumi su
    `DATE`/`DATETIME` ↔ `LocalDate`/`LocalDateTime`.
11. **Izbor verzije servisa** se zadaje konfiguracijom, bez menjanja koda: `ZAKLJUCAVANJE` u Delu A
    (`BEZ_ZASTITE`, `PESIMISTICKO`, `OPTIMISTICKO`) i `app.zakljucavanje` u Delu B (`PESIMISTICKO`, `OPTIMISTICKO`).
12. **Enum kolone** su `VARCHAR(20)`, a ne MySQL `ENUM`, da bi dodavanje vrednosti bilo bez `ALTER TABLE`. Zbog
    `ddl-auto=validate` u Delu B to traži `@JdbcTypeCode(SqlTypes.VARCHAR)`, jer Hibernate 6 za `EnumType.STRING`
    na MySQL-u očekuje tip `enum`.

## 4. Deo A – ručna implementacija

- **Jedna operacija = jedna konekcija = jedna transakcija.** Klasa `baza/Transakcija` uzima konekciju iz Hikari
  pula u try-with-resources bloku, isključuje autocommit, izvršava ceo posao servisa i radi `commit`. Kod bilo
  kakvog izuzetka radi `rollback`. Servis prosleđuje istu `Connection` svim DAO metodama
  (`voziloDao.nadji(konekcija, id)` …). To je ručna verzija onoga što `@Transactional` radi u Delu B. Metoda
  `citaj` dodatno postavlja `setReadOnly(true)`, što odgovara `readOnly = true`.
- Kada bi svaki DAO otvarao svoju konekciju, provera preklapanja i INSERT bi bili u različitim transakcijama.
  Između njih bi mogao da upadne drugi zahtev, a delimičan neuspeh (npr. status rezervacije promenjen, a
  kilometraža vozila nije) ne bi mogao da se poništi.
- REST sloj vraća samo DTO zapise (`dto/*`). Entiteti (`model/*`) ne izlaze iz servisa.
- Greške: `NijePronadjenoException` → 404, `KonfliktException` → 409, `NeispravanZahtevException`, neispravan JSON i
  neispravan parametar → 400, ostalo → 500. Sve ide kroz jedan `MaperIzuzetaka`.
- Dinamički WHERE za filtere pravi mala klasa `dao/Filter`: dodaje uslov samo za parametre koji nisu `null`,
  uvek sa `?` parametrima, bez spajanja vrednosti u SQL.

## 5. Deo B – Spring Boot + JPA

- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate samo proverava da entiteti odgovaraju šemi iz
  `baza/01-sema.sql`. `update`/`create` bi menjali šemu, pa Deo A i Deo B ne bi više delili istu bazu.
  Prilagođeno u entitetima: imena kolona preko podrazumevane snake_case strategije (`kilometrazaPoslednjegServisa`
  → `kilometraza_poslednjeg_servisa`), `@JdbcTypeCode(VARCHAR)` za enum-e, `@Version` na postojećoj koloni
  `version BIGINT NOT NULL DEFAULT 0`, `@ManyToOne(fetch = LAZY)` na `vozilo_id`, `precision/scale` za `DECIMAL`.
- Repozitorijumi: izvedeni upiti (`countByKorisnikAndStatus`, `existsByRegistracijaAndIdNot`, `existsByVoziloId`,
  `findByVoziloIdOrderById`, `findByVoziloIdAndDatumZavrsetkaIsNull`), JPQL `@Query` (`postojiPreklapanje`,
  `nadjiSaVozilom` sa `join fetch`), filtriranje preko `Specification` (`Specifikacije`) i straničenje preko
  `Pageable`.
- Servisi su `@Transactional(readOnly = true)` na nivou klase, a metode koje menjaju podatke imaju `@Transactional`.
- Validacija: Bean Validation na DTO zapisima (`@NotBlank`, `@Positive`, `@FutureOrPresent`…) i na parametrima
  straničenja (`@Min`, `@Max`). Poslovna pravila (trajanje termina, kapacitet, preklapanje) su u servisu.
- `GlobalniHandler` (`@RestControllerAdvice` + `ResponseEntityExceptionHandler`) vraća `ProblemDetail`.
  `OptimisticLockingFailureException` i `PessimisticLockingFailureException` daju 409.
- N+1: `open-in-view=false`, a lista rezervacija koristi `@EntityGraph(attributePaths = "vozilo")` na
  `findAll(Specification, Pageable)`, pa se vozila učitavaju u istom upitu (vidi poglavlje 7).
- OpenAPI: `springdoc-openapi`, `/swagger-ui.html`, `@Tag` i `@Operation` na kontrolerima.
- Testovi (12, svi prolaze, baza preko Testcontainers MySQL 8.4 sa istom šemom i podacima):
  - `@DataJpaTest` `RepozitorijumTest` (5): Specification filter, jedinstvena registracija, JPQL preklapanje
    termina (uključujući granicu `[od, do)`), izvedeni upit, `@EntityGraph` (vozilo inicijalizovano).
  - `@WebMvcTest` `VoziloKontrolerTest` (5): 200 sa stranicom, 404/400/409 kao ProblemDetail, Bean Validation
    zaustavlja zahtev pre servisa.
  - Integracioni `PesimistickoZakljucavanjeTest` i `OptimistickoZakljucavanjeTest`: 50 niti istovremeno rezerviše
    isto vozilo u istom terminu, očekuje se tačno 1 uspeh, 49 odbijenih i 1 aktivna rezervacija u bazi.

## 6. Test konkurentnosti

Klijent `deo-1/.../klijent/KlijentOpterecenja` pravi 50 zahteva za **isto vozilo u istom terminu**
(2027-01-10 – 2027-01-12), svaki od drugog korisnika (da pravilo „2 aktivne" ne bi uticalo). Svi zadaci u
`ExecutorService`-u čekaju na `CountDownLatch`, pa kreću istovremeno. Klijent beleži status svakog odgovora
i poruku greške. Na kraju čita stanje iz baze (`GET /api/rezervacije?status=AKTIVNA&voziloId=`) i broji
aktivne rezervacije koje se preklapaju sa terminom. Isti klijent je pušten nad oba dela, a logovi su u
`dokumentacija/logovi/`.

### Rezultati

| Deo | Verzija | Uspešnih (201) | Odbijenih (409) | Od toga „već rezervisano" | Od toga konflikt verzije / zaključavanja | Aktivnih rezervacija u bazi | Trajanje |
|---|---|---|---|---|---|---|---|
| A | bez zaštite | **20** | 30 | 30 | 0 | **20 – GREŠKA** | 222 ms |
| A | pesimističko (`SELECT … FOR UPDATE`) | 1 | 49 | 49 | 0 | 1 | 237 ms |
| A | optimističko (kolona `version`) | 1 | 49 | 30 | 19 | 1 | 178 ms |
| B | pesimističko (`@Lock(PESSIMISTIC_WRITE)`) | 1 | 49 | 49 | 0 | 1 | 507 ms |
| B | optimističko (`@Version`, `OPTIMISTIC_FORCE_INCREMENT`) | 1 | 49 | 30 | 19 | 1 | 355 ms |

Vremena su iz jednog pokretanja, pa služe samo za grubo poređenje. Deo B je pokrenut neposredno posle starta
aplikacije, dok JIT još nije zagrejan.

### Objašnjenje

**Bez zaštite.** Operacija je „proveri pa upiši": `SELECT` preklapanja, pa `INSERT`. MySQL (InnoDB) radi na
podrazumevanom nivou **REPEATABLE READ**, a običan `SELECT` je *konzistentno čitanje iz snimka* bez ikakvih
zaključavanja. Dvadeset transakcija koje su istovremeno bile između provere i upisa nisu videle tuđe
nekomitovane (pa ni kasnije komitovane) redove. Svaka je zaključila da je termin slobodan i upisala svoju
rezervaciju. Ostalih 30 je stiglo posle tih commit-ova i dobilo 409. Broj „probijenih" zahteva zavisi od veličine
pula (20 konekcija) i rasporeda niti, ali greška se javlja u svakom pokretanju. **READ COMMITTED** ne pomaže
iz istog razloga. **SERIALIZABLE** bi sprečio grešku: InnoDB tada svaki običan `SELECT` pretvara u
`SELECT … FOR SHARE` sa next-key (gap) zaključavanjem opsega indeksa `ix_rezervacija_vozilo_termin`. Dve
transakcije bi držale deljeni lock na istom opsegu, a `INSERT` jedne bi čekao na drugu. MySQL bi to prepoznao
kao deadlock i poništio jednu od njih. Ispravnost bi se dobila, ali preko grešaka 1213 koje bi takođe trebalo
mapirati na 409 ili ponoviti, uz veće zaključavanje svih upita u aplikaciji.

**Pesimističko.** Prvi upit u transakciji je `SELECT … FROM vozilo WHERE id = ? FOR UPDATE`. On uzima
ekskluzivni lock na redu vozila, pa se sve rezervacije istog vozila izvršavaju jedna po jedna. Bitna sitnica je
da je `FOR UPDATE` *zaključavajuće* čitanje i ne pravi snimak. Snimak za REPEATABLE READ nastaje tek pri prvom
običnom `SELECT`-u (provera preklapanja), dakle *posle* dobijanja lock-a. Zato transakcija koja je čekala vidi
rezervaciju koju je pobednik upravo komitovao. Svih 49 odbijenih ima istu, jasnu poruku: „već rezervisano".

**Optimističko (Deo A).** Vozilo se čita bez zaključavanja, zajedno sa `version`. Posle provera ide
`UPDATE vozilo SET version = version + 1 WHERE id = ? AND version = ?`, pa tek onda `INSERT`. UPDATE je
*trenutno čitanje*: čeka lock pobednika i posle njegovog commit-a vidi novu verziju, pa menja 0 redova → 409.
U logu se vide dve grupe: 19 transakcija je počelo pre commit-a pobednika i palo je na proveri verzije, a 30 je
počelo kasnije i već je videlo rezervaciju. Redosled (UPDATE verzije pre INSERT-a) je izabran namerno. INSERT u
`rezervacija` zbog stranog ključa uzima deljeni lock na redu vozila, pa bi obrnuti redosled doveo do deadlock-a.

**Optimističko (Deo B).** `@Lock(OPTIMISTIC_FORCE_INCREMENT)` čita vozilo bez lock-a, a Hibernate povećava
verziju tek pri commit-u, **posle** INSERT-a rezervacije (u Hibernate logu: 20 × `insert into rezervacija`,
pa 20 × `update vozilo set version=? where id=? and version=?`). Tačno taj redosled smo u Delu A izbegli. U ovom
pokretanju je 19 transakcija držalo deljeni lock (FK provera) i tražilo ekskluzivni za `update version`, pa je MySQL
prijavio 19 deadlock-ova („Deadlock found when trying to get lock"). Spring ih prevodi u
`PessimisticLockingFailureException`, a handler ih vraća kao 409. Rezultat je ispravan (1 rezervacija), ali je
put do njega skuplji nego u Delu A.

**Kada koje zaključavanje.** Pesimističko je bolje kada se mnogo zahteva otima o isti red (kao ovde: 50 zahteva
za isti termin). Zahtevi čekaju u redu, nema uzaludnog rada ni deadlock-ova, a odbijeni dobijaju tačan razlog.
Cena je držanje lock-a tokom transakcije i čekanje. Optimističko je bolje kada su sukobi retki (različita vozila
i termini). Ništa se ne zaključava pri čitanju, pa je propusnost veća, a sukob se otkriva tek na kraju i
klijent treba da ponovi. U rezultatima je optimistička verzija bila najbrža u Delu A, ali je skoro polovina
odbijanja bila „pokušajte ponovo", a u Delu B se pojavili deadlock-ovi.

## 7. Poređenje Dela A i Dela B

### SQL upiti

| Operacija | Deo A (ručno) | Deo B (Hibernate log, `org.hibernate.SQL=debug`) |
|---|---|---|
| Lista vozila sa filterom | `SELECT id, registracija, … FROM vozilo WHERE status = ? AND kategorija = ? ORDER BY id LIMIT ? OFFSET ?` + `SELECT COUNT(*) FROM vozilo WHERE status = ? AND kategorija = ?` | `select v1_0.id,v1_0.dnevna_cena,…,v1_0.version from vozilo v1_0 where v1_0.status=? and v1_0.kategorija=? order by v1_0.id limit ?,?` (count upit se preskače kada je prva strana nepotpuna) |
| Lista rezervacija | `SELECT r.id, …, v.registracija … FROM rezervacija r JOIN vozilo v ON v.id = r.vozilo_id WHERE r.status = ? ORDER BY r.id LIMIT ? OFFSET ?` | `select r1_0.id,…,v1_0.id,…,v1_0.version from rezervacija r1_0 join vozilo v1_0 on v1_0.id=r1_0.vozilo_id where r1_0.status=? order by r1_0.id limit ?,?` + `select count(r1_0.id) from rezervacija r1_0 where r1_0.status=?` |
| Zaključavanje vozila | `SELECT … FROM vozilo WHERE id = ? FOR UPDATE` | `select v1_0.id,…,v1_0.version from vozilo v1_0 where v1_0.id=? for update` |
| Provera preklapanja | `SELECT 1 FROM rezervacija WHERE vozilo_id = ? AND status = ? AND datum_od < ? AND ? < datum_do` | `select count(r1_0.id)>0 from rezervacija r1_0 where r1_0.vozilo_id=? and r1_0.status='AKTIVNA' and r1_0.datum_od<? and ?<r1_0.datum_do` |
| Optimistička provera | `UPDATE vozilo SET version = version + 1 WHERE id = ? AND version = ?` (pre INSERT-a) | `update vozilo set version=? where id=? and version=?` (pri commit-u, posle INSERT-a) |

N+1: bez `@EntityGraph` bi lista od 10 rezervacija napravila 1 upit za rezervacije i do 10 upita
`select … from vozilo where id=?` (po jedan za svako vozilo, pri pristupu `getVozilo().getRegistracija()` u DTO
mapiranju). Sa `@EntityGraph` je to jedan upit sa `join`, isto kao ručno pisan JOIN u Delu A. Hibernate bira sve
kolone vozila (i one koje DTO ne koristi), a ručni upit samo `registracija`.

### Broj linija koda po sloju (bez praznih linija)

| Sloj | Deo A | Deo B |
|---|---|---|
| REST | 204 (resursi, `MaperIzuzetaka`, Jackson konfiguracija) | 186 (kontroleri, `GlobalniHandler`) |
| Servis | 292 (+ `Transakcija` 37) | 250 |
| Pristup podacima | 353 (DAO sa ručnim SQL-om i mapiranjem `ResultSet`-a) | 92 (repozitorijumi i `Specifikacije`) |
| Model | 59 (record-i) | 261 (JPA entiteti sa anotacijama, get/set) |
| DTO | 101 | 115 |
| Izuzeci | 25 | 18 |
| Pokretanje | 60 (ručno povezivanje objekata, Hikari, Grizzly) | 13 |
| **Ukupno (main)** | **1131** (+ klijent za opterećenje 99) | **935** |
| Testovi | – | 235 |

Najveća razlika je u sloju pristupa podacima: 353 linije ručnog SQL-a naspram 92 linije interfejsa i
specifikacija. Deo B zauzvrat ima duže entitete i manje kontrole nad generisanim SQL-om (redosled UPDATE-a pri
commit-u, kolone u SELECT-u).

### Konkurentnost

Obe zaštite rade u oba dela (po 1 rezervacija od 50 zahteva). Pesimističko zaključavanje se ponaša isto, jer
oba dela šalju isti `SELECT … FOR UPDATE`. Optimističko se razlikuje: u Delu A smo sami odredili redosled upita i
nema deadlock-ova, a u Delu B Hibernate povećava verziju na kraju transakcije pa se javljaju deadlock-ovi, koje
aplikacija mora da prevede u 409.
