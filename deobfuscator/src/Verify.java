import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Runs ASM's BasicVerifier (stack/local shape check, no class loading) over every method. */
public class Verify {
    static void dump(MethodNode mn, AnalyzerException e) {
        var tx = new org.objectweb.asm.util.Textifier();
        var tv = new org.objectweb.asm.util.TraceMethodVisitor(tx);
        Frame<BasicValue>[] fr = null;
        try { var an = new Analyzer<>(new BasicVerifier()); an.analyze("x", mn); } catch (AnalyzerException ex) {}
        var mm = java.util.regex.Pattern.compile("instruction (\\d+)").matcher(String.valueOf(e.getMessage())); int at = e.node != null ? mn.instructions.indexOf(e.node) : mm.find() ? Integer.parseInt(mm.group(1)) : -1;
        for (int i = Math.max(0, at - 40); i < Math.min(mn.instructions.size(), at + Integer.getInteger("after", 15)); i++) {
            mn.instructions.get(i).accept(tv);
            String t = tx.getText().isEmpty() ? "" : String.valueOf(tx.getText().get(tx.getText().size() - 1)).stripTrailing();
            tx.getText().clear();
            System.out.println((i == at ? ">>" : "  ") + i + " " + t);
        }
        for (TryCatchBlockNode t : mn.tryCatchBlocks)
            System.out.println("  try " + mn.instructions.indexOf(t.start) + "-" + mn.instructions.indexOf(t.end) + " -> " + mn.instructions.indexOf(t.handler) + " " + t.type);
    }

    public static void main(String[] a) throws Exception {
        int ok = 0, bad = 0;
        try (var w = Files.walk(Paths.get(a[0]))) {
            for (Path p : w.filter(x -> x.toString().endsWith(".class")).toList()) {
                ClassNode cn = new ClassNode();
                new ClassReader(Files.readAllBytes(p)).accept(cn, 0);
                for (MethodNode mn : cn.methods) {
                    if (mn.instructions.size() == 0) continue;
                    try { new Analyzer<>(new BasicVerifier()).analyze(cn.name, mn); ok++; }
                    catch (AnalyzerException e) {
                        bad++; System.out.println("BAD " + cn.name + "." + mn.name + mn.desc + " : " + e.getMessage());
                        if (a.length > 1 && (cn.name + "." + mn.name).endsWith(a[1])) dump(mn, e);
                    }
                }
            }
        }
        System.out.println("verified ok=" + ok + " bad=" + bad);
    }
}
