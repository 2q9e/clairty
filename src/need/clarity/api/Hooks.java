package need.clarity.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Hooks {
   private static final Map<String, Hooks.Bool0> BOOL0;
   private static final Map<String, Hooks.Bool1> BOOL1;
   private static final Map<String, Hooks.Dbl0> DBL0;
   private static final Map<String, Hooks.Dbl1> DBL1;
   private static final Map<String, Hooks.Obj0> OBJ0;
   private static final Map<String, Hooks.Obj1> OBJ1;
   private static final Map<String, Hooks.Obj2> OBJ2;
   private static final Map<String, Hooks.Dbl2> DBL2;
   private static final Map<String, Hooks.Act0> ACT0;
   private static final Map<String, Hooks.Act1> ACT1;

   private Hooks() {
   }

   public static void bool0(String hookName, Hooks.Bool0 callback) {
      BOOL0.put(hookName, callback);
   }

   public static void bool1(String hookName, Hooks.Bool1 callback) {
      BOOL1.put(hookName, callback);
   }

   public static void dbl0(String hookName, Hooks.Dbl0 callback) {
      DBL0.put(hookName, callback);
   }

   public static void dbl1(String hookName, Hooks.Dbl1 callback) {
      DBL1.put(hookName, callback);
   }

   public static void obj0(String hookName, Hooks.Obj0 callback) {
      OBJ0.put(hookName, callback);
   }

   public static void obj1(String hookName, Hooks.Obj1 callback) {
      OBJ1.put(hookName, callback);
   }

   public static void obj2(String hookName, Hooks.Obj2 callback) {
      OBJ2.put(hookName, callback);
   }

   public static void dbl2(String hookName, Hooks.Dbl2 callback) {
      DBL2.put(hookName, callback);
   }

   public static void act0(String hookName, Hooks.Act0 callback) {
      ACT0.put(hookName, callback);
   }

   public static void act1(String hookName, Hooks.Act1 callback) {
      ACT1.put(hookName, callback);
   }

   public static boolean bool(String hookName, boolean defaultValue) {
      Hooks.Bool0 hook = BOOL0.get(hookName);
      boolean result;
      if (hook != null) {
         result = hook.get();
      } else {
         result = defaultValue;
      }

      return result;
   }

   public static boolean bool1(String hookName, Object argument, boolean defaultValue) {
      Hooks.Bool1 hook = BOOL1.get(hookName);
      boolean result;
      if (hook != null) {
         result = hook.get(argument);
      } else {
         result = defaultValue;
      }

      return result;
   }

   public static double dbl(String hookName, double defaultValue) {
      Hooks.Dbl0 hook = DBL0.get(hookName);
      double result;
      if (hook != null) {
         result = hook.get();
      } else {
         result = defaultValue;
      }

      return result;
   }

   public static double dbl1(String hookName, Object argument, double defaultValue) {
      Hooks.Dbl1 hook = DBL1.get(hookName);
      double result;
      if (hook != null) {
         result = hook.get(argument);
      } else {
         result = defaultValue;
      }

      return result;
   }

   public static Object obj(String hookName) {
      Hooks.Obj0 hook = OBJ0.get(hookName);
      Object result;
      if (hook != null) {
         result = hook.get();
      } else {
         result = null;
      }

      return result;
   }

   public static Object obj1(String hookName, Object argument) {
      Hooks.Obj1 hook = OBJ1.get(hookName);
      Object result;
      if (hook != null) {
         result = hook.get(argument);
      } else {
         result = null;
      }

      return result;
   }

   public static Object obj2(String hookName, Object firstArgument, Object secondArgument) {
      Hooks.Obj2 hook = OBJ2.get(hookName);
      Object result;
      if (hook != null) {
         result = hook.get(firstArgument, secondArgument);
      } else {
         result = null;
      }

      return result;
   }

   public static double dbl2(String hookName, Object firstArgument, Object secondArgument, double defaultValue) {
      Hooks.Dbl2 hook = DBL2.get(hookName);
      double result;
      if (hook != null) {
         result = hook.get(firstArgument, secondArgument);
      } else {
         result = defaultValue;
      }

      return result;
   }

   public static void run(String hookName) {
      Hooks.Act0 hook = ACT0.get(hookName);
      if (hook != null) {
         hook.run();
      }
   }

   public static void run1(String hookName, Object argument) {
      Hooks.Act1 hook = ACT1.get(hookName);
      if (hook != null) {
         hook.run(argument);
      }
   }

   static {
      ConcurrentHashMap boolHooksWithoutArguments = new ConcurrentHashMap();
      BOOL0 = boolHooksWithoutArguments;
      ConcurrentHashMap boolHooksWithArgument = new ConcurrentHashMap();
      BOOL1 = boolHooksWithArgument;
      ConcurrentHashMap doubleHooksWithoutArguments = new ConcurrentHashMap();
      DBL0 = doubleHooksWithoutArguments;
      ConcurrentHashMap doubleHooksWithArgument = new ConcurrentHashMap();
      DBL1 = doubleHooksWithArgument;
      ConcurrentHashMap objectHooksWithoutArguments = new ConcurrentHashMap();
      OBJ0 = objectHooksWithoutArguments;
      ConcurrentHashMap objectHooksWithOneArgument = new ConcurrentHashMap();
      OBJ1 = objectHooksWithOneArgument;
      ConcurrentHashMap objectHooksWithTwoArguments = new ConcurrentHashMap();
      OBJ2 = objectHooksWithTwoArguments;
      ConcurrentHashMap doubleHooksWithTwoArguments = new ConcurrentHashMap();
      DBL2 = doubleHooksWithTwoArguments;
      ConcurrentHashMap actionHooksWithoutArguments = new ConcurrentHashMap();
      ACT0 = actionHooksWithoutArguments;
      ConcurrentHashMap actionHooksWithArgument = new ConcurrentHashMap();
      ACT1 = actionHooksWithArgument;
   }

   public interface Act0 {
      void run();
   }

   public interface Act1 {
      void run(Object value);
   }

   public interface Bool0 {
      boolean get();
   }

   public interface Bool1 {
      boolean get(Object value);
   }

   public interface Dbl0 {
      double get();
   }

   public interface Dbl1 {
      double get(Object value);
   }

   public interface Dbl2 {
      double get(Object first, Object second);
   }

   public interface Obj0 {
      Object get();
   }

   public interface Obj1 {
      Object get(Object value);
   }

   public interface Obj2 {
      Object get(Object first, Object second);
   }
}
