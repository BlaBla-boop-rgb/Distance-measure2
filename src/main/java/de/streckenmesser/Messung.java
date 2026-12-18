package de.streckenmesser;

import net.minecraft.core.BlockPos;

/** Speichert Start- und Endpunkt und rechnet die Strecke aus. */
public final class Messung {

    public static BlockPos start = null;
    public static BlockPos ende = null;
    /** Strecke im Spiel mit Partikeln markieren */
    public static boolean anzeigen = true;

    private Messung() {}

    public static boolean fertig() {
        return start != null && ende != null;
    }

    public static void reset() {
        start = null;
        ende = null;
    }

    public static int dx() { return Math.abs(ende.getX() - start.getX()); }
    public static int dy() { return Math.abs(ende.getY() - start.getY()); }
    public static int dz() { return Math.abs(ende.getZ() - start.getZ()); }

    /** Länge in Blöcken, Start- und Endblock mitgezählt (wie beim Abzählen im Tunnel). */
    public static int laenge() {
        return Math.max(dx(), Math.max(dy(), dz())) + 1;
    }

    /** Direkte Entfernung zwischen den Blockmitten. */
    public static double luftlinie() {
        double x = dx(), y = dy(), z = dz();
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** Weg, wenn man nur gerade (ohne Diagonalen) laufen kann. */
    public static int laufweg() {
        return dx() + dy() + dz();
    }

    public static String koord(BlockPos p) {
        return p == null ? "-" : p.getX() + " " + p.getY() + " " + p.getZ();
    }
}
