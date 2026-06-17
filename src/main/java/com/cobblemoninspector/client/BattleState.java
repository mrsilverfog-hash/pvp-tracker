package com.cobblemoninspector.client;

import java.util.ArrayList;
import java.util.List;

public class BattleState {
    private static final BattleState INSTANCE = new BattleState();
    public static BattleState get() { return INSTANCE; }

    private boolean inBattle = false;
    private boolean vsPlayer = false;
    private String pokemonName = "";
    private int level = 0;
    private final List<MoveInfo> moves = new ArrayList<>();
    private int[] evs = new int[6];

    public boolean isInBattle()      { return inBattle; }
    public boolean isVsPlayer()      { return vsPlayer; }
    public String  getPokemonName()  { return pokemonName; }
    public int     getLevel()        { return level; }
    public List<MoveInfo> getMoves() { return moves; }
    public int[]   getEvs()          { return evs; }

    public void startBattle(boolean vsPlayer) {
        this.inBattle = true; this.vsPlayer = vsPlayer; clear();
    }
    public void endBattle() {
        this.inBattle = false; this.vsPlayer = false; clear();
    }
    public void setOpponent(String name, int level, List<MoveInfo> moves, int[] evs) {
        this.pokemonName = name; this.level = level;
        this.moves.clear(); this.moves.addAll(moves);
        this.evs = evs != null ? evs : new int[6];
    }
    private void clear() {
        pokemonName = ""; level = 0; moves.clear(); evs = new int[6];
    }

    public record MoveInfo(String name, String type, int pp, int maxPp) {}
}
