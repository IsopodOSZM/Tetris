package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class DetectKeys {
    public static boolean isRightPressed(){
        return Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D);
    }
    public static boolean isLeftPressed(){
        return Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A);
    }
    public static boolean isDownPressed(){
        return Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S);
    }
    public static boolean isSpacePressed(){
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }
    public static boolean isUpPressed(){
        return Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W);
    }
    public static boolean isQPressed(){
        return Gdx.input.isKeyJustPressed(Input.Keys.Q);
    }
    public static boolean isEPressed(){
        return Gdx.input.isKeyJustPressed(Input.Keys.E);
    }
    public static boolean isRPressed(){
        return Gdx.input.isKeyJustPressed(Input.Keys.R);
    }
    public static boolean anyPressed(){
        return isRPressed() || isLeftPressed() || isDownPressed() || isSpacePressed() || isUpPressed() || isQPressed() || isEPressed();
    }
}
