package need.clarity.util;

/**
 * Integer transforms used by the obfuscated control-flow switches in the original client.
 * Keeping their purpose explicit makes the remaining encoded switch expressions traceable.
 */
public final class OpaqueControlFlow {
   private OpaqueControlFlow() {
   }

   /** Applies the transform used to encode switch keys. */
   public static int transformSwitchKey(int value) {
      return value != 0 ? (value * 31 >>> 4) % value ^ value >>> 16 : 0;
   }

   /** Applies the shared integer transform used by encoded branch and state keys. */
   public static int transformStateKey(int value) {
      return (value & -536870912) >> 29 | value << 3;
   }
}
