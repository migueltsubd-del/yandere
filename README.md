# Anime Legends Mod (Minecraft Java 1.21.1 - NeoForge + GeckoLib)

Proyecto estructurado desde cero para subir directamente a **GitHub** y compilar el archivo **`.jar`** mediante **GitHub Actions** (`./gradlew build`).

## 13 Personajes Icónicos Incluidos
1. **Mikasa Ackerman** (*Attack on Titan*) — Cuerpo a Cuerpo / Velocidad
2. **Rem** (*Re:Zero*) — Cuerpo a Cuerpo / Equilibrado
3. **Zero Two** (*Darling in the Franxx*) — Cuerpo a Cuerpo / Fuerza
4. **Nezuko Kamado** (*Demon Slayer*) — Cuerpo a Cuerpo / Fuerza
5. **Hinata Hyuga** (*Naruto*) — Cuerpo a Cuerpo / Velocidad
6. **Saber Artoria** (*Fate/stay night*) — Cuerpo a Cuerpo / Equilibrado
7. **Makima** (*Chainsaw Man*) — A Distancia / Proyectiles
8. **Marin Kitagawa** (*My Dress-Up Darling*) — Soporte / Curación
9. **Violet Evergarden** (*Violet Evergarden*) — Cuerpo a Cuerpo / Equilibrado
10. **Anya Forger** (*Spy x Family*) — Soporte / Curación
11. **Lucy Heartfilia** (*Fairy Tail*) — A Distancia / Proyectiles
12. **Asuka Langley** (*Neon Genesis Evangelion*) — Cuerpo a Cuerpo / Fuerza
13. **Frieren** (*Frieren: Beyond Journey's End*) — A Distancia / Proyectiles

## Cómo compilar el `.jar` en GitHub
1. Sube **todo** el contenido de esta carpeta a un repositorio de GitHub (incluye `gradlew`, `gradlew.bat` y `gradle/wrapper/`, que ya vienen en el proyecto; la carpeta `.github/` también tiene que subirse).
2. Ve a la pestaña **Actions** y ejecuta **Build Minecraft Mod JAR** (también corre solo en cada push a `main`).
3. Al terminar, abre la ejecución y descarga el artefacto **anime-legends-mod-jar**: dentro está `animelegends-1.0.0.jar`.
4. Para publicarlo en **Releases**: crea un tag, p. ej. `git tag v1.0.0 && git push origin v1.0.0`; el workflow adjunta el `.jar` solo.

## Para jugar
Necesitas Minecraft Java **1.21.1** con **NeoForge 21.1.x** y **GeckoLib 4.7+** (ponlo en `mods/` junto al `.jar` del mod).

## Pendiente
Las texturas de `textures/entity/*.png` son provisionales (colores lisos). Reemplázalas por las texturas reales de cada personaje (128x128).
