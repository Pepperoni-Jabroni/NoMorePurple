package pepjebs.no_more_purple.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pepjebs.no_more_purple.config.NoMorePurpleConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NoMorePurpleClientMod implements ClientModInitializer {

    public static final String MOD_ID = "no_more_purple";
    public static final String COMMAND_ID = "glint_color";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static NoMorePurpleConfig CONFIG = null;

    static final List<String> ALL_GLINT_COLORS_WITHOUT_OFF;
    private static final List<String> ALL_GLINT_COLORS;

    static {
        final var colors = DyeColor.values();
        final var array = new String[colors.length + 4];
        int i = 0;
        for (; i < colors.length; i++) {
            array[i] = colors[i].getName();
        }
        array[i++] = "rainbow";
        array[i++] = "light";
        array[i++] = "none";
        array[i] = "off";
        ALL_GLINT_COLORS_WITHOUT_OFF = new ObjectImmutableList<>(array, 0, array.length - 1);
        ALL_GLINT_COLORS = new ObjectImmutableList<>(array);
    }

    private static final Map<String, Identifier> COLOR_NAME_TO_TEXTURE;

    static {
        final var map = new HashMap<String, Identifier>();
        for (final var name : ALL_GLINT_COLORS_WITHOUT_OFF) {
            map.put(name, Identifier.fromNamespaceAndPath(MOD_ID, "textures/misc/glint_" + name + ".png"));
        }
        COLOR_NAME_TO_TEXTURE = Map.copyOf(map);
    }

    @Override
    public void onInitializeClient() {
        // Register config
        AutoConfig.register(NoMorePurpleConfig.class, JanksonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(NoMorePurpleConfig.class).getConfig();

        // Register the "/glint_color <color>" command
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    ClientCommands.literal(COMMAND_ID)
                            .then(ClientCommands.argument(COMMAND_ID, StringArgumentType.string())
                                .suggests(new GlintColorSuggestionProvider())
                                .executes(context -> {
                                    CONFIG.glintColor = context.getArgument(COMMAND_ID, String.class);
                                    AutoConfig.getConfigHolder(NoMorePurpleConfig.class).save();
                                    return 0;
                                })
                            )
            );
        });
    }

    public static List<String> listGlintColors() {
        return ALL_GLINT_COLORS;
    }

    /**
     * Returns the texture to bind instead of {@code location}: our colored glint if {@code location} is one of
     * vanilla's glint textures and a color is configured, otherwise {@code location} unchanged.
     */
    public static Identifier replaceGlintTexture(Identifier location) {
        if (CONFIG == null
                || !(location.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                    || location.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR))) {
            return location;
        }
        return COLOR_NAME_TO_TEXTURE.getOrDefault(CONFIG.glintColor.toLowerCase(Locale.ROOT), location);
    }
}
