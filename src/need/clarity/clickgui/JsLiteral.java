package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsLiteral {
   private final String s;
   private int i;

   private JsLiteral(String var1, int var2) {
      this.s = var1;
      this.i = var2;
   }

   public static Object after(String var0, String var1) {
      int var2 = var0.indexOf(var1);
      return var2 < 0 ? null : new JsLiteral(var0, var2 + var1.length()).value();
   }

   private Object value() {
      this.ws();
      if (this.i >= this.s.length()) {
         return null;
      } else {
         char var1 = this.s.charAt(this.i);
         if (var1 == '{') {
            return this.object();
         } else if (var1 == '[') {
            return this.array();
         } else if (var1 == '"' || var1 == '\'' || var1 == '`') {
            return this.string();
         } else if (var1 == '-' || var1 == '.' || Character.isDigit(var1)) {
            return this.number();
         } else if (this.s.startsWith("true", this.i)) {
            this.i += 4;
            return Boolean.TRUE;
         } else if (this.s.startsWith("false", this.i)) {
            this.i += 5;
            return Boolean.FALSE;
         } else if (this.s.startsWith("null", this.i)) {
            this.i += 4;
            return null;
         } else if (this.s.startsWith("undefined", this.i)) {
            this.i += 9;
            return null;
         } else {
            this.skipExpression();
            return null;
         }
      }
   }

   private Map<String, Object> object() {
      LinkedHashMap var1 = new LinkedHashMap();
      this.i++;

      while (true) {
         this.ws();
         if (this.i >= this.s.length()) {
            return var1;
         }

         char var2 = this.s.charAt(this.i);
         if (var2 == '}') {
            this.i++;
            return var1;
         }

         if (var2 == ',') {
            this.i++;
         } else {
            String var3;
            if (var2 != '"' && var2 != '\'' && var2 != '`') {
               int var4 = this.i;

               while (
                  this.i < this.s.length()
                     && (Character.isLetterOrDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '_' || this.s.charAt(this.i) == '$')
               ) {
                  this.i++;
               }

               var3 = this.s.substring(var4, this.i);
               if (var3.isEmpty()) {
                  this.i++;
                  continue;
               }
            } else {
               var3 = this.string();
            }

            this.ws();
            if (this.i < this.s.length() && this.s.charAt(this.i) == ':') {
               this.i++;
            }

            var1.put(var3, this.value());
         }
      }
   }

   private List<Object> array() {
      ArrayList var1 = new ArrayList();
      this.i++;

      while (true) {
         this.ws();
         if (this.i >= this.s.length()) {
            return var1;
         }

         char var2 = this.s.charAt(this.i);
         if (var2 == ']') {
            this.i++;
            return var1;
         }

         if (var2 == ',') {
            this.i++;
         } else {
            var1.add(this.value());
         }
      }
   }

   private String string() {
      char var1 = this.s.charAt(this.i++);
      StringBuilder var2 = new StringBuilder();

      while (this.i < this.s.length()) {
         char var3 = this.s.charAt(this.i++);
         if (var3 == var1) {
            break;
         }

         if (var3 == '\\' && this.i < this.s.length()) {
            char var4 = this.s.charAt(this.i++);
            switch (var4) {
               case 'n':
                  var2.append('\n');
                  break;
               case 'o':
               case 'p':
               case 'q':
               case 's':
               default:
                  var2.append(var4);
                  break;
               case 'r':
                  var2.append('\r');
                  break;
               case 't':
                  var2.append('\t');
                  break;
               case 'u':
                  if (this.i + 4 <= this.s.length()) {
                     try {
                        var2.append((char)Integer.parseInt(this.s.substring(this.i, this.i + 4), 16));
                     } catch (NumberFormatException var5) {
                     }

                     this.i += 4;
                  }
            }
         } else {
            var2.append(var3);
         }
      }

      return var2.toString();
   }

   private Double number() {
      int var1 = this.i;

      while (this.i < this.s.length() && "+-.0123456789eExX".indexOf(this.s.charAt(this.i)) >= 0) {
         this.i++;
      }

      try {
         return Double.parseDouble(this.s.substring(var1, this.i));
      } catch (NumberFormatException var2) {
         return 0.0;
      }
   }

   private void ws() {
      while (this.i < this.s.length()) {
         char var1 = this.s.charAt(this.i);
         if (Character.isWhitespace(var1)) {
            this.i++;
         } else if (var1 == '/' && this.i + 1 < this.s.length() && this.s.charAt(this.i + 1) == '/') {
            while (this.i < this.s.length() && this.s.charAt(this.i) != '\n') {
               this.i++;
            }
         } else {
            if (var1 == '/' && this.i + 1 < this.s.length() && this.s.charAt(this.i + 1) == '*') {
               int var2 = this.s.indexOf("*/", this.i + 2);
               this.i = var2 < 0 ? this.s.length() : var2 + 2;
               continue;
            }
            break;
         }
      }
   }

   private void skipExpression() {
      int var1 = 0;

      while (this.i < this.s.length()) {
         char var2 = this.s.charAt(this.i);
         if (var2 != '"' && var2 != '\'' && var2 != '`') {
            if (var2 == '(' || var2 == '[' || var2 == '{') {
               var1++;
            } else if (var2 != ')' && var2 != ']' && var2 != '}') {
               if (var2 == ',' && var1 == 0) {
                  return;
               }
            } else {
               if (var1 == 0) {
                  return;
               }

               var1--;
            }

            this.i++;
         } else {
            this.string();
         }
      }
   }
}
