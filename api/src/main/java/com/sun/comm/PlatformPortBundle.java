package com.sun.comm;

public class PlatformPortBundle extends PathBundle {
   public PlatformPortBundle() {
      String portName = null;
      String portPath = null;

      int i;
      for(i = 0; i < 1024; ++i) {
         portName = "serpath" + i;
         if ((portPath = CommProperties.getProperty(portName)) == null) {
            break;
         }

         super.add(portPath, 1);
      }

      for(i = 0; i < 1024; ++i) {
         portName = "parpath" + i;
         if ((portPath = CommProperties.getProperty(portName)) == null) {
            break;
         }

         super.add(portPath, 2);
      }

   }
}
