package pepjebs.no_more_purple.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pepjebs.no_more_purple.client.NoMorePurpleClientMod;

/**
 * In 26.3 every enchantment glint render type (items, entities, armor, shields, trims) samples one of two
 * shared textures. Swapping that texture when a render type's textures are bound recolors all of them.
 */
@Mixin(RenderSetup.class)
@Environment(EnvType.CLIENT)
public class RenderSetupMixin {

    @ModifyArg(
            method = "prepareTextures",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/TextureManager;getTexture(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/AbstractTexture;"
            )
    )
    private Identifier swapGlintTexture(Identifier location) {
        return NoMorePurpleClientMod.replaceGlintTexture(location);
    }
}
