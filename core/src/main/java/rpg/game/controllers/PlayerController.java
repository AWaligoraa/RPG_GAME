package rpg.game.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import rpg.game.entities.Player;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

import static rpg.game.utils.Direction.*;

public class PlayerController {

    public void update(Player player, float delta, MapHandler mapHandler, java.util.List<rpg.game.entities.Orc> orcList) {
        if (player.isDead()) {
            return;
        }

        player.updateAnimationTime(delta);

        if (player.currentState == Player.State.ATTACKING) {
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            player.attack();

            com.badlogic.gdx.math.Rectangle attackBox = new com.badlogic.gdx.math.Rectangle(player.getBounds());

            float reach = 17f;
            switch (player.getCurrentDirection()) {
                case UP:    attackBox.y += reach; break;
                case DOWN:  attackBox.y -= reach; break;
                case LEFT:  attackBox.x -= reach; break;
                case RIGHT: attackBox.x += reach; break;
            }

            if (orcList != null) {
                for (rpg.game.entities.Orc orc : orcList) {
                    if (orc.currentState != rpg.game.entities.Orc.State.DYING &&
                        orc.currentState != rpg.game.entities.Orc.State.DEAD) {

                        if (attackBox.overlaps(orc.getBounds())) {
                            int dmg = player.getDamage();
                            orc.takeDamage(dmg, player);
                        }
                    }
                }
            }

            return;
        }

        // 4. OBSŁUGA RUCHU (WASD)
        Vector2 movement = new Vector2();
        float speed = player.getSpeed() * delta;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            movement.y += 1f;
            player.setDirection(UP);
        } else if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            movement.y -= 1f;
            player.setDirection(DOWN);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            movement.x -= 1f;
            player.setDirection(LEFT);
        } else if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            movement.x += 1f;
            player.setDirection(Direction.RIGHT);
        }

        boolean isMoving = movement.len2() > 0f;
        player.setMoving(isMoving);

        if (isMoving) {
            movement.nor().scl(speed);
            player.move(movement.x, movement.y, mapHandler);
        }
    }
}
