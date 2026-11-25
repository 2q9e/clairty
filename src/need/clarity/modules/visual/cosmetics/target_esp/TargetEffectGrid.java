package need.clarity.modules.visual.cosmetics.target_esp;

/** Grid dimensions used to tessellate the faceted cosmetic. */
record TargetEffectGrid(int columns, int rows, double cell) {
   /** Returns the total number of cells in the grid. */
   int a() {
      return this.columns * this.rows;
   }

   // Preserve the accessor names used by the existing decompiled callers.
   public int d() {
      return this.columns;
   }

   public int e() {
      return this.rows;
   }

   public double f() {
      return this.cell;
   }

   // Preserve the obfuscated aliases for the record's generated object methods.
   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }
}
