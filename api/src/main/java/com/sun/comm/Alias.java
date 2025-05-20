package com.sun.comm;

class Alias {
   private String unitNbr = "";
   private String basename = "";
   private String original;

   public Alias(String name) {
      this.original = name;
      int p = -1;

      for(int i = name.length() - 1; i >= 0; --i) {
         if (name.charAt(i) >= '0' && name.charAt(i) <= '9') {
            p = i;
         }
      }

      if (p != -1) {
         this.basename = name.substring(0, p);
         this.unitNbr = name.substring(p);
      } else {
         this.basename = name;
      }

   }

   public String getOriginal() {
      return this.original;
   }

   public String getBasename() {
      return this.basename;
   }

   public boolean matchesWildcard(String name) {
      return name.equals(this.basename);
   }

   public int getUnitNbr() {
      return Integer.parseInt(this.unitNbr);
   }

   public String appendAliasUnitNbr(String wild) {
      return wild + this.unitNbr;
   }
}
