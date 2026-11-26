package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsLiteral {
   private final String sourceText;
   private int cursorIndex;

   private JsLiteral(String source, int cursorPosition) {
      this.sourceText = source;
      this.cursorIndex = cursorPosition;
   }

   public static Object after(String source, String marker) {
      int markerIndex = source.indexOf(marker);
      return markerIndex < 0 ? null : new JsLiteral(source, markerIndex + marker.length()).value();
   }

   private Object value() {
      this.ws();
      if (this.cursorIndex >= this.sourceText.length()) {
         return null;
      } else {
         char nextCharacter = this.sourceText.charAt(this.cursorIndex);
         if (nextCharacter == '{') {
            return this.object();
         } else if (nextCharacter == '[') {
            return this.array();
         } else if (nextCharacter == '"' || nextCharacter == '\'' || nextCharacter == '`') {
            return this.string();
         } else if (nextCharacter == '-' || nextCharacter == '.' || Character.isDigit(nextCharacter)) {
            return this.number();
         } else if (this.sourceText.startsWith("true", this.cursorIndex)) {
            this.cursorIndex += 4;
            return Boolean.TRUE;
         } else if (this.sourceText.startsWith("false", this.cursorIndex)) {
            this.cursorIndex += 5;
            return Boolean.FALSE;
         } else if (this.sourceText.startsWith("null", this.cursorIndex)) {
            this.cursorIndex += 4;
            return null;
         } else if (this.sourceText.startsWith("undefined", this.cursorIndex)) {
            this.cursorIndex += 9;
            return null;
         } else {
            this.skipExpression();
            return null;
         }
      }
   }

   private Map<String, Object> object() {
      LinkedHashMap<String, Object> objectValues = new LinkedHashMap<>();
      this.cursorIndex++;

      while (true) {
         this.ws();
         if (this.cursorIndex >= this.sourceText.length()) {
            return objectValues;
         }

         char nextCharacter = this.sourceText.charAt(this.cursorIndex);
         if (nextCharacter == '}') {
            this.cursorIndex++;
            return objectValues;
         }

         if (nextCharacter == ',') {
            this.cursorIndex++;
         } else {
            String key;
            if (nextCharacter != '"' && nextCharacter != '\'' && nextCharacter != '`') {
               int keyStart = this.cursorIndex;

               while (
                  this.cursorIndex < this.sourceText.length()
                     && (Character.isLetterOrDigit(this.sourceText.charAt(this.cursorIndex)) || this.sourceText.charAt(this.cursorIndex) == '_' || this.sourceText.charAt(this.cursorIndex) == '$')
               ) {
                  this.cursorIndex++;
               }

               key = this.sourceText.substring(keyStart, this.cursorIndex);
               if (key.isEmpty()) {
                  this.cursorIndex++;
                  continue;
               }
            } else {
               key = this.string();
            }

            this.ws();
            if (this.cursorIndex < this.sourceText.length() && this.sourceText.charAt(this.cursorIndex) == ':') {
               this.cursorIndex++;
            }

            objectValues.put(key, this.value());
         }
      }
   }

   private List<Object> array() {
      ArrayList<Object> arrayValues = new ArrayList<>();
      this.cursorIndex++;

      while (true) {
         this.ws();
         if (this.cursorIndex >= this.sourceText.length()) {
            return arrayValues;
         }

         char nextCharacter = this.sourceText.charAt(this.cursorIndex);
         if (nextCharacter == ']') {
            this.cursorIndex++;
            return arrayValues;
         }

         if (nextCharacter == ',') {
            this.cursorIndex++;
         } else {
            arrayValues.add(this.value());
         }
      }
   }

   private String string() {
      char quoteCharacter = this.sourceText.charAt(this.cursorIndex++);
      StringBuilder decodedString = new StringBuilder();

      while (this.cursorIndex < this.sourceText.length()) {
         char currentCharacter = this.sourceText.charAt(this.cursorIndex++);
         if (currentCharacter == quoteCharacter) {
            break;
         }

         if (currentCharacter == '\\' && this.cursorIndex < this.sourceText.length()) {
            char escapedCharacter = this.sourceText.charAt(this.cursorIndex++);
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
                  if (this.cursorIndex + 4 <= this.sourceText.length()) {
                     try {
                        decodedString.append((char)Integer.parseInt(this.sourceText.substring(this.cursorIndex, this.cursorIndex + 4), 16));
                     } catch (NumberFormatException invalidUnicodeEscape) {
                     }

                     this.cursorIndex += 4;
                  }
            }
         } else {
            decodedString.append(currentCharacter);
         }
      }

      return decodedString.toString();
   }

   private Double number() {
      int numberStart = this.cursorIndex;

      while (this.cursorIndex < this.sourceText.length() && "+-.0123456789eExX".indexOf(this.sourceText.charAt(this.cursorIndex)) >= 0) {
         this.cursorIndex++;
      }

      try {
         return Double.parseDouble(this.sourceText.substring(numberStart, this.cursorIndex));
      } catch (NumberFormatException invalidNumber) {
         return 0.0;
      }
   }

   private void ws() {
      while (this.cursorIndex < this.sourceText.length()) {
         char nextCharacter = this.sourceText.charAt(this.cursorIndex);
         if (Character.isWhitespace(nextCharacter)) {
            this.cursorIndex++;
         } else if (nextCharacter == '/' && this.cursorIndex + 1 < this.sourceText.length() && this.sourceText.charAt(this.cursorIndex + 1) == '/') {
            while (this.cursorIndex < this.sourceText.length() && this.sourceText.charAt(this.cursorIndex) != '\n') {
               this.cursorIndex++;
            }
         } else {
            if (nextCharacter == '/' && this.cursorIndex + 1 < this.sourceText.length() && this.sourceText.charAt(this.cursorIndex + 1) == '*') {
               int commentEnd = this.sourceText.indexOf("*/", this.cursorIndex + 2);
               this.cursorIndex = commentEnd < 0 ? this.sourceText.length() : commentEnd + 2;
               continue;
            }
            break;
         }
      }
   }

   private void skipExpression() {
      int nestingDepth = 0;

      while (this.cursorIndex < this.sourceText.length()) {
         char nextCharacter = this.sourceText.charAt(this.cursorIndex);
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

            this.cursorIndex++;
         } else {
            this.string();
         }
      }
   }
}
