package com.game.shooting_game.gameScene.damage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DotPopupBufferTest {
    private static final double EPS = 1e-9;

    @Test
    void 何もためていなければ0を返す() {
        DotPopupBuffer buf = new DotPopupBuffer();
        assertEquals(0, buf.update(1.0, true), EPS);
        assertEquals(0, buf.update(1.0, false), EPS);
        assertEquals(0, buf.getPending(), EPS);
    }

    @Test
    void 間隔未満では0で_間隔に達したら合計を返して空になる() {
        DotPopupBuffer buf = new DotPopupBuffer();
        buf.add(3);
        buf.add(4);
        assertEquals(7, buf.getPending(), EPS);

        assertEquals(0, buf.update(DotPopupBuffer.INTERVAL - 0.1, true), EPS);
        assertEquals(7, buf.getPending(), EPS); // まだ出していない

        assertEquals(7, buf.update(0.1, true), EPS); // 合計が INTERVAL に達した
        assertEquals(0, buf.getPending(), EPS);
        assertEquals(0, buf.update(DotPopupBuffer.INTERVAL, true), EPS); // 空になっている
    }

    @Test
    void activeがfalseなら間隔を待たずに出し切る() {
        DotPopupBuffer buf = new DotPopupBuffer();
        buf.add(5);
        assertEquals(5, buf.update(0.01, false), EPS);
        assertEquals(0, buf.getPending(), EPS);
    }

    @Test
    void ゼロ以下のaddは無視する() {
        DotPopupBuffer buf = new DotPopupBuffer();
        buf.add(0);
        buf.add(-3);
        assertEquals(0, buf.getPending(), EPS);
        assertEquals(0, buf.update(DotPopupBuffer.INTERVAL, false), EPS);

        buf.add(2);
        buf.add(-10); // ためた分を減らさない
        assertEquals(2, buf.getPending(), EPS);
    }

    @Test
    void 空のあいだはtimerが進まず_ためていない時間は次の間隔に数えない() {
        DotPopupBuffer buf = new DotPopupBuffer();
        // 何もためていない間に十分な時間が過ぎる
        assertEquals(0, buf.update(10.0, true), EPS);

        buf.add(1);
        // ためた直後の最初の update では、間隔未満なので出さない
        assertEquals(0, buf.update(0.1, true), EPS);
        assertEquals(1, buf.update(DotPopupBuffer.INTERVAL, true), EPS);
    }

    @Test
    void 出したあとのtimerは0に戻り_次の間隔をあらためて数える() {
        DotPopupBuffer buf = new DotPopupBuffer();
        buf.add(1);
        assertEquals(1, buf.update(DotPopupBuffer.INTERVAL, true), EPS);

        buf.add(2);
        assertEquals(0, buf.update(DotPopupBuffer.INTERVAL - 0.1, true), EPS);
        assertEquals(2, buf.update(0.1, true), EPS);
    }

    @Test
    void 毎フレーム少量を足すと間隔ごとに合計が1つにまとまる() {
        DotPopupBuffer buf = new DotPopupBuffer();
        double dt = 1.0 / 60;
        int frames = 0;
        double out = 0;
        // 最初の1つが出るまで回す(途中は常に0)。浮動小数の誤差で±1フレームずれうるので上限は余裕を持たせる
        while (out == 0 && frames < 100) {
            buf.add(1);
            out = buf.update(dt, true);
            frames++;
        }
        assertTrue(frames >= 30 && frames <= 31, "frames=" + frames);
        assertEquals(frames, out, EPS); // 毎フレーム1ずつ足した分が全部まとまっている
        assertEquals(0, buf.getPending(), EPS);

        // 2つ目も同じようにまとまる
        int frames2 = 0;
        out = 0;
        while (out == 0 && frames2 < 100) {
            buf.add(1);
            out = buf.update(dt, true);
            frames2++;
        }
        assertTrue(frames2 >= 30 && frames2 <= 31, "frames2=" + frames2);
        assertEquals(frames2, out, EPS);
    }
}
