package com.xkingdark.betterbonemeal.core.mixin.blocks;

import com.xkingdark.betterbonemeal.core.util.PlantColumns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CactusBlock.class)
public abstract class CactusBlockMixin extends Block implements BonemealableBlock {
    public CactusBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        return PlantColumns.canGrowUp(level, pos, this);
    }

    @Override
    public boolean isBonemealSuccess(@NonNull Level level, @NonNull RandomSource random, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(@NonNull ServerLevel level, @NonNull RandomSource random, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull BonemealSource source) {
        BlockPos above = PlantColumns.findEnd(level, pos, this, Direction.UP).above();

        if (!level.isEmptyBlock(above)) {
            return;
        }

        if (random.nextDouble() <= 0.25F) {
            level.setBlockAndUpdate(above, Blocks.CACTUS_FLOWER.defaultBlockState());
            return;
        }

        BlockState newState = this.defaultBlockState();

        level.setBlockAndUpdate(above, newState);
        level.neighborChanged(newState, above, this, null, false);
    }
}