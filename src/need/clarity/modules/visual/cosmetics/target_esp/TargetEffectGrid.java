package need.clarity.modules.visual.cosmetics.target_esp;

/** Grid dimensions used to tessellate the faceted cosmetic. */
record TargetEffectGrid(int columns, int rows, double cell) {
   /** Returns the total number of cells in the grid. */
   int cellCount() {
      return this.columns * this.rows;
   }
}
