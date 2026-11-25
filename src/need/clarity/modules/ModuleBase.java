package need.clarity.modules;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;

public abstract class ModuleBase {
   private final String name;
   private final String category;
   private boolean enabled;
   private boolean enableHookRan;

   protected ModuleBase(String var1, String var2) {
      this.name = var1;
      this.category = var2;
      this.enabled = ClarityConfig.isEnabled(var1);
      ModuleRegistry.register(this);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onTick() {
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void ensureEnableHook() {
      if (this.enabled && !this.enableHookRan) {
         this.enableHookRan = true;

         try {
            this.onEnable();
         } catch (Throwable var1) {
         }
      }
   }

   public void setEnabled(boolean var1) {
      if (this.enabled == var1) {
         if (var1) {
            this.ensureEnableHook();
         }
      } else {
         this.enabled = var1;
         ClarityConfig.setModuleEnabled(this.name, var1);
         if (var1) {
            this.enableHookRan = true;
            this.onEnable();
         } else {
            this.enableHookRan = false;
            this.onDisable();
         }

         try {
            Object[] var25 = new Object[2];
            String var28 = this.name;
            var25[0] = var28;
            Boolean var30 = var1;
            var25[1] = var30;
            Hooks.run1("Notifications.moduleToggled", var25);
         } catch (Throwable var31) {
         }
      }
   }

   public void toggle() {
      boolean var4;
      if (!this.enabled) {
         var4 = true;
      } else {
         var4 = false;
      }

      this.setEnabled(var4);
   }

   public String getName() {
      return this.name;
   }

   public String getCategory() {
      return this.category;
   }

   protected <T> T getSetting(String var1, T var2) {
      Object var7 = ClarityConfig.getSetting(this.name, var1);
      if (var7 != null && var2 != null) {
         try {
            if (var7 instanceof String var8 && !(var2 instanceof String)) {
               String var9 = var8.trim();
               if (var2 instanceof Boolean) {
                  if (!var9.equalsIgnoreCase("true") && !var9.equalsIgnoreCase("false")) {
                     return (T)var2;
                  }

                  return (T)Boolean.valueOf(var9);
               }

               if (var2 instanceof Number) {
                  var7 = Double.parseDouble(var9);
               }
            }

            if (var7 instanceof Boolean var99 && var2 instanceof Number) {
               double var40;
               if (var99) {
                  var40 = 1.0;
               } else {
                  var40 = 0.0;
               }

               var7 = var40;
            }

            if (var7 instanceof Number var100) {
               if (var2 instanceof Integer) {
                  return (T)Integer.valueOf(var100.intValue());
               }

               if (var2 instanceof Long) {
                  return (T)Long.valueOf(var100.longValue());
               }

               if (var2 instanceof Float) {
                  return (T)Float.valueOf(var100.floatValue());
               }

               if (var2 instanceof Double) {
                  return (T)Double.valueOf(var100.doubleValue());
               }

               if (var2 instanceof Boolean) {
                  boolean var61;
                  if (var100.doubleValue() != 0.0) {
                     var61 = true;
                  } else {
                     var61 = false;
                  }

                  return (T)Boolean.valueOf(var61);
               }
            }

            if (var2 instanceof String && !(var7 instanceof String)) {
               return (T)String.valueOf(var7);
            } else {
               Object var74;
               if (var2.getClass().isInstance(var7)) {
                  var74 = var7;
               } else {
                  var74 = var2;
               }

               return (T)var74;
            }
         } catch (RuntimeException var101) {
            return (T)var2;
         }
      } else {
         Object var15;
         if (var7 == null) {
            var15 = var2;
         } else {
            var15 = var7;
         }

         return (T)var15;
      }
   }

   protected void putSetting(String var1, Object var2) {
      ClarityConfig.putSetting(this.name, var1, var2);
   }
}
