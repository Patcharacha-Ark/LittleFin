package littlefin.aquarium;
import javafx.application.Application;import javafx.animation.AnimationTimer;import javafx.scene.Scene;import javafx.scene.canvas.*;import javafx.scene.control.*;import javafx.scene.layout.*;import javafx.scene.paint.Color;import javafx.scene.image.Image;import javafx.scene.effect.ColorAdjust;import javafx.geometry.*;import javafx.stage.Stage;import javafx.stage.FileChooser;import javafx.embed.swing.SwingFXUtils;import javax.imageio.ImageIO;import java.util.*;import static littlefin.aquarium.Catalog.*;import static littlefin.aquarium.Tank.*;
public final class AquariumApp extends Application {
 private Runnable returnToBoat;
 private AnimationTimer timer;
 public void setReturnToBoat(Runnable action){returnToBoat=action;}
 public void closeAquarium(){stopPlayer();if(timer!=null)timer.stop();save();}
 @Override public void stop(){closeAquarium();}
 private boolean room=true;
 private boolean creatingTank=false;
 private final Set<javafx.scene.input.KeyCode> keys=EnumSet.noneOf(javafx.scene.input.KeyCode.class);
 private double playerX=100,playerY=520,mouseX=-1,mouseY=-1;
 private boolean walking=false,running=false;
 private double velocityX=0,velocityY=0;
 private int facing=2; // down
 private static final double WALK_SPEED=190,RUN_SPEED=350,ACCEL=1800,BRAKE=2400,AVATAR_SIZE=156;private static final double BASE_SPRITE_SIZE = 64.0;
 private static final String[] DIRECTIONS={"right","down_right","down","down_left","left","up_left","up","up_right"};
 private record Avatar(Image image,boolean flip) {}
 private final HBox cards=new HBox(9),roomTop=new HBox(8);
 private final FlowPane editorTop=new FlowPane(8,4);
 private final VBox tray=new VBox(5);
 private final ScrollPane sideScroll=new ScrollPane();
 private final ScrollPane catalogScroll=new ScrollPane(cards);
 private final Catalog catalog=new Catalog();private final Sprites sprites=new Sprites();private Tank[] tanks=new Tank[3];private int slot=0;private ObjectInTank selected;private Item pending;private Layer activeLayer=Layer.MIDDLE;private String tool="Select";private boolean relax=false,dragging=false;private double dragX,dragY,clock;private final Deque<byte[]> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
 private final Canvas canvas=new Canvas(980,565);private final BorderPane root=new BorderPane();private final VBox side=new VBox(8);private final HBox top=new HBox(8),bottom=new HBox(8);private final Label status=new Label(),counts=new Label();private final ComboBox<Water> water=new ComboBox<>();private final ComboBox<Substrate> substrate=new ComboBox<>();private final ComboBox<Layer> layer=new ComboBox<>();private final ComboBox<Kind> category=new ComboBox<>();private final ListView<Item> list=new ListView<>();private final TextField search=new TextField();private final Slider scale=new Slider(.5,1.5,1),rotation=new Slider(-180,180,0);private boolean syncing;private double ox,oy,z=1;private Stage stage;
 private Tank tank(){return tanks[slot];}private void note(String s){status.setText(s);}private Button button(String title,Runnable action){Button b=new Button(title);b.setOnAction(e->action.run());return b;}
 @Override public void start(Stage stage){this.stage=stage;try{tanks=Store.load();}catch(Exception e){note("Save could not be loaded: "+e.getMessage());}root.setStyle("-fx-background-color:#e7eee6;-fx-font-family: 'System';-fx-font-size:13px;");root.setPadding(new Insets(12));top.setAlignment(Pos.CENTER_LEFT);bottom.setAlignment(Pos.CENTER_LEFT);side.setPadding(new Insets(8));side.setPrefWidth(260);side.setStyle("-fx-background-color:#f6f5e9;-fx-background-radius:12;");root.setTop(top);sideScroll.setContent(side);sideScroll.setFitToWidth(true);sideScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);sideScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);sideScroll.setPrefWidth(280);sideScroll.setMinWidth(235);sideScroll.setMaxWidth(290);sideScroll.setMinHeight(0);root.setRight(sideScroll);root.setBottom(tray);StackPane center=new StackPane(canvas);center.setMinSize(0,0);center.setPrefSize(0,0);canvas.setManaged(false);center.setStyle("-fx-background-color:#d0ded7;-fx-background-radius:12;");root.setCenter(center);BorderPane.setMargin(sideScroll,new Insets(8,0,8,8));BorderPane.setMargin(center,new Insets(8,0,8,0));canvas.widthProperty().bind(center.widthProperty());canvas.heightProperty().bind(center.heightProperty());
 roomTop.setAlignment(Pos.CENTER_LEFT);editorTop.setAlignment(Pos.CENTER_LEFT);editorTop.setMinWidth(0);HBox.setHgrow(editorTop,Priority.ALWAYS);
 roomTop.getChildren().addAll(new Label("LITTLEFIN  /  AQUARIUM ROOM"),button("Save",this::save));
 if(returnToBoat!=null)roomTop.getChildren().add(button("Back to boat",returnToBoat));
 editorTop.getChildren().addAll(button("Back to room",this::showRoom),button("New / reset tank",this::newTank),button("Undo",()->history(undo,redo)),button("Redo",()->history(redo,undo)),button("Save",this::save),button("Relax / Edit",this::toggleRelax),button("Screenshot",this::screenshot));
 
 water.getItems().setAll(Water.FRESHWATER,Water.SALTWATER);substrate.getItems().setAll(Substrate.values());layer.getItems().setAll(Layer.values());category.getItems().setAll(Kind.values());category.setValue(Kind.PLANT);layer.setValue(Layer.MIDDLE);search.setPromptText("Search catalog");list.setPrefHeight(260);VBox.setVgrow(list,Priority.ALWAYS);list.setCellFactory(v->new ListCell<>(){protected void updateItem(Item i,boolean empty){super.updateItem(i,empty);setText(empty||i==null?null:i.name()+"  ·  "+i.water()+"\n"+i.w()+" × "+i.h()+" px"+(i.animal()?" · "+i.space()+" space":""));}});
 water.setOnAction(e->{if(syncing||tank()==null)return;Water w=water.getValue();if(w==tank().water)return;if(tank().objects.stream().anyMatch(o->catalog.items.get(o.id).animal()&&!catalog.items.get(o.id).compatible(w))){note("Remove incompatible animals first");sync();return;}checkpoint();tank().changeWater(w,catalog);sync();note("Water changed; incompatible plants lose health.");});substrate.setOnAction(e->{if(syncing||tank()==null)return;var s=substrate.getValue();if(s==null)return;if(!s.compatible(tank().water)){note("Substrate incompatible with water");sync();return;}checkpoint();tank().substrate=s;});layer.setOnAction(e->{if(syncing)return;activeLayer=layer.getValue();if(selected!=null&&pending==null){checkpoint();selected.layer=activeLayer;}});category.setOnAction(e->filter());search.textProperty().addListener((a,b,c)->filter());
 list.setOnMouseClicked(e->{if(e.getClickCount()==2)choose();});scale.valueChangingProperty().addListener((a,b,c)->{if(c&&selected!=null)checkpoint();});rotation.valueChangingProperty().addListener((a,b,c)->{if(c&&selected!=null)checkpoint();});scale.valueProperty().addListener((a,b,c)->{if(!syncing&&selected!=null&&!catalog.items.get(selected.id).animal())selected.scale=c.doubleValue();});rotation.valueProperty().addListener((a,b,c)->{if(!syncing&&selected!=null&&!catalog.items.get(selected.id).animal())selected.rotation=c.doubleValue();});
 side.getChildren().addAll(new Label("AQUATANK STUDIO"),new Label("Water type"),water,new Label("Substrate"),substrate,new HBox(5,button("Pour",()->setTool("Pour")),button("Scoop",()->setTool("Scoop")),button("Select",()->setTool("Select"))),new Label("Depth layer"),layer,new Label("Scale / Rotation"),scale,rotation,new HBox(5,button("Flip",()->edit(()->selected.flip=!selected.flip)),button("Delete",this::delete),button("Ground",()->edit(()->selected.grounded=!selected.grounded))),new HBox(5,button("Forward",()->reorder(1)),button("Backward",()->reorder(-1))),counts);
 FlowPane categories=new FlowPane(8,4);categories.setAlignment(Pos.CENTER_LEFT);
 categories.getChildren().addAll(new Label("CATALOG"),button("Plants",()->pickCategory(Kind.PLANT)),button("Rocks & decor",()->pickCategory(Kind.DECOR)),button("Fish",()->pickCategory(Kind.FISH)),button("Creatures",()->pickCategory(Kind.CREATURE)),search);
 catalogScroll.setFitToHeight(true);catalogScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);catalogScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);catalogScroll.setPrefHeight(132);catalogScroll.setMinHeight(100);catalogScroll.setMinWidth(0);cards.setPadding(new Insets(5));
 catalogScroll.setOnScroll(e->{if(Math.abs(e.getDeltaY())>Math.abs(e.getDeltaX())){catalogScroll.setHvalue(clamp(catalogScroll.getHvalue()-e.getDeltaY()/Math.max(200,cards.getWidth()-catalogScroll.getViewportBounds().getWidth()),0,1));e.consume();}});
 bottom.getChildren().add(status);tray.getChildren().addAll(categories,catalogScroll,bottom);status.setWrapText(true);status.setMaxWidth(Double.MAX_VALUE);HBox.setHgrow(status,Priority.ALWAYS);bottom.setMinWidth(0);tray.setMinWidth(0);root.setOnKeyPressed(e->{if(room)return;switch(e.getCode()){case ESCAPE->{pending=null;tool="Select";selected=null;syncSelection();}case DELETE,BACK_SPACE->{if(!search.isFocused())delete();}default->{}}});
 canvas.setOnMousePressed(e->{if(room)roomClick(e.getX(),e.getY());else press(e.getX(),e.getY());});canvas.setOnMouseMoved(e->{mouseX=e.getX();mouseY=e.getY();});canvas.setOnMouseExited(e->{mouseX=-1;mouseY=-1;});canvas.setOnMouseDragged(e->drag(e.getX(),e.getY()));canvas.setOnMouseReleased(e->dragging=false);Scene scene=new Scene(root,1280,800);
 scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED,e->{if(room){if(creatingTank)return;keys.add(e.getCode());if(e.getCode()==javafx.scene.input.KeyCode.E){int nearest=0;for(int i=1;i<3;i++)if(Math.abs(playerX-tableX(i))<Math.abs(playerX-tableX(nearest)))nearest=i;if(Math.abs(playerX-tableX(nearest))<165)openTank(nearest);}e.consume();}});
 scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_RELEASED,e->keys.remove(e.getCode()));stage.focusedProperty().addListener((a,b,c)->{if(!c)stopPlayer();});stage.setTitle("LittleFin • AquaTank Studio");stage.setScene(scene);Rectangle2D bounds=javafx.stage.Screen.getPrimary().getVisualBounds();stage.setMinWidth(Math.min(760,bounds.getWidth()));stage.setMinHeight(Math.min(480,bounds.getHeight()-40));stage.setWidth(Math.min(1280,bounds.getWidth()-24));stage.setHeight(Math.min(840,bounds.getHeight()-24));stage.show();stage.centerOnScreen();stage.setOnCloseRequest(e->{if(returnToBoat!=null){e.consume();returnToBoat.run();}else closeAquarium();});sync();filter();showRoom();timer=new AnimationTimer(){long last;public void handle(long now){double dt=last==0?0:Math.min(.05,(now-last)/1e9);last=now;clock+=dt;if(room&&!creatingTank)walk(dt);for(Tank t:tanks)if(t!=null)t.tick(catalog,dt);render();}};timer.start(); }
 private void setTool(String s){tool=s;pending=null;note(s+": click or drag inside tank");}
 private void pickCategory(Kind k){category.setValue(k);filter();}
 private void filter(){Kind k=category.getValue();String q=search.getText().toLowerCase(Locale.ROOT);cards.getChildren().clear();for(Item item:catalog.items.values())if(item.kind()==k&&item.name().toLowerCase(Locale.ROOT).contains(q)){
 Canvas thumb=new Canvas(92,68);GraphicsContext g=thumb.getGraphicsContext2D();g.setImageSmoothing(false);g.translate(46,34);Image im=sprites.get(item.path());if(im!=null){double f=Math.min(84/im.getWidth(),60/im.getHeight());g.drawImage(im,-im.getWidth()*f/2,-im.getHeight()*f/2,im.getWidth()*f,im.getHeight()*f);}else fallback(g,item,62,49,new ObjectInTank(item.id(),0,0,item.layer(),false));
 Label title=new Label(item.name());title.setWrapText(true);title.setMaxWidth(108);Label type=new Label(item.water()==Water.ANY?"Any water":item.water()==Water.FRESHWATER?"Freshwater":"Saltwater");type.setStyle("-fx-font-size:10px;");VBox card=new VBox(2,thumb,title,type);card.setAlignment(Pos.CENTER);card.setPrefWidth(116);card.setMinWidth(116);card.setPadding(new Insets(4));card.setStyle("-fx-background-color:#f7f3e5;-fx-background-radius:8;-fx-border-color:#9bb5a6;-fx-border-radius:8;");card.setOnMouseClicked(e->choose(item));cards.getChildren().add(card);}
 catalogScroll.setHvalue(0);}
 
 private void choose(){choose(list.getSelectionModel().getSelectedItem());}
 private void choose(Item i){if(tank()==null){note("Create a tank first");return;}if(i==null)return;String problem=tank().canAdd(i,catalog);if(!problem.isEmpty()){note(problem);return;}selected=null;pending=i;tool="Place";activeLayer=i.layer();syncing=true;layer.setValue(activeLayer);syncing=false;note("Click tank to place "+i.name()+(i.compatible(tank().water)?"":" — wrong water, health will decrease"));}
 private void newTank(){
  if(creatingTank)return;
  creatingTank=true;stopPlayer();
  final int target=slot;
  final boolean fromRoom=room;
  Dialog<ButtonType> dialog=new Dialog<>();
  dialog.initOwner(stage);
  dialog.setTitle("Choose tank size");
  dialog.setHeaderText(tanks[target]==null?"Create Tank "+(target+1):"Reset Tank "+(target+1)+" — existing contents will be removed");
  ComboBox<Size> sizes=new ComboBox<>();sizes.getItems().setAll(Size.values());sizes.setValue(Size.MEDIUM);
  ComboBox<Water> waters=new ComboBox<>();waters.getItems().setAll(Water.FRESHWATER,Water.SALTWATER);waters.setValue(Water.FRESHWATER);
  VBox content=new VBox(10,new Label("Tank size"),sizes,new Label("Water type"),waters);content.setPadding(new Insets(12));
  dialog.getDialogPane().setContent(content);
  ButtonType create=new ButtonType(tanks[target]==null?"Create":"Reset",ButtonBar.ButtonData.OK_DONE);
  dialog.getDialogPane().getButtonTypes().setAll(create,ButtonType.CANCEL);
  dialog.setOnHidden(e->{
   creatingTank=false;keys.clear();
   if(dialog.getResult()!=create)return;
   slot=target;checkpoint();tanks[target]=new Tank(sizes.getValue(),waters.getValue());
   selected=null;pending=null;tool="Select";
   if(fromRoom)enterEditor();else sync();
   note("Tank created. Select Pour to add substrate.");
  });
  dialog.show();
 }
 private void sync(){syncing=true;if(tank()!=null){water.setValue(tank().water);substrate.setValue(tank().substrate);}side.setDisable(tank()==null);syncing=false;syncSelection();}
 private void syncSelection(){syncing=true;if(selected!=null){scale.setValue(selected.scale);rotation.setValue(selected.rotation);layer.setValue(selected.layer);activeLayer=selected.layer;}else layer.setValue(activeLayer);syncing=false;}
 private void checkpoint(){undo.push(Store.snapshot(tanks));while(undo.size()>40)undo.removeLast();redo.clear();}
 private void history(Deque<byte[]> from,Deque<byte[]> to){if(from.isEmpty())return;to.push(Store.snapshot(tanks));tanks=Store.restore(from.pop());selected=null;pending=null;tool="Select";sync();}
 private void edit(Runnable r){if(selected!=null&&!catalog.items.get(selected.id).animal()){checkpoint();r.run();}}
 private void delete(){if(tank()!=null&&selected!=null){checkpoint();tank().objects.remove(selected);selected=null;syncSelection();}}
 private void reorder(int d){if(selected==null||tank()==null)return;var a=tank().objects;int i=a.indexOf(selected),j=i+d;while(j>=0&&j<a.size()&&a.get(j).layer!=selected.layer)j+=d;if(j>=0&&j<a.size()){checkpoint();Collections.swap(a,i,j);}}
 private void save(){try{Store.save(tanks);note("Saved to "+Store.PATH);}catch(Exception e){note("Save failed: "+e.getMessage());}}
 private void toggleRelax(){relax=!relax;sideScroll.setVisible(!relax);sideScroll.setManaged(!relax);tray.setVisible(!relax);tray.setManaged(!relax);selected=null;pending=null;tool="Select";}
 private void screenshot(){FileChooser f=new FileChooser();f.setInitialFileName("aquarium.png");f.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG","*.png"));var file=f.showSaveDialog(stage);if(file!=null)try{ImageIO.write(SwingFXUtils.fromFXImage(canvas.snapshot(null,null),null),"png",file);note("Screenshot saved");}catch(Exception e){note(e.getMessage());}}
 private double clamp(double x,double a,double b){return Math.max(a,Math.min(b,x));}
 private void press(double sx,double sy){Tank t=tank();if(t==null||relax)return;double x=(sx-ox)/z,y=(sy-oy)/z;if(x<0||x>t.size.w||y<0||y>t.size.h)return;if(tool.equals("Pour")||tool.equals("Scoop")){checkpoint();dragging=true;t.sculpt(x,tool.equals("Pour")?8:-8);return;}if(pending!=null){String p=t.canAdd(pending,catalog);if(!p.isEmpty()){note(p);return;}checkpoint();boolean ground=!pending.animal()||pending.movement().equals("BOTTOM_DWELLING")||pending.movement().equals("STATIONARY");selected=new ObjectInTank(pending.id(),x,y,activeLayer,ground);t.objects.add(selected);syncSelection();note("Placed "+pending.name());pending=null;tool="Select";return;}selected=null;for(int l=2;l>=0&&selected==null;l--)for(int i=t.objects.size()-1;i>=0;i--){var o=t.objects.get(i);if(o.layer.ordinal()!=l)continue;Item item=catalog.items.get(o.id);double w=drawW(o,item),h=drawH(o,item),yy=cy(t,o,item);double angle=Math.toRadians(-o.rotation),dx=x-o.x,dy=y-yy;double lx=dx*Math.cos(angle)-dy*Math.sin(angle),ly=dx*Math.sin(angle)+dy*Math.cos(angle);if(Math.abs(lx)<=w/2&&Math.abs(ly)<=h/2){selected=o;break;}}if(selected!=null){checkpoint();dragging=true;dragX=x-selected.x;dragY=y-selected.y;note(catalog.items.get(selected.id).name()+" · Health "+(int)selected.health);}syncSelection();}
 private void drag(double sx,double sy){if(!dragging||tank()==null||relax)return;Tank t=tank();double x=clamp((sx-ox)/z,0,t.size.w),y=clamp((sy-oy)/z,0,t.size.h);if(tool.equals("Pour")||tool.equals("Scoop")){t.sculpt(x,tool.equals("Pour")?3:-3);return;}if(selected!=null){selected.x=clamp(x-dragX,0,t.size.w);selected.y=clamp(y-dragY,0,t.size.h);}}
 private double depth(ObjectInTank o){return switch(o.layer){case BACK->.80;case MIDDLE->1;case FRONT->1.10;};}private double drawW(ObjectInTank o,Item i){return i.w()*o.scale*depth(o);}private double drawH(ObjectInTank o,Item i){return i.h()*o.scale*depth(o);}private double cy(Tank t,ObjectInTank o,Item i){return o.grounded?t.ground(o.x,o.layer)-drawH(o,i)/2:o.y;}
 private void render(){if(room){renderRoom();return;}GraphicsContext g=canvas.getGraphicsContext2D();double cw=canvas.getWidth(),ch=canvas.getHeight();g.setFill(Color.web("#d0ded7"));g.fillRect(0,0,cw,ch);Tank t=tank();if(t==null){g.setFill(Color.web("#526b60"));g.fillText("Select New / reset tank to create Tank "+(slot+1),Math.max(10,cw/2-140),ch/2);counts.setText("");return;}z=Math.max(.1,Math.min((cw-40)/t.size.w,(ch-45)/t.size.h)); // preserve true relative sizes when room permits
 z=Math.min(z,1.0);ox=(cw-t.size.w*z)/2;oy=(ch-t.size.h*z)/2;g.save();g.translate(ox,oy);g.scale(z,z);g.setImageSmoothing(false);g.beginPath();g.rect(0,0,t.size.w,t.size.h);g.clip();g.setFill(new javafx.scene.paint.LinearGradient(0,0,0,1,true,javafx.scene.paint.CycleMethod.NO_CYCLE,new javafx.scene.paint.Stop(0,Color.web(t.water==Water.FRESHWATER?"#b9ded3":"#a1d9ed")),new javafx.scene.paint.Stop(1,Color.web(t.water==Water.FRESHWATER?"#719b89":"#417b99"))));g.fillRect(0,0,t.size.w,t.size.h);g.setFill(Color.color(1,1,.88,.10));for(int i=0;i<3;i++){double x=t.size.w*(.12+i*.32);g.fillPolygon(new double[]{x,x+40,x+160,x+90},new double[]{0,0,t.size.h,t.size.h},4);}drawSand(g,t);for(Layer l:Layer.values())for(var o:t.objects)if(o.layer==l)drawObject(g,t,o);if(pending!=null&&mouseX>=ox&&mouseX<=ox+t.size.w*z&&mouseY>=oy&&mouseY<=oy+t.size.h*z){ObjectInTank ghost=new ObjectInTank(pending.id(),(mouseX-ox)/z,(mouseY-oy)/z,activeLayer,!pending.animal()||pending.movement().equals("BOTTOM_DWELLING")||pending.movement().equals("STATIONARY"));ghost.flip=false;g.save();g.setGlobalAlpha(.65);drawObject(g,t,ghost);g.restore();}g.setStroke(Color.color(.9,1,1,.35));for(int i=0;i<16;i++){double x=(i*83+24)%t.size.w,y=t.size.h-(clock*(12+i%4)+i*47)%t.size.h;g.strokeOval(x,y,3+i%5,3+i%5);}g.setStroke(Color.color(1,1,1,.45));g.setLineWidth(3);g.strokeLine(8,12,t.size.w-8,12);g.restore();g.setStroke(Color.web("#536d68"));g.setLineWidth(5);g.strokeRect(ox,oy,t.size.w*z,t.size.h*z);counts.setText("Fish space "+t.used(catalog,Kind.FISH)+"/"+t.size.fish+"   Creature "+t.used(catalog,Kind.CREATURE)+"/"+t.size.creature+"\nDecor "+(t.used(catalog,Kind.PLANT)+t.used(catalog,Kind.DECOR))+"/"+t.size.decor);}
 private void showRoom(){room=true;relax=false;stopPlayer();selected=null;pending=null;dragging=false;tool="Select";top.getChildren().setAll(roomTop);sideScroll.setVisible(false);sideScroll.setManaged(false);tray.setVisible(false);tray.setManaged(false);root.requestFocus();}
 private void openTank(int i){if(creatingTank)return;slot=i;stopPlayer();selected=null;pending=null;tool="Select";if(tank()==null){newTank();return;}enterEditor();}
 private void enterEditor(){room=false;relax=false;top.getChildren().setAll(editorTop);sideScroll.setVisible(true);sideScroll.setManaged(true);tray.setVisible(true);tray.setManaged(true);sync();filter();note("Click a catalog card, move your mouse, then click inside the tank to place it.");root.requestFocus();}
 private double tableX(int i){return 225+375*i;}
 private double roomScale(){return Math.max(.01,Math.min(canvas.getWidth()/1200,canvas.getHeight()/650));}
 private void roomClick(double sx,double sy){double r=roomScale(),x=(sx-(canvas.getWidth()-1200*r)/2)/r,y=(sy-(canvas.getHeight()-650*r)/2)/r;for(int i=0;i<3;i++)if(Math.abs(x-tableX(i))<=160&&y>=95&&y<=475){openTank(i);return;}}
 private boolean down(javafx.scene.input.KeyCode a,javafx.scene.input.KeyCode b){return keys.contains(a)||keys.contains(b);}
 private void stopPlayer(){keys.clear();velocityX=velocityY=0;walking=running=false;}
 private void walk(double dt){
  double dx=(down(javafx.scene.input.KeyCode.D,javafx.scene.input.KeyCode.RIGHT)?1:0)-(down(javafx.scene.input.KeyCode.A,javafx.scene.input.KeyCode.LEFT)?1:0);
  double dy=(down(javafx.scene.input.KeyCode.S,javafx.scene.input.KeyCode.DOWN)?1:0)-(down(javafx.scene.input.KeyCode.W,javafx.scene.input.KeyCode.UP)?1:0);
  double m=Math.hypot(dx,dy);boolean sprint=keys.contains(javafx.scene.input.KeyCode.SHIFT);
  if(m>0){dx/=m;dy/=m;facing=Math.floorMod((int)Math.round(Math.atan2(dy,dx)/(Math.PI/4)),8);}
  double speed=sprint?RUN_SPEED:WALK_SPEED;
  double tx=dx*speed,ty=dy*speed;
  double vx=tx-velocityX,vy=ty-velocityY,delta=Math.hypot(vx,vy);
  double step=(m>0?ACCEL:BRAKE)*dt;
  if(delta<=step){velocityX=tx;velocityY=ty;}else{velocityX+=vx/delta*step;velocityY+=vy/delta*step;}
  double oldX=playerX,oldY=playerY;
  playerX=clamp(playerX+velocityX*dt,40,1160);playerY=clamp(playerY+velocityY*dt,470,610);
  if(playerX==40||playerX==1160)velocityX=0;if(playerY==470||playerY==610)velocityY=0;
  walking=dt>0&&Math.hypot(playerX-oldX,playerY-oldY)/dt>8;
  running=walking&&Math.hypot(velocityX,velocityY)>WALK_SPEED+20;
 }
 private Avatar findAvatar(String action,int direction){
  String base="assets/aquarium/room/";
  int mirror=Math.floorMod(4-direction,8);
  Image img=sprites.get(base+action+"_"+DIRECTIONS[direction]+".gif");
  if(img!=null)return new Avatar(img,false);
  img=sprites.get(base+action+"_"+DIRECTIONS[direction]+".png");
  if(img!=null)return new Avatar(img,false);
  if(mirror!=direction){
   img=sprites.get(base+action+"_"+DIRECTIONS[mirror]+".gif");if(img!=null)return new Avatar(img,true);
   img=sprites.get(base+action+"_"+DIRECTIONS[mirror]+".png");if(img!=null)return new Avatar(img,true);
  }
  return null;
 }
 private Avatar roomAvatar(){
  String action=running?"run":walking?"walk":"idle";
  Avatar a=findAvatar(action,facing);if(a!=null)return a;
  if(running){a=findAvatar("walk",facing);if(a!=null)return a;}
  String base="assets/aquarium/room/";
  boolean flip=facing==3||facing==4||facing==5;
  Image img=sprites.get(base+action+".gif");if(img==null&&running)img=sprites.get(base+"walk.gif");
  if(img!=null)return new Avatar(img,flip);
  a=findAvatar("idle",facing);if(a!=null)return a;
  img=sprites.get(base+"standing.png");return new Avatar(img,flip);
 }
 private void renderRoom(){GraphicsContext g=canvas.getGraphicsContext2D();double r=roomScale();g.setFill(Color.web("#ddd5bd"));g.fillRect(0,0,canvas.getWidth(),canvas.getHeight());g.save();g.translate((canvas.getWidth()-1200*r)/2,(canvas.getHeight()-650*r)/2);g.scale(r,r);g.setImageSmoothing(false);
 g.setFill(Color.web("#e7dfca"));g.fillRect(0,0,1200,430);g.setFill(Color.web("#bba482"));g.fillRect(0,430,1200,220);g.setStroke(Color.web("#ae9475"));for(int y=450;y<650;y+=35)g.strokeLine(0,y,1200,y);for(int x=0;x<1200;x+=100)g.strokeLine(x,430,x,650);
 Image bg=sprites.get("assets/aquarium/room/room.png");if(bg!=null)g.drawImage(bg,0,0,1200,650);
 g.setFill(Color.web("#526b60"));g.setFont(javafx.scene.text.Font.font(24));g.fillText("Aquarium Room",35,45);g.setFont(javafx.scene.text.Font.font(14));g.fillText("WASD / arrows: walk   |   SHIFT: run   |   Click a table or E nearby",35,70);
 for(int i=0;i<3;i++){double x=tableX(i);Tank t=tanks[i];g.setFill(Color.web("#8a674c"));g.fillRect(x-152,370,304,18);g.fillRect(x-137,388,18,72);g.fillRect(x+119,388,18,72);g.setFill(Color.web("#b18a64"));g.fillRect(x-152,368,304,9);if(t==null){g.setStroke(Color.web("#9d947d"));g.setLineDashes(6,5);g.strokeRect(x-120,188,240,178);g.setLineDashes();g.setFill(Color.web("#6d796a"));g.fillText("+ Create aquarium",x-65,270);}else{double z=Math.min(290.0/960,210.0/540);double w=t.size.w*z,h=t.size.h*z;g.save();g.translate(x-w/2,367-h);g.scale(z,z);g.beginPath();g.rect(0,0,t.size.w,t.size.h);g.clip();g.setFill(Color.web(t.water==Water.FRESHWATER?"#a0c8b9":"#83bcd2"));g.fillRect(0,0,t.size.w,t.size.h);drawSand(g,t);for(Layer l:Layer.values())for(var o:t.objects)if(o.layer==l)drawObject(g,t,o);g.restore();g.setStroke(Color.web("#526b68"));g.setLineWidth(3);g.strokeRect(x-w/2,367-h,w,h);g.setLineWidth(1);g.setStroke(Color.color(1,1,1,.6));g.strokeLine(x-w/2+4,367-h+7,x+w/2-4,367-h+7);}
 g.setFill(Color.web("#514d40"));g.fillText("Tank "+(i+1)+(t==null?"  ·  Empty":"  ·  "+t.size+" / "+t.water),x-105,490);}
 Avatar pose=roomAvatar();Image avatar=pose.image();g.save();g.translate(Math.round(playerX),Math.round(playerY));if(pose.flip())g.scale(-1,1);if(avatar!=null){double f = AVATAR_SIZE / BASE_SPRITE_SIZE;double footOffset = (avatar.getHeight() - BASE_SPRITE_SIZE) / 2.0 * f;g.drawImage(avatar,-avatar.getWidth()*f/2,-avatar.getHeight()*f+footOffset,avatar.getWidth()*f,avatar.getHeight()*f);}else{g.setFill(Color.web("#78916a"));g.fillRect(-15,-40,30,30);g.setFill(Color.web("#e8bd95"));g.fillOval(-15,-65,30,30);g.setFill(Color.web("#c7a05f"));g.fillRect(-21,-65,42,8);g.setFill(Color.web("#735b45"));double step=walking?Math.sin(clock*(running?22:13))*5:0;g.fillRect(-13,-13+step,10,13);g.fillRect(3,-13-step,10,13);}g.restore();g.restore();}
  private void drawSand(GraphicsContext g,Tank t){Color col=Color.web(switch(t.substrate){case NATURAL_SAND->"#c9b58c";case WHITE_SAND,CORAL_SAND->"#e5dfc9";case AQUASOIL->"#78614d";case BLACK_GRAVEL->"#58625e";case RIVER_GRAVEL->"#9d9787";});double w=t.size.w/48.0;for(int j=0;j<48;j++){double h=t.sand[j];g.setFill(col);g.fillRect(j*w,t.size.h-h,w+.5,h);g.setFill(Color.color(.25,.22,.16,.17));for(int k=0;k<5;k++){double yy=3+(j*7+k*13)%Math.max(1,h);if(yy<h)g.fillRect(j*w+(k*7)%w,t.size.h-yy,3,2);}}}
 private void drawObject(GraphicsContext g,Tank t,ObjectInTank o){Item i=catalog.items.get(o.id);if(i==null)return;double w=drawW(o,i),h=drawH(o,i),y=cy(t,o,i);g.save();g.translate(o.x,y);g.rotate(o.rotation);if(o.flip)g.scale(-1,1);if(o.health<100){ColorAdjust fx=new ColorAdjust();fx.setSaturation(-(100-o.health)/100);fx.setBrightness(-.25*(100-o.health)/100);g.setEffect(fx);}Image img=sprites.get(i.path());if(img!=null){double s=Math.min(w/img.getWidth(),h/img.getHeight());double iw=img.getWidth()*s,ih=img.getHeight()*s;g.drawImage(img,-iw/2,o.grounded?h/2-ih:-ih/2,iw,ih);}else fallback(g,i,w,h,o);g.setEffect(null);if(selected==o&&!relax){g.setStroke(Color.web("#fff6cc"));g.setLineWidth(1.5);g.setLineDashes(5,3);g.strokeRect(-w/2,-h/2,w,h);g.setLineDashes();}g.restore();if(o.health<100&&!relax){g.setFill(Color.web("#883f37"));g.fillText(o.health==0?"Dead":(int)o.health+"%",o.x-15,y-h/2-4);}}
 private void fallback(GraphicsContext g,Item i,double w,double h,ObjectInTank o){if(i.kind()==Kind.PLANT){g.setFill(Color.web(o.health==0?"#8e7961":i.water()==Water.SALTWATER?"#b77d94":"#527f58"));for(int k=0;k<7;k++){double x=(k-3)*w/8;g.fillPolygon(new double[]{-w*.05,x-w*.08,x,x+w*.08,w*.05},new double[]{h/2,-h*.1,-h/2+(k%3)*h*.13,-h*.1,h/2},5);}}else if(i.kind()==Kind.DECOR){g.setFill(Color.web("#7b8a83"));g.fillPolygon(new double[]{-w/2,-w*.4,-w*.12,w*.25,w/2,w*.4},new double[]{h/2,-h*.1,-h/2,-h*.35,0,h/2},6);g.setFill(Color.web("#aab5a6"));g.fillPolygon(new double[]{-w*.4,-w*.12,w*.25,0},new double[]{-h*.1,-h/2,-h*.35,0},4);}else {g.setFill(Color.hsb(Math.floorMod(i.name().hashCode(),360),.43,.9));g.fillOval(-w*.32,-h*.22,w*.72,h*.44);g.fillPolygon(new double[]{-w*.22,-w*.5,-w*.5},new double[]{0,-h*.24,h*.24},3);g.setFill(Color.web("#263d40"));g.fillOval(w*.21,-h*.09,Math.max(2,w*.06),Math.max(2,w*.06));}}
 public static void main(String[] args){launch(args);}
}
