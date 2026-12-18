package de.streckenmesser;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Das Menü: Start- und Endpunkt setzen, Ergebnis ansehen, Markierung an/aus. */
public class MessScreen extends Screen {

    private static final int WEISS = 0xFFFFFFFF;
    private static final int GRAU = 0xFFAAAAAA;
    private static final int GRUEN = 0xFF55FF55;
    private static final int ORANGE = 0xFFFFAA00;
    private static final int TUERKIS = 0xFF55FFFF;
    private static final int ROT = 0xFFFF5555;

    private final EditBox[] startFelder = new EditBox[3];
    private final EditBox[] endeFelder = new EditBox[3];
    private Button markierungKnopf;
    private String hinweis = "";
    /** verhindert, dass beim Befüllen der Felder doppelt gesetzt wird */
    private boolean befuelle = false;

    public MessScreen() {
        super(Component.literal("Streckenmesser"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int links = cx - 155;
        int rechts = cx + 5;

        // --- Startpunkt ---
        for (int i = 0; i < 3; i++) {
            startFelder[i] = feld(links + i * 51, 52);
        }
        this.addRenderableWidget(Button.builder(Component.literal("Meine Position"),
            b -> setzeStart(spielerPos())).bounds(links, 76, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Angeschauter Block"),
            b -> setzeStart(angeschaut())).bounds(links, 100, 150, 20).build());

        // --- Endpunkt ---
        for (int i = 0; i < 3; i++) {
            endeFelder[i] = feld(rechts + i * 51, 52);
        }
        this.addRenderableWidget(Button.builder(Component.literal("Meine Position"),
            b -> setzeEnde(spielerPos())).bounds(rechts, 76, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Angeschauter Block"),
            b -> setzeEnde(angeschaut())).bounds(rechts, 100, 150, 20).build());

        // --- Unten ---
        markierungKnopf = Button.builder(markierungText(), b -> {
            Messung.anzeigen = !Messung.anzeigen;
            b.setMessage(markierungText());
        }).bounds(links, 128, 150, 20).build();
        this.addRenderableWidget(markierungKnopf);

        this.addRenderableWidget(Button.builder(Component.literal("Zurücksetzen"), b -> {
            Messung.reset();
            hinweis = "";
            fuelleFelder();
        }).bounds(rechts, 128, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> this.onClose())
            .bounds(cx - 75, this.height - 28, 150, 20).build());

        fuelleFelder();

        // Felder reagieren auf Eingaben -> Punkt wird sofort übernommen
        for (EditBox f : startFelder) f.setResponder(s -> ausFeldern(true));
        for (EditBox f : endeFelder) f.setResponder(s -> ausFeldern(false));
    }

    private EditBox feld(int x, int y) {
        EditBox box = new EditBox(this.font, x, y, 48, 18, Component.literal("Koordinate"));
        box.setMaxLength(9);
        this.addRenderableWidget(box);
        return box;
    }

    private Component markierungText() {
        return Component.literal("Markierung: " + (Messung.anzeigen ? "AN" : "AUS"));
    }

    private BlockPos spielerPos() {
        return this.minecraft.player == null ? null : this.minecraft.player.blockPosition();
    }

    private BlockPos angeschaut() {
        HitResult hit = this.minecraft.hitResult;
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            return bhr.getBlockPos().immutable();
        }
        hinweis = "Du schaust gerade keinen Block an.";
        return null;
    }

    private void setzeStart(BlockPos pos) {
        if (pos == null) return;
        Messung.start = pos;
        hinweis = "";
        fuelleFelder();
    }

    private void setzeEnde(BlockPos pos) {
        if (pos == null) return;
        Messung.ende = pos;
        hinweis = "";
        fuelleFelder();
    }

    private void fuelleFelder() {
        befuelle = true;
        schreibe(startFelder, Messung.start);
        schreibe(endeFelder, Messung.ende);
        befuelle = false;
    }

    private static void schreibe(EditBox[] felder, BlockPos p) {
        if (p == null) {
            for (EditBox f : felder) f.setValue("");
        } else {
            felder[0].setValue(String.valueOf(p.getX()));
            felder[1].setValue(String.valueOf(p.getY()));
            felder[2].setValue(String.valueOf(p.getZ()));
        }
    }

    private void ausFeldern(boolean istStart) {
        if (befuelle) return;
        EditBox[] f = istStart ? startFelder : endeFelder;
        try {
            BlockPos p = new BlockPos(
                Integer.parseInt(f[0].getValue()),
                Integer.parseInt(f[1].getValue()),
                Integer.parseInt(f[2].getValue()));
            if (istStart) Messung.start = p; else Messung.ende = p;
            hinweis = "";
        } catch (NumberFormatException e) {
            // noch nicht alle drei Zahlen eingetragen
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Partikel laufen weiter, während das Menü offen ist
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int links = cx - 155;
        int rechts = cx + 5;

        mitte(g, "Streckenmesser", cx, 14, WEISS);
        g.text(this.font, "Startpunkt  (X  Y  Z)", links, 40, GRUEN, true);
        g.text(this.font, "Endpunkt  (X  Y  Z)", rechts, 40, ORANGE, true);

        int y = 158;
        if (Messung.fertig()) {
            mitte(g, "Länge: " + Messung.laenge() + " Blöcke", cx, y, GRUEN);
            mitte(g, "(Start- und Endblock mitgezählt)", cx, y + 11, GRAU);
            mitte(g, String.format("Luftlinie: %.1f Blöcke", Messung.luftlinie()), cx, y + 25, WEISS);

            int achsen = (Messung.dx() > 0 ? 1 : 0) + (Messung.dy() > 0 ? 1 : 0) + (Messung.dz() > 0 ? 1 : 0);
            int extra = 0;
            if (achsen > 1) {
                mitte(g, "Laufweg ohne Diagonalen: " + Messung.laufweg() + " Blöcke", cx, y + 37, WEISS);
                extra = 12;
            }
            mitte(g, "X: " + Messung.dx() + "   Y: " + Messung.dy() + "   Z: " + Messung.dz(),
                cx, y + 37 + extra, TUERKIS);
        } else {
            mitte(g, "Setze einen Start- und einen Endpunkt.", cx, y, GRAU);
            mitte(g, "Tipp: Mit \"Meine Position\" an den Tunnelanfang stellen,", cx, y + 14, GRAU);
            mitte(g, "dann zum Ende laufen, M drücken und das Ende setzen.", cx, y + 25, GRAU);
        }

        if (!hinweis.isEmpty()) {
            mitte(g, hinweis, cx, this.height - 42, ROT);
        }
    }

    private void mitte(GuiGraphicsExtractor g, String text, int cx, int y, int farbe) {
        g.text(this.font, text, cx - this.font.width(text) / 2, y, farbe, true);
    }
}
