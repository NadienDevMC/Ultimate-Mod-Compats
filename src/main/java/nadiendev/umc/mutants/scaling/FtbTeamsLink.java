package nadiendev.umc.mutants.scaling;

import java.util.UUID;
import javax.annotation.Nullable;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.server.level.ServerPlayer;

/** Only loaded when FTB Teams is installed. */
final class FtbTeamsLink {

    private FtbTeamsLink() {
    }

    /** The id of the player's party team, or null when the player is on their own. */
    @Nullable
    static UUID partyOf(ServerPlayer player) {
        if (!FTBTeamsAPI.api().isManagerLoaded()) {
            return null;
        }
        return FTBTeamsAPI.api().getManager().getTeamForPlayer(player)
                .filter(Team::isPartyTeam)
                .map(Team::getId)
                .orElse(null);
    }
}
