# F1 Race Center

Forma–1-es adatbázis-kezelő webalkalmazás – Java alkalmazások gyakorlati beadandó, Neumann János Egyetem, 2026.

## Készítők

- Tóth Szabolcs – TB8BGC
- Wéber Dominik – FL6KPT

## Funkciók

- Reszponzív főoldal, regisztráció, bejelentkezés és kijelentkezés.
- Nagydíjak, pilóták és versenyeredmények böngészése és keresése.
- Kapcsolatfelvételi űrlap szerveroldali validációval és adatbázisba mentéssel.
- Bejelentkezéshez kötött üzenetlista, fordított időrendben.
- Interaktív Chart.js diagramok.
- Adminisztrátori vezérlőpult és pilóta CRUD.
- REST API jogosultságkezeléssel, Postman tesztgyűjteménnyel.

## Technológiák

Java 25, Spring Boot 4.2.0, Spring MVC, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, Maven, H2, MySQL, MariaDB, HTML, CSS, JavaScript, Chart.js és HTML5 UP TXT sablon.

## Gyors indítás (oktatói Demo környezet)

Szükséges: JDK 25, Git (klónozáshoz), valamint internetkapcsolat az első Maven-függőségletöltéshez. Külön Maven-telepítés és MySQL-szerver nem szükséges.

```powershell
git clone https://github.com/szaTB8BGC/JavaGyakorlatiBeadando2026.git
cd JavaGyakorlatiBeadando2026
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Linux/macOS alatt:

```bash
chmod +x mvnw
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Böngésző: http://localhost:8080/

A Demo profil automatikusan létrehozza a memóriában működő H2-adatbázist, betölti a Forma–1-es adatokat, a két tesztfiókot és az öt mintaüzenetet. Az alkalmazás leállításakor a demóban végzett módosítások elvesznek. A következő indítás tiszta tesztkörnyezetet hoz létre.

| Kezdeti adatok | Darabszám |
|---|---:|
| Nagydíjak | 756 |
| Pilóták | 801 |
| Versenyeredmények | 2259 |
| Mintaüzenetek | 5 |
| Tesztfiókok | 2 |

## Oktatói tesztfiókok

| Felhasználónév | Jelszó | Szerepkör |
|---|---|---|
| `demo_user` | `DemoUser2026!` | USER |
| `demo_admin` | `DemoAdmin2026!` | ADMIN |

Ezek nyilvános, kizárólag helyi Demo tesztfiókok. Nem éles szerverhez tartozó hozzáférési adatok.

## Oldalak és jogosultságok

| Útvonal | Látogató | USER | ADMIN |
|---|---|---|---|
| `/` | Igen | Igen | Igen |
| `/adatbazis` | Igen | Igen | Igen |
| `/diagram` | Igen | Igen | Igen |
| `/kapcsolat` | Igen | Igen | Igen |
| `/rest` | Igen | Igen | Igen |
| `/messages` | Nem | Igen | Igen |
| `/crud` | Nem | Nem | Igen |
| `/admin` | Nem | Nem | Igen |

A webes REST oldal lekérdezésre szolgál. Az adminisztrátori módosítások a CRUD felületen vagy a REST API-n végezhetők el.

## REST API

Alap URL: `http://localhost:8080/api/pilotak`

| Metódus | Útvonal | Jogosultság | Sikeres státusz |
|---|---|---|---|
| GET | `/api/pilotak` | Nyilvános | 200 |
| GET | `/api/pilotak/{az}` | Nyilvános | 200 |
| POST | `/api/pilotak` | ADMIN | 201 |
| PUT | `/api/pilotak/{az}` | ADMIN | 200 |
| DELETE | `/api/pilotak/{az}` | ADMIN | 204 |

A módosító REST-kérések HTTP Basic hitelesítést használnak. A példák kizárólag a helyi Demo környezethez készültek.

### cURL példák (Windows PowerShell)

```powershell
curl.exe http://localhost:8080/api/pilotak/1
```

Pilóta létrehozása:

```powershell
$body = '{"nev":"Teszt Pilota","nem":"F","szuldat":"2000-01-01","nemzet":"magyar"}'
$body | curl.exe -u 'demo_admin:DemoAdmin2026!' -H 'Content-Type: application/json' --data-binary '@-' http://localhost:8080/api/pilotak
```

Módosítás és törlés esetén a létrehozás válaszában kapott `az` értéket kell használni.

### Postman automatikus tesztelés

1. Indítsd el az alkalmazást Demo profilban.
2. Importáld a `postman/F1_Race_Center.postman_collection.json` fájlt.
3. Válaszd a Run collection lehetőséget, Functional / Local módot, egy iterációval.
4. Futtasd mind a tíz kérést sorrendben. Javasolt a tárolt sütik mellőzése.

A gyűjtemény automatikusan továbbadja az új pilóta azonosítóját a módosítási és törlési teszteknek.

| Teszt | Elvárt HTTP-kód |
|---|---:|
| Összes pilóta lekérdezése | 200 |
| Egy pilóta lekérdezése | 200 |
| Létrehozás | 201 |
| Módosítás | 200 |
| Törlés | 204 |
| Törölt pilóta lekérdezése | 404 |
| Hitelesítés nélküli törlés | 401 |
| USER szerepkörű törlés | 403 |
| Hibás adatok beküldése | 400 |
| Hivatkozott pilóta törlése | 409 |

A negatív teszteknél a 4xx válaszkód az elvárt működést jelzi.

## Adatbázisprofilok

| Profil | Adatbázis | Cél |
|---|---|---|
| `demo` (alapértelmezett) | H2 | Helyi oktatói tesztelés |
| `local` | MySQL | Fejlesztés |
| `rivendell` | MariaDB | Egyetemi szerveres telepítés |

A `local` profil külön MySQL-adatbázist és megfelelő jogosultságú felhasználót igényel. Beállításai: `MYSQL_HOST`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`. Az utolsó változóban a saját jelszót kell megadni, nem a forráskódba írni. A szerverprofil külön, nem nyilvános konfigurációt igényel. A Rivendell telepítése még nincs véglegesítve.

## Projekt felépítése

```text
src/main/java/com/example/gyakbeadando26/
    config/       Biztonság és Demo inicializálás
    controller/   Webes és REST vezérlők
    entity/       Adatbázis-entitások
    repository/   Adatbázis-hozzáférés
src/main/resources/
    data/         Demo SQL-adatok
    static/       Stílusok, képek, JavaScript
    templates/    Thymeleaf sablonok
postman/          REST API tesztgyűjtemény
pom.xml           Maven-konfiguráció
```

## Források

- Forma–1 adatállomány: az oktató által biztosított adatbázis.
- HTML5 UP TXT sablon: https://html5up.net/txt
- Chart.js: https://www.chartjs.org/
- Spring Boot: https://spring.io/projects/spring-boot

A projekt oktatási célra készült. A felhasznált külső összetevőkre azok saját licencfeltételei vonatkoznak.

## Szerveroldali telepítés

Az alkalmazás sikeresen telepítésre került a Neumann
János Egyetem Rivendell Linux-szerverére.

- Weboldal: http://rivendell.nje.hu:9443/fl6kpt/
- Operációs rendszer: Debian Linux
- Java: 25.0.5
- Apache Tomcat: 11.0.7
- Spring Boot: 4.2.0
- Adatbázis: MariaDB 11.8.6
- WAR-fájl: fl6kpt.war
- Aktív Spring-profil: rivendell

A REST API mind a tíz automatizált Postman-tesztje
sikeresen teljesült H2 és MariaDB környezetben is.

A szerveroldali hozzáférési adatokat a nyilvános
GitHub repository nem tartalmazza.