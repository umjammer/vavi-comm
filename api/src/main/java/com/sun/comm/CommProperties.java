package com.sun.comm;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;
import java.util.StringTokenizer;

public class CommProperties {
   private static Properties commProps = new Properties();
   private static String propFilename = null;

   public static String getProperty(String propName) {
      return commProps.getProperty(propName);
   }

   public static String getPropFilename() {
      return propFilename;
   }

   private static String findPropFile(String filename) {
      if ((new File(filename)).exists()) {
         return filename;
      } else {
         StringTokenizer st = new StringTokenizer(System.getProperty("java.class.path"), File.pathSeparator);

         File p;
         do {
            if (!st.hasMoreTokens()) {
               String defaultPath = System.getProperty("java.home") + File.separator + "lib" + File.separator + filename;
               if ((new File(defaultPath)).exists()) {
                  return defaultPath;
               }

               defaultPath = System.getProperty("java.home") + File.separator + "jre" + File.separator + "lib" + File.separator + filename;
               if ((new File(defaultPath)).exists()) {
                  return defaultPath;
               }

               return null;
            }

            p = null;
            File f = new File(st.nextToken());
            if (f.exists()) {
               if (f.isDirectory()) {
                  p = new File(f.getPath() + File.separator + filename);
               } else if (f.getParent() != null) {
                  p = new File(f.getParent() + File.separator + filename);
               }
            }
         } while(!p.exists());

         return p.getPath();
      }
   }

   static {
      try {
         if ((propFilename = findPropFile("javax.comm.properties")) != null) {
            commProps.load(new BufferedInputStream(new FileInputStream(new File(propFilename))));
         } else {
            System.err.println("javax.comm:  Can't find javax.comm.properties!");
         }
      } catch (Exception var1) {
         System.err.println("javax.comm:  Error loading javax.comm.properties!");
         System.err.println(var1.getMessage());
      }

   }
}
