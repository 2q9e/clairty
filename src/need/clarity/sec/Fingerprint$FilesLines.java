package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class Fingerprint$FilesLines {
   static long count(String filePath, String searchText) {
      long matchingLineCount = 0L;
      Iterator lineIterator = read(filePath).iterator();

      while (lineIterator.hasNext()) {
         if (((String)lineIterator.next()).contains(searchText)) {
            matchingLineCount++;
         }
      }

      return matchingLineCount;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   static List<String> read(String filePath) {
      ArrayList lines = new ArrayList();
      ArrayList resultLines = lines;

      try {
         FileReader fileReader = new FileReader(filePath);
         BufferedReader bufferedReader = new BufferedReader(fileReader);
         BufferedReader readerToClose = bufferedReader;

         try {
            while (true) {
               String lineText = readerToClose.readLine();
               if (lineText == null) {
                  break;
               }

               resultLines.add(lineText);
            }
         } catch (Throwable lineReadFailure) {
            try {
               readerToClose.close();
            } catch (Throwable readerCloseFailure) {
               lineReadFailure.addSuppressed(readerCloseFailure);
            }

            throw lineReadFailure;
         }

         readerToClose.close();
         return resultLines;
      } catch (Throwable fileReadFailure) {
         return resultLines;
      }
   }
}
