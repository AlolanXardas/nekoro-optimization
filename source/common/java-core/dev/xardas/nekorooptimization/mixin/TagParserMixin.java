package dev.xardas.nekorooptimization.mixin;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Text NBT (in commands and items) nested too deep is refused instead of overflowing the stack. */
@Mixin(TagParser.class)
public abstract class TagParserMixin {
    @Unique
    private static final SimpleCommandExceptionType NEKOROOPTIMIZATION$TOO_DEEP =
            new SimpleCommandExceptionType(Component.literal("NBT is nested too deep"));

    @Shadow @Final private StringReader reader;

    @Unique private int nekorooptimization$depth;

    @Inject(method = {"readStruct", "readList"}, at = @At("HEAD"))
    private void nekorooptimization$enter(CallbackInfoReturnable<?> cir) throws CommandSyntaxException {
        if (++this.nekorooptimization$depth > OptimizationConfig.get().maxTextNbtDepth) {
            throw NEKOROOPTIMIZATION$TOO_DEEP.createWithContext(this.reader);
        }
    }

    @Inject(method = {"readStruct", "readList"}, at = @At("RETURN"))
    private void nekorooptimization$leave(CallbackInfoReturnable<?> cir) {
        this.nekorooptimization$depth--;
    }
}
