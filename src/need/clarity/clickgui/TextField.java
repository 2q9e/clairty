package need.clarity.clickgui;

public final class TextField {
   public String text = "";
   public int caret = 0;
   public boolean allSelected = false;
   public final int maxLen;

   public TextField(int var1) {
      this.maxLen = var1;
   }

   public void set(String var1) {
      this.text = var1 == null ? "" : var1;
      this.caret = this.text.length();
      this.allSelected = false;
   }

   public void type(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         if (this.allSelected) {
            this.text = "";
            this.caret = 0;
            this.allSelected = false;
         }

         StringBuilder var2 = new StringBuilder();

         for (char var6 : var1.toCharArray()) {
            if (var6 >= ' ' && var6 != 127) {
               var2.append(var6);
            }
         }

         String var7 = var2.toString();
         if (this.text.length() + var7.length() > this.maxLen) {
            var7 = var7.substring(0, Math.max(0, this.maxLen - this.text.length()));
         }

         this.text = this.text.substring(0, this.caret) + var7 + this.text.substring(this.caret);
         this.caret = this.caret + var7.length();
      }
   }

   public boolean key(int var1, boolean var2, String var3) {
      switch (var1) {
         case 65:
            if (var2) {
               this.allSelected = true;
               this.caret = this.text.length();
               return true;
            }

            return false;
         case 86:
            if (var2 && var3 != null) {
               this.type(var3.replace("\n", " "));
               return true;
            }

            return false;
         case 259:
            if (this.allSelected) {
               this.text = "";
               this.caret = 0;
               this.allSelected = false;
               return true;
            } else if (this.caret == 0) {
               return true;
            } else {
               int var4 = this.caret - 1;
               if (var2) {
                  var4 = this.caret;

                  while (var4 > 0 && this.text.charAt(var4 - 1) == ' ') {
                     var4--;
                  }

                  while (var4 > 0 && this.text.charAt(var4 - 1) != ' ') {
                     var4--;
                  }
               }

               this.text = this.text.substring(0, var4) + this.text.substring(this.caret);
               this.caret = var4;
               return true;
            }
         case 261:
            if (this.allSelected) {
               this.text = "";
               this.caret = 0;
               this.allSelected = false;
               return true;
            }

            if (this.caret < this.text.length()) {
               this.text = this.text.substring(0, this.caret) + this.text.substring(this.caret + 1);
            }

            return true;
         case 262:
            this.caret = Math.min(this.text.length(), this.caret + 1);
            this.allSelected = false;
            return true;
         case 263:
            this.caret = Math.max(0, this.caret - 1);
            this.allSelected = false;
            return true;
         case 268:
            this.caret = 0;
            this.allSelected = false;
            return true;
         case 269:
            this.caret = this.text.length();
            this.allSelected = false;
            return true;
         default:
            return false;
      }
   }
}
