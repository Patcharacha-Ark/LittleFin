
package littlefin.graphics;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import littlefin.aquatic.ActiveTime;
import littlefin.aquatic.AquaticSpecies;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;
import littlefin.world.Location;

/** Displays the species encyclopedia and appearance-time controls. */
public final class AquapediaUI {

    /** Manager used by this aquapedia ui. */
    private final SceneManager manager;
    /** Input used by this aquapedia ui. */
    private final InputManager input;

    /** Whether open is active or enabled. */
    private boolean open = false;

    /** Selected location used by this aquapedia ui. */
    private Location selectedLocation = Location.POND;
    /** Selected species used by this aquapedia ui. */
    private AquaticSpecies selectedSpecies;

    /** Page used by this aquapedia ui. */
    private int page = 0;

    /** Constant defining the button x. */
    private static final double BUTTON_X = 1100;
    /** Constant defining the button y. */
    private static final double BUTTON_Y = 735;
    /** Constant defining the button w. */
    private static final double BUTTON_W = 155;
    /** Constant defining the button h. */
    private static final double BUTTON_H = 45;

    /** Constant defining the panel x. */
    private static final double PANEL_X = 150;
    /** Constant defining the panel y. */
    private static final double PANEL_Y = 65;
    /** Constant defining the panel w. */
    private static final double PANEL_W = 980;
    /** Constant defining the panel h. */
    private static final double PANEL_H = 670;

    /** Constant defining the items per page. */
    private static final int ITEMS_PER_PAGE = 8;
    /** Constant defining the row h. */
    private static final double ROW_H = 72;

    /** Constant defining the left x. */
    private static final double LEFT_X = 180;
    /** Constant defining the detail x. */
    private static final double DETAIL_X = 700;

    /** Constant defining the panel color. */
    private static final Color PANEL_COLOR =
            Color.rgb(24, 42, 55, 0.97);

    /**
     * Creates a aquapedia ui with the supplied configuration.
     *
     * @param manager manager used by the operation
     * @param input input manager providing keyboard and mouse state
     */
    public AquapediaUI(SceneManager manager, InputManager input) {
        this.manager = manager;
        this.input = input;

        selectLocation(Location.POND);
    }

    /**
     * Checks whether open is active or true.
     *
     * @return true if the check succeeds; false otherwise
     */
    public boolean isOpen() {
        return open;
    }

    /** Closes the current interface. */
    public void close() {
        open = false;
    }

    /**
     * Advances the simulation or component state for the elapsed frame time.
     *
     * @param surfaceScene surface scene used by the operation
     */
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

        // Time selector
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

        // Close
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

        List<AquaticSpecies> species = getSpecies();

        // Species selection
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(
                start + ITEMS_PER_PAGE,
                species.size()
        );

        for (int i = start; i < end; i++) {

            int localIndex = i - start;

            int column = localIndex / 4;
            int row = localIndex % 4;

            double x = LEFT_X + column * 250;
            double y = 205 + row * ROW_H;

            if (inside(mx, my, x, y, 235, 62)) {

                selectedSpecies = species.get(i);

                input.clearMouseClick();
                return;
            }
        }

        // Previous page
        if (inside(mx, my, 180, 520, 105, 40)
                && page > 0) {

            page--;

            selectedSpecies = species.get(
                    page * ITEMS_PER_PAGE
            );

            input.clearMouseClick();
            return;
        }

        // Next page
        if (inside(mx, my, 300, 520, 105, 40)
                && (page + 1) * ITEMS_PER_PAGE < species.size()) {

            page++;

            selectedSpecies = species.get(
                    page * ITEMS_PER_PAGE
            );

            input.clearMouseClick();
            return;
        }

        input.clearMouseClick();
    }

    /**
     * Changes the selected location in the encyclopedia.
     *
     * @param location destination or habitat to use
     */
    private void selectLocation(Location location) {

        selectedLocation = location;
        page = 0;

        List<AquaticSpecies> species = getSpecies();

        selectedSpecies = species.isEmpty()
                ? null
                : species.get(0);
    }

    /**
     * Returns species for the current encyclopedia selection.
     *
     * @return the species result
     */
    private List<AquaticSpecies> getSpecies() {

        List<AquaticSpecies> result = new ArrayList<>();

        for (AquaticSpecies species : AquaticSpecies.values()) {

            if (species.habitat == selectedLocation) {
                result.add(species);
            }
        }

        return result;
    }

    /**
     * Checks whether a point lies inside the specified bounds.
     *
     * @param mx mx used by the operation
     * @param my my used by the operation
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @param width width in pixels
     * @param height height in pixels
     * @return true if the check succeeds; false otherwise
     */
    private boolean inside(
            double mx, double my,
            double x, double y,
            double width, double height) {

        return mx >= x && mx <= x + width
                && my >= y && my <= y + height;
    }

    /**
     * Draws the current state to the supplied graphics context.
     *
     * @param g graphics context used for drawing
     */
    public void render(GraphicsContext g) {

        drawAquapediaButton(g);

        if (open) {
            drawWindow(g);
        }
    }

    /**
     * Renders the surface time selector for the current state.
     *
     * @param g graphics context used for drawing
     */
    public void renderSurfaceTimeSelector(GraphicsContext g) {

        g.save();

        // Panel shadow
        g.setFill(Color.rgb(35, 43, 35, 0.25));
        g.fillRoundRect(23, 719, 230, 78, 12, 12);

        // Panel
        g.setFill(Color.web("#E8DFC5"));
        g.fillRoundRect(18, 714, 230, 78, 12, 12);

        // Border
        g.setStroke(Color.web("#8C7958"));
        g.setLineWidth(2);
        g.strokeRoundRect(18, 714, 230, 78, 12, 12);

        // Heading
        g.setFill(Color.web("#52634B"));
        g.setFont(Font.font("Arial", 11));
        g.fillText("TIME OF DAY", 29, 730);

        // Buttons
        drawTimeButton(g, 50, 744, "☀", ActiveTime.DAY);
        drawTimeButton(g, 138, 744, "☾", ActiveTime.NIGHT);

        g.restore();
    }

    /**
     * Draws the aquapedia button using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     */
    private void drawAquapediaButton(GraphicsContext g) {

        g.setFill(Color.rgb(25, 65, 80, 0.95));

        g.fillRoundRect(
                BUTTON_X, BUTTON_Y,
                BUTTON_W, BUTTON_H,
                14, 14
        );

        g.setStroke(Color.rgb(160, 220, 220));
        g.setLineWidth(2);

        g.strokeRoundRect(
                BUTTON_X, BUTTON_Y,
                BUTTON_W, BUTTON_H,
                14, 14
        );

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 17));

        g.fillText(
                "AQUAPEDIA",
                BUTTON_X + 20,
                BUTTON_Y + 28
        );
    }

    /**
     * Draws the time button using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @param label label used by the operation
     * @param time time value used by this operation
     */
    private void drawTimeButton(
            GraphicsContext g,
            double x,
            double y,
            String label,
            ActiveTime time) {

        boolean active = manager.activeTime() == time;

        // Button background
        g.setFill(active
                ? Color.rgb(225, 175, 80)
                : Color.rgb(35, 60, 75, 0.95));

        g.fillRoundRect(x, y, 78, 34, 10, 10);

        // White border
        g.setStroke(Color.WHITE);
        g.setLineWidth(2);
        g.strokeRoundRect(x, y, 78, 34, 10, 10);

        // Centered icon
        g.setFill(active ? Color.BLACK : Color.WHITE);
        g.setFont(Font.font("Arial", 18));
        g.fillText(label, x + 30, y + 23);
    }

    /**
     * Draws the window using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     */
    private void drawWindow(GraphicsContext g) {

        // Dark overlay
        g.setFill(Color.rgb(0, 0, 0, 0.65));
        g.fillRect(0, 0, 1280, 800);

        // Main panel
        g.setFill(PANEL_COLOR);

        g.fillRoundRect(
                PANEL_X, PANEL_Y,
                PANEL_W, PANEL_H,
                25, 25
        );

        g.setStroke(Color.rgb(150, 210, 220));
        g.setLineWidth(3);

        g.strokeRoundRect(
                PANEL_X, PANEL_Y,
                PANEL_W, PANEL_H,
                25, 25
        );

        // Title
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 30));

        g.fillText("AQUAPEDIA", 185, 112);

        // Discovery counter
        g.setFont(Font.font("Arial", 14));

        g.fillText(
                manager.discoveredCount()
                        + " / "
                        + AquaticSpecies.values().length
                        + " DISCOVERED",
                440, 108
        );

        // Close button
        g.setFill(Color.rgb(150, 65, 65));
        g.fillRoundRect(1060, 78, 45, 40, 10, 10);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 23));
        g.fillText("X", 1074, 106);

        // Habitat tabs
        drawTab(g, Location.POND, 195, "POND");
        drawTab(g, Location.RIVER, 350, "RIVER");
        drawTab(g, Location.SEA, 505, "SEA");

        // Section titles
        g.setFill(Color.LIGHTBLUE);
        g.setFont(Font.font("Arial", 16));

        g.fillText("SPECIES COLLECTION", 185, 195);
        g.fillText("SPECIES INFORMATION", 715, 195);

        drawSpeciesList(g);
        drawSelectedSpecies(g);
    }

    /**
     * Draws the tab using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     * @param location destination or habitat to use
     * @param x horizontal coordinate
     * @param label label used by the operation
     */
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

    /**
     * Draws the species list using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     */
    private void drawSpeciesList(GraphicsContext g) {

        List<AquaticSpecies> species = getSpecies();

        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(
                start + ITEMS_PER_PAGE,
                species.size()
        );

        for (int i = start; i < end; i++) {

            AquaticSpecies item = species.get(i);

            int localIndex = i - start;

            int column = localIndex / 4;
            int row = localIndex % 4;

            double x = LEFT_X + column * 250;
            double y = 205 + row * ROW_H;

            boolean discovered = manager.discovered(item);
            boolean selected = selectedSpecies == item;

            // Species card
            g.setFill(selected
                    ? Color.rgb(80, 125, 135)
                    : Color.rgb(40, 62, 75));

            g.fillRoundRect(x, y, 235, 62, 12, 12);

            // Selection border
            if (selected) {
                g.setStroke(Color.rgb(255, 220, 130));
                g.setLineWidth(2);
                g.strokeRoundRect(x, y, 235, 62, 12, 12);
            }

            // Sprite
            Image image = Assets.image(item.spritePath());

            if (image != null && !image.isError()) {

                g.save();

                if (!discovered) {
                    ColorAdjust silhouette = new ColorAdjust();
                    silhouette.setSaturation(-1);
                    silhouette.setBrightness(-1);
                    g.setEffect(silhouette);
                }

                g.drawImage(image, x + 8, y + 7, 48, 48);

                g.restore();

            } else {

                g.setFill(discovered
                        ? Color.LIGHTBLUE
                        : Color.BLACK);

                g.fillOval(x + 13, y + 15, 38, 30);
            }

            // Name
            g.setFill(discovered
                    ? Color.WHITE
                    : Color.LIGHTGRAY);

            g.setFont(Font.font("Arial", 12));

            g.fillText(
                    discovered ? item.displayName : "???",
                    x + 62, y + 26
            );

            // Status
            g.setFont(Font.font("Arial", 10));

            g.fillText(
                    discovered
                            ? "DISCOVERED"
                            : "NOT DISCOVERED",
                    x + 62, y + 45
            );
        }

        // Page number
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 13));

        g.fillText(
                "Page " + (page + 1)
                        + " / "
                        + Math.max(1,
                        (species.size() + ITEMS_PER_PAGE - 1)
                                / ITEMS_PER_PAGE),
                185, 585
        );

        drawPageButton(g, 180, 520, "PREV");
        drawPageButton(g, 300, 520, "NEXT");
    }

    /**
     * Draws the page button using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @param label label used by the operation
     */
    private void drawPageButton(
            GraphicsContext g,
            double x,
            double y,
            String label) {

        g.setFill(Color.rgb(55, 90, 105));

        g.fillRoundRect(x, y, 105, 40, 10, 10);

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 14));

        g.fillText(label, x + 30, y + 26);
    }

    /**
     * Draws the selected species using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     */
    private void drawSelectedSpecies(GraphicsContext g) {

        // Information panel
        g.setFill(Color.rgb(35, 60, 75));

        g.fillRoundRect(
                DETAIL_X, 205,
                400, 500,
                18, 18
        );

        if (selectedSpecies == null) {

            g.setFill(Color.LIGHTGRAY);
            g.setFont(Font.font("Arial", 16));

            g.fillText(
                    "No species available.",
                    DETAIL_X + 25, 260
            );

            return;
        }

        AquaticSpecies species = selectedSpecies;

        boolean discovered = manager.discovered(species);

        // Large sprite
        Image image = Assets.image(species.spritePath());

        if (image != null && !image.isError()) {

            g.save();

            if (!discovered) {
                ColorAdjust silhouette = new ColorAdjust();
                silhouette.setSaturation(-1);
                silhouette.setBrightness(-1);
                g.setEffect(silhouette);
            }

            g.drawImage(
                    image,
                    DETAIL_X + 130,
                    225,
                    130,
                    130
            );

            g.restore();
        }

        // Name
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", 23));

        g.fillText(
                discovered ? species.displayName : "???",
                DETAIL_X + 20,
                385
        );

        // Category
        drawInfoLine(
                g, "Category",
                species.creature ? "Creature" : "Fish",
                425
        );

        // Habitat
        drawInfoLine(
                g, "Habitat",
                species.habitat.name(),
                458
        );

        // Discovery
        drawInfoLine(
                g, "Status",
                discovered ? "DISCOVERED" : "NOT DISCOVERED",
                491
        );

        // Appearance time
        drawInfoLine(
                g, "Appearance",
                species.activeTime.name(),
                524
        );

        // Temperament
        drawInfoLine(
                g, "Temperament",
                species.temperament.name(),
                557
        );

        // Movement
        drawInfoLine(
                g, "Movement",
                species.movement.name(),
                590
        );

        // Size
        drawInfoLine(
                g, "Size",
                String.format("%.1f", species.size),
                623
        );

        // Speed
        drawInfoLine(
                g, "Speed",
                String.format("%.1f", species.speed),
                656
        );

        // Additional information
        g.setFill(Color.LIGHTBLUE);
        g.setFont(Font.font("Arial", 11));

        g.fillText(
                "Depth: " +
                        String.format("%.0f%% - %.0f%%",
                                species.minDepth * 100,
                                species.maxDepth * 100),
                DETAIL_X + 20, 680
        );

        g.fillText(
                "Population: " + species.population,
                DETAIL_X + 20, 697
        );

        g.fillText(
                "Damage: " + species.damage
                        + " | Weapon: "
                        + species.requiredWeapon().name(),
                DETAIL_X + 190, 697
        );
    }

    /**
     * Draws the info line using the supplied rendering state.
     *
     * @param g graphics context used for drawing
     * @param label label used by the operation
     * @param value value used by the operation
     * @param y vertical coordinate
     */
    private void drawInfoLine(
            GraphicsContext g,
            String label,
            String value,
            double y) {

        g.setFont(Font.font("Arial", 13));

        g.setFill(Color.LIGHTBLUE);
        g.fillText(label + ":", DETAIL_X + 20, y);

        g.setFill(Color.WHITE);
        g.fillText(value, DETAIL_X + 145, y);
    }
}
