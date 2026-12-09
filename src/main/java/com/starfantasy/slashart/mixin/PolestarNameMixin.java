package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.util.ShimmeringText;
import java.util.ArrayList;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class PolestarNameMixin {
    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void starFantasy$bladeGradient(CallbackInfoReturnable<Component> ci) {
        ItemStack stack = (ItemStack)(Object)this;
        if (!(stack.getItem() instanceof ItemSlashBlade) || stack.hasCustomHoverName()) return;
        String bladeId = stack.getDescriptionId();
        if ("item.slashblade.denia_5".equals(bladeId)) {
            ci.setReturnValue(ShimmeringText.bubbles(ci.getReturnValue()));
            return;
        }
        if ("item.slashblade.denia_5_ex".equals(bladeId)) {
            ci.setReturnValue(ShimmeringText.banquet(ci.getReturnValue()));
            return;
        }
        int[] colors = switch (bladeId) {
            case "item.slashblade.defier_thorn" -> new int[]{0x64E6DF, 0xFFFFFF, 0x4B96F5};
            case "item.slashblade.everbright_polestar", "item.slashblade.everbright_polestar_light_wings" -> new int[]{0xFF91D2, 0x60B5FF};
            case "item.slashblade.miyabi_4" -> new int[]{0x246B4B, 0x75E6DF};
            case "item.slashblade.fire_fly_4", "item.slashblade.fire_fly_4_ex" -> new int[]{0x75E6DF, 0xE6D17A, 0xF4FFF8};
            case "item.slashblade.denia_4" -> new int[]{0xFFADD8, 0xB9DEFF};
            case "item.slashblade.denia_4_ex" -> new int[]{0x304B9B, 0xA966DD};
            case "item.slashblade.cyrene_4" -> new int[]{0xFFADD8, 0xA966DD};
            case "item.slashblade.march7th_4" -> new int[]{0xB9DEFF, 0xFFFFFF, 0xFFADD8};
            case "item.slashblade.march7th_4_ex" -> new int[]{0x8B202D, 0xEF4848};
            case "item.slashblade.herta_4" -> new int[]{0xA966DD, 0xB0B0B0};
            default -> null;
        };
        if (colors == null) return;
        String text = ci.getReturnValue().getString();
        var letters = new ArrayList<Integer>();
        var styles = new ArrayList<Style>();
        StringDecomposer.iterateFormatted(text, Style.EMPTY, (index, style, codePoint) -> {
            letters.add(codePoint);
            styles.add(style);
            return true;
        });
        var name = Component.empty();
        for (int i = 0; i < letters.size(); i++) {
            double position = letters.size() < 2 ? 0 : (double) i * (colors.length - 1) / (letters.size() - 1);
            int segment = Math.min((int) position, colors.length - 2);
            double t = position - segment;
            int from = colors[segment], to = colors[segment + 1];
            int red = (int)Math.round((from >> 16) + ((to >> 16) - (from >> 16)) * t);
            int green = (int)Math.round((from >> 8 & 255) + ((to >> 8 & 255) - (from >> 8 & 255)) * t);
            int blue = (int)Math.round((from & 255) + ((to & 255) - (from & 255)) * t);
            name.append(Component.literal(new String(Character.toChars(letters.get(i))))
                    .setStyle(styles.get(i).withColor((red << 16) | (green << 8) | blue).withItalic(false)));
        }
        ci.setReturnValue(name);
    }
}
