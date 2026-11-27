package net.tpwithme;

import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.players.ServerOpListEntry;
import net.tpwithme.config.TpWithMeConfig;
import net.tpwithme.permission.PermissionManager;

import java.util.List;

import static net.tpwithme.RegressionTests.check;
import static net.tpwithme.RegressionTests.field;

final class CommandRegressionTests {
    static void run(GameTestHelper h, ServerPlayer player) throws Exception {
        var server = h.getLevel().getServer();
        var commands = server.getCommands();
        var config = TpWithMeConfig.get();
        var source = player.createCommandSourceStack();
        var ops = server.getPlayerList().getOps();
        var profile = player.nameAndId();
        try {
            for (String subcommand : List.of("info", "reload")) {
                for (var level : List.of(LevelBasedPermissionSet.ALL, LevelBasedPermissionSet.MODERATOR,
                        LevelBasedPermissionSet.GAMEMASTER)) {
                    boolean[] succeeded = {false};
                    commands.performPrefixedCommand(source.withPermission(level)
                            .withCallback((success, result) -> succeeded[0] = success && result == 1),
                            "tpwithme " + subcommand);
                    boolean allowed = level == LevelBasedPermissionSet.GAMEMASTER;
                    check(h, succeeded[0] == allowed && (allowed || TpWithMeConfig.get() == config),
                            "command " + subcommand + " respects " + level.level());
                }
            }
            check(h, TpWithMeConfig.get() != config, "authorized reload replaces live configuration");
            for (var level : List.of(LevelBasedPermissionSet.ALL, LevelBasedPermissionSet.MODERATOR,
                    LevelBasedPermissionSet.GAMEMASTER)) {
                ops.add(new ServerOpListEntry(profile, level, false));
                var packet = commands.suggestionBox().toPacket(player);
                var suggestions = SuggestionBox.fromPacket(packet)
                        .parse("tpwithme ", new ServerPlayerSuggestionContext(player)).computeSuggestions().join()
                        .getList().stream().map(suggestion -> suggestion.getText()).toList();
                check(h, level == LevelBasedPermissionSet.GAMEMASTER
                                ? suggestions.containsAll(List.of("info", "reload")) : suggestions.isEmpty(),
                        "serialized command tree respects " + level.level() + ": " + suggestions);
            }
        } finally {
            ops.remove(profile);
            field(TpWithMeConfig.class, "instance").set(null, config);
            PermissionManager.refreshState();
        }
    }
}
