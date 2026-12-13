package littlefin.aquarium;
import java.io.*;import java.nio.file.*;
public final class Store {
 public static final Path PATH=Path.of(System.getProperty("user.home"),".littlefin","aquarium-v1.bin");
 public static byte[] snapshot(Tank[] t){try(var b=new ByteArrayOutputStream();var o=new ObjectOutputStream(b)){o.writeObject(t);o.flush();return b.toByteArray();}catch(IOException e){throw new UncheckedIOException(e);}}
 public static Tank[] restore(byte[] b){try(var in=new ObjectInputStream(new ByteArrayInputStream(b))){in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("maxdepth=20;maxrefs=20000;maxarray=20000;littlefin.aquarium.*;java.base/*;!*"));Tank[] t=(Tank[])in.readObject();if(t.length!=3)throw new IOException("Invalid tank count");return t;}catch(IOException e){throw new UncheckedIOException(e);}catch(ClassNotFoundException e){throw new IllegalStateException(e);}}
 public static void save(Tank[] t)throws IOException{Files.createDirectories(PATH.getParent());Path tmp=PATH.resolveSibling("aquarium.tmp");Files.write(tmp,snapshot(t));Files.move(tmp,PATH,StandardCopyOption.REPLACE_EXISTING);}
 public static Tank[] load()throws IOException{return Files.exists(PATH)?restore(Files.readAllBytes(PATH)):new Tank[3];}
}
