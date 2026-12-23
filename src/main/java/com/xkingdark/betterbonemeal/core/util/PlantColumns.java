package com.xkingdark.betterbonemeal.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

public final class PlantColumns {
    private static final int MAX_HEIGHT = 3;

    private PlantColumns() {}

    public static BlockPos findEnd(LevelReader level, BlockPos pos, Block block, Direction direction) {
        BlockPos end = pos;

        while (level.getBlockState(end.relative(direction)).is(block)) {
            end = end.relative(direction);
        }

        return end;
    }

    public static boolean canGrowUp(LevelReader level, BlockPos pos, Block block) {
        BlockPos top = PlantColumns.findEnd(level, pos, block, Direction.UP);
        BlockPos bottom = PlantColumns.findEnd(level, pos, block, Direction.DOWN);
        BlockPos above = top.above();

        if (!level.isEmptyBlock(above)) {
            return false;
        }

        return (
            above.getY() < level.getMaxY() && top.getY() - bottom.getY() + 1 < MAX_HEIGHT
        );
    }
}