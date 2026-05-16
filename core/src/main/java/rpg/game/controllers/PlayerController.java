package rpg.game.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import rpg.game.entities.Player;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public class PlayerController {

    public void update(Player player, float delta, MapHandler mapHandler) {

        player.updateAnimationTime(delta);

        // 2. Jeśli postać jest w trakcie ataku, nie pozwalamy jej chodzić ani atakować ponownie
        if (player.currentState == Player.State.ATTACKING) {
            return;
        }

        // 3. SPRAWDZANIE ATAKU
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            player.attack();
            return;
        }

        // 4. OBSŁUGA RUCHU (WASD)
        float dx = 0;
        float dy = 0;
        float speed = player.getSpeed() * delta;
        boolean isMoving = false;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            dy += speed;
            player.setDirection(Direction.UP);
            isMoving = true;
        } else if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            dy -= speed;
            player.setDirection(Direction.DOWN);
            isMoving = true;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            dx -= speed;
            player.setDirection(Direction.LEFT);
            isMoving = true;
        } else if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            dx += speed;
            player.setDirection(Direction.RIGHT);
            isMoving = true;
        }

        player.setMoving(isMoving);

        if (isMoving) {
            player.move(dx, dy, mapHandler);
        }
    }
}
