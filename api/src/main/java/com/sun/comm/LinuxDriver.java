package com.sun.comm;

import java.io.IOException;
import javax.comm.CommDriver;
import javax.comm.CommPort;

public class LinuxDriver implements CommDriver {
   private static boolean debug = false;
   private boolean driverInitialized = false;

   public void initialize() {
      if (!this.driverInitialized) {
         try {
            System.loadLibrary("LinuxSerialParallel");
         } catch (SecurityException var2) {
            System.err.println("Security Exception LinuxSerialParallel: " + var2);
         } catch (UnsatisfiedLinkError var3) {
            System.err.println("Error loading LinuxSerialParallel: " + var3);
         }

         this.driverInitialized = true;
      }

   }

   public CommPort getCommPort(String portName, int portType) {
      CommPort port = null;

      try {
         switch (portType) {
            case 1:
               port = new LinuxSerial(portName);
               break;
            case 2:
               port = new LinuxParallel(portName);
         }

         return (CommPort)port;
      } catch (IOException var5) {
         System.err.println("\n");
         throw new RuntimeException("\n" + var5.getMessage());
      }
   }
}
