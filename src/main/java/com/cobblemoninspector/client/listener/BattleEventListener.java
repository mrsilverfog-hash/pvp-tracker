package com.cobblemoninspector.client.listener;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemoninspector.client.BattleState;
import com.cobblemoninspector.client.BattleState.MoveInfo;
import com.cobblemoninspector.client.CobblemonInspectorClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Environment(EnvType.CLIENT)
public class BattleEventListener {

    public static void register() {
        CobblemonEvents.BATTLE_STARTED_POST.subscribe(event -> {
            var actors = event.getBattle().getActors();
            boolean vsPlayer = actors.stream()
                .filter(a -> a instanceof PlayerBattleActor)
                .anyMatch(a -> {
                    var uuid = ((PlayerBattleActor) a).getPlayerUUIDs().iterator().next();
                    var me = MinecraftClient.getInstance().player;
                    return me != null && !uuid.equals(me.getUuid());
                });
            BattleState.get().startBattle(vsPlayer);
            CobblemonInspectorClient.LOGGER.info("[Inspector] Battle started vsPlayer={}", vsPlayer);
            refresh(actors);
        });

        CobblemonEvents.BATTLE_FAINTED.subscribe(event ->
            refresh(event.getBattle().getActors()));

        CobblemonEvents.BATTLE_VICTORY.subscribe(event ->
            BattleState.get().endBattle());

        CobblemonEvents.BATTLE_FLED.subscribe(event ->
            BattleState.get().endBattle());
    }

    private static void refresh(Collection<BattleActor> actors) {
        var me = MinecraftClient.getInstance().player;
        if (me == null) return;
        for (BattleActor actor : actors) {
            if (!(actor instanceof PlayerBattleActor pa)) continue;
            if (pa.getPlayerUUIDs().iterator().next().equals(me.getUuid())) continue;
            actor.getActivePokemon().forEach(ap ->
                populate(ap.getBattlePokemon().getOriginalPokemon()));
        }
    }

    private static void populate(Pokemon p) {
        List<MoveInfo> moves = new ArrayList<>();
        p.getMoveSet().getMoves().forEach(m -> {
            if (m != null) moves.add(new MoveInfo(m.getName(), m.getType().getName(), m.getCurrentPp(), m.getMaxPp()));
        });
        var e = p.getEvs();
        int[] evs = {
            e.getOrDefault(Stats.HP, 0),
            e.getOrDefault(Stats.ATTACK, 0),
            e.getOrDefault(Stats.DEFENCE, 0),
            e.getOrDefault(Stats.SPECIAL_ATTACK, 0),
            e.getOrDefault(Stats.SPECIAL_DEFENCE, 0),
            e.getOrDefault(Stats.SPEED, 0)
        };
        BattleState.get().setOpponent(p.getSpecies().getName(), p.getLevel(), moves, evs);
        CobblemonInspectorClient.LOGGER.info("[Inspector] Opponent: {} lv{}", p.getSpecies().getName(), p.getLevel());
    }
}
