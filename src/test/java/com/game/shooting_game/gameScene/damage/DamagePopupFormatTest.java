package com.game.shooting_game.gameScene.damage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DamagePopupFormatTest {
    /** まとめる表記(compact=true) */
    private static String compact(double amount, boolean crit) {
        return DamagePopupManager.format(amount, crit, true);
    }

    /** まとめない表記(compact=false。カンマ区切りの全桁) */
    private static String full(double amount, boolean crit) {
        return DamagePopupManager.format(amount, crit, false);
    }

    // ---- compact=true ----

    @Test
    void まとめる_小さい数はそのまま() {
        assertEquals("1", compact(0, false)); // 最低1
        assertEquals("29", compact(29.4, false));
        assertEquals("9999", compact(9999, false)); // カンマなし
    }

    @Test
    void まとめる_大きい数は万億兆にまとめる() {
        assertEquals("1万", compact(10_000, false));
        assertEquals("22.7万", compact(227_426, false));
        assertEquals("231万", compact(2_314_060, false));
        assertEquals("1億", compact(100_000_000, false));
        assertEquals("1.2億", compact(120_000_000, false));
        assertEquals("1兆", compact(1_000_000_000_000L, false));
        assertEquals("1.5兆", compact(1_500_000_000_000L, false));
    }

    @Test
    void まとめる_会心は感嘆符が付く() {
        assertEquals("22.7万!", compact(227_426, true));
        assertEquals("5!", compact(5, true));
        assertEquals("1.2億!", compact(120_000_000, true));
    }

    // ---- compact=false ----

    @Test
    void まとめない_小さい数はそのまま() {
        assertEquals("1", full(0, false)); // 最低1
        assertEquals("29", full(29.4, false));
        assertEquals("999", full(999, false)); // カンマが入らない最大
    }

    @Test
    void まとめない_カンマ区切りの全桁で出す() {
        assertEquals("1,000", full(1_000, false));
        assertEquals("9,999", full(9_999, false));
        assertEquals("10,000", full(10_000, false)); // まとめる表記なら「1万」になる境界
        assertEquals("227,426", full(227_426, false));
        assertEquals("2,314,060", full(2_314_060, false));
        assertEquals("99,999,999", full(99_999_999, false));
        assertEquals("100,000,000", full(100_000_000, false)); // まとめる表記なら「1億」になる境界
        assertEquals("120,000,000", full(120_000_000, false));
    }

    @Test
    void まとめない_兆の位でも全桁で出す() {
        assertEquals("1,000,000,000,000", full(1_000_000_000_000L, false));
        assertEquals("1,500,000,000,000", full(1_500_000_000_000L, false));
    }

    @Test
    void まとめない_会心は感嘆符が付く() {
        assertEquals("227,426!", full(227_426, true));
        assertEquals("5!", full(5, true));
        assertEquals("120,000,000!", full(120_000_000, true));
    }

    // ---- 両方の表記に共通 ----

    @Test
    void 小数は四捨五入し_1未満は1になる() {
        for (boolean c : new boolean[] { true, false }) {
            assertEquals("1", DamagePopupManager.format(0.4, false, c));
            assertEquals("1", DamagePopupManager.format(-5, false, c));
            assertEquals("30", DamagePopupManager.format(29.5, false, c));
            assertEquals("29", DamagePopupManager.format(29.49, false, c));
            assertEquals("1!", DamagePopupManager.format(0, true, c));
        }
        // 丸めた結果が桁の境界をまたぐ場合
        assertEquals("1万", compact(9_999.5, false));
        assertEquals("10,000", full(9_999.5, false));
    }
}
