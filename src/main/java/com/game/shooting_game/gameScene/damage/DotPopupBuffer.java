package com.game.shooting_game.gameScene.damage;

/**
 * 継続ダメージ(毒・炎)のダメージ数字をまとめる入れ物
 * 継続ダメージは毎フレーム少しずつ入るので、そのまま数字を出すと毎フレーム1つずつ数字が出て画面を埋めてしまう。
 * 一定の間隔ぶんを足し合わせ、1つの数字として出す。画面や船に依存しない計算だけを持つ(テストできる)。
 */
public final class DotPopupBuffer {
    /** 数字を出す間隔(秒) */
    public static final double INTERVAL = 0.5;

    private double pending = 0; // まだ数字にしていないダメージの合計
    private double timer = 0; // 最初にためてからの経過時間(秒)

    /**
     * 継続ダメージをためる
     *
     * @param amount ダメージ量(0以下は無視する)
     */
    public void add(double amount) {
        if (amount > 0)
            pending += amount;
    }

    /**
     * 時間を進め、数字を出す時になったら、ためた量を返す
     *
     * @param dt     経過時間
     * @param active 継続ダメージがまだ続くか(続かなければ、間隔を待たずに出し切る)
     * @return 数字として出す量(出さないときは0)
     */
    public double update(double dt, boolean active) {
        if (pending <= 0) {
            timer = 0;
            return 0;
        }
        timer += dt;
        if (active && timer < INTERVAL)
            return 0;
        double out = pending;
        pending = 0;
        timer = 0;
        return out;
    }

    /** まだ数字にしていないダメージの合計 */
    public double getPending() {
        return pending;
    }
}
