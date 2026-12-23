package com.xkingdark.betterbonemeal.core.mixin.blocks;

import com.xkingdark.betterbonemeal.core.util.PlantColumns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(VineBlock.class)
public class VineBlockMixin extends Block implements BonemealableBlock {
    public VineBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        BlockPos below = PlantColumns.findEnd(level, pos, this, Direction.DOWN).below();

        if (!level.isEmptyBlock(below)) {
            return false;
        }

        return below.getY() >= level.dimensionType().minY();
    }

    @Override
    public boolean isBonemealSuccess(@NonNull Level level, @NonNull RandomSource random, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(@NonNull ServerLevel level, @NonNull RandomSource random, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        BlockPos below = PlantColumns.findEnd(level, pos, this, Direction.DOWN).below();

        if (level.isEmptyBlock(below)) {
            level.setBlockAndUpdate(below, state);
        }
    }
}