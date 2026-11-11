# Testprotokoll – 26.10.2026

Geprüfte Umgebung: Linux, Java 17, Maven 3.9.11. Die Prüfungen wurden durch ChatGPT ausgeführt, nicht auf dem Mac der Verfasserin. Java 21 ist als Laufzeit vorgesehen; ein eigener Test auf dem Mac bleibt erforderlich.

## Automatisierte Integrationstests

`mvn package`: BUILD SUCCESS. Sechs Tests, null Fehler, null fehlgeschlagene Tests, keine übersprungenen Tests. Quellcode: `src/test/java/de/likeherotozero/HeroTests.java`.

- Öffentliche Anzeige und fehlende Daten: erfolgreich.
- Geschützte Verwaltung, gültige und ungültige Anmeldung: erfolgreich.
- Ansichten und Ablehnung eines POST ohne CSRF-Token: erfolgreich.
- Negativen Wert ablehnen und gültigen neuen Datensatz speichern: erfolgreich.
- Doppeltes Land-Jahr-Paar und Zukunftsjahr ablehnen: erfolgreich.
- Korrektur speichern und veralteten Bearbeitungsstand ablehnen: erfolgreich.

Die Tests verwenden eine getrennte In-Memory-Datenbank. Mockito verwendet den Subclass-MockMaker, damit keine dynamische JVM-Agent-Anbindung nötig ist.

## Laufender Server und Dateipersistenz

Das erzeugte ausführbare JAR wurde in einem separaten Testverzeichnis gestartet. Über echte HTTP-Anfragen wurden Anmeldung, Anlage des fiktiven Deutschland-Wertes 2025 mit 123,456 Mt, Korrektur auf 123,457 Mt, Abmeldung und anschließende öffentliche Anzeige geprüft. Alle Schritte erfolgreich.

Danach wurde der Prozess beendet und das gleiche JAR mit demselben Datenverzeichnis neu gestartet. Der korrigierte Wert 123,457 Mt blieb erhalten: erfolgreich. Die fiktiven Testdaten sind nicht in den mitgelieferten Quelldaten enthalten.

## Grenzen des Nachweises

Ein visueller Browsertest war in der Prüfungsumgebung wegen eines fehlgeschlagenen Browserdownloads nicht möglich. Die HTML-Ansichten wurden serverseitig gerendert und per HTTP geprüft, ihr Layout jedoch nicht visuell abgenommen. Auf dem Mac sind Layout, Bedienung und Start mit Corretto 21 noch zu prüfen und echte Screenshots für den Bericht anzufertigen. Es wurden keine vollständigen Sicherheits-, Last- oder Barrierefreiheitstests durchgeführt.
