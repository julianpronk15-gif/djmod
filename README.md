# DJ Mod - Fabric, Minecraft 26.4 (fase 2)

## Jar maken
Windows (makkelijkst): dubbelklik `bouw-jar.bat`. Het jar verschijnt op je bureaublad.
Optie A (geen installatie): zet deze map in een GitHub-repo -> tabblad Actions -> "build" -> download artifact `djmod-jar`
  (gebruik het .jar-bestand zonder "-sources").
Optie B: JDK 25 + Gradle 9.8: `gradle build` -> build/libs/djmod-0.1.0.jar

## Modrinth-instance
Fabric-instance voor 26.4 + Fabric API, daarna het jar in de mods-map slepen.

## Spelen
1. Stroomkast (Power Outlet) plaatsen. Alles moet via Stroomkabel hiermee verbonden zijn (evt. via Rack).
2. DJ-mixer + Speakers: verbind met XLR-kabel (direct of via Rack). Mixer en speakers hebben stroom nodig.
3. Lichtmixer: XLR naar de DJ-mixer (de beat) en XLR naar de Discolampen. Lampen en lichtmixer hebben stroom nodig.
4. DJ-mixer rechtsklik = start/stop, sneak+klik = volgend nummer.
   Lichtmixer rechtsklik = show aan/uit, sneak+klik = diagnose.
5. Kabel: klik op apparaat 1, dan apparaat 2. Sneak+klik met kabel = kabels losmaken.
6. Kassa binnen 12 blokken van een spelende DJ-mixer verdient munten; rechtsklik om op te halen.
7. Winkel: sneak+klik = ander product, klik = kopen.
Eigen muziek: assets/djmod/sounds/music/track_1.ogg (2, 3). BPM/lengte in ModSounds.java.
