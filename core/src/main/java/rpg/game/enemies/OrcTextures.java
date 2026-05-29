package rpg.game.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import rpg.game.utils.GameConfig;

// Zestaw 4 spritesheetow orka (idle, walk, attack, death).
final class OrcTextures {
    final Texture idle;
    final Texture walk;
    final Texture attack;
    final Texture death;

    private OrcTextures(Texture idle, Texture walk, Texture attack, Texture death) {
        this.idle = idle;
        this.walk = walk;
        this.attack = attack;
        this.death = death;
    }

    static OrcTextures loadOrc1() {
        return loadVariant(1, 2);
    }

    static OrcTextures loadOrc2() {
        return loadVariant(2, 2);
    }

    private static OrcTextures loadVariant(int variant, int fallbackVariant) {
        return new OrcTextures(
            load(GameConfig.orcTexturePath(variant, "idle"), GameConfig.orcTexturePath(fallbackVariant, "idle")),
            load(GameConfig.orcTexturePath(variant, "walk"), GameConfig.orcTexturePath(fallbackVariant, "walk")),
            load(GameConfig.orcTexturePath(variant, "attack"), GameConfig.orcTexturePath(fallbackVariant, "attack")),
            load(GameConfig.orcTexturePath(variant, "death"), GameConfig.orcTexturePath(fallbackVariant, "death"))
        );
    }

    private static Texture load(String path, String fallbackPath) {
        if (Gdx.files.internal(path).exists()) {
            return new Texture(path);
        }
        return new Texture(fallbackPath);
    }

    void dispose() {
        idle.dispose();
        walk.dispose();
        attack.dispose();
        death.dispose();
    }

    boolean sharesTexturesWith(OrcTextures other) {
        return idle == other.idle;
    }
}
