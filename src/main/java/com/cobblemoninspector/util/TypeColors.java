package com.cobblemoninspector.util;

import java.util.HashMap;
import java.util.Map;

public class TypeColors {
    private static final Map<String, Integer> C = new HashMap<>();
    static {
        C.put("normal",0xFFA8A878); C.put("fire",0xFFF08030); C.put("water",0xFF6890F0);
        C.put("electric",0xFFF8D030); C.put("grass",0xFF78C850); C.put("ice",0xFF98D8D8);
        C.put("fighting",0xFFC03028); C.put("poison",0xFFA040A0); C.put("ground",0xFFE0C068);
        C.put("flying",0xFFA890F0); C.put("psychic",0xFFF85888); C.put("bug",0xFFA8B820);
        C.put("rock",0xFFB8A038); C.put("ghost",0xFF705898); C.put("dragon",0xFF7038F8);
        C.put("dark",0xFF705848); C.put("steel",0xFFB8B8D0); C.put("fairy",0xFFEE99AC);
    }
    public static int get(String t) { return C.getOrDefault(t.toLowerCase(), 0xFFAAAAAA); }
    public static int getBg(String t) {
        int c=get(t); return (0xAA<<24)|(((c>>16&0xFF)/2)<<16)|(((c>>8&0xFF)/2)<<8)|((c&0xFF)/2);
    }
}
