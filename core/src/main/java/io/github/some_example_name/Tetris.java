package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.awt.*;
import java.sql.Time;
import java.util.*;
import java.util.List;

/** {@link ApplicationListener} implementation shared by all platforms. */
public class Tetris extends ApplicationAdapter {
    Texture brickCell;
    Sprite brickSprite;
    Texture YouLost;
    Texture ClickToStart;
    private SpriteBatch batch;
    FitViewport viewport;
    private Texture image;
    FreeTypeFontGenerator fontGen;

    float controlDelay;
    float fallDelay;
    float controlInterval;
    float fallInterval;
    TetrisBlock heldBlock;
    BlockCollection fallenBlocks;
    Vector2 worldDims;

    boolean freezegame;
    boolean gameLost;

    boolean godMode;

    @Override
    public void create() {
        // ENGINE-NECESSARY GLOBAL VARIABLES + CONFIGURATION
        fontGen = new FreeTypeFontGenerator(Gdx.files.internal("Roboto.ttf"));
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        brickCell = new Texture("cell.png");
        YouLost = new Texture("Lost.png");
        ClickToStart = new Texture("Start.png");
        brickSprite = new Sprite(brickCell);
        brickSprite.setSize(1,1);
        viewport = new FitViewport(27,30);
        brickSprite.setY(viewport.getWorldHeight()-1f);

        // USER GLOBAL VARIABLES
        controlDelay = 0f;
        fallDelay = 0f;
        controlInterval = .1f;
        fallInterval = .5f;
        heldBlock = new TetrisBlock();
        worldDims = new Vector2(viewport.getWorldWidth(),viewport.getWorldHeight());
        heldBlock.resetPosition(worldDims.x,worldDims.y);
        fallenBlocks = new BlockCollection();

        godMode = false;
        freezegame = true;
        gameLost = false;
    }

    @Override
    public void render() {
        if(!freezegame){
            input();
        }
        logic();
        draw();
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
        fontGen.dispose();
    }
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true); // true centers the camera
    }
    private void input(){
        moveEveryInterval();
    }
    private void logic(){
        if(freezegame && !gameLost){
            if(Gdx.input.isTouched() || DetectKeys.anyPressed()){
                freezegame = false;
            }
            return;
        }
        else if(gameLost){
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    Gdx.app.exit();
                }
            }, 5
                );
        }
        for(int x = 0; x<(int)worldDims.y; x++){
            if(fallenBlocks.getOccupationArray().get(x)==(1L<<(int)worldDims.x)-1 ){
                fallenBlocks.removeRow(x);
            }
        }
        if(!heldBlock.isWithinBounds(new Rectangle(-1, -1, worldDims.x+2, worldDims.y+2))){
            heldBlock.resetPosition(worldDims.x, worldDims.y);
        }
    }
    private void draw(){
        ScreenUtils.clear(0.15f, 0.15f, 0.6f, 1f);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        viewport.apply();
        batch.begin();
        heldBlock.draw(batch);
        fallenBlocks.draw(batch);

        if(freezegame && !gameLost){
            batch.draw(ClickToStart, 0,0,worldDims.x,worldDims.y);
        }
        else if(freezegame && gameLost){
            batch.draw(YouLost, 0,0, worldDims.x, worldDims.y);
        }


        batch.end();
    }

    private void moveEveryInterval(){
        float speed = 1f;
        float deltaTime = Gdx.graphics.getDeltaTime();
        // BLOCK DROPPING
        if(DetectKeys.isSpacePressed()){
            for(int x=heldBlock.getY()-1; x>=0; x--){
                TetrisBlock foreSightBlock = new TetrisBlock(heldBlock);
                foreSightBlock.setY(x);
                if(!isValidPosition(foreSightBlock)){
                    heldBlock.setY(x+1);
                    break;
                }
                if(x==0){
                    heldBlock.setY(x);
                    break;
                }
            }
            handleFallen();
            return;
        }
        // ROTATION
        TetrisBlock rotatedBlock = null;
        List<TetrisBlock> rotatedBlockPossiblities = new ArrayList<>();
        if(DetectKeys.isEPressed()){
            rotatedBlock = heldBlock.rotateBlock(1);
            rotatedBlockPossiblities = WallKickTests.rotateTestPossibilities(1,rotatedBlock);
//            heldBlock.test();
        }
        else if(DetectKeys.isQPressed()){
            rotatedBlock = heldBlock.rotateBlock(-1);
            rotatedBlockPossiblities = WallKickTests.rotateTestPossibilities(-1,rotatedBlock);
        }
        if(!rotatedBlockPossiblities.isEmpty()){
            for(TetrisBlock x : rotatedBlockPossiblities){
                if(isValidPosition(x)){
                    heldBlock = new TetrisBlock(x);
                    rotatedBlockPossiblities.clear();
                    break;
                }
            }
        }

        // LEFT RIGHT CONTROLS && GOD MODE CONTROLS
        if(controlDelay >= controlInterval){
            controlDelay = 0f;
            if(DetectKeys.isRightPressed() && isValidPosition(new TetrisBlock(heldBlock).translateX(speed))){
                heldBlock.translateX(speed);
            }
            else if(DetectKeys.isLeftPressed() && isValidPosition(new TetrisBlock(heldBlock).translateX(-speed))){
                heldBlock.translateX(-speed);
            }
            if(DetectKeys.isDownPressed() && godMode && isValidPosition(new TetrisBlock(heldBlock).translateY(-speed))){
                heldBlock.translateY(-speed);
            }
            else if(DetectKeys.isUpPressed() && godMode && isValidPosition(new TetrisBlock(heldBlock).translateY(speed))){
                heldBlock.translateY(speed);
            }
        }
        else{
            controlDelay += deltaTime;
        }
        // FALLING
        if(fallDelay >= fallInterval && !godMode){
            fallDelay = 0f;
            TetrisBlock fallenPosition = new TetrisBlock(heldBlock);
            fallenPosition.translateY(-speed);
            if(!isValidPosition(fallenPosition)){
                handleFallen();
            }
            else{
                heldBlock.translateY(-speed);
            }
        }
        else{
            if(DetectKeys.isDownPressed()) fallDelay += 16*deltaTime;
            else fallDelay += deltaTime;
        }
    }

    public void handleFallen(){
        fallenBlocks.add(heldBlock);
        heldBlock = new TetrisBlock();
        heldBlock.resetPosition(worldDims.x,worldDims.y);
        if(!isValidPosition(heldBlock)){
            freezegame = true;
            gameLost = true;
        }
    }
    public boolean isValidPosition(TetrisBlock blockPos){
        for(Sprite x : blockPos.getBlock()){
            Vector2 pos = x.getBoundingRectangle().getPosition(Vector2.One);
            if(pos.x<0 || pos.x>=Tetris.this.worldDims.x || pos.y<0 || pos.y>=Tetris.this.worldDims.y) {
                return false;
            }
            if(fallenBlocks.cellOccupied((int)pos.y, (int)(Tetris.this.worldDims.x-pos.x-1))) {
                return false;
            }
        }
        return true;
    }
}
