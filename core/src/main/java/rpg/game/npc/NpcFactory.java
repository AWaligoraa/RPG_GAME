package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Tworzy konkretne klasy NPC na podstawie typu wpisanego w Tiled.
public class NpcFactory {
    private final Map<String, NpcCreator> creators = new HashMap<>();

    public NpcFactory() {
        register("dziadek", OldManNpc::new);
        register("sprzedawca", MerchantNpc::new);
        register("tajemniczaosoba", MysteriousPersonNpc::new);
        register("straznik", ForestGuardNpc::new);
        register("forestguard", ForestGuardNpc::new);
    }

    public NPC create(String type, float x, float y, String message, TextureRegion[][] sprites) {
        NpcCreator creator = creators.get(normalize(type));

        if (creator == null) {
            return new GenericNpc(x, y, message, sprites);
        }

        return creator.create(x, y, message, sprites);
    }

    private void register(String type, NpcCreator creator) {
        creators.put(normalize(type), creator);
    }

    private String normalize(String type) {
        if (type == null) {
            return "";
        }

        return type.toLowerCase(Locale.ROOT);
    }

    private interface NpcCreator {
        NPC create(float x, float y, String message, TextureRegion[][] sprites);
    }
}
