
package littlefin.graphics;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.image.Image;

import littlefin.aquatic.ActiveTime;
import littlefin.aquatic.AquaticSpecies;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;
import littlefin.world.Location;

public final class AquapediaUI {

    private final SceneManager manager;
    private final InputManager input;

    private boolean open = false;

    private Location selectedLocation = Location.POND;
    private AquaticSpecies selectedSpecies;

    private int page = 0;

    private static final double BUTTON_X = 1100;
    private static final double BUTTON_Y = 735;
    private static final double BUTTON_W = 155;
    private static final double BUTTON_H = 45;

    private static final double PANEL_X = 150;
    private static final double PANEL_Y = 65;
    private static final double PANEL_W = 980;
    private static final double PANEL_H = 670;

    private static final double ROW_H = 66;

    private static final Color PANEL_COLOR =
            Color.rgb(24, 42, 55, 0.97);

    public AquapediaUI(SceneManager manager, InputManager input) {
        this.manager = manager;
        this.input = input;
    }

    public boolean isOpen() {
        return open;
    }

    public void close() {
        open = false;
    }

    public void update(boolean surfaceScene) {

        if (input.tap(KeyCode.ESCAPE) && open) {
            open = false;
            return;
        }

        if (!input.mouseClicked()) {
            return;
        }

        double mx = input.mouseX();
        double my = input.mouseY();

        // Aquapedia button
        if (inside(mx, my,
                BUTTON_X, BUTTON_Y,
                BUTTON_W, BUTTON_H)) {

            open = !open;
            input.clearMouseClick();
            return;
        }

        // Surface time selector
        if (surfaceScene && !open) {

            if (inside(mx, my, 25, 735, 105, 42)) {
                manager.setActiveTime(ActiveTime.DAY);
                input.clearMouseClick();
                return;
            }

            if (inside(mx, my, 140, 735, 105, 42)) {
                manager.setActiveTime(ActiveTime.NIGHT);
                input.clearMouseClick();
                return;
            }
        }

        if (!open) {
            return;
        }

        // Close button
        if (inside(mx, my, 1060, 78, 45, 40)) {
            open = false;
            input.clearMouseClick();
            return;
        }

        // Habitat tabs
        if (inside(mx, my, 195, 135, 145, 42)) {
            selectLocation(Location.POND);
            input.clearMouseClick();
            return;
        }

        if (inside(mx, my, 350, 135, 145, 42)) {
            selectLocation(Location.RIVER);
            input.clearMouseClick();
            return;
        }

        if (inside(mx, my, 505, 135, 145, 42)) {
            selectLocation(Location.SEA);
            input.clearMouseClick();
            return;
        }

        // Species list
        List<AquaticSpecies> species = getSpecies();

        int start = page * 8;
        int end = Math.min(start + 8, species.size());

        for (int i = start; i < end; i++) {

            int localIndex = i - start;
            int column = localIndex / 4;
            int row = localIndex % 4;

            double x = 185 + column * 310;
            double y = 205 + row * ROW_H;

            if (inside(mx, my, x, y, 290, 58)) {
                selectedSpecies = species.get(i);
                input.clearMouseClick();
                return;
            }
        }

        // Previous page
        if (inside(mx, my, 190, 500, 110, 40) && page > 0) {
            page--;
            selectedSpecies = null;
            input.clearMouseClick();
            return;
        }

        // Next page
        if (inside(mx, my, 330, 500, 110, 40)
                && (page + 1) * 8 < species.size()) {
            page++;
            selectedSpecies = null;
            input.clearMouseClick();
            return;
        }

        input.clearMouseClick();
    }

    private void selectLocation(Location location) {
        selectedLocation = location;
        selectedSpecies = null;
        page = 0;
    }

    private List<AquaticSpecies> getSpecies() {

        List<AquaticSpecies> result = new ArrayList<>();

        for (AquaticSpecies species : AquaticSpecies.values()) {
            if (species.habitat == selectedLocation) {
                result.add(species);
            }
        }

        return result;
    }

    private boolean inside(
            double mx, double my,
            double x, double y,
            double width, double height) {

        return mx >= x && mx <= x + width
                && my >= y && my <= y + height;
    }

    public void render(GraphicsContext g) {

        drawAquapediaButton(g);

        if (open) {
            drawWindow(g);
        }
    }

    public void renderSurfaceTimeSelector(GraphicsContext g) {

        drawTimeButton(g, 25, 735, "DAY", ActiveTime.DAY);
        drawTimeButton(g, 140, 735, "NIGHT", ActiveTime.NIGHT);
    }

    private void drawAquapediaButton(GraphicsContext g) {

        g.setFill(Color.rgb(25, 65, 80, 0.95));
        g.fillRoundRect(
                BUTTON_X, BUTTON_Y,
                BUTTON_W, BUTTON_H,
                14, 14);

        g.setStroke(Color.rgb(160, 220, 220));
        g.setLineWidth(2);
        g.strokeRoundRect(
                BUTTON_X, BUTTON_Y,
                BUTTON_W, BUTTON_H,
                14, 14);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 17));
        g.fillText("AQUAPEDIA", BUTTON_X + 20, BUTTON_Y + 28);
    }

    private void drawTimeButton(
            GraphicsContext g,
            double x,
            double y,
            String label,
            ActiveTime time) {

        boolean active = manager.activeTime() == time;

        g.setFill(active
                ? Color.rgb(225, 175, 80)
                : Color.rgb(35, 60, 75, 0.95));

        g.fillRoundRect(x, y, 105, 42, 12, 12);

        g.setStroke(Color.WHITE);
        g.strokeRoundRect(x, y, 105, 42, 12, 12);

        g.setFill(active ? Color.BLACK : Color.WHITE);
        g.setFont(Font.font("Arial", 16));
        g.fillText(label, x + 28, y + 27);
    }

    private void drawWindow(GraphicsContext g) {

        g.setFill(Color.rgb(0, 0, 0, 0.65));
        g.fillRect(0, 0, 1280, 800);

        g.setFill(PANEL_COLOR);
        g.fillRoundRect(
                PANEL_X, PANEL_Y,
                PANEL_W, PANEL_H,
                25, 25);

        g.setStroke(Color.rgb(150, 210, 220));
        g.setLineWidth(3);
        g.strokeRoundRect(
                PANEL_X, PANEL_Y,
                PANEL_W, PANEL_H,
                25, 25);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 30));
        g.fillText("AQUAPEDIA", 185, 112);

        g.setFont(Font.font("Arial", 14));
        g.fillText(
                manager.discoveredCount()
                        + " / "
                        + AquaticSpecies.values().length
                        + " DISCOVERED",
                440, 108);

        // Close button
        g.setFill(Color.rgb(150, 65, 65));
        g.fillRoundRect(1060, 78, 45, 40, 10, 10);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 23));
        g.fillText("X", 1074, 106);

        drawTab(g, Location.POND, 195, "POND");
        drawTab(g, Location.RIVER, 350, "RIVER");
        drawTab(g, Location.SEA, 505, "SEA");

        drawSpeciesList(g);
        drawSelectedSpecies(g);
    }

    private void drawTab(
            GraphicsContext g,
            Location location,
            double x,
            String label) {

        boolean active = selectedLocation == location;

        g.setFill(active
                ? Color.rgb(100, 175, 175)
                : Color.rgb(45, 70, 85));

        g.fillRoundRect(x, 135, 145, 42, 12, 12);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 17));
        g.fillText(label, x + 40, 162);
    }

    private void drawSpeciesList(GraphicsContext g) {

        List<AquaticSpecies> species = getSpecies();

        int start = page * 8;
        int end = Math.min(start + 8, species.size());

        for (int i = start; i < end; i++) {

            AquaticSpecies item = species.get(i);

            int localIndex = i - start;
            int column = localIndex / 4;
            int row = localIndex % 4;

            double x = 185 + column * 310;
            double y = 205 + row * ROW_H;

            boolean discovered = manager.discovered(item);
            boolean selected = selectedSpecies == item;

            g.setFill(selected
                    ? Color.rgb(80, 125, 135)
                    : Color.rgb(40, 62, 75));

            g.fillRoundRect(x, y, 290, 58, 12, 12);

            Image image = Assets.image(item.spritePath());

            if (image != null) {

                g.save();

                if (!discovered) {
                    ColorAdjust silhouette = new ColorAdjust();
                    silhouette.setSaturation(-1);
                    silhouette.setBrightness(-1);
                    g.setEffect(silhouette);
                }

                g.drawImage(image, x + 8, y + 5, 48, 48);
                g.restore();

            } else {

                g.setFill(discovered
                        ? Color.LIGHTBLUE
                        : Color.BLACK);

                g.fillOval(x + 13, y + 12, 38, 30);
            }

            g.setFill(discovered ? Color.WHITE : Color.LIGHTGRAY);
            g.setFont(Font.font("Arial", 14));

            String name = discovered
                    ? item.displayName
                    : "???";

            g.fillText(name, x + 65, y + 25);

            g.setFont(Font.font("Arial", 11));
            g.fillText(
                    discovered
                            ? manager.appearanceTime(item).name()
                            : "NOT DISCOVERED",
                    x + 65, y + 43);
        }

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 13));

        g.fillText(
                "Page " + (page + 1)
                        + " / "
                        + Math.max(1, (species.size() + 7) / 8),
                190, 530);

        drawPageButton(g, 190, 500, "PREV");
        drawPageButton(g, 330, 500, "NEXT");
    }

    private void drawPageButton(
            GraphicsContext g,
            double x,
            double y,
            String label) {

        g.setFill(Color.rgb(55, 90, 105));
        g.fillRoundRect(x, y, 110, 40, 10, 10);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 14));
        g.fillText(label, x + 30, y + 26);
    }

    private void drawSelectedSpecies(GraphicsContext g) {

        if (selectedSpecies == null) {
            g.setFill(Color.LIGHTGRAY);
            g.setFont(Font.font("Arial", 17));
            g.fillText(
                    "Select a species to view its information.",
                    750, 235);
            return;
        }

        AquaticSpecies species = selectedSpecies;

        boolean discovered = manager.discovered(species);

        g.setFill(Color.rgb(35, 60, 75));
        g.fillRoundRect(735, 205, 365, 320, 18, 18);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 21));

        g.fillText(
                discovered ? species.displayName : "???",
                760, 245);

        g.setFont(Font.font("Arial", 15));

        g.fillText(
                "Habitat: " + species.habitat.name(),
                760, 280);

        g.fillText(
                "Status: " + (discovered ? "DISCOVERED" : "UNKNOWN"),
                760, 310);

        g.fillText(
                "Appearance: " + manager.appearanceTime(species).name(),
                760, 345);
    }
}
