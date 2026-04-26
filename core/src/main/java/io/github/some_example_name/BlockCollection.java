package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.sun.tools.javac.util.Convert;

import java.util.*;

public class BlockCollection {
    private List<List<Sprite>> blocks;
    private List<Long> occupationArray;
    private Vector2 worldSize;

    BlockCollection(){
        this(new Vector2(27,30));
    }
    BlockCollection(float x, float y){
        this(new Vector2(x,y));
    }
    BlockCollection(Vector2 worldSize){
        occupationArray = new ArrayList<>();
        worldSize.x = Math.min(worldSize.x, 63);
        this.worldSize = worldSize;
        blocks = new ArrayList<>();
        for(int x=0; x<worldSize.y; x++){
            occupationArray.add(0L);
        }

        for(int x=0; x<worldSize.y; x++){
            List<Sprite> buffer = new ArrayList<>();
            buffer.addAll(Collections.nCopies((int)worldSize.x, null));
            blocks.add(buffer);
        }
    }

    public void draw(Batch batch) {
        for(List<Sprite> block : blocks){
            for(Sprite cell : block){
                if(cell == null) continue;
                cell.draw(batch);
            }
        }
    }
    public void removeRow(int index){
        occupationArray.remove(index);
        occupationArray.add(0L);
        blocks.remove(index);
        List<Sprite> buffer = new ArrayList<>();
        buffer.addAll(Collections.nCopies((int)worldSize.x,null));
        blocks.add(buffer);
        for(int x = index; x<worldSize.y; x++){
            for(Sprite cell : blocks.get(x)){
                if(cell==null) continue;

                cell.translateY(-1);
            }
        }
    }
    public boolean cellOccupied(int row, int col){
        if(row<0 || col<0) return false;
        long cellValue = ((occupationArray.get(row) & 1L<<col) / (1L<<col));
        return cellValue==1;
    }
    public void add(TetrisBlock a){
        List<Sprite> blockSegments = a.getBlock();
        for(Sprite x : blockSegments) {
            Vector2 pos = new Vector2(x.getBoundingRectangle().x, x.getBoundingRectangle().y);
            occupationArray.set((int) pos.y, occupationArray.get((int) pos.y) | 1L << (long) (worldSize.x - pos.x - 1));
            blocks.get((int) pos.y).set((int) pos.x, x);
        }
    }
    public Long getRow(int index){
        return occupationArray.get(index);
    }
    public void printBlockArray(){
        for(List<Sprite> x : blocks){
            System.out.println(x);
        }
    }
    public void printOccupationArray(){
        for(int x = occupationArray.size()-1; x>=0; x--){
            System.out.print("{ ");
            for(int y = (int)worldSize.x-1; y>=0; y--){
                System.out.print((occupationArray.get(x) & (1L<<y))/(1L<<y)+" ");
            }
            System.out.println(" } "+occupationArray.get(x)+" "+((1L<<(int)worldSize.x)-1)+" "+((1L<<(int)worldSize.x)-1==occupationArray.get(x)));
        }
        System.out.println("\n");
    }

    public List<List<Sprite>> getBlocks(){
        return blocks;
    }
    public List<Long> getOccupationArray(){
        return occupationArray;
    }


}
