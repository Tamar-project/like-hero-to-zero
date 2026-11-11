# Entwurf und Nachweise für die Fallstudie

## Anforderungen und Abnahmekriterien

| ID | Umfang | Nachweis |
|---|---|---|
| M1 | Öffentliche Länderabfrage ohne Anmeldung | Deutschland auswählen; höchstes vorhandenes Bezugsjahr, Wert, Einheit und Quelle vergleichen |
| M2 | Registrierte Forschende ergänzen Daten | Anmelden, gültigen neuen Land-Jahr-Wert speichern; öffentlich abrufen |
| S1 | Korrektur aus dem Szenariotext | Bestehenden Datensatz bearbeiten; öffentlich geänderten Wert prüfen |
| T1 | Persistenz | Anwendung stoppen und starten; hinzugefügte Daten bleiben erhalten |
| T2 | Schutz der Bearbeitung | Ohne Sitzung `/admin` aufrufen; Weiterleitung zur Anmeldung |
| T3 | Datenqualität | Negativer Wert, fehlende Quelle, Zukunftsjahr und Duplikat werden abgewiesen |
| C1 | Optionale Freigabe | Nicht implementiert; Änderungen sofort sichtbar |

## Navigation

```mermaid
flowchart TD
    A[Öffentliche Länderabfrage] --> B[Anmeldung]
    B --> C[Datenverwaltung]
    C --> D[Neuen Wert erfassen]
    C --> E[Wert korrigieren]
    D --> C
    E --> C
    C -->|Abmelden| A
    C --> A
```

## Datenbankentwurf

```mermaid
erDiagram
    COUNTRY ||--o{ EMISSION : hat
    COUNTRY {
        varchar code PK
        varchar name
    }
    EMISSION {
        bigint id PK
        varchar country_code FK
        integer observation_year
        decimal co2_mt
        varchar source
        varchar updated_by
        timestamp updated_at
        bigint version
    }
    RESEARCHER_ACCOUNT {
        varchar username PK
        varchar password_hash
    }
```

`country_code` und `observation_year` bilden gemeinsam einen eindeutigen Schlüssel. `updated_by` speichert einen Bezeichner (auch „Datenimport“) und ist bewusst kein Fremdschlüssel. Es wird nur der letzte Bearbeiter erfasst, kein Audit-Verlauf. Physische SQL-Typen des tatsächlich erzeugten H2-Schemas zusätzlich überprüfen und im Bericht abbilden.

## UML der anwendungseigenen Beans

```mermaid
classDiagram
    class HeroApplication
    class WebController {
      home()
      login()
      admin()
      create()
      edit()
      add()
      update()
    }
    class EmissionService {
      save()
    }
    class CountryRepository
    class EmissionRepository
    class ResearcherRepository
    class DataInitializer {
      run()
    }
    class SecurityConfig {
      passwordEncoder()
      userDetailsService()
      securityFilterChain()
    }
    class PasswordEncoder
    class UserDetailsService
    class SecurityFilterChain
    WebController --> CountryRepository
    WebController --> EmissionRepository
    WebController --> EmissionService
    EmissionService --> CountryRepository
    EmissionService --> EmissionRepository
    DataInitializer --> CountryRepository
    DataInitializer --> EmissionRepository
    DataInitializer --> ResearcherRepository
    DataInitializer --> PasswordEncoder
    SecurityConfig ..> PasswordEncoder : erzeugt
    SecurityConfig ..> UserDetailsService : erzeugt
    SecurityConfig ..> SecurityFilterChain : erzeugt
    UserDetailsService --> ResearcherRepository
```

Erfasst sind alle selbst definierten Komponenten, die Repository-Proxies und die expliziten `@Bean`-Produkte. Spring-intern automatisch konfigurierte Infrastruktur ist nicht einzeln dargestellt. Country, Emission, Researcher und EmissionForm sind keine Spring-Beans. Die Startkonfiguration HeroApplication aktiviert die automatische Konfiguration und Komponentensuche.

## Geplante Bildschirmnachweise

1. Öffentliche Länderabfrage: Land, Jahr, Wert, Einheit und Quelle sichtbar.
2. Anmeldung und geschützte Übersicht.
3. Formular eines neuen Datensatzes und sichtbare Speicherung.
4. Fehlermeldung eines doppelten Land-Jahr-Paars.
5. Korrektur und aktualisierte öffentliche Anzeige.
6. Tatsächliches H2-Schema und ein gespeicherter Datensatz (IntelliJ-Datenbankansicht; Anwendung ggf. wegen Dateisperre vorher stoppen).
7. Neustart mit erhaltenem Testdatensatz.

Diese Liste bezeichnet noch keine auf dem Mac ausgeführten Nachweise. Screenshots müssen aus der tatsächlich laufenden Anwendung stammen. Testdaten klar als fiktiv kennzeichnen.

## Berichtsgliederung

1. Ausgangssituation und Zielsetzung
2. Anforderungen und Abgrenzung
3. Entwurf von Oberfläche, Navigation, Datenmodell und Architektur
4. Technische Umsetzung und Datenübernahme
5. Prüfung der Funktionen und Persistenz
6. Kritische Bewertung und Fazit

7–10 Seiten Textteil gemäß bereitgestelltem Prüfungsleitfaden; Verzeichnisse und Anhänge separat. Gestaltung gemäß den bereitgestellten IU-Richtlinien. Für die Abgabe Quellen prüfen, aktuelle Zitiervorgaben anwenden, tatsächliche Ergebnisse ergänzen und Repository-URL eintragen.
