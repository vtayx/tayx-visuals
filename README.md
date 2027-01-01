# Tayx Visuals (Fabric 1.21.11)

## Die .jar bauen (kostenlos ueber GitHub, dein PC muss nichts kompilieren)
1. Auf github.com anmelden und ein neues Repository erstellen.
2. ZIP entpacken. Im Repository "Add file -> Upload files" und den Inhalt des Ordners
   (src, build.gradle, settings.gradle, gradle.properties) hineinziehen, "Commit changes".
3. "Add file -> Create new file", als Namen `.github/workflows/build.yml` eintippen und den
   Inhalt der Datei build.yml aus der ZIP einfuegen, "Commit changes".
4. Tab "Actions" oeffnen, warten bis der Lauf gruen ist, unten "tayx-visuals-jar" herunterladen.
5. Aus dem Download die `tayx-visuals-2.4.1.jar` (nicht die mit "sources") in `.minecraft/mods`.

Du brauchst nur den Fabric Loader fuer 1.21.11. Die Fabric API ist nicht noetig.

Wird der Lauf rot: den Fehlertext kopieren und schicken.

## Bedienung
- Right Shift: ClickGUI. Linksklick = an/aus, Rechtsklick = Einstellungen mit Mehrfachauswahl und 3D-Vorschau (Cosmetics im Spiel mit F5)
- C gedrueckt halten: Zoom
- `#sky` (No Pack Sky an): zeigt die Sky-Dateien deiner aktiven Packs
- `#scan` (Light Border an): zeigt Border-Groesse und Entities in der Naehe
- Pack Mixer: Packs als .zip oder Ordner nach `resourcepacks`, "Neu scannen", Styles waehlen, "Anwenden"
