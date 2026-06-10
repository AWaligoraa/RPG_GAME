package rpg.game.enemies;

import com.badlogic.gdx.graphics.Texture;

// Mocniejszy ork w obozie wodzow (te same animacje, wyzsze statystyki).
public class OrcBrute extends Orc {
    public OrcBrute(float startX, float startY, Texture idleTex, Texture walkTex, Texture attackTex, Texture deathTex) {
        super(startX, startY, idleTex, walkTex, attackTex, deathTex, 150, 150, 22, 55f);
    }
}
