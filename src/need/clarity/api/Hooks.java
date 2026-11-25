package need.clarity.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Hooks {
   private static final Map<String, Hooks$Bool0> BOOL0;
   private static final Map<String, Hooks$Bool1> BOOL1;
   private static final Map<String, Hooks$Dbl0> DBL0;
   private static final Map<String, Hooks$Dbl1> DBL1;
   private static final Map<String, Hooks$Obj0> OBJ0;
   private static final Map<String, Hooks$Obj1> OBJ1;
   private static final Map<String, Hooks$Obj2> OBJ2;
   private static final Map<String, Hooks$Dbl2> DBL2;
   private static final Map<String, Hooks$Act0> ACT0;
   private static final Map<String, Hooks$Act1> ACT1;

   private Hooks() {
   }

   public static void bool0(String var0, Hooks$Bool0 var1) {
      BOOL0.put(var0, var1);
   }

   public static void bool1(String var0, Hooks$Bool1 var1) {
      BOOL1.put(var0, var1);
   }

   public static void dbl0(String var0, Hooks$Dbl0 var1) {
      DBL0.put(var0, var1);
   }

   public static void dbl1(String var0, Hooks$Dbl1 var1) {
      DBL1.put(var0, var1);
   }

   public static void obj0(String var0, Hooks$Obj0 var1) {
      OBJ0.put(var0, var1);
   }

   public static void obj1(String var0, Hooks$Obj1 var1) {
      OBJ1.put(var0, var1);
   }

   public static void obj2(String var0, Hooks$Obj2 var1) {
      OBJ2.put(var0, var1);
   }

   public static void dbl2(String var0, Hooks$Dbl2 var1) {
      DBL2.put(var0, var1);
   }

   public static void act0(String var0, Hooks$Act0 var1) {
      ACT0.put(var0, var1);
   }

   public static void act1(String var0, Hooks$Act1 var1) {
      ACT1.put(var0, var1);
   }

   public static boolean bool(String var0, boolean var1) {
      Hooks$Bool0 var4 = BOOL0.get(var0);
      boolean var9;
      if (var4 != null) {
         var9 = var4.get();
      } else {
         var9 = var1;
      }

      return var9;
   }

   public static boolean bool1(String var0, Object var1, boolean var2) {
      Hooks$Bool1 var5 = BOOL1.get(var0);
      boolean var10;
      if (var5 != null) {
         var10 = var5.get(var1);
      } else {
         var10 = var2;
      }

      return var10;
   }

   public static double dbl(String var0, double var1) {
      Hooks$Dbl0 var5 = DBL0.get(var0);
      double var10;
      if (var5 != null) {
         var10 = var5.get();
      } else {
         var10 = var1;
      }

      return var10;
   }

   public static double dbl1(String var0, Object var1, double var2) {
      Hooks$Dbl1 var6 = DBL1.get(var0);
      double var11;
      if (var6 != null) {
         var11 = var6.get(var1);
      } else {
         var11 = var2;
      }

      return var11;
   }

   public static Object obj(String var0) {
      Hooks$Obj0 var3 = OBJ0.get(var0);
      Object var8;
      if (var3 != null) {
         var8 = var3.get();
      } else {
         var8 = null;
      }

      return var8;
   }

   public static Object obj1(String var0, Object var1) {
      Hooks$Obj1 var4 = OBJ1.get(var0);
      Object var8;
      if (var4 != null) {
         var8 = var4.get(var1);
      } else {
         var8 = null;
      }

      return var8;
   }

   public static Object obj2(String var0, Object var1, Object var2) {
      Hooks$Obj2 var6 = OBJ2.get(var0);
      Object var11;
      if (var6 != null) {
         var11 = var6.get(var1, var2);
      } else {
         var11 = null;
      }

      return var11;
   }

   public static double dbl2(String var0, Object var1, Object var2, double var3) {
      Hooks$Dbl2 var8 = DBL2.get(var0);
      double var13;
      if (var8 != null) {
         var13 = var8.get(var1, var2);
      } else {
         var13 = var3;
      }

      return var13;
   }

   public static void run(String var0) {
      Hooks$Act0 var3 = ACT0.get(var0);
      if (var3 != null) {
         var3.run();
      }
   }

   public static void run1(String var0, Object var1) {
      Hooks$Act1 var4 = ACT1.get(var0);
      if (var4 != null) {
         var4.run(var1);
      }
   }

   static {
      ConcurrentHashMap var0 = new ConcurrentHashMap();
      BOOL0 = var0;
      ConcurrentHashMap var1 = new ConcurrentHashMap();
      BOOL1 = var1;
      ConcurrentHashMap var2 = new ConcurrentHashMap();
      DBL0 = var2;
      ConcurrentHashMap var3 = new ConcurrentHashMap();
      DBL1 = var3;
      ConcurrentHashMap var4 = new ConcurrentHashMap();
      OBJ0 = var4;
      ConcurrentHashMap var5 = new ConcurrentHashMap();
      OBJ1 = var5;
      ConcurrentHashMap var6 = new ConcurrentHashMap();
      OBJ2 = var6;
      ConcurrentHashMap var7 = new ConcurrentHashMap();
      DBL2 = var7;
      ConcurrentHashMap var8 = new ConcurrentHashMap();
      ACT0 = var8;
      ConcurrentHashMap var9 = new ConcurrentHashMap();
      ACT1 = var9;
   }
}
