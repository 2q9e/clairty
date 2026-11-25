import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Counts methods that still read an obfuscation key through the control-flow transform helper. */
public class KeyStat {
    public static void main(String[] a) throws Exception {
        Set<String> failing = new HashSet<>(Files.readAllLines(Paths.get(a[1])));
        int withKey = 0, failWithKey = 0, failNoKey = 0;
        try (var w = Files.walk(Paths.get(a[0]))) {
            for (Path p : w.filter(x -> x.toString().endsWith(".class")).toList()) {
                ClassNode cn = new ClassNode();
                new ClassReader(Files.readAllBytes(p)).accept(cn, 0);
                for (MethodNode mn : cn.methods) {
                    boolean key = false;
                    for (AbstractInsnNode i : mn.instructions)
                        if (i instanceof MethodInsnNode m && m.owner.equals("need/clarity/util/OpaqueControlFlow")) key = true;
                    String id = cn.name.replace('/', '.') + " " + mn.name;
                    boolean f = failing.contains(id);
                    if (key) withKey++;
                    if (f && key) failWithKey++;
                    if (f && !key) { failNoKey++; System.out.println("fail without key: " + id); }
                }
            }
        }
        System.out.println("methods still using key=" + withKey + " failing&key=" + failWithKey + " failing&noKey=" + failNoKey);
    }
}
