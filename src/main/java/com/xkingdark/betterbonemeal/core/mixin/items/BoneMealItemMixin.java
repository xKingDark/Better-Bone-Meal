package com.xkingdark.betterbonemeal.core.mixin.items;

import com.xkingdark.betterbonemeal.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
public class BoneMealItemMixin {
    @Inject(
        method = "useOn",
        at = @At("HEAD"),
        cancellable = true
    )
    private void useOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Player player = context.getPlayer();
        // Only crouching on a supported plant that can still grow is handled here, the rest is left to vanilla.
        if (player == null || !player.isCrouching()) {
            return;
        }

        BlockPos blockPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);

        if (
            !(blockState.getBlock() instanceof BonemealableBlock plant)
            || !betterBoneMeal$canGrowFully(blockState.getBlock())
            || !plant.isValidBonemealTarget(level, blockPos, blockState, BonemealSource.INTERACTION)) {
            return;
        }

        ItemStack itemStack = context.getItemInHand();

        player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        level.levelEvent(1505, blockPos, 15);

        cir.setReturnValue(InteractionResult.SUCCESS);

        if (plant instanceof CropBlock crop) {
            int maxAge = crop.getMaxAge();
            int age = crop.getAge(blockState);
            int amount = 0;

            while (age < maxAge && amount < itemStack.getCount()) {
                age = Math.min(maxAge, age + Mth.nextInt(level.getRandom(), 2, 5));
                amount++;
            }

            level.setBlockAndUpdate(blockPos, crop.getStateForAge(age));
            itemStack.shrink(amount);
            return;
        }

        // Other plants grow one step per bone meal until they are done or the stack runs out.
        do {
            plant.performBonemeal(serverLevel, level.getRandom(), blockPos, blockState, BonemealSource.INTERACTION);

            itemStack.shrink(1);
            blockState = level.getBlockState(blockPos);
        } while (!itemStack.isEmpty() && blockState.getBlock() == plant && plant.isValidBonemealTarget(level, blockPos, blockState, BonemealSource.INTERACTION));
    }

    @Unique
    private static boolean betterBoneMeal$canGrowFully(Block block) {
        return block instanceof CropBlock
            || block instanceof NetherWartBlock
            || block instanceof SugarCaneBlock
            || block instanceof CactusBlock
            || block instanceof VineBlock;
    }
}