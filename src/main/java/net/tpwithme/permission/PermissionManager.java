package net.tpwithme.permission;

import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.tpwithme.TpWithMe;
import net.tpwithme.config.TpWithMeConfig;

public final class PermissionManager {

    public static final String USE_PERMISSION = "tpwithme.use";
    public static final String CROSS_DIMENSIONAL_TELEPORT_PERMISSION =
            "tpwithme.crossdimensionalteleport";
    public static final String ENDER_PEARL_TELEPORT_PERMISSION =
            "tpwithme.enderpearlteleport";
    public static final String CHORUS_FRUIT_TELEPORT_PERMISSION =
            "tpwithme.chorusfruitteleport";

    private static final Identifier USE_NODE = fabricNode(USE_PERMISSION);
    private static final Identifier CROSS_DIMENSION_NODE = fabricNode(CROSS_DIMENSIONAL_TELEPORT_PERMISSION);
    private static final Identifier ENDER_PEARL_NODE = fabricNode(ENDER_PEARL_TELEPORT_PERMISSION);
    private static final Identifier CHORUS_FRUIT_NODE = fabricNode(CHORUS_FRUIT_TELEPORT_PERMISSION);

    private static boolean luckPermsInstalled;
    private static volatile boolean luckPermsActive;

    private PermissionManager() {}

    public static void refreshState() {
        luckPermsInstalled = FabricLoader.getInstance().isModLoaded("luckperms");
        luckPermsActive = TpWithMeConfig.get().useLuckPerms && luckPermsInstalled;

        if (luckPermsActive) {
            TpWithMe.LOGGER.debug("{} LuckPerms permissions are active.", TpWithMe.prefix());
            return;
        }

        if (TpWithMeConfig.get().useLuckPerms) {
            TpWithMe.LOGGER.warn("{} useLuckPerms is enabled, but LuckPerms is not installed. Everyone can use TpWithMe.",
                    TpWithMe.prefix());
            return;
        }

        TpWithMe.LOGGER.debug("{} LuckPerms integration is disabled in the config.", TpWithMe.prefix());
    }

    public static boolean isLuckPermsActive() {
        return luckPermsActive;
    }

    public static boolean canUse(ServerPlayer player) {
        return can(player, USE_NODE);
    }

    public static boolean canCrossDimensionalTeleport(ServerPlayer player) {
        return can(player, CROSS_DIMENSION_NODE);
    }

    public static boolean canEnderPearlTeleport(ServerPlayer player) {
        return can(player, ENDER_PEARL_NODE);
    }

    public static boolean canChorusFruitTeleport(ServerPlayer player) {
        return can(player, CHORUS_FRUIT_NODE);
    }

    private static boolean can(ServerPlayer player, Identifier node) {
        return !luckPermsActive || ((PermissionContextOwner) player).checkPermission(node, false);
    }

    private static Identifier fabricNode(String luckPermsNode) {
        // LuckPerms translates namespace:path back to the existing dotted node.
        return Identifier.parse(luckPermsNode.replaceFirst("\\.", ":"));
    }
}
