package com.devaxo.templeoftheaxolotl.client;
import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
public final class FirstPersonModelMode {
 private static final Path CONFIG=Path.of("config","tota-first-person.properties");
 private static boolean enabled=read();
 private static boolean read(){Properties p=new Properties();try(var in=Files.newInputStream(CONFIG)){p.load(in);}catch(IOException ignored){return true;}return Boolean.parseBoolean(p.getProperty("enabled","true"));}
 public static boolean enabled(){return enabled;}
 public static void set(boolean value){enabled=value;var p=new Properties();p.setProperty("enabled",Boolean.toString(value));try{Files.createDirectories(CONFIG.getParent());try(var out=Files.newOutputStream(CONFIG)){p.store(out,"Temple first-person body");}}catch(IOException ignored){}}
}
