package com.example.examplemod.command;

import com.example.examplemod.entity.FieldGuardian;
import com.example.examplemod.fermebos;
import com.example.examplemod.item.FieldScytheItem;
import com.example.examplemod.registry.ModEntities;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /fermebos toggle_scythe - перемикає форму коси (викликається клавішею Shift+R, доступна всім).
 * /fermebos spawn_boss    - тестовий виклик боса (лише оператори).
 */
@Mod.EventBusSubscriber(modid = fermebos.MODID)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("fermebos")
                .then(Commands.literal("toggle_scythe").executes(ctx -> toggleScythe(ctx.getSource())))
                .then(Commands.literal("spawn_boss").requires(s -> s.hasPermission(2))
                        .executes(ctx -> spawnBoss(ctx.getSource()))));
    }

    private static int toggleScythe(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof FieldScytheItem)) {
            stack = player.getItemInHand(InteractionHand.OFF_HAND);
        }
        if (!(stack.getItem() instanceof FieldScytheItem)) {
            return 0;
        }
        boolean poison = !FieldScytheItem.isPoison(stack);
        FieldScytheItem.setPoison(stack, poison);
        player.displayClientMessage(Component.translatable(poison
                ? "message.fermebos.scythe_poison" : "message.fermebos.scythe_normal"), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, poison ? 0.6F : 1.4F);
        return 1;
    }

    private static int spawnBoss(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerLevel level = source.getLevel();
        FieldGuardian boss = ModEntities.FIELD_GUARDIAN.get().create(level);
        if (boss == null) {
            return 0;
        }
        boss.moveTo(source.getPosition().x, source.getPosition().y, source.getPosition().z, 0.0F, 0.0F);
        boss.beginSpawnAnimation();
        level.addFreshEntity(boss);
        return 1;
    }
}
