package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsLiteral {
   private final String s;
   private int i;

   private JsLiteral(String source, int cursorPosition) {
      this.s = source;
      this.i = cursorPosition;
   }

   public static Object after(String source, String marker) {
      int markerIndex = source.indexOf(marker);
      return markerIndex < 0 ? null : new JsLiteral(source, markerIndex + marker.length()).value();
   }

   private Object value() {
      this.ws();
      if (this.i >= this.s.length()) {
         return null;
      } else {
         char nextCharacter = this.s.charAt(this.i);
         if (nextCharacter == '{') {
            return this.object();
         } else if (nextCharacter == '[') {
            return this.array();
         } else if (nextCharacter == '"' || nextCharacter == '\'' || nextCharacter == '`') {
            return this.string();
         } else if (nextCharacter == '-' || nextCharacter == '.' || Character.isDigit(nextCharacter)) {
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
      LinkedHashMap objectValues = new LinkedHashMap();
      this.i++;

      while (true) {
         this.ws();
         if (this.i >= this.s.length()) {
            return objectValues;
         }

         char nextCharacter = this.s.charAt(this.i);
         if (nextCharacter == '}') {
            this.i++;
            return objectValues;
         }

         if (nextCharacter == ',') {
            this.i++;
         } else {
            String key;
            if (nextCharacter != '"' && nextCharacter != '\'' && nextCharacter != '`') {
               int keyStart = this.i;

               while (
                  this.i < this.s.length()
                     && (Character.isLetterOrDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '_' || this.s.charAt(this.i) == '$')
               ) {
                  this.i++;
               }

               key = this.s.substring(keyStart, this.i);
               if (key.isEmpty()) {
                  this.i++;
                  continue;
               }
            } else {
               key = this.string();
            }

            this.ws();
            if (this.i < this.s.length() && this.s.charAt(this.i) == ':') {
               this.i++;
            }

            objectValues.put(key, this.value());
         }
      }
   }

   private List<Object> array() {
      ArrayList arrayValues = new ArrayList();
      this.i++;

      while (true) {
         this.ws();
         if (this.i >= this.s.length()) {
            return arrayValues;
         }

         char nextCharacter = this.s.charAt(this.i);
         if (nextCharacter == ']') {
            this.i++;
            return arrayValues;
         }

         if (nextCharacter == ',') {
            this.i++;
         } else {
            arrayValues.add(this.value());
         }
      }
   }

   private String string() {
      char quoteCharacter = this.s.charAt(this.i++);
      StringBuilder decodedString = new StringBuilder();

      while (this.i < this.s.length()) {
         char currentCharacter = this.s.charAt(this.i++);
         if (currentCharacter == quoteCharacter) {
            break;
         }

         if (currentCharacter == '\\' && this.i < this.s.length()) {
            char escapedCharacter = this.s.charAt(this.i++);
            switch (escapedCharacter) {
               case 'n':
                  decodedString.append('\n');
                  break;
               case 'o':
               case 'p':
               case 'q':
               case 's':
               default:
                  decodedString.append(escapedCharacter);
                  break;
               case 'r':
                  decodedString.append('\r');
                  break;
               case 't':
                  decodedString.append('\t');
                  break;
               case 'u':
                  if (this.i + 4 <= this.s.length()) {
                     try {
                        decodedString.append((char)Integer.parseInt(this.s.substring(this.i, this.i + 4), 16));
                     } catch (NumberFormatException invalidUnicodeEscape) {
                     }

                     this.i += 4;
                  }
            }
         } else {
            decodedString.append(currentCharacter);
         }
      }

      return decodedString.toString();
   }

   private Double number() {
      int numberStart = this.i;

      while (this.i < this.s.length() && "+-.0123456789eExX".indexOf(this.s.charAt(this.i)) >= 0) {
         this.i++;
      }

      try {
         return Double.parseDouble(this.s.substring(numberStart, this.i));
      } catch (NumberFormatException invalidNumber) {
         return 0.0;
      }
   }

   private void ws() {
      while (this.i < this.s.length()) {
         char nextCharacter = this.s.charAt(this.i);
         if (Character.isWhitespace(nextCharacter)) {
            this.i++;
         } else if (nextCharacter == '/' && this.i + 1 < this.s.length() && this.s.charAt(this.i + 1) == '/') {
            while (this.i < this.s.length() && this.s.charAt(this.i) != '\n') {
               this.i++;
            }
         } else {
            if (nextCharacter == '/' && this.i + 1 < this.s.length() && this.s.charAt(this.i + 1) == '*') {
               int commentEnd = this.s.indexOf("*/", this.i + 2);
               this.i = commentEnd < 0 ? this.s.length() : commentEnd + 2;
               continue;
            }
            break;
         }
      }
   }

   private void skipExpression() {
      int nestingDepth = 0;

      while (this.i < this.s.length()) {
         char nextCharacter = this.s.charAt(this.i);
         if (nextCharacter != '"' && nextCharacter != '\'' && nextCharacter != '`') {
            if (nextCharacter == '(' || nextCharacter == '[' || nextCharacter == '{') {
               nestingDepth++;
            } else if (nextCharacter != ')' && nextCharacter != ']' && nextCharacter != '}') {
               if (nextCharacter == ',' && nestingDepth == 0) {
                  return;
               }
            } else {
               if (nestingDepth == 0) {
                  return;
               }

               nestingDepth--;
            }

            this.i++;
         } else {
            this.string();
         }
      }
   }
}
