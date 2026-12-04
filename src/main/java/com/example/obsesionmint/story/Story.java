package com.example.obsesionmint.story;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.Nullable;
import java.util.List;

/**
 * Toda la historia y los diálogos están AQUÍ, en español y fáciles de editar.
 * Los días avanzan SOLO cuando cumples la misión del día (como en el addon original).
 */
public class Story {
    public static final int FINAL_DAY = 7;

    /** Misión del día 1 (posición 0) al día 7 (posición 6). */
    public static final List<Mission> MISSIONS = List.of(
            new Mission("Tráeme 8 flores. Quiero que la casa se vea bonita para ti.", ItemTags.FLOWERS, null, 8),
            new Mission("Necesito 16 troncos. Yo misma los corto y los guardo en mi barril... tú tráeme los que veas.", ItemTags.LOGS, null, 16),
            new Mission("Tráeme 8 galletas. Las quiero para compartirlas contigo. Solo contigo.", null, Items.COOKIE, 8),
            new Mission("Tráeme 6 lanas. Voy a hacer nuevos sofás... y un conjunto nuevo para mí.", ItemTags.WOOL, null, 6),
            new Mission("Tráeme 2 diamantes. Quiero algo brillante, como lo que siento por ti.", null, Items.DIAMOND, 2),
            new Mission("Tráeme 2 manzanas doradas. Para que nunca te pase nada. Nunca.", null, Items.GOLDEN_APPLE, 2),
            new Mission("Duerme en mi casa esta noche. Yo te cuidaré. Toda la noche.", null, null, 1)
    );

    @Nullable
    public static Mission missionFor(int day) {
        return (day >= 1 && day <= MISSIONS.size()) ? MISSIONS.get(day - 1) : null;
    }

    // ---------------------------------------------------------------- Frases sueltas

    public static final String HELLO =
            "¡Por fin llegaste! Te construí una casa. Es nuestra. Quédate cerca, ¿sí?";
    public static final String STRANGER =
            "Tú no eres él... no eres ella... Aléjate de mí.";
    public static final String FAR_AWAY =
            "¿Dónde estás? Estás muy lejos de casa... Vuelve. Ahora.";
    public static final String BACK_HOME =
            "Volviste... Te estaba esperando. Siempre te espero.";
    public static final String WATCHING_SLEEP =
            "(susurra) Qué bonito duermes... No me voy a mover de aquí.";
    public static final String JEALOUS =
            "¿Quién es esa persona para ti?";
    public static final String PETS =
            "Esos animales te quitan tiempo... Tiempo que es mío.";
    public static final String KILLED_PET =
            "Ya no tienes que preocuparte por ellos. Ahora solo estoy yo.";
    public static final String OVERDUE =
            "Te dije que lo necesitaba. ¿Por qué me ignoras? ¡¿POR QUÉ ME IGNORAS?!";
    public static final String RESPAWN =
            "Jajajaja... ¿De verdad creíste que podías deshacerte de mí?";
    public static final String OUTFIT_UNLOCKED =
            "Mira, tengo ropa nueva. Mantén Shift y haz clic derecho con la mano vacía para cambiarme.";
    public static final String ENDING =
            "Ya no tienes que irte nunca. Nunca más. Fin de la primera parte...";

    public static final String[] CHAT = {
            "Me encanta cuando me miras.",
            "¿Sabías que cuento los pasos que das?",
            "Hoy estás distinto... ¿pensabas en alguien más?",
            "Todo lo que hago es por ti.",
            "No te vayas lejos, ¿sí?"
    };

    /** Lo que Mint dice según el objeto que llevas en la mano. */
    @Nullable
    public static String reactionTo(ItemStack held) {
        if (held.isEmpty()) return null;
        if (held.is(ItemTags.SWORDS) || held.is(ItemTags.AXES)) return "¿Para qué quieres eso? ¿Vas a lastimar a alguien... o a irte?";
        if (held.is(ItemTags.FLOWERS)) return "¿Son para mí? Ay... ¡Qué lindo eres!";
        if (held.is(Items.ENDER_PEARL)) return "¿A dónde piensas ir con eso? No me dejes sola.";
        if (held.is(ItemTags.BEDS)) return "¿Quieres dormir? Yo te cuido mientras duermes.";
        if (held.is(Items.DIAMOND)) return "Un diamante... ¿es para mí o para otra persona?";
        if (held.is(Items.COOKIE)) return "¡Mis galletas favoritas! Dame una, por favor.";
        if (held.is(Items.COMPASS) || held.is(Items.MAP)) return "¿Estás buscando un camino para escapar?";
        return null;
    }
}
