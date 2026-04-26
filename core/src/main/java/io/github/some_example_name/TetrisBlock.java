package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TetrisBlock{
    private final static Texture text = new Texture("cell.png");
    public enum BLOCKS {I_BLOCK,SQUARE_BLOCK,L_BLOCK,REVERSE_L_BLOCK,KNEE_BLOCK,REVERSE_KNEE_BLOCK,FORK_BLOCK};
    public enum ROTATIONS {NONE, RIGHT_ROTATION, LEFT_ROTATION, DOUBLE_ROTATED };

    private List<Sprite> Block;
    public BLOCKS blockType;
    public ROTATIONS rotationState;

    public TetrisBlock(){
        this(BLOCKS.values()[new Random().nextInt(7)]);
    }
    public TetrisBlock(BLOCKS block){
        switch (block){
            case I_BLOCK:
                Block = createIBlock();
                blockType = BLOCKS.I_BLOCK;
                break;
            case L_BLOCK:
                Block = createLBlock();
                blockType = BLOCKS.L_BLOCK;
                break;
            case REVERSE_L_BLOCK:
                Block = createReverseLBlock();
                blockType = BLOCKS.REVERSE_L_BLOCK;
                break;
            case KNEE_BLOCK:
                Block = createKneeBlock();
                blockType = BLOCKS.KNEE_BLOCK;
                break;
            case REVERSE_KNEE_BLOCK:
                Block = createReverseKneeBlock();
                blockType = BLOCKS.REVERSE_KNEE_BLOCK;
                break;
            case SQUARE_BLOCK:
                Block = createSquareBlock();
                blockType = BLOCKS.SQUARE_BLOCK;
                break;
            case FORK_BLOCK:
                Block = createForkBlock();
                blockType = BLOCKS.FORK_BLOCK;
                break;
        }
        rotationState = ROTATIONS.NONE;
    }
    public TetrisBlock(TetrisBlock block){
        Block = new ArrayList<>();
        for(Sprite x : block.Block){
            if(new Sprite(x) == null){
                System.out.println("WHAT");
                continue;
            }
            Block.add(new Sprite(x));
        }
        blockType = block.blockType;
        rotationState = block.rotationState;

    }
    public int getY(){
        return (int) getBoundingRectangle().y;
    }
    public int getX(){
        return (int) getBoundingRectangle().x;
    }
    public int getWidth(){
        return (int) getBoundingRectangle().width;
    }
    public int getHeight(){
        return (int) getBoundingRectangle().height;
    }
    public void setY(float y){
        Rectangle blockCoord = getBoundingRectangle();
        translateY(y-blockCoord.getY());
    }
    public void setX(float x){
        Rectangle blockCoord = getBoundingRectangle();
        translateX(x-blockCoord.getX());
    }
    public void setPosition(float x, float y){
        setX(x);
        setY(y);
    }
    public void resetPosition(float worldWidth, float worldHeight){
        setX((float)Math.floor(worldWidth/2));
        setY(worldHeight-getBoundingRectangle().height);
    }
    public void test(){
        System.out.println("\n"+rotationState);
        for(BLOCKS x : BLOCKS.values()){
            TetrisBlock a = new TetrisBlock(x);
            Vector2 center = a.getBoundingRectangle().getCenter(Vector2.Zero);
            center = new Vector2(center.x,center.y-2f);
//            center = rotateCenter(center);
            System.out.println(x.toString()+": "+center);
        }
    }
    public TetrisBlock rotateBlock(int rotationDirection){
        if(blockType == BLOCKS.SQUARE_BLOCK) return this;
        TetrisBlock buffer = new TetrisBlock(this);

        Rectangle blockRect = buffer.getBoundingRectangle();
        System.out.println(blockRect);
        blockRect = adjustCenter(blockRect);
        Vector2 center = blockRect.getCenter(Vector2.Zero);
        System.out.println(blockRect+" "+center);
        center = new Vector2((float)Math.floor(center.x),(float)Math.floor(center.y));
        System.out.println(center);

        buffer.rotateState(rotationDirection);

        for(Sprite x : buffer.Block){
            Vector2 pos = x.getBoundingRectangle().getPosition(Vector2.Zero);
            pos.sub(center);
            if(rotationDirection>0){
                pos = rotationCWMatrix(pos);
            }
            else{
                pos = rotationCCWMatrix(pos);
            }
            pos.add(center);
            x.setPosition(pos.x, pos.y);
        }
        if(buffer.blockType == BLOCKS.I_BLOCK) buffer.translateY(-1f);
        return buffer;
    }

    public Rectangle getBoundingRectangle(){
        Rectangle BlockBoundingRectangle = Block.get(0).getBoundingRectangle();

        for(Sprite x : Block){
            BlockBoundingRectangle.merge(x.getBoundingRectangle());
        }

        return BlockBoundingRectangle;
    }
    public boolean isTouching(Rectangle bound){
        for(Sprite x : Block){
            if(bound.overlaps(x.getBoundingRectangle())){
                return true;
            }
        }

        return false;
    }
    public boolean isWithinBounds(Rectangle bound){
        bound.y -= 1;
        bound.x -= 1;
        bound.width += 2;
        bound.height += 2;
        for(Sprite x : Block){
            if(!bound.contains(x.getBoundingRectangle())){
                return false;
            }
        }
        return true;
    }
    public List<Sprite> getBlock(){
        return Block;
    }
    public TetrisBlock translateX(float xAmount) {
        for(Sprite x : Block){
            x.translateX(xAmount);
        }
        return this;
    }
    public TetrisBlock translateY(float yAmount) {
        for(Sprite sprite : Block){
            sprite.translateY(yAmount);
        }
        return this;
    }
    public TetrisBlock translate(float xAmount, float yAmount){
        return translateX(xAmount).translateY(yAmount);
    }
    public void draw(Batch batch) {
        for(Sprite sprite : Block){
            sprite.draw(batch);
        }
    }
    private static List<Sprite> createIBlock(){
        // ####
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            temp.translateX(x);
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createSquareBlock() {
        // ##
        // ##
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            temp.translate(x%2, (float)(x/2));
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createLBlock() {
        // ###
        // #
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            if(x<3) temp.translate(x, 0);
            else temp.translate(2,1);
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createReverseLBlock() {
        // ###
        //   #
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            if(x<3) temp.translate(x, 0);
            else temp.translate(0,1);
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createKneeBlock() {
        //  ##
        // ##
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            if(x<2){
                temp.translate(x,0);
            }
            else{
                temp.translate(x-1,1);
            }
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createReverseKneeBlock() {
        // ##
        //  ##
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            if(x<2){
                temp.translate(x,1);
            }
            else{
                temp.translate(x-1,0);
            }
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static List<Sprite> createForkBlock() {
        //  #
        // ###
        List<Sprite> IBlock = new ArrayList<>();
        for(int x=0; x<4; x++) {
            Sprite temp = new Sprite(text);
            if(x==3){
                temp.translate(1f,1f);
            }
            else{
                temp.translate(x,0);
            }
            temp.setSize(1f, 1f);
            IBlock.add(temp);
        }
        return IBlock;
    }
    private static Vector2 rotationCWMatrix(Vector2 a){
        return new Vector2(a.y, -a.x);
    }
    private static Vector2 rotationCCWMatrix(Vector2 a){
        return new Vector2(-a.y, a.x);
    }
    private static Vector2 rotationFlipMatrix(Vector2 a){
        return new Vector2(-a.x, -a.y);
    }
    public void rotateState(int direction){
        if(direction>0){

            switch (rotationState){
                case NONE:
                    rotationState = ROTATIONS.RIGHT_ROTATION;

                    break;
                case RIGHT_ROTATION:
                    rotationState = ROTATIONS.DOUBLE_ROTATED;

                    break;
                case DOUBLE_ROTATED:
                    rotationState = ROTATIONS.LEFT_ROTATION;

                    break;
                case LEFT_ROTATION:
                    rotationState = ROTATIONS.NONE;

                    break;
            }
        }
        if(direction<0){

            switch (rotationState){
                case NONE:
                    rotationState = ROTATIONS.LEFT_ROTATION;

                    break;
                case RIGHT_ROTATION:
                    rotationState = ROTATIONS.NONE;

                    break;
                case DOUBLE_ROTATED:
                    rotationState = ROTATIONS.RIGHT_ROTATION;

                    break;
                case LEFT_ROTATION:
                    rotationState = ROTATIONS.DOUBLE_ROTATED;

                    break;
            }
        }
    }
    private Rectangle adjustCenter(Rectangle blockRect){
        if(blockType == BLOCKS.I_BLOCK){
            switch(rotationState){
                case NONE:
                    blockRect.y -= 2;
                    blockRect.height += 3;
                    break;
                case RIGHT_ROTATION:
                    blockRect.x -= 2;
                    blockRect.width += 3;
                    break;
                case DOUBLE_ROTATED:
                    blockRect.y -= 1;
                    blockRect.height += 3;
                    break;
                case LEFT_ROTATION:
                    blockRect.x -= 1;
                    blockRect.width += 3;
                    break;
            }
            return blockRect;
        }
        switch(rotationState){
            case NONE:
                blockRect.y -= 1;
                blockRect.height += 1;
                break;
            case RIGHT_ROTATION:
                blockRect.x -= 1;
                blockRect.width += 1;
                break;
            case DOUBLE_ROTATED:
                blockRect.height += 1;
                break;
            case LEFT_ROTATION:
                blockRect.width += 1;
                break;
        }
        return blockRect;
    }
    public void setRotationState(ROTATIONS a){
        rotationState = a;
    }
}
