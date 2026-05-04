package rpg.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Player {
    Texture image;
    public float x, y;
    float speed = 200; // Prędkość w pikselach na sekundę

    public Player() {
        image = new Texture("libGDX.png");
        x = 100;
        y = 100;
    }

    public void update() {

        float dt = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.W)) y += speed * dt;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) y -= speed * dt;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) x -= speed * dt;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) x += speed * dt;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(image, x, y);
    }

    public void dispose() {
        image.dispose();
    }
}
