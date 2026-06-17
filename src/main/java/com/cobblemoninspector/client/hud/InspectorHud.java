package com.cobblemoninspector.client.hud;

import com.cobblemoninspector.client.BattleState;
import com.cobblemoninspector.client.BattleState.MoveInfo;
import com.cobblemoninspector.util.TypeColors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;

@Environment(EnvType.CLIENT)
public class InspectorHud {

    private static final int W       = 160;
    private static final int PAD     = 5;
    private static final int LH      = 10;
    private static final int MOVE_H  = 13;
    private static final int BAR_W   = 44;
    private static final int BAR_H   = 4;

    private static final int BG          = 0xBB000000;
    private static final int HEADER_BG   = 0xCC1A1A2E;
    private static final int SECTION_BG  = 0xCC16213E;
    private static final int WHITE       = 0xFFFFFFFF;
    private static final int YELLOW      = 0xFFFFD700;
    private static final int GRAY        = 0xFFAAAAAA;
    private static final int BAR_EMPTY   = 0xFF333333;
    private static final int BAR_FILL    = 0xFF00C8FF;
    private static final int EV_MAX      = 0xFF00FF88;

    public void render(DrawContext ctx, float delta) {
        BattleState s = BattleState.get();
        if (!s.isInBattle()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;

        TextRenderer font = mc.textRenderer;
        List<MoveInfo> moves = s.getMoves();
        int[] evs = s.getEvs();

        int x = ctx.getScaledWindowWidth() - W - 4;
        int y = 4;

        int h = (LH + PAD*2)
              + (LH+2) + (moves.isEmpty() ? MOVE_H+2 : moves.size()*(MOVE_H+2)) + PAD
              + (LH+2) + 3*(LH+3) + PAD;

        // border + bg
        ctx.fill(x-1, y-1, x+W+1, y+h+1, 0xFF0F3460);
        ctx.fill(x,   y,   x+W,   y+h,   BG);

        // header
        ctx.fill(x, y, x+W, y+LH+PAD*2, HEADER_BG);
        String title = "\u2694 " + s.getPokemonName().toUpperCase() + "  lv." + s.getLevel();
        drawC(ctx, font, title, x, y+PAD, W, YELLOW);
        y += LH + PAD*2;

        // MOVES
        ctx.fill(x, y, x+W, y+LH, SECTION_BG);
        draw(ctx, font, "MOVES", x+PAD, y+1, GRAY);
        y += LH+2;
        if (moves.isEmpty()) {
            draw(ctx, font, "  -", x+PAD, y, GRAY);
            y += MOVE_H+2;
        } else {
            for (MoveInfo m : moves) { drawMove(ctx, font, m, x, y); y += MOVE_H+2; }
        }
        y += PAD;

        // EVS
        ctx.fill(x, y, x+W, y+LH, SECTION_BG);
        draw(ctx, font, "EV SPREAD", x+PAD, y+1, GRAY);
        y += LH+2;

        String[] labels = {"HP","Atk","Def","SpA","SpD","Spe"};
        int[] cols = {0xFF77DD77,0xFFFF6B6B,0xFFFFD700,0xFF74B9FF,0xFF55EFC4,0xFFFD79A8};
        int half = W/2;
        for (int r=0; r<3; r++) {
            drawEv(ctx, font, labels[r*2],   evs[r*2],   cols[r*2],   x+PAD,  y, half-PAD);
            drawEv(ctx, font, labels[r*2+1], evs[r*2+1], cols[r*2+1], x+half, y, half-PAD);
            y += LH+3;
        }
    }

    private void drawMove(DrawContext ctx, TextRenderer font, MoveInfo m, int x, int y) {
        ctx.fill(x+PAD-1, y, x+W-PAD+1, y+MOVE_H, 0x44FFFFFF);
        int bw=36, bx=x+W-PAD-bw;
        ctx.fill(bx, y+1, bx+bw, y+MOVE_H-1, TypeColors.getBg(m.type()));
        drawC(ctx, font, m.type().toUpperCase(), bx, y+2, bw, TypeColors.get(m.type()));
        String n = m.name().length()>14 ? m.name().substring(0,13)+"." : m.name();
        draw(ctx, font, n, x+PAD+1, y+2, WHITE);
        if (m.maxPp()>0) {
            float r=(float)m.pp()/m.maxPp();
            int pc = r>0.5f ? 0xFF55EFC4 : r>0.25f ? 0xFFFFD700 : 0xFFFF6B6B;
            int py=y+MOVE_H-3, pw=(int)(30*r);
            ctx.fill(x+PAD+1, py, x+PAD+1+pw, py+1, pc);
            ctx.fill(x+PAD+1+pw, py, x+PAD+31, py+1, BAR_EMPTY);
        }
    }

    private void drawEv(DrawContext ctx, TextRenderer font, String label, int ev, int col, int x, int y, int w) {
        draw(ctx, font, label, x, y, col);
        int lw=font.getWidth(label)+2, bx=x+lw, by=y+(LH-BAR_H)/2;
        int fw=(int)(BAR_W*(ev/252f));
        ctx.fill(bx, by, bx+BAR_W, by+BAR_H, BAR_EMPTY);
        if (fw>0) ctx.fill(bx, by, bx+fw, by+BAR_H, ev>=252 ? EV_MAX : BAR_FILL);
        draw(ctx, font, String.valueOf(ev), bx+BAR_W+2, y, ev>=252 ? EV_MAX : ev>0 ? WHITE : GRAY);
    }

    private void draw(DrawContext ctx, TextRenderer f, String t, int x, int y, int c) {
        ctx.drawText(f, Text.literal(t), x, y, c, false);
    }
    private void drawC(DrawContext ctx, TextRenderer f, String t, int px, int y, int w, int c) {
        ctx.drawText(f, Text.literal(t), px+(w-f.getWidth(t))/2, y, c, false);
    }
}
