# Tayx Visuals (Fabric 1.21.11)

## Die .jar bauen (kostenlos ueber GitHub, dein PC muss nichts kompilieren)
1. Auf github.com anmelden und ein neues Repository erstellen.
2. ZIP entpacken. Im Repository "Add file -> Upload files" und den Inhalt des Ordners
   (src, build.gradle, settings.gradle, gradle.properties) hineinziehen, "Commit changes".
3. "Add file -> Create new file", als Namen `.github/workflows/build.yml` eintippen und den
   Inhalt der Datei build.yml aus der ZIP einfuegen, "Commit changes".
4. Tab "Actions" oeffnen, warten bis der Lauf gruen ist, unten "tayx-visuals-jar" herunterladen.
5. Aus dem Download die `tayx-visuals-2.2.0.jar` (nicht die mit "sources") in `.minecraft/mods`.

Du brauchst nur den Fabric Loader fuer 1.21.11. Die Fabric API ist nicht noetig.

Wird der Lauf rot: den Fehlertext kopieren und schicken.

## Bedienung
- Right Shift: ClickGUI. Linksklick = an/aus, Rechtsklick = Einstellungen mit Mehrfachauswahl und 3D-Vorschau (Cosmetics im Spiel mit F5)
- C gedrueckt halten: Zoom
- Client Chat (Utility, erst einschalten): `#hallo` schreibt nur an Tayx-Nutzer, `#mute name` blendet jemanden aus.
  Ist das Modul AUS, geht `#hallo` ganz normal an den Server. Der Chat laeuft ueber ntfy.sh und ist oeffentlich.
- `#scan` (Client Chat oder Light Border an): zeigt Border-Groesse und Entities in der Naehe
- Pack Mixer: Packs als .zip oder Ordner nach `resourcepacks`, "Neu scannen", Styles waehlen, "Anwenden"
