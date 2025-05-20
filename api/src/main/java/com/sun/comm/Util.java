package com.sun.comm;

public class Util {
   public static void hexdump(byte[] buf, int size) {
      int bufoffset = 0;
      System.out.println("\nDumping " + size + " bytes from input buffer:\n");
      int extraLoop = 0;
      if (size % 16 != 0) {
         extraLoop = 1;
      }

      for(int i = 0; i < size / 16 + extraLoop; ++i) {
         String addr = Integer.toHexString(bufoffset);
         switch (addr.length()) {
            case 0:
               addr = "0000" + addr;
               break;
            case 1:
               addr = "000" + addr;
               break;
            case 2:
               addr = "00" + addr;
               break;
            case 3:
               addr = "0" + addr;
         }

         System.out.print(addr + ": ");

         int j;
         for(j = 0; j < 16; ++j) {
            String c = "";
            if (j >= size - i * 16) {
               c = "00";
            } else {
               c = Integer.toHexString(buf[j + bufoffset]);
            }

            if (c.length() < 2) {
               c = "0" + c;
            } else if (c.length() > 2) {
               c = c.substring(6);
            }

            System.out.print(c + " ");
            if ((j + 1) % 8 == 0) {
               System.out.print(" ");
            }
         }

         for(j = 0; j < 16; ++j) {
            if (j >= size - i * 16) {
               System.out.print('.');
            } else {
               char c = (char)buf[j + bufoffset];
               int n = buf[j + bufoffset];
               if (n < 32 || n > 127) {
                  c = '.';
               }

               System.out.print(c);
            }
         }

         System.out.println("");
         bufoffset += 16;
      }

      System.out.println("");
   }
}
