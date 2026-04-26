package io.github.some_example_name;

import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WallKickTests {
    static List<List<Vector2>> generalRotationTests = Arrays.asList(
        Arrays.asList(new Vector2(0,0), new Vector2(-1,0), new Vector2(-1,1), new Vector2(0,-2), new Vector2(-1,-2)),   // DST R
        Arrays.asList(new Vector2(0,0), new Vector2(1,0), new Vector2(1,-1), new Vector2(0,2), new Vector2(1,2)),       // SRC R
        Arrays.asList(new Vector2(0,0), new Vector2(1,0), new Vector2(1,1), new Vector2(0,-2), new Vector2(1,-2)),      // DST L
        Arrays.asList(new Vector2(0,0), new Vector2(-1,0), new Vector2(-1,-1), new Vector2(0,2), new Vector2(-1,2))     // SRC L
    );
    static List<List<Vector2>> iBlockRotationTests = Arrays.asList(
        Arrays.asList(new Vector2(0,0), new Vector2(-2,0), new Vector2(1,0), new Vector2(-2,-1), new Vector2(1,2)),     // 0 -> R, L -> 2
        Arrays.asList(new Vector2(0,0), new Vector2(2,0), new Vector2(-1,0), new Vector2(2,1), new Vector2(-1,-2)),     // R -> 0, 2 -> L
        Arrays.asList(new Vector2(0,0), new Vector2(-1,0), new Vector2(2,0), new Vector2(-1,2), new Vector2(2,-1)),     // 0 -> L, R -> 2
        Arrays.asList(new Vector2(0,0), new Vector2(1,0), new Vector2(-2,0), new Vector2(1,-2), new Vector2(-2,1))      // L -> 0, 2 -> R
    );

    public static List<TetrisBlock> rotateTestPossibilities(int direction, TetrisBlock block){
        TetrisBlock.ROTATIONS DST = block.rotationState;
        TetrisBlock.ROTATIONS SRC;
        SRC = calculateSourceRotation(direction, DST);
        List<TetrisBlock> possibilities = new ArrayList<>();
        List<Vector2> Tests = decideTestSet(SRC, DST, block.blockType);

        for(Vector2 test : Tests){
            TetrisBlock possiblity = new TetrisBlock(block).translate(test.x, test.y);
            possibilities.add(possiblity);
        }

        return possibilities;
    }

    //hell itself made those tables
    private static List<Vector2> decideTestSet(TetrisBlock.ROTATIONS src, TetrisBlock.ROTATIONS dst, TetrisBlock.BLOCKS blockType) {
        if(blockType == TetrisBlock.BLOCKS.I_BLOCK){
            if(dst == TetrisBlock.ROTATIONS.RIGHT_ROTATION && src == TetrisBlock.ROTATIONS.NONE || dst == TetrisBlock.ROTATIONS.DOUBLE_ROTATED && src == TetrisBlock.ROTATIONS.LEFT_ROTATION){
                return iBlockRotationTests.get(0);
            }
            else if (src == TetrisBlock.ROTATIONS.RIGHT_ROTATION && dst == TetrisBlock.ROTATIONS.NONE || src == TetrisBlock.ROTATIONS.DOUBLE_ROTATED && dst == TetrisBlock.ROTATIONS.LEFT_ROTATION) {
                return iBlockRotationTests.get(1);
            }
            if(dst == TetrisBlock.ROTATIONS.LEFT_ROTATION && src == TetrisBlock.ROTATIONS.NONE || src == TetrisBlock.ROTATIONS.RIGHT_ROTATION && dst == TetrisBlock.ROTATIONS.DOUBLE_ROTATED){
                return iBlockRotationTests.get(2);
            }
            else if (src == TetrisBlock.ROTATIONS.LEFT_ROTATION && dst == TetrisBlock.ROTATIONS.NONE || src == TetrisBlock.ROTATIONS.DOUBLE_ROTATED && dst == TetrisBlock.ROTATIONS.RIGHT_ROTATION) {
                return iBlockRotationTests.get(3);
            }
        }

        if(dst == TetrisBlock.ROTATIONS.RIGHT_ROTATION){
            return generalRotationTests.get(0);
        }
        else if (src == TetrisBlock.ROTATIONS.RIGHT_ROTATION) {
            return generalRotationTests.get(1);
        }
        if(dst == TetrisBlock.ROTATIONS.LEFT_ROTATION){
            return generalRotationTests.get(2);
        }

        return generalRotationTests.get(3);

    }

    private static TetrisBlock.ROTATIONS calculateSourceRotation(int direction, TetrisBlock.ROTATIONS dst) {
        if(direction < 0){
            switch (dst){
                case NONE:
                    return TetrisBlock.ROTATIONS.RIGHT_ROTATION;
                case RIGHT_ROTATION:
                    return TetrisBlock.ROTATIONS.DOUBLE_ROTATED;
                case DOUBLE_ROTATED:
                    return TetrisBlock.ROTATIONS.LEFT_ROTATION;
                case LEFT_ROTATION:
                    return TetrisBlock.ROTATIONS.NONE;
            }
        }
        switch (dst){
            case NONE:
                return TetrisBlock.ROTATIONS.LEFT_ROTATION;
            case RIGHT_ROTATION:
                return TetrisBlock.ROTATIONS.NONE;
            case DOUBLE_ROTATED:
                return TetrisBlock.ROTATIONS.RIGHT_ROTATION;
            case LEFT_ROTATION:
                return TetrisBlock.ROTATIONS.DOUBLE_ROTATED;
            default:
                return TetrisBlock.ROTATIONS.NONE;
        }
    }
}
