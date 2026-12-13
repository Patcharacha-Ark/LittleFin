package littlefin.aquarium;

import javafx.application.Application;
import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.embed.swing.SwingFXUtils;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import littlefin.aquarium.Catalog.Water;
import littlefin.aquarium.Catalog.Kind;
import littlefin.aquarium.Catalog.Layer;
import littlefin.aquarium.Catalog.Size;
import littlefin.aquarium.Catalog.Item;
import littlefin.aquarium.Tank.Substrate;
import littlefin.aquarium.Tank.ObjectInTank;


import littlefin.aquatic.CatchBox;
import littlefin.aquatic.AquaticSpecies;
import littlefin.audio.SoundManager;

/** Coordinates the aquarium room, editor interface, rendering and persistence. */
public final class AquariumApp extends Application {

 /** Return to boat used by this aquarium app. */
 private Runnable returnToBoat;
 /** Boat inventory holding captured aquatic species. */
 private CatchBox boatBox;
 /** Timer used by this aquarium app. */
 private AnimationTimer timer;
 /** Focus listener used by this aquarium app. */
 private javafx.beans.value.ChangeListener<Boolean> focusListener;

 /**
  * Connects the boat inventory and clears history if the inventory reference changes.
  *
  * @param box inventory box used by the operation
  */
 public void setCatchBox(CatchBox box) {
  if (this.boatBox != box) editHistory.clear();
  this.boatBox = box;
 }

 /** Stops room movement and clears its active state. */
 public void clearMovement() {
  roomController.stop();
 }

 /**
  * Initializes the aquarium interface for embedding in the main game.
  *
  * @param stage JavaFX stage hosting the interface
  * @return the create embedded view result
  */
 public BorderPane createEmbeddedView(Stage stage) {
  initializeView(stage);
  return root;
 }

 /**
  * Registers the callback used to return to the boat.
  *
  * @param action callback invoked when the action occurs
  */
 public void setReturnToBoat(Runnable action) {
  returnToBoat = action;
 }

 /** Stops aquarium audio and animation and removes the focus listener. */
 public void closeAquarium() {
  stopTankAmbience();
  roomController.stop();

  if (timer != null) {
   timer.stop();
   timer = null;
  }

  if (focusListener != null) {
   stage.focusedProperty().removeListener(focusListener);
   focusListener = null;
  }

  save();
 }
 /** Starts tank ambience. */
 private void startTankAmbience() {
  if (!tankAmbiencePlaying) {
   SoundManager.loop("tank");
   tankAmbiencePlaying = true;
  }
 }

 /** Stops tank ambience. */
 private void stopTankAmbience() {
  if (tankAmbiencePlaying) {
   SoundManager.stop("tank");
   tankAmbiencePlaying = false;
  }
 }

 /** Stops the active operation and releases its associated resources. */
 @Override
 public void stop() {
  closeAquarium();
 }

 /** Whether the room view is active. */
 private boolean room = true;
 /** Whether creating tank is active or enabled. */
 private boolean creatingTank = false;
 /** Whether tank ambience playing is active or enabled. */
 private boolean tankAmbiencePlaying = false;

 /** Room controller used by this aquarium app. */
 private final RoomController roomController = new RoomController();

 /** Most recent mouse horizontal coordinate. */
 private double mouseX = -1;
 /** Most recent mouse vertical coordinate. */
 private double mouseY = -1;


 /** Constant defining the avatar size. */
 private static final double AVATAR_SIZE = 156;
 /** Constant defining the base sprite size. */
 private static final double BASE_SPRITE_SIZE = 64.0;

 /** Constant defining the directions. */
 private static final String[] DIRECTIONS = {
         "right", "down_right", "down", "down_left",
         "left", "up_left", "up", "up_right"
 };

 /**
  * Pairs an avatar image with its horizontal flip flag.
  *
  * @param image image
  * @param flip whether the sprite is mirrored horizontally
  */
 private record Avatar(Image image, boolean flip) {}

 /** Cards used by this aquarium app. */
 private final HBox cards = new HBox(9);
 /** Room top used by this aquarium app. */
 private final HBox roomTop = new HBox(8);
 /** Editor top used by this aquarium app. */
 private final FlowPane editorTop = new FlowPane(8, 4);
 /** Tray used by this aquarium app. */
 private final VBox tray = new VBox(5);
 /** Side scroll used by this aquarium app. */
 private final ScrollPane sideScroll = new ScrollPane();
 /** Catalog scroll used by this aquarium app. */
 private final ScrollPane catalogScroll = new ScrollPane(cards);

 /** Catalog used by this aquarium app. */
 private final Catalog catalog = new Catalog();
 /** Sprites used by this aquarium app. */
 private final Sprites sprites = new Sprites();
 /** Renderer used by this aquarium app. */
 private final AquariumRenderer renderer = new AquariumRenderer(catalog, sprites);
 /** Editor used by this aquarium app. */
 private final AquariumEditorController editor = new AquariumEditorController(catalog);

 /** Array of aquarium slots or serialized tank state. */
 private Tank[] tanks = new Tank[3];
 /** Index of the currently selected aquarium slot. */
 private int slot = 0;

 /** Currently selected object or weapon. */
 private ObjectInTank selected;
 /** Catalog item awaiting placement. */
 private Item pending;
 /** Species awaiting transfer from the boat inventory. */
 private AquaticSpecies pendingBoatSpecies;

 /** Active layer used by this aquarium app. */
 private Layer activeLayer = Layer.MIDDLE;
 /** Tool used by this aquarium app. */
 private String tool = "Select";

 /** Whether the simplified aquarium viewing mode is active. */
 private boolean relax = false;
 /** Whether an object is currently being dragged. */
 private boolean dragging = false;

 /** Horizontal offset of the active drag. */
 private double dragX;
 /** Vertical offset of the active drag. */
 private double dragY;
 /** Elapsed animation time. */
 private double clock;

 /** Edit history used by this aquarium app. */
 private final AquariumHistory editHistory = new AquariumHistory();


 /** Canvas used by this aquarium app. */
 private final Canvas canvas = new Canvas(980, 565);
 /** Root used by this aquarium app. */
 private final BorderPane root = new BorderPane();
 /** Side used by this aquarium app. */
 private final VBox side = new VBox(8);
 /** Top used by this aquarium app. */
 private final HBox top = new HBox(8);
 /** Bottom used by this aquarium app. */
 private final HBox bottom = new HBox(8);

 /** Status used by this aquarium app. */
 private final Label status = new Label();
 /** Counts used by this aquarium app. */
 private final Label counts = new Label();

 /** Water type or control used to select it. */
 private final ComboBox<Water> water = new ComboBox<>();
 /** Substrate type or control used to select it. */
 private final ComboBox<Substrate> substrate = new ComboBox<>();
 /** Rendering depth layer or its selection control. */
 private final ComboBox<Layer> layer = new ComboBox<>();
 /** Category used by this aquarium app. */
 private final ComboBox<Kind> category = new ComboBox<>();

 /** List used by this aquarium app. */
 private final ListView<Item> list = new ListView<>();
 /** Search used by this aquarium app. */
 private final TextField search = new TextField();

 /** Object scale or the corresponding editor control. */
 private final Slider scale = new Slider(.5, 1.5, 1);
 /** Object rotation or the corresponding editor control. */
 private final Slider rotation = new Slider(-180, 180, 0);

 /** Whether interface controls are being synchronized with model state. */
 private boolean syncing;

 /** Horizontal origin of the aquarium drawing area. */
 private double ox;
 /** Vertical origin of the aquarium drawing area. */
 private double oy;
 /** Scale factor used to convert aquarium coordinates to screen coordinates. */
 private double z = 1;

 /** Stage used by this aquarium app. */
 private Stage stage;

 /**
  * Returns the current tank.
  *
  * @return the tank result
  */
 private Tank tank() {
  return tanks[slot];
 }

 /**
  * Displays a status message in the aquarium interface.
  *
  * @param s value supplied to the operation
  */
 private void note(String s) {
  status.setText(s);
 }

 /**
  * Creates a button that invokes the supplied action.
  *
  * @param title text displayed on the button or HUD
  * @param action callback invoked when the action occurs
  * @return the button result
  */
 private Button button(String title, Runnable action) {
  Button b = new Button(title);
  b.setOnAction(e -> action.run());
  return b;
 }

 /**
  * Initializes and displays the application or starts the requested operation.
  *
  * @param stage JavaFX stage hosting the interface
  */
 @Override
 public void start(Stage stage) {
  initializeView(stage);

  stage.setTitle("LittleFin • AquaTank Studio");
  stage.setScene(new Scene(root, 1280, 800));

  Rectangle2D bounds =
          javafx.stage.Screen.getPrimary().getVisualBounds();

  stage.setMinWidth(Math.min(760, bounds.getWidth()));
  stage.setMinHeight(Math.min(480, bounds.getHeight() - 40));

  stage.setWidth(Math.min(1280, bounds.getWidth() - 24));
  stage.setHeight(Math.min(840, bounds.getHeight() - 24));

  stage.show();
  stage.centerOnScreen();

  focusListener = (a, b, c) -> {
   if (!c) roomController.stop();
  };

  stage.focusedProperty().addListener(focusListener);

  stage.setOnCloseRequest(e -> {
   if (returnToBoat != null) {
    e.consume();
    returnToBoat.run();
   } else {
    closeAquarium();
   }
  });

  root.requestFocus();
 }

 /**
  * Constructs and initializes the aquarium interface.
  *
  * @param stage JavaFX stage hosting the interface
  */
 private void initializeView(Stage stage) {

  this.stage = stage;

  root.setFocusTraversable(true);

  try {
   tanks = Store.load();
  } catch (Exception e) {
   note("Save could not be loaded: " + e.getMessage());
  }

  root.setStyle(
          "-fx-background-color:#e7eee6;" +
                  "-fx-font-family: 'System';" +
                  "-fx-font-size:13px;"
  );

  root.setPadding(new Insets(12));

  top.setAlignment(Pos.CENTER_LEFT);
  bottom.setAlignment(Pos.CENTER_LEFT);

  side.setPadding(new Insets(8));
  side.setPrefWidth(260);

  side.setStyle(
          "-fx-background-color:#f6f5e9;" +
                  "-fx-background-radius:12;"
  );

  root.setTop(top);

  sideScroll.setContent(side);
  sideScroll.setFitToWidth(true);

  sideScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
  sideScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

  sideScroll.setPrefWidth(280);
  sideScroll.setMinWidth(235);
  sideScroll.setMaxWidth(290);
  sideScroll.setMinHeight(0);

  root.setRight(sideScroll);
  root.setBottom(tray);

  StackPane center = new StackPane(canvas);

  center.setMinSize(0, 0);
  center.setPrefSize(0, 0);

  canvas.setManaged(false);

  center.setStyle(
          "-fx-background-color:#d0ded7;" +
                  "-fx-background-radius:12;"
  );

  root.setCenter(center);

  BorderPane.setMargin(sideScroll, new Insets(8, 0, 8, 8));
  BorderPane.setMargin(center, new Insets(8, 0, 8, 0));

  canvas.widthProperty().bind(center.widthProperty());
  canvas.heightProperty().bind(center.heightProperty());

  roomTop.setAlignment(Pos.CENTER_LEFT);
  editorTop.setAlignment(Pos.CENTER_LEFT);
  editorTop.setMinWidth(0);

  HBox.setHgrow(editorTop, Priority.ALWAYS);

  roomTop.getChildren().addAll(
          new Label("LITTLEFIN  /  AQUARIUM ROOM"),
          button("Boat Box", this::openBoatBox),
          button("Save", this::save)
  );

  if (returnToBoat != null) {
   roomTop.getChildren().add(
           button("Back to boat", returnToBoat)
   );
  }

  editorTop.getChildren().addAll(
          button("Back to room", this::showRoom),
          button("New / reset tank", this::newTank),
          button("Undo", () -> history(true)),
          button("Redo", () -> history(false)),
          button("Save", this::save),
          button("Relax / Edit", this::toggleRelax),
          button("Screenshot", this::screenshot)
  );

  water.getItems().setAll(
          Water.FRESHWATER,
          Water.SALTWATER
  );

  substrate.getItems().setAll(Substrate.values());
  layer.getItems().setAll(Layer.values());
  category.getItems().setAll(Kind.values());

  category.setValue(Kind.PLANT);
  layer.setValue(Layer.MIDDLE);

  search.setPromptText("Search catalog");

  list.setPrefHeight(260);
  VBox.setVgrow(list, Priority.ALWAYS);

  list.setCellFactory(v -> new ListCell<>() {
   @Override
   protected void updateItem(Item i, boolean empty) {
    super.updateItem(i, empty);

    setText(
            empty || i == null
                    ? null
                    : i.name()
                    + "  ·  " + i.water()
                    + "\n" + i.w() + " × " + i.h() + " px"
                    + (i.animal()
                    ? " · " + i.space() + " space"
                    : "")
    );
   }
  });

  water.setOnAction(e -> {
   if (syncing || tank() == null) return;

   Water w = water.getValue();

   if (w == tank().getWater()) return;

   if (tank().getObjects().stream().anyMatch(o -> {
    Item item = catalog.items.get(o.id);
    return item != null
            && item.animal()
            && !item.compatible(w);
   })) {
    note("Remove incompatible animals first");
    sync();
    return;
   }

   checkpoint();
   tank().changeWater(w, catalog);
   sync();

   note("Water changed; incompatible plants lose health.");
  });

  substrate.setOnAction(e -> {
   if (syncing || tank() == null) return;

   var s = substrate.getValue();

   if (s == null) return;

   if (!s.compatible(tank().getWater())) {
    note("Substrate incompatible with water");
    sync();
    return;
   }

   checkpoint();
   tank().setSubstrate(s);
  });

  layer.setOnAction(e -> {
   if (syncing) return;

   activeLayer = layer.getValue();

   if (selected != null && pending == null) {
    checkpoint();
    selected.layer = activeLayer;
   }
  });

  category.setOnAction(e -> filter());

  search.textProperty().addListener(
          (a, b, c) -> filter()
  );

  list.setOnMouseClicked(e -> {
   if (e.getClickCount() == 2) choose();
  });

  scale.valueChangingProperty().addListener((a, b, c) -> {
   if (c && selected != null) checkpoint();
  });

  rotation.valueChangingProperty().addListener((a, b, c) -> {
   if (c && selected != null) checkpoint();
  });

  scale.valueProperty().addListener((a, b, c) -> {
   if (!syncing
           && selected != null
           && !catalog.items.get(selected.id).animal()) {
    selected.scale = c.doubleValue();
   }
  });

  rotation.valueProperty().addListener((a, b, c) -> {
   if (!syncing
           && selected != null
           && !catalog.items.get(selected.id).animal()) {
    selected.rotation = c.doubleValue();
   }
  });

  side.getChildren().addAll(
          new Label("AQUATANK STUDIO"),
          new Label("Water type"),
          water,
          new Label("Substrate"),
          substrate,
          new HBox(
                  5,
                  button("Pour", () -> setTool("Pour")),
                  button("Scoop", () -> setTool("Scoop")),
                  button("Select", () -> setTool("Select"))
          ),
          new Label("Depth layer"),
          layer,
          new Label("Scale / Rotation"),
          scale,
          rotation,
          new HBox(
                  5,
                  button("Flip", () ->
                          edit(() -> selected.flip = !selected.flip)
                  ),
                  button("Delete", this::delete),
                  button("Ground", () ->
                          edit(() -> selected.grounded = !selected.grounded)
                  )
          ),
          new HBox(
                  5,
                  button("Forward", () -> reorder(1)),
                  button("Backward", () -> reorder(-1))
          ),
          counts
  );

  FlowPane categories = new FlowPane(8, 4);
  categories.setAlignment(Pos.CENTER_LEFT);

  categories.getChildren().addAll(
          new Label("CATALOG"),
          button("Plants", () -> pickCategory(Kind.PLANT)),
          button("Rocks & decor", () -> pickCategory(Kind.DECOR)),
          button("Fish", () -> pickCategory(Kind.FISH)),
          button("Creatures", () -> pickCategory(Kind.CREATURE)),
          search
  );

  catalogScroll.setFitToHeight(true);
  catalogScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
  catalogScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
  catalogScroll.setPrefHeight(132);
  catalogScroll.setMinHeight(100);
  catalogScroll.setMinWidth(0);

  cards.setPadding(new Insets(5));

  catalogScroll.setOnScroll(e -> {
   if (Math.abs(e.getDeltaY()) > Math.abs(e.getDeltaX())) {
    catalogScroll.setHvalue(
            clamp(
                    catalogScroll.getHvalue()
                            - e.getDeltaY()
                            / Math.max(
                            200,
                            cards.getWidth()
                                    - catalogScroll.getViewportBounds().getWidth()
                    ),
                    0,
                    1
            )
    );
    e.consume();
   }
  });

  bottom.getChildren().add(status);

  tray.getChildren().addAll(
          categories,
          catalogScroll,
          bottom
  );

  status.setWrapText(true);
  status.setMaxWidth(Double.MAX_VALUE);

  HBox.setHgrow(status, Priority.ALWAYS);

  bottom.setMinWidth(0);
  tray.setMinWidth(0);

  root.setOnKeyPressed(e -> {
   if (room) return;

   switch (e.getCode()) {
    case ESCAPE -> {
     pending = null;
     pendingBoatSpecies = null;
     tool = "Select";
     selected = null;
     syncSelection();
    }
    case DELETE, BACK_SPACE -> {
     if (!search.isFocused()) delete();
    }
    default -> {}
   }
  });

  canvas.setOnMousePressed(e -> {
   if (room) {
    roomClick(e.getX(), e.getY());
   } else {
    press(e.getX(), e.getY());
   }
  });

  canvas.setOnMouseMoved(e -> {
   mouseX = e.getX();
   mouseY = e.getY();
  });

  canvas.setOnMouseExited(e -> {
   mouseX = -1;
   mouseY = -1;
  });

  canvas.setOnMouseDragged(e -> drag(e.getX(), e.getY()));
  canvas.setOnMouseReleased(e -> dragging = false);

  root.addEventFilter(
          javafx.scene.input.KeyEvent.KEY_PRESSED,
          e -> {
           if (room) {
            if (creatingTank) return;

            roomController.press(e.getCode());

            if (e.getCode() == javafx.scene.input.KeyCode.E) {
             int nearest = 0;

             for (int i = 1; i < 3; i++) {
              if (Math.abs(roomController.getX() - tableX(i))
                      < Math.abs(roomController.getX() - tableX(nearest))) {
               nearest = i;
              }
             }

             if (Math.abs(roomController.getX() - tableX(nearest)) < 165) {
              openTank(nearest);
             }
            }

            e.consume();
           }
          }
  );

  root.addEventFilter(
          javafx.scene.input.KeyEvent.KEY_RELEASED,
          e -> roomController.release(e.getCode())
  );

  sync();
  filter();
  showRoom();

  timer = new AnimationTimer() {
   long last;

   @Override
   public void handle(long now) {
    double dt = last == 0
            ? 0
            : Math.min(.05, (now - last) / 1e9);

    last = now;
    clock += dt;

    if (room && !creatingTank) {
     roomController.update(dt);
    }

    for (Tank t : tanks) {
     if (t != null) {
      t.tick(catalog, dt);
     }
    }

    render();
   }
  };

  timer.start();
 }

 // --------------------------------------------------
 // BOAT BOX INVENTORY
 // --------------------------------------------------

 /**
  * Normalizes resource paths for species matching.
  *
  * @param path resource path
  * @return the normalize asset path result
  */
 private String normalizeAssetPath(String path) {
  if (path == null) return "";

  String normalized = path.replace('\\', '/');

  while (normalized.startsWith("assets/")) {
   normalized = normalized.substring("assets/".length());
  }

  return normalized;
 }

 /**
  * Checks whether a catalog item and aquatic species reference the same sprite.
  *
  * @param item catalog item being processed
  * @param species aquatic species involved in the operation
  * @return true if the check succeeds; false otherwise
  */
 private boolean sameSpeciesPath(Item item, AquaticSpecies species) {
  if (item == null || species == null) return false;

  return normalizeAssetPath(item.path()).equals(
          normalizeAssetPath(species.spritePath())
  );
 }

 /**
  * Finds an available boat-inventory species matching the catalog item.
  *
  * @param item catalog item being processed
  * @return a matching available species, or null if none is found
  */
 private AquaticSpecies findBoatSpecies(Item item) {
  if (boatBox == null || item == null) return null;

  for (AquaticSpecies species : boatBox.items().keySet()) {
   if (boatBox.count(species) > 0
           && sameSpeciesPath(item, species)) {
    return species;
   }
  }

  return null;
 }

 /**
  * Counts available specimens matching the catalog item.
  *
  * @param item catalog item being processed
  * @return the boat box count result
  */
 private int boatBoxCount(Item item) {
  if (boatBox == null || item == null) return 0;

  int total = 0;

  for (AquaticSpecies species : boatBox.items().keySet()) {
   if (sameSpeciesPath(item, species)) {
    total += boatBox.count(species);
   }
  }

  return total;
 }

 /** Displays the available captured animals in the boat inventory. */
 private void openBoatBox() {
  SoundManager.play("openBox");

  if (boatBox == null) {
   note("Boat Box is not connected.");
   return;
  }

  ListView<AquaticSpecies> inventory = new ListView<>();

  for (var entry : boatBox.items().entrySet()) {
   if (entry.getValue() > 0) {
    inventory.getItems().add(entry.getKey());
   }
  }

  if (inventory.getItems().isEmpty()) {
   note("Your Boat Box is empty.");
   return;
  }

  inventory.setCellFactory(view -> new ListCell<>() {
   @Override
   protected void updateItem(AquaticSpecies species, boolean empty) {
    super.updateItem(species, empty);

    if (empty || species == null) {
     setText(null);
    } else {
     setText(
             species.displayName
                     + "  × "
                     + boatBox.count(species)
     );
    }
   }
  });

  inventory.setPrefSize(320, 300);

  Dialog<ButtonType> dialog = new Dialog<>();

  dialog.initOwner(stage);
  dialog.setTitle("Boat Box");
  dialog.setHeaderText(
          "Choose an animal to place in your aquarium"
  );

  VBox content = new VBox(
          10,
          new Label(
                  "Stored: "
                          + boatBox.size()
                          + " / "
                          + boatBox.capacity()
          ),
          inventory
  );

  content.setPadding(new Insets(12));

  dialog.getDialogPane().setContent(content);

  ButtonType choose = new ButtonType(
          "Choose",
          ButtonBar.ButtonData.OK_DONE
  );

  dialog.getDialogPane().getButtonTypes().setAll(
          choose,
          ButtonType.CANCEL
  );

  dialog.setResultConverter(button ->
          button == choose ? choose : ButtonType.CANCEL
  );

  dialog.showAndWait().ifPresent(result -> {
   if (result != choose) return;

   AquaticSpecies species =
           inventory.getSelectionModel().getSelectedItem();

   if (species == null) {
    note("Select an animal first.");
    return;
   }

   chooseTankForSpecies(species);
  });
 }

 /**
  * Prompts for a tank and prepares the captured species for placement.
  *
  * @param species aquatic species involved in the operation
  */
 private void chooseTankForSpecies(AquaticSpecies species) {

  if (boatBox == null || boatBox.count(species) <= 0) {
   note("This animal is no longer in the Boat Box.");
   return;
  }

  Item foundItem = null;

  for (Item catalogItem : catalog.items.values()) {
   if (sameSpeciesPath(catalogItem, species)) {
    foundItem = catalogItem;
    break;
   }
  }

  if (foundItem == null) {
   note("Could not find this animal in the aquarium catalog.");
   return;
  }

  final Item item = foundItem;

  List<Integer> availableTanks = new ArrayList<>();

  for (int i = 0; i < tanks.length; i++) {
   if (tanks[i] != null) {
    String problem = tanks[i].canAdd(item, catalog);

    if (problem.isEmpty()) {
     availableTanks.add(i);
    }
   }
  }

  if (availableTanks.isEmpty()) {
   note(
           "No compatible tank available. "
                   + "Create or check a tank first."
   );
   return;
  }

  List<String> choices = new ArrayList<>();

  for (int i : availableTanks) {
   choices.add("Tank " + (i + 1));
  }

  ChoiceDialog<String> dialog = new ChoiceDialog<>(
          choices.get(0),
          choices
  );

  dialog.initOwner(stage);
  dialog.setTitle("Choose Aquarium");

  dialog.setHeaderText(
          "Place " + species.displayName + " in which tank?"
  );

  dialog.showAndWait().ifPresent(choice -> {
   int selectedIndex = choices.indexOf(choice);

   if (selectedIndex < 0) return;

   slot = availableTanks.get(selectedIndex);

   selected = null;
   pending = item;
   pendingBoatSpecies = species;

   activeLayer = Layer.MIDDLE;
   tool = "Place";

   enterEditor();

   note(
           "Click inside Tank "
                   + (slot + 1)
                   + " to place "
                   + species.displayName
   );
  });
 }

 // --------------------------------------------------
 // CATALOG
 // --------------------------------------------------

 /**
  * Changes the editing tool and clears pending placement.
  *
  * @param s value supplied to the operation
  */
 private void setTool(String s) {
  tool = s;
  pending = null;
  pendingBoatSpecies = null;
  note(s + ": click or drag inside tank");
 }

 /**
  * Changes the catalog category and refreshes the results.
  *
  * @param k catalog category
  */
 private void pickCategory(Kind k) {
  category.setValue(k);
  filter();
 }

 /** Refreshes the catalog display according to the selected filters. */
 private void filter() {

  Kind k = category.getValue();

  if (k == null) return;

  String q = search.getText().toLowerCase(Locale.ROOT);

  cards.getChildren().clear();

  for (Item item : catalog.items.values()) {

   if (item.kind() != k
           || !item.name().toLowerCase(Locale.ROOT).contains(q)) {
    continue;
   }

   int quantity = item.animal()
           ? boatBoxCount(item)
           : 0;

   if (item.animal() && quantity <= 0) {
    continue;
   }

   Canvas thumb = new Canvas(92, 68);

   GraphicsContext g = thumb.getGraphicsContext2D();

   g.setImageSmoothing(false);
   g.translate(46, 34);

   Image im = sprites.get(item.path());

   if (im != null) {
    double f = Math.min(
            84 / im.getWidth(),
            60 / im.getHeight()
    );

    g.drawImage(
            im,
            -im.getWidth() * f / 2,
            -im.getHeight() * f / 2,
            im.getWidth() * f,
            im.getHeight() * f
    );
   } else {
    renderer.fallback(
            g,
            item,
            62,
            49,
            new ObjectInTank(
                    item.id(),
                    0,
                    0,
                    item.layer(),
                    false
            )
    );
   }

   Label title = new Label(
           item.animal()
                   ? item.name() + "  × " + quantity
                   : item.name()
   );

   title.setWrapText(true);
   title.setMaxWidth(108);

   Label type = new Label(
           item.water() == Water.ANY
                   ? "Any water"
                   : item.water() == Water.FRESHWATER
                   ? "Freshwater"
                   : "Saltwater"
   );

   type.setStyle("-fx-font-size:10px;");

   VBox card = new VBox(2, thumb, title, type);

   card.setAlignment(Pos.CENTER);
   card.setPrefWidth(116);
   card.setMinWidth(116);
   card.setPadding(new Insets(4));

   card.setStyle(
           "-fx-background-color:#f7f3e5;" +
                   "-fx-background-radius:8;" +
                   "-fx-border-color:#9bb5a6;" +
                   "-fx-border-radius:8;"
   );

   card.setOnMouseClicked(e -> choose(item));

   cards.getChildren().add(card);
  }

  catalogScroll.setHvalue(0);
 }

 /** Selects a catalog item and prepares the appropriate editing operation. */
 private void choose() {
  choose(list.getSelectionModel().getSelectedItem());
 }

 /**
  * Selects a catalog item and prepares the appropriate editing operation.
  *
  * @param i item or index being processed
  */
 private void choose(Item i) {

  if (i == null) return;

  if (i.animal()) {
   AquaticSpecies species = findBoatSpecies(i);

   if (species == null) {
    note("This animal is not in your Boat Box.");
    return;
   }

   chooseTankForSpecies(species);
   return;
  }

  if (tank() == null) {
   note("Create a tank first");
   return;
  }

  pendingBoatSpecies = null;

  String problem = tank().canAdd(i, catalog);

  if (!problem.isEmpty()) {
   note(problem);
   return;
  }

  selected = null;
  pending = i;
  tool = "Place";

  activeLayer = i.layer();

  syncing = true;
  layer.setValue(activeLayer);
  syncing = false;

  note(
          "Click tank to place "
                  + i.name()
                  + (i.compatible(tank().getWater())
                  ? ""
                  : " — wrong water, health will decrease")
  );
 }
 // --------------------------------------------------
 // TANK CREATION
 // --------------------------------------------------

 /** Prompts for tank configuration and creates a tank in the selected slot. */
 private void newTank() {

  if (creatingTank) return;

  creatingTank = true;
  roomController.stop();

  final int target = slot;
  final boolean fromRoom = room;

  Dialog<ButtonType> dialog = new Dialog<>();

  dialog.initOwner(stage);
  dialog.setTitle("Choose tank size");

  dialog.setHeaderText(
          tanks[target] == null
                  ? "Create Tank " + (target + 1)
                  : "Reset Tank " + (target + 1)
                  + " — existing contents will be removed"
  );

  ComboBox<Size> sizes = new ComboBox<>();
  sizes.getItems().setAll(Size.values());
  sizes.setValue(Size.MEDIUM);

  ComboBox<Water> waters = new ComboBox<>();
  waters.getItems().setAll(
          Water.FRESHWATER,
          Water.SALTWATER
  );
  waters.setValue(Water.FRESHWATER);

  VBox content = new VBox(
          10,
          new Label("Tank size"),
          sizes,
          new Label("Water type"),
          waters
  );

  content.setPadding(new Insets(12));
  dialog.getDialogPane().setContent(content);

  ButtonType create = new ButtonType(
          tanks[target] == null ? "Create" : "Reset",
          ButtonBar.ButtonData.OK_DONE
  );

  dialog.getDialogPane().getButtonTypes().setAll(
          create,
          ButtonType.CANCEL
  );

  dialog.setOnHidden(e -> {

   creatingTank = false;
   roomController.clearKeys();

   if (dialog.getResult() != create) return;

   slot = target;

   checkpoint();

   tanks[target] = new Tank(
           sizes.getValue(),
           waters.getValue()
   );

   selected = null;
   pending = null;
   pendingBoatSpecies = null;
   tool = "Select";

   if (fromRoom) {
    enterEditor();
   } else {
    sync();
   }

   note("Tank created. Select Pour to add substrate.");
  });

  dialog.show();
 }

 // --------------------------------------------------
 // EDITOR STATE
 // --------------------------------------------------

 /** Synchronizes editor controls with the current tank. */
 private void sync() {

  syncing = true;

  if (tank() != null) {
   water.setValue(tank().getWater());
   substrate.setValue(tank().getSubstrate());
  }

  side.setDisable(tank() == null);

  syncing = false;

  syncSelection();
 }

 /** Synchronizes editor controls with the selected object. */
 private void syncSelection() {

  syncing = true;

  if (selected != null) {
   scale.setValue(selected.scale);
   rotation.setValue(selected.rotation);
   layer.setValue(selected.layer);
   activeLayer = selected.layer;
  } else {
   layer.setValue(activeLayer);
  }

  syncing = false;
 }


 /** Records the current tank and inventory state and clears the redo history. */
 private void checkpoint() {
  editHistory.checkpoint(tanks, boatBox);
 }

 /**
  * Applies an undo or redo operation and synchronizes the editor.
  *
  * @param undo whether the requested history operation is undo
  */
 private void history(boolean undo) {
  Tank[] restored = editHistory.restore(undo, tanks, boatBox);
  if (restored == null) return;
  tanks = restored;
  selected = null;
  pending = null;
  pendingBoatSpecies = null;
  tool = "Select";
  sync();
  filter();
 }

 /**
  * Records history and applies the requested edit to a selected non-animal object.
  *
  * @param r edit action to execute
  */
 private void edit(Runnable r) {

  if (selected != null
          && !catalog.items.get(selected.id).animal()) {

   checkpoint();
   r.run();
  }
 }

 /** Removes the selected object and updates the editor. */
 private void delete() {

  if (tank() != null && selected != null) {

   Item item = catalog.items.get(selected.id);

   checkpoint();

   tank().removeObject(selected);

   // Play release sound only when removing an animal.
   if (item != null && item.animal()) {
    SoundManager.play("release");
   }

   selected = null;

   syncSelection();

   note(
           item != null && item.animal()
                   ? "Animal released from aquarium."
                   : "Object removed."
   );
  }
 }

 /**
  * Changes the selected object order within its rendering layer.
  *
  * @param d relative order or direction adjustment
  */
 private void reorder(int d) {

  if (selected == null || tank() == null) return;

  var a = tank().getObjects();

  int i = a.indexOf(selected);
  int j = i + d;

  while (j >= 0
          && j < a.size()
          && a.get(j).layer != selected.layer) {
   j += d;
  }

  if (j >= 0 && j < a.size()) {
   checkpoint();
   tank().swapObjects(i, j);
  }
 }

 /** Writes the current state to persistent storage. */
 private void save() {

  try {
   Store.save(tanks);
   note("Saved to " + Store.PATH);
  } catch (Exception e) {
   note("Save failed: " + e.getMessage());
  }
 }

 /** Toggles the simplified aquarium viewing mode. */
 private void toggleRelax() {

  relax = !relax;

  sideScroll.setVisible(!relax);
  sideScroll.setManaged(!relax);

  tray.setVisible(!relax);
  tray.setManaged(!relax);

  selected = null;
  pending = null;
  pendingBoatSpecies = null;
  tool = "Select";
 }

 /** Prompts for a PNG file and saves an aquarium screenshot. */
 private void screenshot() {

  FileChooser f = new FileChooser();

  f.setInitialFileName("aquarium.png");

  f.getExtensionFilters().add(
          new FileChooser.ExtensionFilter("PNG", "*.png")
  );

  var file = f.showSaveDialog(stage);

  if (file != null) {
   try {
    ImageIO.write(
            SwingFXUtils.fromFXImage(
                    canvas.snapshot(null, null),
                    null
            ),
            "png",
            file
    );

    note("Screenshot saved");

   } catch (Exception e) {
    note(e.getMessage());
   }
  }
 }

 /**
  * Restricts a numeric value to the supplied inclusive bounds.
  *
  * @param x horizontal coordinate
  * @param a lower bound or first value
  * @param b upper bound or second value
  * @return the value constrained to the supplied bounds
  */
 private double clamp(double x, double a, double b) {
  return Math.max(a, Math.min(b, x));
 }

 // --------------------------------------------------
 // PLACE OBJECTS IN TANK
 // --------------------------------------------------

 /**
  * Handles a pointer or key press in the current controller.
  *
  * @param sx horizontal screen coordinate
  * @param sy vertical screen coordinate
  */
 private void press(double sx, double sy) {

  Tank t = tank();

  if (t == null || relax) return;

  double x = (sx - ox) / z;
  double y = (sy - oy) / z;

  if (x < 0 || x > t.getSize().w || y < 0 || y > t.getSize().h) {
   return;
  }

  if (tool.equals("Pour") || tool.equals("Scoop")) {

   checkpoint();
   dragging = true;

   t.sculpt(
           x,
           tool.equals("Pour") ? 8 : -8
   );

   return;
  }

  if (pending != null) {

   String problem = t.canAdd(pending, catalog);

   if (!problem.isEmpty()) {
    note(problem);
    return;
   }

   if (pendingBoatSpecies != null) {

    if (boatBox == null
            || boatBox.count(pendingBoatSpecies) <= 0) {

     note("This animal is no longer in Boat Box.");

     pending = null;
     pendingBoatSpecies = null;
     tool = "Select";

     filter();
     return;
    }
   }

   checkpoint();

   ObjectInTank placed = editor.place(t, pending, x, y, activeLayer,
           boatBox, pendingBoatSpecies);
   if (placed == null) {
    selected = null;
    pending = null;
    pendingBoatSpecies = null;
    tool = "Select";
    note("Could not remove animal from Boat Box.");
    filter();
    return;
   }

   selected = placed;
   syncSelection();

   note("Placed " + pending.name());

   pending = null;
   pendingBoatSpecies = null;

   tool = "Select";

   filter();

   return;
  }

  selected = editor.hitTest(t, x, y);

  if (selected != null) {

   checkpoint();
   dragging = true;

   dragX = x - selected.x;
   dragY = y - selected.y;

   note(
           catalog.items.get(selected.id).name()
                   + " · Health "
                   + (int) selected.health
   );
  }

  syncSelection();
 }

 /**
  * Handles an active pointer drag inside the aquarium.
  *
  * @param sx horizontal screen coordinate
  * @param sy vertical screen coordinate
  */
 private void drag(double sx, double sy) {

  if (!dragging || tank() == null || relax) return;

  Tank t = tank();

  double x = clamp(
          (sx - ox) / z,
          0,
          t.getSize().w
  );

  double y = clamp(
          (sy - oy) / z,
          0,
          t.getSize().h
  );

  if (tool.equals("Pour") || tool.equals("Scoop")) {

   t.sculpt(
           x,
           tool.equals("Pour") ? 3 : -3
   );

   return;
  }

  if (selected != null) {

   editor.move(t, selected, x - dragX, y - dragY);
  }
 }


 // --------------------------------------------------
 // RENDER TANK
 // --------------------------------------------------

 /** Draws the current state to the supplied graphics context. */
 private void render() {

  if (room) {
   renderRoom();
   return;
  }

  GraphicsContext g = canvas.getGraphicsContext2D();

  double cw = canvas.getWidth();
  double ch = canvas.getHeight();

  g.setFill(Color.web("#d0ded7"));
  g.fillRect(0, 0, cw, ch);

  Tank t = tank();

  if (t == null) {

   g.setFill(Color.web("#526b60"));

   g.fillText(
           "Select New / reset tank to create Tank " + (slot + 1),
           Math.max(10, cw / 2 - 140),
           ch / 2
   );

   counts.setText("");
   return;
  }

  z = Math.max(
          .1,
          Math.min(
                  (cw - 40) / t.getSize().w,
                  (ch - 45) / t.getSize().h
          )
  );

  z = Math.min(z, 1.0);

  ox = (cw - t.getSize().w * z) / 2;
  oy = (ch - t.getSize().h * z) / 2;

  g.save();

  g.translate(ox, oy);
  g.scale(z, z);

  g.setImageSmoothing(false);

  g.beginPath();
  g.rect(0, 0, t.getSize().w, t.getSize().h);
  g.clip();

  g.setFill(
          new javafx.scene.paint.LinearGradient(
                  0, 0, 0, 1, true,
                  javafx.scene.paint.CycleMethod.NO_CYCLE,
                  new javafx.scene.paint.Stop(
                          0,
                          Color.web(
                                  t.getWater() == Water.FRESHWATER
                                          ? "#b9ded3"
                                          : "#a1d9ed"
                          )
                  ),
                  new javafx.scene.paint.Stop(
                          1,
                          Color.web(
                                  t.getWater() == Water.FRESHWATER
                                          ? "#719b89"
                                          : "#417b99"
                          )
                  )
          )
  );

  g.fillRect(0, 0, t.getSize().w, t.getSize().h);

  g.setFill(Color.color(1, 1, .88, .10));

  for (int i = 0; i < 3; i++) {

   double x = t.getSize().w * (.12 + i * .32);

   g.fillPolygon(
           new double[]{
                   x, x + 40, x + 160, x + 90
           },
           new double[]{
                   0, 0, t.getSize().h, t.getSize().h
           },
           4
   );
  }

  renderer.drawSand(g, t);

  for (Layer l : Layer.values()) {
   for (var o : t.getObjects()) {
    if (o.layer == l) {
     renderer.drawObject(g, t, o, selected, relax);
    }
   }
  }

  if (pending != null
          && mouseX >= ox
          && mouseX <= ox + t.getSize().w * z
          && mouseY >= oy
          && mouseY <= oy + t.getSize().h * z) {

   ObjectInTank ghost = new ObjectInTank(
           pending.id(),
           (mouseX - ox) / z,
           (mouseY - oy) / z,
           activeLayer,
           !pending.animal()
                   || pending.movement().equals("BOTTOM_DWELLING")
                   || pending.movement().equals("STATIONARY")
   );

   ghost.flip = false;

   g.save();
   g.setGlobalAlpha(.65);
   renderer.drawObject(g, t, ghost, selected, relax);
   g.restore();
  }

  g.setStroke(Color.color(.9, 1, 1, .35));

  for (int i = 0; i < 16; i++) {

   double x = (i * 83 + 24) % t.getSize().w;

   double y = t.getSize().h
           - (clock * (12 + i % 4) + i * 47) % t.getSize().h;

   g.strokeOval(x, y, 3 + i % 5, 3 + i % 5);
  }

  g.setStroke(Color.color(1, 1, 1, .45));
  g.setLineWidth(3);

  g.strokeLine(
          8, 12,
          t.getSize().w - 8, 12
  );

  g.restore();

  g.setStroke(Color.web("#536d68"));
  g.setLineWidth(5);

  g.strokeRect(
          ox,
          oy,
          t.getSize().w * z,
          t.getSize().h * z
  );

  counts.setText(
          "Fish space "
                  + t.used(catalog, Kind.FISH)
                  + "/" + t.getSize().fish
                  + "   Creature "
                  + t.used(catalog, Kind.CREATURE)
                  + "/" + t.getSize().creature
                  + "\nDecor "
                  + (
                  t.used(catalog, Kind.PLANT)
                          + t.used(catalog, Kind.DECOR)
          )
                  + "/" + t.getSize().decor
  );
 }

 // --------------------------------------------------
 // ROOM
 // --------------------------------------------------

 /** Switches the interface to the aquarium room. */
 private void showRoom() {

  room = true;
  relax = false;

  startTankAmbience();

  roomController.stop();

  selected = null;
  pending = null;
  pendingBoatSpecies = null;

  dragging = false;
  tool = "Select";

  top.getChildren().setAll(roomTop);

  sideScroll.setVisible(false);
  sideScroll.setManaged(false);

  tray.setVisible(false);
  tray.setManaged(false);

  root.requestFocus();
 }

 /**
  * Opens the requested aquarium slot or prompts for creation.
  *
  * @param i item or index being processed
  */
 private void openTank(int i) {

  if (creatingTank) return;

  slot = i;

  roomController.stop();

  selected = null;
  pending = null;
  pendingBoatSpecies = null;

  tool = "Select";

  if (tank() == null) {
   newTank();
   return;
  }

  enterEditor();
 }

 /** Switches the interface to the aquarium editor. */
 private void enterEditor() {

  room = false;
  relax = false;

  startTankAmbience();

  top.getChildren().setAll(editorTop);

  sideScroll.setVisible(true);
  sideScroll.setManaged(true);

  tray.setVisible(true);
  tray.setManaged(true);

  sync();
  filter();

  note(
          "Click a catalog card, move your mouse, "
                  + "then click inside the tank to place it."
  );

  root.requestFocus();
 }

 /**
  * Calculates the horizontal position of an aquarium table.
  *
  * @param i item or index being processed
  * @return the table x result
  */
 private double tableX(int i) {
  return 225 + 375 * i;
 }

 /**
  * Calculates the scale required to fit the room in the canvas.
  *
  * @return the room scale result
  */
 private double roomScale() {
  return Math.max(
          .01,
          Math.min(
                  canvas.getWidth() / 1200,
                  canvas.getHeight() / 650
          )
  );
 }

 /**
  * Converts screen coordinates and handles a click on an aquarium table.
  *
  * @param sx horizontal screen coordinate
  * @param sy vertical screen coordinate
  */
 private void roomClick(double sx, double sy) {

  double r = roomScale();

  double x = (
          sx - (canvas.getWidth() - 1200 * r) / 2
  ) / r;

  double y = (
          sy - (canvas.getHeight() - 650 * r) / 2
  ) / r;

  for (int i = 0; i < 3; i++) {

   if (Math.abs(x - tableX(i)) <= 160
           && y >= 95
           && y <= 475) {

    openTank(i);
    return;
   }
  }
 }

 // --------------------------------------------------
 // PLAYER MOVEMENT
 // --------------------------------------------------


 /**
  * Loads the avatar sprite for an action and facing direction, with mirroring if needed.
  *
  * @param action callback invoked when the action occurs
  * @param direction movement or facing direction
  * @return the find avatar result
  */
 private Avatar findAvatar(String action, int direction) {

  String base = "assets/aquarium/room/";

  int mirror = Math.floorMod(4 - direction, 8);

  Image img = sprites.get(
          base + action + "_" + DIRECTIONS[direction] + ".gif"
  );

  if (img != null) {
   return new Avatar(img, false);
  }

  img = sprites.get(
          base + action + "_" + DIRECTIONS[direction] + ".png"
  );

  if (img != null) {
   return new Avatar(img, false);
  }

  if (mirror != direction) {

   img = sprites.get(
           base + action + "_" + DIRECTIONS[mirror] + ".gif"
   );

   if (img != null) {
    return new Avatar(img, true);
   }

   img = sprites.get(
           base + action + "_" + DIRECTIONS[mirror] + ".png"
   );

   if (img != null) {
    return new Avatar(img, true);
   }
  }

  return null;
 }

 /**
  * Selects the avatar sprite for the current movement state.
  *
  * @return the room avatar result
  */
 private Avatar roomAvatar() {

  String action = roomController.isRunning()
          ? "run"
          : roomController.isWalking()
          ? "walk"
          : "idle";

  Avatar a = findAvatar(action, roomController.getFacing());

  if (a != null) return a;

  if (roomController.isRunning()) {
   a = findAvatar("walk", roomController.getFacing());
   if (a != null) return a;
  }

  String base = "assets/aquarium/room/";

  boolean flip =
          roomController.getFacing() == 3
                  || roomController.getFacing() == 4
                  || roomController.getFacing() == 5;

  Image img = sprites.get(base + action + ".gif");

  if (img == null && roomController.isRunning()) {
   img = sprites.get(base + "walk.gif");
  }

  if (img != null) {
   return new Avatar(img, flip);
  }

  a = findAvatar("idle", roomController.getFacing());

  if (a != null) return a;

  img = sprites.get(base + "standing.png");

  return new Avatar(img, flip);
 }

 // --------------------------------------------------
 // RENDER ROOM
 // --------------------------------------------------

 /** Renders the room for the current state. */
 private void renderRoom() {

  GraphicsContext g = canvas.getGraphicsContext2D();

  double r = roomScale();

  g.setFill(Color.web("#ddd5bd"));

  g.fillRect(
          0,
          0,
          canvas.getWidth(),
          canvas.getHeight()
  );

  g.save();

  g.translate(
          (canvas.getWidth() - 1200 * r) / 2,
          (canvas.getHeight() - 650 * r) / 2
  );

  g.scale(r, r);

  g.setImageSmoothing(false);

  g.setFill(Color.web("#e7dfca"));
  g.fillRect(0, 0, 1200, 430);

  g.setFill(Color.web("#bba482"));
  g.fillRect(0, 430, 1200, 220);

  g.setStroke(Color.web("#ae9475"));

  for (int y = 450; y < 650; y += 35) {
   g.strokeLine(0, y, 1200, y);
  }

  for (int x = 0; x < 1200; x += 100) {
   g.strokeLine(x, 430, x, 650);
  }

  Image bg = sprites.get(
          "assets/aquarium/room/room.png"
  );

  if (bg != null) {
   g.drawImage(bg, 0, 0, 1200, 650);
  }

  g.setFill(Color.web("#526b60"));
  g.setFont(javafx.scene.text.Font.font(24));
  g.fillText("Aquarium Room", 35, 45);

  g.setFont(javafx.scene.text.Font.font(14));

  g.fillText(
          "WASD / arrows: walk   |   SHIFT: run   |   Click a table or E nearby",
          35,
          70
  );

  for (int i = 0; i < 3; i++) {

   double x = tableX(i);
   Tank t = tanks[i];

   g.setFill(Color.web("#8a674c"));

   g.fillRect(x - 152, 370, 304, 18);
   g.fillRect(x - 137, 388, 18, 72);
   g.fillRect(x + 119, 388, 18, 72);

   g.setFill(Color.web("#b18a64"));
   g.fillRect(x - 152, 368, 304, 9);

   if (t == null) {

    g.setStroke(Color.web("#9d947d"));
    g.setLineDashes(6, 5);

    g.strokeRect(
            x - 120,
            188,
            240,
            178
    );

    g.setLineDashes();

    g.setFill(Color.web("#6d796a"));
    g.fillText("+ Create aquarium", x - 65, 270);

   } else {

    double z = Math.min(
            290.0 / 960,
            210.0 / 540
    );

    double w = t.getSize().w * z;
    double h = t.getSize().h * z;

    g.save();

    g.translate(x - w / 2, 367 - h);
    g.scale(z, z);

    g.beginPath();
    g.rect(0, 0, t.getSize().w, t.getSize().h);
    g.clip();

    g.setFill(
            Color.web(
                    t.getWater() == Water.FRESHWATER
                            ? "#a0c8b9"
                            : "#83bcd2"
            )
    );

    g.fillRect(0, 0, t.getSize().w, t.getSize().h);

    renderer.drawSand(g, t);

    for (Layer l : Layer.values()) {
     for (var o : t.getObjects()) {
      if (o.layer == l) {
       renderer.drawObject(g, t, o, selected, relax);
      }
     }
    }

    g.restore();

    g.setStroke(Color.web("#526b68"));
    g.setLineWidth(3);

    g.strokeRect(
            x - w / 2,
            367 - h,
            w,
            h
    );

    g.setLineWidth(1);
    g.setStroke(Color.color(1, 1, 1, .6));

    g.strokeLine(
            x - w / 2 + 4,
            367 - h + 7,
            x + w / 2 - 4,
            367 - h + 7
    );
   }

   g.setFill(Color.web("#514d40"));

   g.fillText(
           "Tank " + (i + 1)
                   + (t == null
                   ? "  ·  Empty"
                   : "  ·  " + t.getSize() + " / " + t.getWater()),
           x - 105,
           490
   );
  }

  Avatar pose = roomAvatar();
  Image avatar = pose.image();

  g.save();

  g.translate(
          Math.round(roomController.getX()),
          Math.round(roomController.getY())
  );

  if (pose.flip()) {
   g.scale(-1, 1);
  }

  if (avatar != null) {

   double f = AVATAR_SIZE / BASE_SPRITE_SIZE;

   double footOffset =
           (avatar.getHeight() - BASE_SPRITE_SIZE) / 2.0 * f;

   g.drawImage(
           avatar,
           -avatar.getWidth() * f / 2,
           -avatar.getHeight() * f + footOffset,
           avatar.getWidth() * f,
           avatar.getHeight() * f
   );

  } else {

   g.setFill(Color.web("#78916a"));
   g.fillRect(-15, -40, 30, 30);

   g.setFill(Color.web("#e8bd95"));
   g.fillOval(-15, -65, 30, 30);

   g.setFill(Color.web("#c7a05f"));
   g.fillRect(-21, -65, 42, 8);

   g.setFill(Color.web("#735b45"));

   double step = roomController.isWalking()
           ? Math.sin(clock * (roomController.isRunning() ? 22 : 13)) * 5
           : 0;

   g.fillRect(-13, -13 + step, 10, 13);
   g.fillRect(3, -13 - step, 10, 13);
  }

  g.restore();
  g.restore();
 }


 /**
  * Launches the application from the command line.
  *
  * @param args command-line arguments
  */
 public static void main(String[] args) {
  launch(args);
 }
}
