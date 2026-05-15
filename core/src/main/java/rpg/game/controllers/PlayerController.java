package rpg.game.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;

import rpg.game.world.MapHandler;
import rpg.game.entities.Player;
import rpg.game.utils.Direction;

public class PlayerController {

    // Wektor pomocniczy do obliczania kierunku ruchu
    private final Vector2 movement = new Vector2();

    public void update(Player player, float delta, MapHandler mapHandler) {
        movement.set(0, 0); // Zerujemy wektor co klatkę

        // 1. Zbieranie Inputu
        if (Gdx.input.isKeyPressed(Input.Keys.W)) movement.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) movement.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) movement.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) movement.x += 1;

        boolean isMoving = !movement.isZero();
        player.setMoving(isMoving);

        // 2. Aplikowanie ruchu i animacji
        if (isMoving) {
            movement.nor(); // MAGIA! Normalizujemy wektor (blokada przyspieszenia po skosie)

            // Wyliczanie kierunku dla animacji (priorytet osi X nad Y)
            if (Math.abs(movement.x) > Math.abs(movement.y)) {
                player.setDirection(movement.x > 0 ? Direction.RIGHT : Direction.LEFT);
            } else {
                player.setDirection(movement.y > 0 ? Direction.UP : Direction.DOWN);
            }

            // Obliczanie faktycznego przesunięcia w pikselach
            float dx = movement.x * player.getSpeed() * delta;
            float dy = movement.y * player.getSpeed() * delta;

            // Zlecenie Modelowi (Player) fizycznego ruchu
            player.move(dx, dy, mapHandler);
        }

        // Aktualizacja czasu animacji
        player.updateAnimationTime(delta);
    }
}
