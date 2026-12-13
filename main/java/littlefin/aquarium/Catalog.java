package littlefin.aquarium;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class Catalog {
 public enum Water { FRESHWATER, SALTWATER, ANY }
 public enum Kind { PLANT, DECOR, FISH, CREATURE }
 public enum Layer { BACK, MIDDLE, FRONT }
 public enum Size { SMALL(480,300,8,5,25,40), MEDIUM(720,420,16,10,50,55), LARGE(960,540,30,20,100,70);
 public final int w,h,fish,creature,decor,sand; Size(int w,int h,int f,int c,int d,int s){this.w=w;this.h=h;fish=f;creature=c;decor=d;sand=s;} }
 public record Item(String id,String name,Kind kind,Water water,int w,int h,Layer layer,String path,String movement,double speed,int space) { public boolean living(){return kind!=Kind.DECOR;} public boolean animal(){return kind==Kind.FISH||kind==Kind.CREATURE;} public boolean compatible(Water t){return water==Water.ANY||water==t;} }
 public final Map<String,Item> items=new LinkedHashMap<>();
 public Catalog(){
 plant("java_moss","Java Moss",100,50,Layer.FRONT,Water.FRESHWATER);plant("dwarf_hairgrass","Dwarf Hairgrass",64,70,Layer.FRONT,Water.FRESHWATER);plant("monte_carlo","Monte Carlo",90,40,Layer.FRONT,Water.FRESHWATER);plant("anubias_nana","Anubias Nana",110,100,Layer.MIDDLE,Water.FRESHWATER);plant("java_fern","Java Fern",130,160,Layer.MIDDLE,Water.FRESHWATER);plant("bucephalandra","Bucephalandra",95,85,Layer.MIDDLE,Water.FRESHWATER);plant("cryptocoryne","Cryptocoryne",120,130,Layer.MIDDLE,Water.FRESHWATER);plant("rotala","Rotala",100,220,Layer.BACK,Water.FRESHWATER);plant("vallisneria","Vallisneria",85,260,Layer.BACK,Water.FRESHWATER);plant("amazon_sword","Amazon Sword",170,230,Layer.BACK,Water.FRESHWATER);
 plant("sea_lettuce","Sea Lettuce",110,85,Layer.FRONT,Water.SALTWATER);plant("halimeda","Halimeda",100,130,Layer.MIDDLE,Water.SALTWATER);plant("caulerpa","Caulerpa",100,170,Layer.MIDDLE,Water.SALTWATER);plant("star_polyps","Green Star Polyps",110,65,Layer.FRONT,Water.SALTWATER);plant("mushroom_coral","Mushroom Coral",95,70,Layer.FRONT,Water.SALTWATER);plant("zoanthid","Zoanthid",120,85,Layer.FRONT,Water.SALTWATER);plant("acropora","Acropora",170,210,Layer.BACK,Water.SALTWATER);plant("sea_fan","Sea Fan",160,230,Layer.BACK,Water.SALTWATER);
 decor("seiryu_stone","Seiryu Stone",160,140);decor("dragon_stone","Dragon Stone",150,180);decor("river_pebbles","River Pebbles",100,55);decor("driftwood","Driftwood",240,200);decor("lava_rock","Lava Rock",130,110);decor("reef_rock","Reef Rock",220,170);decor("ceramic_cave","Ceramic Cave",140,100);decor("seashell","Seashell",55,40);decor("treasure_chest","Treasure Chest",110,85);
 try(var in=Catalog.class.getResourceAsStream("/species.csv")){if(in==null)throw new IOException("Missing species.csv");try(var r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){r.readLine();for(String line;(line=r.readLine())!=null;){String[] a=line.split(",",-1);int w=Math.max(26,(int)(Double.parseDouble(a[7])*.85));Kind k=a[2].equals("fish")?Kind.FISH:Kind.CREATURE;String id=a[3];items.put(id,new Item(id,a[0],k,a[1].equals("SEA")?Water.SALTWATER:Water.FRESHWATER,w,w,Layer.MIDDLE,a[3],a[5],Double.parseDouble(a[8])*.55,Math.max(1,(int)Math.ceil(w/65.0))));}}}catch(IOException e){throw new UncheckedIOException(e);}}
 private void plant(String id,String n,int w,int h,Layer l,Water t){items.put(id,new Item(id,n,Kind.PLANT,t,w,h,l,"assets/aquarium/plants/"+id+".png","STATIONARY",0,0));}
 private void decor(String id,String n,int w,int h){items.put(id,new Item(id,n,Kind.DECOR,Water.ANY,w,h,Layer.MIDDLE,"assets/aquarium/decor/"+id+".png","STATIONARY",0,0));}
}
