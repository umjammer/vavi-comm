package com.sun.comm;

public class SunrayInfo {
   public static native String getSessionTerminalId();

   public static native String getSessionDevRoot();

   public static native String getDTUdevRoot(String var0);

   public static native boolean isDTUonline(String var0);

   public static native boolean isSessionActive();
}
