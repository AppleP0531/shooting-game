package com.game.shooting_game.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

/**
 * 画像ファイルが見つからないときに、代わりに出すダミー画像(「?」の入った市松模様。要素ごとに色が違う)
 *
 * img/null/<要素名>.png があればそれを使い、なければ同じ見た目をコードで描く。
 * どの要素の画像が欠けているかが、ひと目で分かるようにするためのもの。
 * 船(自機・敵・ボス)は、種類ごとの機体の形で切り抜いた市松模様にする(外側は透明)。
 */
public final class NullImage {
    /** 要素の種類(色が違う) */
    public enum Kind {
        BULLET(new Color(255, 80, 200)), // 弾
        ITEM(new Color(80, 220, 120)), // アイテム
        RESOURCE(new Color(255, 190, 60)), // 素材
        ENEMY(new Color(255, 90, 90)), // 敵
        BOSS(new Color(190, 60, 60)), // ボス
        PLAYER(new Color(80, 160, 255)), // 自機
        OBJECT(new Color(170, 170, 170)), // そのほかの物(シールドなど)
        MODULE(new Color(180, 120, 255)), // モジュール
        UI(new Color(255, 255, 255)); // ボタンなど

        private final Color color;

        Kind(Color color) {
            this.color = color;
        }

        public Color getColor() {
            return color;
        }
    }

    private static final int SIZE = 96;
    private static final Map<Kind, BufferedImage> CACHE = new EnumMap<>(Kind.class);

    private NullImage() {
    }

    /** ダミー画像(1枚) */
    public static synchronized BufferedImage of(Kind kind) {
        return CACHE.computeIfAbsent(kind, k -> {
            try {
                return UIBuilder.loadImage("/static/img/null/" + k.name().toLowerCase() + ".png");
            } catch (java.io.IOException | RuntimeException e) {
                return render(k);
            }
        });
    }

    /** 使うコマ数ぶんに並べたダミー画像(アニメーションの添字がずれないよう、同じ絵を並べる) */
    public static BufferedImage[] frames(Kind kind, int count) {
        BufferedImage[] frames = new BufferedImage[Math.max(1, count)];
        java.util.Arrays.fill(frames, of(kind));
        return frames;
    }

    /** 船(自機・敵・ボス)の種類か。船は正方形ではなく、機体の形で切り抜く */
    public static boolean isShip(Kind kind) {
        return kind == Kind.PLAYER || kind == Kind.ENEMY || kind == Kind.BOSS;
    }

    /**
     * 船の種類ごとの機体の形(96x96の画像の座標。機首は上)
     * 敵・ボスはゲーム内で180度回して描かれるので、画像では上向きのままで下向きに見える。
     *
     * @return 機体の形。船でなければnull
     */
    public static Shape silhouette(Kind kind) {
        // 右半分の頂点(中心線からのxのずれ, y)。左右対称にして閉じた形にする
        int[][] half = switch (kind) {
            // 自機: 細い機首と、後ろに伸びる後退翼の戦闘機
            case PLAYER -> new int[][] { { 0, 4 }, { 9, 22 }, { 13, 38 }, { 44, 62 }, { 44, 74 }, { 14, 70 },
                    { 12, 80 }, { 22, 88 }, { 22, 93 }, { 0, 88 } };
            // 敵: 前に張り出した前進翼と、二股の尾翼
            case ENEMY -> new int[][] { { 0, 6 }, { 6, 20 }, { 9, 34 }, { 40, 20 }, { 45, 28 }, { 20, 56 },
                    { 18, 70 }, { 30, 84 }, { 27, 91 }, { 9, 81 }, { 0, 86 } };
            // ボス: 幅の広い重厚な機体(機首の両脇の主砲、厚い翼、二股の尾)
            case BOSS -> new int[][] { { 0, 4 }, { 8, 14 }, { 10, 26 }, { 17, 27 }, { 17, 8 }, { 24, 8 },
                    { 25, 30 }, { 44, 42 }, { 46, 62 }, { 40, 68 }, { 28, 63 }, { 26, 78 }, { 35, 89 },
                    { 14, 92 }, { 8, 84 }, { 0, 88 } };
            default -> null;
        };
        if (half == null)
            return null;
        double mid = SIZE / 2.0;
        Path2D.Double p = new Path2D.Double();
        p.moveTo(mid + half[0][0], half[0][1]);
        for (int i = 1; i < half.length; i++)
            p.lineTo(mid + half[i][0], half[i][1]);
        // 左半分は逆順にたどる(中心線上の頂点は重ねない)
        for (int i = half.length - 1; i >= 0; i--)
            if (half[i][0] != 0)
                p.lineTo(mid - half[i][0], half[i][1]);
        p.closePath();
        return p;
    }

    /** コードでダミー画像を描く(img/null の画像もこれで作った) */
    public static BufferedImage render(Kind kind) {
        BufferedImage im = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = kind.getColor();
        Color dark = new Color(c.getRed() / 4, c.getGreen() / 4, c.getBlue() / 4);
        int cell = SIZE / 6;
        for (int y = 0; y < 6; y++)
            for (int x = 0; x < 6; x++) {
                g.setColor((x + y) % 2 == 0 ? c : dark);
                g.fillRect(x * cell, y * cell, cell, cell);
            }
        Shape ship = silhouette(kind);
        // 船は「?」を機体からはみ出さない大きさにする
        drawQuestion(g, ship == null ? 60 : 40);
        if (ship != null) {
            // 機体の形の外側を消して透明にする(縁は滑らかにする)。
            // DstIn は描いた範囲にしか効かないので、画像全体ぶんのマスクを重ねる
            BufferedImage mask = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D mg = mask.createGraphics();
            mg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            mg.setColor(Color.WHITE);
            mg.fill(ship);
            mg.dispose();
            g.setComposite(AlphaComposite.DstIn);
            g.drawImage(mask, 0, 0, null);
            g.setComposite(AlphaComposite.SrcOver);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(ship);
        } else {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(4f));
            g.drawRect(2, 2, SIZE - 5, SIZE - 5);
        }
        g.dispose();
        return im;
    }

    /** 中央に影つきの「?」を描く */
    private static void drawQuestion(Graphics2D g, int fontSize) {
        g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        var fm = g.getFontMetrics();
        int tx = (SIZE - fm.stringWidth("?")) / 2;
        int ty = (SIZE - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(Color.BLACK);
        g.drawString("?", tx + 2, ty + 2);
        g.setColor(Color.WHITE);
        g.drawString("?", tx, ty);
    }
}
