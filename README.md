# Like Hero To Zero

Lokal ausführbarer Java-Prototyp für Aufgabe 1.1 im Kurs IPWA02-01. Öffentliche Länderabfrage, Anmeldung für ein vorab registriertes wissenschaftliches Konto sowie Hinzufügen und Korrigieren von CO₂-Daten. Die Daten bleiben in einer H2-Dateidatenbank gespeichert.

## Start auf deinem Mac

1. ZIP entpacken. Den Ordner `like-hero-to-zero` an einen dauerhaften Ort verschieben, beispielsweise `Dokumente/Uni`.
2. In IntelliJ: File → Open → den entpackten Ordner auswählen. Falls gefragt, als Maven-Projekt öffnen und dem selbst angeforderten Projekt vertrauen. Dein bisheriges `demo`-Projekt muss nicht gelöscht werden.
3. Als Project SDK dein installiertes Amazon Corretto 21 wählen. Die Code-Zielversion 17 ist absichtlich gesetzt: Der Code läuft auch mit Java 21. Es ist keine weitere Java-Installation nötig.
4. Maven-Import abschließen lassen. Beim ersten Mal ist Internet zum Laden der Bibliotheken erforderlich.
5. `src/main/java/de/likeherotozero/HeroApplication.java` öffnen und das grüne Dreieck neben `main` anklicken.
6. Im Browser http://localhost:8080 öffnen.
7. Falls Port 8080 belegt ist: die alte `DemoApplication` in IntelliJ stoppen.

Alternative im Projektordner: `bash mvnw spring-boot:run`. Tests: `bash mvnw test`.

## Lokaler Demo-Zugang

- Benutzername: `wissenschaft`
- Passwort: `Hero-Lokal-2026!`

Dieses vorab angelegte Konto dient der lokalen Vorführung. Das Passwort wird als BCrypt-Hash in der Datenbank gespeichert. Kein öffentliches Registrierungsformular ist vorgesehen: Die Aufgabenstellung setzt registrierte Forschende voraus. Die Demo-Zugangsdaten sind öffentlich dokumentiert und daher nicht für einen öffentlichen Server geeignet. Die Anwendung bindet standardmäßig ausschließlich an 127.0.0.1. Vor einem öffentlichen Betrieb sind individuelle Konten, sichere Zugangsdaten, HTTPS und ein Betriebs-/Berechtigungskonzept erforderlich. Ein öffentliches Code-Repository bedeutet nicht, dass auch die laufende Anwendung öffentlich gehostet werden muss.

## Bedienung

- Auf der Startseite Land auswählen und „Anzeigen“ klicken. Der Wert mit dem höchsten vorhandenen Bezugsjahr für das gewählte Land wird angezeigt.
- „Datenverwaltung“ führt zur Anmeldung. Danach Land wählen und vorhandene Einträge bearbeiten oder einen neuen Wert ergänzen.
- Einheit durchgängig: Millionen Tonnen CO₂ (Mt). 1 Mt = 1.000.000 Tonnen = 1.000 kt.
- Land, Jahr, Wert und Quelle sind Pflichtangaben. Negative Werte, Jahre in der Zukunft und doppelte Land-Jahr-Paare werden zurückgewiesen. Maximal drei Nachkommastellen.
- Änderungen werden unmittelbar öffentlich sichtbar. Der optionale redaktionelle Freigabeprozess ist nicht umgesetzt.
- Nach dem Speichern abmelden und den öffentlichen Wert prüfen.

## Daten und Speicherung

Mitgeliefert sind 5.375 Datensätze für 215 Länder/Gebiete für die Jahre 2000 bis 2024. Es handelt sich um echte Werte der Kennzahl `co2` aus Our World in Data, ursprüngliche Quelle Global Carbon Budget (2025). Nicht jede Gebietseinheit ist ein souveräner Staat; die Auswahl folgt den im Datensatz vorhandenen dreistelligen ISO-Codes. Regionale OWID-Aggregate wurden ausgeschlossen. Fehlende Werte werden nicht zu Null umgewandelt. Die Anzeige „neuester Wert“ bezieht sich immer auf den lokalen Datenbestand, nicht auf das laufende Kalenderjahr.

Die Kennzahl enthält jährliche territoriale CO₂-Emissionen ohne Landnutzungsänderungen. Andere Treibhausgase und Pro-Kopf-Werte sind nicht enthalten. Der Ausschnitt beginnt bewusst im Jahr 2000; ältere Werte werden nicht importiert. Es erfolgt kein automatischer Online-Abgleich. Datenstand und SHA-256-Prüfsumme des Ausgangsdownloads stehen in `docs/data-provenance.json`; die Originalbeschreibung der Kennzahl in `docs/co2-codebook.json`.

Beim ersten Start erfolgt der Import in `data/hero.mv.db`. Spätere Starts überschreiben vorhandene Daten nicht. Immer aus demselben Projekt-/Arbeitsverzeichnis starten. Der Ordner `data` wird nicht auf GitHub hochgeladen. Zum Neustarttest einen eindeutig als Test gekennzeichneten Eintrag erfassen, Anwendung stoppen und erneut starten. Danach kontrollieren, ob der Eintrag weiterhin vorhanden ist. Testdaten vor Abgabe fachlich bereinigen bzw. eine frische separate Demo-Kopie verwenden.

## Technik

Spring Boot 3.5.16, Spring MVC/Beans, Thymeleaf, Spring Security, Spring Data JPA, Hibernate und H2. Dieses eigenständige Paket verwendet Maven statt des anfänglich angelegten Gradle-Demos; IntelliJ unterstützt beides. Spring Boot 3.5 ist eine bewusste Versionswahl für dieses geprüfte Paket. Dateien der beiden Projekte bitte nicht vermischen.

Controller: HTTP und Ansichten. Service: fachliche Prüfungen und Transaktionen. Repository: Datenzugriff. Entitäten: Country, Emission und Researcher. Optimistische Versionsprüfung verhindert das stille Überschreiben veralteter Bearbeitungsstände. Ein Datenbank-Unique-Constraint sichert die Eindeutigkeit von Land und Jahr zusätzlich ab. POST-Formulare verwenden CSRF-Tokens; die Zugriffskontrolle gilt serverseitig.

## GitHub und Bericht

Ein neues öffentliches Repository anlegen, diesen Projektquellcode einschließlich README und `docs` hochladen. `data`, `target`, `.idea` und persönliche Dateien ausschließen; `.gitignore` ist enthalten. Die IU-Aufgabenstellung und das Kursskript nicht veröffentlichen. Repository-URL und zugehörigen Commit im Bericht nennen.

Das Paket ist ein Prototyp mit Begleitdokumentation, noch kein fertiger 7–10-seitiger Fallstudienbericht. Der Bericht muss die tatsächliche Version, eigene Prüfung, echte Screenshots, Literatur und die erlaubte KI-Unterstützung dokumentieren. Hinweise und Diagrammquellen stehen in `docs/ENTWURF.md`.

## Bekannte Grenzen

Ein lokales Demo-Konto; keine Kontenverwaltung, keine Freigabe, kein vollständiger Änderungsverlauf, keine Migrationen oder Backups. `ddl-auto=update` ist eine Prototyp-Lösung. Länderbezeichnungen entsprechen der englischen Datenquelle. Seiten und Datenmodell sind auf eine Emissionskennzahl ausgerichtet. Eine fachliche Quellenprüfung neu eingetragener Werte erfolgt durch die anmeldete Person. Automatisierte Tests ersetzen keinen vollständigen Sicherheits-, Last- oder Barrierefreiheitstest.

## Quellen und Datenrechte

- Our World in Data: https://github.com/owid/co2-data
- Datendownload: https://owid-public.owid.io/data/co2/owid-co2-data.csv (Abruf 26.10.2026)
- Codebook: https://github.com/owid/co2-data/blob/master/owid-co2-codebook.csv
- Global Carbon Budget (2025): https://globalcarbonbudget.org/
- OWID-eigene Inhalte stehen unter CC BY; bei Drittanbieter-Daten gelten zusätzlich deren ursprüngliche Bedingungen. Quellenangaben und Urheberhinweise bei Weitergabe beibehalten.
- Spring Boot: https://docs.spring.io/spring-boot/3.5/system-requirements.html
- Spring Security: https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/reference/
- H2: https://www.h2database.com/html/features.html

Projektcode, Tests, Gestaltung und Dokumentationsentwürfe wurden mit ChatGPT erstellt. Nutzung und eigene Überprüfung entsprechend den geltenden IU-Regeln offenlegen.
