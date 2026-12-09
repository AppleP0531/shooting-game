package com.game.shooting_game.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Shape;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.game.shooting_game.ui.NullImage.Kind;

class NullImageTest {
    private static final int[][] CORNERS = { { 0, 0 }, { 95, 0 }, { 0, 95 }, { 95, 95 }, { 3, 3 } };

    private static int alpha(BufferedImage im, int x, int y) {
        return im.getRGB(x, y) >>> 24;
    }

    @Test
    @DisplayName("どの要素でも、ダミー画像が正方形(96x96)で描ける")
    void renderAll() {
        for (Kind k : Kind.values()) {
            BufferedImage im = NullImage.render(k);
            assertThat(im.getWidth()).as(k + " の幅").isEqualTo(96);
            assertThat(im.getHeight()).as(k + " の高さ").isEqualTo(96);
        }
    }

    @Test
    @DisplayName("船以外は、四隅も不透明な正方形")
    void nonShipCornersOpaque() {
        for (Kind k : Kind.values()) {
            if (NullImage.isShip(k))
                continue;
            BufferedImage im = NullImage.render(k);
            for (int[] c : CORNERS)
                assertThat(alpha(im, c[0], c[1])).as(k + " の角 " + c[0] + "," + c[1]).isEqualTo(255);
        }
    }

    @Test
    @DisplayName("船は、四隅が透明で中央が不透明")
    void shipCornersTransparent() {
        for (Kind k : Kind.values()) {
            if (!NullImage.isShip(k))
                continue;
            BufferedImage im = NullImage.render(k);
            for (int[] c : CORNERS)
                assertThat(alpha(im, c[0], c[1])).as(k + " の角 " + c[0] + "," + c[1]).isZero();
            assertThat(alpha(im, 48, 48)).as(k + " の中央").isEqualTo(255);
        }
    }

    @Test
    @DisplayName("isShip は、自機・敵・ボスだけ true")
    void isShip() {
        for (Kind k : Kind.values())
            assertThat(NullImage.isShip(k)).as(k.name())
                    .isEqualTo(k == Kind.PLAYER || k == Kind.ENEMY || k == Kind.BOSS);
    }

    @Test
    @DisplayName("silhouette は、船では機体の形を返し、船以外では null")
    void silhouetteNullness() {
        for (Kind k : Kind.values()) {
            if (NullImage.isShip(k))
                assertThat(NullImage.silhouette(k)).as(k.name()).isNotNull();
            else
                assertThat(NullImage.silhouette(k)).as(k.name()).isNull();
        }
    }

    @Test
    @DisplayName("機体の形は、中央を含み、四隅を含まない")
    void silhouetteShape() {
        for (Kind k : Kind.values()) {
            if (!NullImage.isShip(k))
                continue;
            Shape s = NullImage.silhouette(k);
            assertThat(s.contains(48, 48)).as(k + " の中央").isTrue();
            for (int[] c : CORNERS)
                assertThat(s.contains(c[0], c[1])).as(k + " の角 " + c[0] + "," + c[1]).isFalse();
        }
    }

    @Test
    @DisplayName("機体の形は、左右対称")
    void silhouetteSymmetric() {
        double[][] points = { { 30.5, 50.5 }, { 20.5, 20.5 }, { 10.5, 60.5 }, { 60.5, 80.5 }, { 45.5, 5.5 },
                { 5.5, 40.5 }, { 70.5, 30.5 }, { 35.5, 75.5 }, { 25.5, 90.5 }, { 8.5, 10.5 } };
        for (Kind k : Kind.values()) {
            if (!NullImage.isShip(k))
                continue;
            Shape s = NullImage.silhouette(k);
            int inside = 0;
            for (double[] p : points) {
                assertThat(s.contains(96 - p[0], p[1])).as(k + " の点 " + p[0] + "," + p[1])
                        .isEqualTo(s.contains(p[0], p[1]));
                if (s.contains(p[0], p[1]))
                    inside++;
            }
            // 点がすべて外側では、対称性を確かめたことにならない
            assertThat(inside).as(k + " の内側の点の数").isPositive();
        }
    }

    @Test
    @DisplayName("機体の形から輪郭線ぶん離れた外側は、画像でも透明")
    void outsideSilhouetteTransparent() {
        int[][] around = { { 5, 0 }, { -5, 0 }, { 0, 5 }, { 0, -5 }, { 4, 4 }, { -4, -4 }, { 4, -4 }, { -4, 4 } };
        for (Kind k : Kind.values()) {
            if (!NullImage.isShip(k))
                continue;
            Shape s = NullImage.silhouette(k);
            BufferedImage im = NullImage.render(k);
            int checked = 0;
            for (int y = 0; y < 96; y += 3)
                for (int x = 0; x < 96; x += 3) {
                    boolean far = !s.contains(x + 0.5, y + 0.5);
                    for (int[] d : around)
                        far &= !s.contains(x + 0.5 + d[0], y + 0.5 + d[1]);
                    if (!far)
                        continue;
                    checked++;
                    assertThat(alpha(im, x, y)).as(k + " の点 " + x + "," + y).isZero();
                }
            assertThat(checked).as(k + " で確かめた点の数").isGreaterThan(100);
        }
    }

    @Test
    @DisplayName("要素ごとに色が違う(船以外は角、船は機体の内側の点で比べる)")
    void colorsDiffer() {
        java.util.Set<Integer> colors = new java.util.HashSet<>();
        for (Kind k : Kind.values()) {
            BufferedImage im = NullImage.render(k);
            colors.add(NullImage.isShip(k) ? im.getRGB(48, 20) : im.getRGB(0, 0));
        }
        assertThat(colors).hasSize(Kind.values().length);
    }

    @Test
    @DisplayName("frames は、指定のコマ数ぶん(0以下でも1枚)の同じ絵を返す")
    void frames() {
        assertThat(NullImage.frames(Kind.ENEMY, 12)).hasSize(12).doesNotContainNull();
        assertThat(NullImage.frames(Kind.ENEMY, 0)).hasSize(1);
        BufferedImage[] f = NullImage.frames(Kind.BULLET, 4);
        assertThat(f[0]).isSameAs(f[3]);
    }
}
