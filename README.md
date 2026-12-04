# Obsesión Mint (Minecraft Java 1.20.1 · Forge)

Mod de historia y terror psicológico leve: **Mint**, una compañera que te quiere... demasiado.
Inspirado en las mecánicas del addon de Bedrock *OBSESIÓN* (NutriaChill). El personaje, su skin, textos y
código son **originales**; no se usó ningún modelo, textura ni voz del addon. No necesita otros mods.

## Cómo se juega
1. Saca el **huevo de Mint** (pestaña creativa "Huevos de aparición") y haz **clic derecho** en ella.
   Te adopta y **construye una casa** frente a ti (cerca, barril, cama, sofás).
2. Cada día te pide una **misión** (se escribe en el chat). Los días solo avanzan al cumplirla:
   entrégale los objetos con clic derecho. Días: flores → troncos → galletas → lanas → diamantes → manzanas doradas → dormir en su casa.
3. Al cumplir una misión te deja **Desayuno de Mint**. En el día 4 te da el **Peluche Lobo-Gato** y desbloquea su 2º atuendo
   (**Shift + clic derecho con la mano vacía** para cambiarlo).
4. En el día 2 corta árboles ella sola y guarda la madera en su **barril**.

## Reacciones de Mint
Habla en el chat cuando: llevas ciertos objetos (espada, flores, perla de ender, cama...), te alejas mucho de casa, vuelves,
duermes (te mira), tienes mascotas, hay otro jugador cerca (celos), o tardas demasiado en una misión (te ciega unos segundos).
Desde el día 2 **ataca a tus mascotas** domesticadas: se desactiva con `KILL_PETS = false` en `ObsesionMintMod.java`.
Si la matas, **vuelve riéndose** a los 10 segundos con su historia intacta.

## No incluido (a propósito o pendiente)
Voces (no hay audio: se escribe en el chat; puedes añadir tus propias grabaciones), labios sincronizados, 2ª parte (días 8-11 y finales),
sabotaje del portal del Nether, notas/fotos de lore, disco de música, puertas tapiadas, cuadro y animaciones especiales (llorar, enojarse).

## Compilar el .jar
- **GitHub**: sube todo, ve a *Actions → Build Minecraft Mod JAR → Run workflow* y descarga `obsesion-mint-forge-1.20.1-jar`.
- **Local**: Java 17 y `./gradlew build` (jar en `build/libs/`). Ponlo en `mods/` con Forge 47.x para Minecraft 1.20.1.

## Dónde tocar
| Quiero... | Archivo |
|---|---|
| Cambiar diálogos y misiones | `story/Story.java` |
| Cambiar el comportamiento de Mint | `entity/MintEntity.java` |
| Cambiar la casa | `story/HouseBuilder.java` |
| Cambiar skins | `assets/obsesion_mint/textures/entity/mint*.png` (64x64) |
