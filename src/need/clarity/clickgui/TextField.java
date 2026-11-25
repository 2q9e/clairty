package need.clarity.clickgui;

public final class TextField {
   public String text = "";
   public int caret = 0;
   public boolean allSelected = false;
   public final int maxLen;

   public TextField(int maxLength) {
      this.maxLen = maxLength;
   }

   public void set(String value) {
      this.text = value == null ? "" : value;
      this.caret = this.text.length();
      this.allSelected = false;
   }

   public void type(String input) {
      if (input != null && !input.isEmpty()) {
         if (this.allSelected) {
            this.text = "";
            this.caret = 0;
            this.allSelected = false;
         }

         StringBuilder filteredInput = new StringBuilder();

         for (char character : input.toCharArray()) {
            if (character >= ' ' && character != 127) {
               filteredInput.append(character);
            }
         }

         String typedText = filteredInput.toString();
         if (this.text.length() + typedText.length() > this.maxLen) {
            typedText = typedText.substring(0, Math.max(0, this.maxLen - this.text.length()));
         }

         this.text = this.text.substring(0, this.caret) + typedText + this.text.substring(this.caret);
         this.caret = this.caret + typedText.length();
      }
   }

   public boolean key(int keyCode, boolean controlDown, String clipboardText) {
      switch (keyCode) {
         case 65:
            if (controlDown) {
               this.allSelected = true;
               this.caret = this.text.length();
               return true;
            }

            return false;
         case 86:
            if (controlDown && clipboardText != null) {
               this.type(clipboardText.replace("\n", " "));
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
               int deletionStart = this.caret - 1;
               if (controlDown) {
                  deletionStart = this.caret;

                  while (deletionStart > 0 && this.text.charAt(deletionStart - 1) == ' ') {
                     deletionStart--;
                  }

                  while (deletionStart > 0 && this.text.charAt(deletionStart - 1) != ' ') {
                     deletionStart--;
                  }
               }

               this.text = this.text.substring(0, deletionStart) + this.text.substring(this.caret);
               this.caret = deletionStart;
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
