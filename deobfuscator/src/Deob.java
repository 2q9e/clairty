import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/**
 * Static deobfuscator for clarity.jar.
 * Only executes code that passes a whitelist (pure arithmetic / String / charset ops).
 */
public class Deob implements Opcodes {
    static Map<String, ClassNode> classes = new TreeMap<>();
    static Map<String, byte[]> resources = new TreeMap<>();
    static Map<String, Method> opaque = new HashMap<>();          // "owner.name(I)I" -> method
    static Map<String, Class<?>> sandboxes = new HashMap<>();     // owner -> sandbox class
    static int stUnflattened, stPathStrings, stFoldedJumps, stStrings, stDead, stFakeThrows, stJunk, stNoSandbox;
    static Set<String> log = new TreeSet<>();

    public static void main(String[] a) throws Exception {
        Path in = Paths.get(a[0]), out = Paths.get(a[1]);
        try (var w = Files.walk(in)) {
            for (Path p : w.filter(Files::isRegularFile).toList()) {
                String rel = in.relativize(p).toString().replace('\\', '/');
                byte[] b = Files.readAllBytes(p);
                if (rel.endsWith(".class")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, ClassReader.SKIP_FRAMES);
                    classes.put(cn.name, cn);
                } else resources.put(rel, b);
            }
        }
        loadOpaqueHelpers();
        for (ClassNode cn : classes.values()) buildSandbox(cn);
        for (ClassNode cn : classes.values()) {
            stripJunkInit(cn);
            for (MethodNode mn : cn.methods) {
                try { processMethod(cn, mn); if (hasEncrypted(mn)) pathPass(cn, mn); if (!Boolean.getBoolean("nounflatten")) unflattenPass(cn, mn); }
                catch (Throwable t) { log.add("FAIL " + cn.name + "." + mn.name + mn.desc + " : " + t); }
            }
            removeUnused(cn);
        }
        for (ClassNode cn : classes.values()) removeUnused(cn);
        // what is left undecrypted?
        for (ClassNode cn : classes.values()) for (MethodNode mn : cn.methods) for (AbstractInsnNode i : mn.instructions)
            if (isDecryptCall(i)) log.add("STILL ENCRYPTED " + cn.name + "." + mn.name + mn.desc + " -> " + ((MethodInsnNode) i).owner + "." + ((MethodInsnNode) i).name);
        Map<String, String> renames = moduleRenames();
        write(out, renames);
        System.out.printf("path-sensitive strings=%d unflattened methods=%d%n", stPathStrings, stUnflattened);
        System.out.printf("jumps folded=%d strings=%d dead insns=%d fake throws=%d junk=%d noSandbox=%d renames=%d%n",
                stFoldedJumps, stStrings, stDead, stFakeThrows, stJunk, stNoSandbox, renames.size());
        Files.write(out.resolveSibling("deob.log"), log);
        Files.write(out.resolveSibling("renames.txt"), renames.entrySet().stream().map(e -> e.getKey() + " -> " + e.getValue()).toList());
    }

    // ------------------------------------------------------------------ whitelist / loading

    static class BytesLoader extends ClassLoader {
        BytesLoader() { super(null); }
        Class<?> def(String name, byte[] b) { return defineClass(name.replace('/', '.'), b, 0, b.length); }
        @Override protected Class<?> loadClass(String n, boolean r) throws ClassNotFoundException {
            if (n.startsWith("java.")) return ClassLoader.getPlatformClassLoader().loadClass(n);
            throw new ClassNotFoundException(n);
        }
    }

    /** Classes whose methods are all static (I)I and touch nothing but locals. */
    static void loadOpaqueHelpers() throws Exception {
        for (ClassNode cn : classes.values()) {
            boolean ok = !cn.methods.isEmpty() && cn.fields.isEmpty();
            for (MethodNode mn : cn.methods) {
                if (mn.name.equals("<init>")) { ok &= isTrivialCtor(mn); continue; }
                ok &= (mn.access & ACC_STATIC) != 0 && mn.desc.equals("(I)I") && pureArith(mn);
            }
            if (!ok) continue;
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            cn.accept(cw);
            Class<?> k = new BytesLoader().def(cn.name, cw.toByteArray());
            for (MethodNode mn : cn.methods) if (!mn.name.startsWith("<")) {
                Method m = k.getDeclaredMethod(mn.name, int.class); m.setAccessible(true);
                opaque.put(cn.name + "." + mn.name + mn.desc, m);
            }
            log.add("opaque helper class: " + cn.name);
        }
    }

    static boolean isTrivialCtor(MethodNode mn) {
        for (AbstractInsnNode i : mn.instructions)
            if (i instanceof MethodInsnNode m && !(m.owner.equals("java/lang/Object") && m.name.equals("<init>"))) return false;
            else if (i instanceof FieldInsnNode || i instanceof TypeInsnNode || i instanceof InvokeDynamicInsnNode) return false;
        return true;
    }

    static boolean pureArith(MethodNode mn) {
        for (AbstractInsnNode i : mn.instructions)
            if (i instanceof MethodInsnNode || i instanceof FieldInsnNode || i instanceof TypeInsnNode
                    || i instanceof InvokeDynamicInsnNode || i.getOpcode() == ATHROW || i instanceof MultiANewArrayInsnNode)
                return false;
        return true;
    }

    static final Set<String> SAFE_OWNERS = Set.of("java/lang/String", "java/lang/Integer", "java/nio/ByteBuffer",
            "java/nio/CharBuffer", "java/nio/charset/Charset", "java/lang/Object", "java/lang/Math", "java/util/Arrays");

    static boolean isDecryptor(MethodNode mn) {
        return (mn.access & ACC_STATIC) != 0 && (mn.access & (ACC_NATIVE | ACC_ABSTRACT)) == 0 &&(mn.desc.equals("([BI)Ljava/lang/String;") || mn.desc.equals("([B[BI)Ljava/lang/String;"));
    }
    static boolean hasCode(MethodNode mn) { return (mn.access & (ACC_NATIVE | ACC_ABSTRACT)) == 0; }
    static boolean isByteArrayGen(MethodNode mn) { return (mn.access & ACC_STATIC) != 0 && hasCode(mn) && mn.desc.equals("()[B"); }
    static boolean isIntHelper(MethodNode mn) { return (mn.access & ACC_STATIC) != 0 && hasCode(mn) && mn.desc.equals("(II)I") && pureArith(mn); }

    /** Copy decryptors + byte[] generators + their static-field initialisers into an isolated, whitelisted class. */
    static void buildSandbox(ClassNode cn) {
        List<MethodNode> keep = cn.methods.stream().filter(m -> isDecryptor(m) || isByteArrayGen(m) || isIntHelper(m)).toList();
        if (keep.stream().noneMatch(m -> isDecryptor(m) || isByteArrayGen(m) || isIntHelper(m))) return;
        String sbx = "sbx/" + cn.name.replace('/', '_');
        ClassNode s = new ClassNode();
        s.version = V21; s.access = ACC_PUBLIC; s.name = sbx; s.superName = "java/lang/Object";
        Set<String> neededFields = new HashSet<>();
        for (MethodNode m : keep) {
            MethodNode c = copy(m, cn.name, sbx);
            c.access = ACC_PUBLIC | ACC_STATIC;
            s.methods.add(c);
            for (AbstractInsnNode i : c.instructions)
                if (i instanceof FieldInsnNode f && f.owner.equals(sbx)) neededFields.add(f.name);
        }
        MethodNode clinit = cn.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElse(null);
        MethodNode sclinit = new MethodNode(ACC_STATIC, "<clinit>", "()V", null, null);
        for (String fname : neededFields) {
            FieldNode fn = cn.fields.stream().filter(f -> f.name.equals(fname)).findFirst().orElse(null);
            if (fn == null) { log.add("sandbox " + cn.name + ": missing field " + fname); return; }
            s.fields.add(new FieldNode(ACC_PUBLIC | ACC_STATIC, fn.name, fn.desc, null, fn.value));
            if (fn.value != null) continue;
            List<AbstractInsnNode> slice = clinit == null ? null : sliceFor(clinit, cn.name, fname);
            if (slice == null) { log.add("sandbox " + cn.name + ": cannot slice init of " + fname); return; }
            Map<LabelNode, LabelNode> lm = new HashMap<>();
            for (AbstractInsnNode i : slice) {
                AbstractInsnNode c = i.clone(lm);
                retarget(c, cn.name, sbx);
                sclinit.instructions.add(c);
            }
        }
        sclinit.instructions.add(new InsnNode(RETURN));
        s.methods.add(sclinit);
        // whitelist
        for (MethodNode m : s.methods) for (AbstractInsnNode i : m.instructions) {
            String bad = null;
            if (i instanceof MethodInsnNode mi && !mi.owner.equals(sbx) && !SAFE_OWNERS.contains(mi.owner)) bad = mi.owner + "." + mi.name;
            if (i instanceof FieldInsnNode fi && !fi.owner.equals(sbx) && !fi.owner.equals("java/nio/charset/StandardCharsets")) bad = fi.owner + "." + fi.name;
            if (i instanceof TypeInsnNode ti && i.getOpcode() == NEW && !ti.desc.equals("java/lang/String")) bad = "new " + ti.desc;
            if (i instanceof InvokeDynamicInsnNode) bad = "indy";
            if (bad != null) { log.add("sandbox " + cn.name + " rejected: " + bad); stNoSandbox++; return; }
        }
        try {
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS) {
                @Override protected String getCommonSuperClass(String a, String b) { return "java/lang/Object"; }
            };
            s.accept(cw);
            Class<?> k = new BytesLoader().def(sbx, cw.toByteArray());
            sandboxes.put(cn.name, k);
        } catch (Throwable t) { log.add("sandbox " + cn.name + " load failed: " + t); stNoSandbox++; }
    }

    static MethodNode copy(MethodNode m, String from, String to) {
        MethodNode c = new MethodNode(m.access, m.name, m.desc, m.signature, null);
        m.accept(c);
        for (AbstractInsnNode i : c.instructions) retarget(i, from, to);
        c.localVariables = null;
        return c;
    }

    static void retarget(AbstractInsnNode i, String from, String to) {
        if (i instanceof MethodInsnNode mi && mi.owner.equals(from)) mi.owner = to;
        if (i instanceof FieldInsnNode fi && fi.owner.equals(from)) fi.owner = to;
    }

    /** Backward slice of the straight-line code that computes the value stored by PUTSTATIC owner.f. */
    static List<AbstractInsnNode> sliceFor(MethodNode clinit, String owner, String f) {
        for (AbstractInsnNode i : clinit.instructions) {
            if (i.getOpcode() == PUTSTATIC && ((FieldInsnNode) i).owner.equals(owner) && ((FieldInsnNode) i).name.equals(f)) {
                LinkedList<AbstractInsnNode> out = new LinkedList<>();
                out.addFirst(i);
                int need = 1;
                AbstractInsnNode p = i.getPrevious();
                while (need > 0 && p != null) {
                    if (p.getOpcode() < 0) { p = p.getPrevious(); continue; }
                    int[] e = stackEffect(p);
                    if (e == null) return null;
                    need = need - e[1] + e[0];
                    out.addFirst(p);
                    p = p.getPrevious();
                }
                return need == 0 ? out : null;
            }
        }
        return null;
    }

    /** {consumed, produced} for the handful of opcodes a field initialiser uses. */
    static int[] stackEffect(AbstractInsnNode i) {
        int op = i.getOpcode();
        if (op >= ACONST_NULL && op <= LDC || op == GETSTATIC || op == NEW) return new int[]{0, 1};
        if (op == DUP) return new int[]{1, 2};
        if (op == CHECKCAST || op == ARRAYLENGTH || op == I2B || op == NEWARRAY || op == ANEWARRAY) return new int[]{1, 1};
        if (op == BASTORE || op == CASTORE || op == IASTORE || op == AASTORE) return new int[]{3, 0};
        if (op == IXOR || op == IADD || op == ISUB || op == IMUL || op == IAND || op == IOR || op == ISHL || op == ISHR || op == IUSHR) return new int[]{2, 1};
        if (i instanceof MethodInsnNode m) {
            Type t = Type.getMethodType(m.desc);
            int c = t.getArgumentTypes().length + (op == INVOKESTATIC ? 0 : 1);
            return new int[]{c, t.getReturnType() == Type.VOID_TYPE ? 0 : 1};
        }
        return null;
    }

    // ------------------------------------------------------------------ constant propagation

    static final class CV implements Value {
        final int size; final Object c; final Type type;
        CV(Type t, int size, Object c) { this.type = t; this.size = size; this.c = c; }
        public int getSize() { return size; }
        boolean isConst() { return c != null; }
        @Override public boolean equals(Object o) {
            return o instanceof CV v && v.size == size && Objects.equals(type, v.type) && constEq(c, v.c);
        }
        @Override public int hashCode() { return size * 31 + (c instanceof byte[] b ? Arrays.hashCode(b) : Objects.hashCode(c)); }
        static boolean constEq(Object a, Object b) {
            if (a instanceof byte[] x && b instanceof byte[] y) return Arrays.equals(x, y);
            return Objects.equals(a, b);
        }
    }

    static class ConstInterp extends Interpreter<CV> {
        final String owner;
        ConstInterp(String owner) { super(ASM9); this.owner = owner; }
        static CV unk(int size) { return new CV(null, size, null); }
        static CV k(Object o) { return new CV(null, (o instanceof Long || o instanceof Double) ? 2 : 1, o); }

        public CV newValue(Type t) {
            if (t == Type.VOID_TYPE) return null;
            return new CV(t, t == null ? 1 : t.getSize(), null);
        }
        public CV newOperation(AbstractInsnNode i) {
            switch (i.getOpcode()) {
                case ICONST_M1, ICONST_0, ICONST_1, ICONST_2, ICONST_3, ICONST_4, ICONST_5: return k(i.getOpcode() - ICONST_0);
                case BIPUSH, SIPUSH: return k(((IntInsnNode) i).operand);
                case LCONST_0, LCONST_1: return k((long) (i.getOpcode() - LCONST_0));
                case DCONST_0, DCONST_1: return new CV(null, 2, null);
                case LDC: {
                    Object v = ((LdcInsnNode) i).cst;
                    if (v instanceof Integer || v instanceof String || v instanceof Long) return k(v);
                    return (v instanceof Double) ? unk(2) : unk(1);
                }
                case GETSTATIC: return unk(Type.getType(((FieldInsnNode) i).desc).getSize());
                default: return unk(1);
            }
        }
        public CV copyOperation(AbstractInsnNode i, CV v) { return v; }
        public CV unaryOperation(AbstractInsnNode i, CV v) {
            int op = i.getOpcode();
            if (v.c instanceof Integer x) switch (op) {
                case I2B: return k((int) (byte) (int) x);
                case I2S: return k((int) (short) (int) x);
                case I2C: return k((int) (char) (int) x);
                case INEG: return k(-x);
                case I2L: return k((long) x);
            }
            switch (op) {
                case IFEQ, IFNE, IFLT, IFGE, IFGT, IFLE, IFNULL, IFNONNULL, TABLESWITCH, LOOKUPSWITCH,
                     IRETURN, LRETURN, FRETURN, DRETURN, ARETURN, ATHROW, PUTSTATIC, MONITORENTER, MONITOREXIT: return null;
                case I2L, I2D, L2D, F2L, F2D, D2L, LNEG, DNEG: return unk(2);
                case GETFIELD: return unk(Type.getType(((FieldInsnNode) i).desc).getSize());
                case CHECKCAST: return v.c instanceof String ? v : unk(1);
                default: return unk(1);
            }
        }
        public CV binaryOperation(AbstractInsnNode i, CV a, CV b) {
            int op = i.getOpcode();
            if (a.c instanceof Integer x && b.c instanceof Integer y) switch (op) {
                case IXOR: return k(x ^ y); case IADD: return k(x + y); case ISUB: return k(x - y);
                case IMUL: return k(x * y); case IAND: return k(x & y); case IOR: return k(x | y);
                case ISHL: return k(x << y); case ISHR: return k(x >> y); case IUSHR: return k(x >>> y);
                case IDIV: if (y != 0) return k(x / y); break;
                case IREM: if (y != 0) return k(x % y); break;
            }
            if (a.c instanceof Long x && b.c instanceof Long y) switch (op) {
                case LXOR: return k(x ^ y); case LADD: return k(x + y); case LSUB: return k(x - y);
                case LCMP: return k(Long.compare(x, y));
            }
            switch (op) {
                case IF_ICMPEQ, IF_ICMPNE, IF_ICMPLT, IF_ICMPGE, IF_ICMPGT, IF_ICMPLE, IF_ACMPEQ, IF_ACMPNE, PUTFIELD: return null;
                case LALOAD, DALOAD, LADD, LSUB, LMUL, LDIV, LREM, LSHL, LSHR, LUSHR, LAND, LOR, LXOR,
                     DADD, DSUB, DMUL, DDIV, DREM: return unk(2);
                default: return unk(1);
            }
        }
        public CV ternaryOperation(AbstractInsnNode i, CV a, CV b, CV c) { return null; }
        public CV naryOperation(AbstractInsnNode i, List<? extends CV> vs) {
            if (i instanceof MethodInsnNode m) {
                Type rt = Type.getReturnType(m.desc);
                Object r = evalCall(owner, m, vs);
                if (r != null) return k(r);
                return rt == Type.VOID_TYPE ? null : new CV(rt, rt.getSize(), null);
            }
            if (i instanceof InvokeDynamicInsnNode d) {
                Type rt = Type.getReturnType(d.desc);
                return rt == Type.VOID_TYPE ? null : unk(rt.getSize());
            }
            return unk(1);
        }
        public void returnOperation(AbstractInsnNode i, CV v, CV e) {}
        public CV merge(CV a, CV b) {
            if (a.equals(b)) return a;
            return new CV(null, Math.max(a.size, b.size), null);
        }
    }

    /** Fold calls we can prove pure: opaque helpers, Integer.parseInt(const), byte[] generators, decryptors, (II)I helpers. */
    static Object evalCall(String owner, MethodInsnNode m, List<? extends CV> vs) {
        try {
            if (m.getOpcode() != INVOKESTATIC) return null;
            for (CV v : vs) if (!v.isConst()) return null;
            Method om = opaque.get(m.owner + "." + m.name + m.desc);
            if (om != null) return om.invoke(null, (Integer) vs.get(0).c);
            if (m.owner.equals("java/lang/Integer") && m.name.equals("parseInt") && m.desc.equals("(Ljava/lang/String;)I"))
                return Integer.parseInt((String) vs.get(0).c);
            Class<?> sb = sandboxes.get(m.owner);
            if (sb == null) return null;
            if (m.desc.equals("()[B")) return ((byte[]) sbCall(sb, m.name, new Class<?>[0])).clone();
            if (m.desc.equals("(II)I")) return sbCall(sb, m.name, new Class<?>[]{int.class, int.class}, vs.get(0).c, vs.get(1).c);
            if (m.desc.equals("([BI)Ljava/lang/String;"))
                return sbCall(sb, m.name, new Class<?>[]{byte[].class, int.class}, ((byte[]) vs.get(0).c).clone(), vs.get(1).c);
            if (m.desc.equals("([B[BI)Ljava/lang/String;"))
                return sbCall(sb, m.name, new Class<?>[]{byte[].class, byte[].class, int.class},
                        ((byte[]) vs.get(0).c).clone(), ((byte[]) vs.get(1).c).clone(), vs.get(2).c);
        } catch (Throwable t) { /* not foldable */ }
        return null;
    }

    static Object sbCall(Class<?> k, String name, Class<?>[] sig, Object... args) throws Exception {
        Method mm = k.getDeclaredMethod(name, sig);
        mm.setAccessible(true);
        return mm.invoke(null, args);
    }

    /** Flow analysis that follows only feasible edges. Returns frames (null = unreachable). */
    @SuppressWarnings("unchecked")
    static Frame<CV>[] analyze(String owner, MethodNode mn) throws AnalyzerException { return analyze(owner, mn, new HashSet<>()); }

    /** As above; `entered` receives every try/catch block some feasible exception edge enters. */
    @SuppressWarnings("unchecked")
    static Frame<CV>[] analyze(String owner, MethodNode mn, Set<TryCatchBlockNode> entered) throws AnalyzerException {
        InsnList insns = mn.instructions;
        Frame<CV>[] frames = new Frame[insns.size()];
        ConstInterp in = new ConstInterp(owner);
        List<TryCatchBlockNode>[] handlers = handlers(mn);
        Deque<Integer> work = new ArrayDeque<>();
        frames[0] = entryFrame(owner, mn); work.add(0);
        int guard = 0;
        List<Integer> succ = new ArrayList<>();
        while (!work.isEmpty()) {
            if (++guard > 2_000_000) throw new AnalyzerException(null, "no fixpoint");
            int idx = work.poll();
            Frame<CV> f = frames[idx];
            AbstractInsnNode insn = insns.get(idx);
            succ.clear();
            Frame<CV> after = step(insns, idx, f, in, succ);
            for (int s : succ) merge(frames, s, after, in, work);
            if (handlers[idx] != null && insn.getOpcode() >= 0 && canThrow(insn)) for (TryCatchBlockNode t : handlers[idx]) {
                entered.add(t);
                merge(frames, insns.indexOf(t.handler), handlerFrame(f, t), in, work);
            }
        }
        return frames;
    }

    @SuppressWarnings("unchecked")
    static List<TryCatchBlockNode>[] handlers(MethodNode mn) {
        InsnList insns = mn.instructions;
        List<TryCatchBlockNode>[] handlers = new List[insns.size()];
        for (TryCatchBlockNode t : mn.tryCatchBlocks) {
            int s = insns.indexOf(t.start), e = insns.indexOf(t.end);
            for (int j = s; j < e; j++) { if (handlers[j] == null) handlers[j] = new ArrayList<>(); handlers[j].add(t); }
        }
        return handlers;
    }

    static Frame<CV> entryFrame(String owner, MethodNode mn) {
        Frame<CV> f0 = new Frame<>(mn.maxLocals, mn.maxStack + 4);
        Type[] args = Type.getArgumentTypes(mn.desc);
        int l = 0;
        if ((mn.access & ACC_STATIC) == 0) f0.setLocal(l++, new CV(Type.getObjectType(owner), 1, null));
        for (Type t : args) { f0.setLocal(l++, new CV(t, t.getSize(), null)); if (t.getSize() == 2) f0.setLocal(l++, new CV(null, 1, null)); }
        while (l < mn.maxLocals) f0.setLocal(l++, new CV(null, 1, null));
        return f0;
    }

    static Frame<CV> handlerFrame(Frame<CV> f, TryCatchBlockNode t) {
        Frame<CV> h = new Frame<>(f);
        h.clearStack();
        h.push(new CV(Type.getObjectType(t.type == null ? "java/lang/Throwable" : t.type), 1, null));
        return h;
    }

    /** Executes one instruction on a copy of f; adds the feasible successor indices to succ. */
    static Frame<CV> step(InsnList insns, int idx, Frame<CV> f, ConstInterp in, List<Integer> succ) throws AnalyzerException {
        AbstractInsnNode insn = insns.get(idx);
        Frame<CV> after = new Frame<>(f);
        int op = insn.getOpcode();
        if (op < 0) { succ.add(idx + 1); return after; }
        Boolean cond = condition(insn, f);
        if (insn instanceof JumpInsnNode j) {
            after.execute(insn, in);
            int target = insns.indexOf(j.label);
            if (op == GOTO) succ.add(target);
            else if (op == JSR) throw new AnalyzerException(insn, "jsr");
            else if (cond == null) { succ.add(idx + 1); succ.add(target); }
            else succ.add(cond ? target : idx + 1);
        } else if (insn instanceof TableSwitchInsnNode || insn instanceof LookupSwitchInsnNode) {
            CV key = f.getStack(f.getStackSize() - 1);
            after.execute(insn, in);
            if (key.c instanceof Integer kv) succ.add(insns.indexOf(switchTarget(insn, kv)));
            else for (LabelNode ln : switchLabels(insn)) succ.add(insns.indexOf(ln));
        } else if (op == ATHROW || (op >= IRETURN && op <= RETURN) || op == RET) {
            if (op != ATHROW) after.execute(insn, in);
        } else {
            after.execute(insn, in);
            succ.add(idx + 1);
        }
        return after;
    }

    static LabelNode switchTarget(AbstractInsnNode insn, int kv) {
        if (insn instanceof TableSwitchInsnNode ts) { int ix = kv - ts.min; return ix >= 0 && ix < ts.labels.size() ? ts.labels.get(ix) : ts.dflt; }
        LookupSwitchInsnNode ls = (LookupSwitchInsnNode) insn;
        int ix = ls.keys.indexOf(kv);
        return ix >= 0 ? ls.labels.get(ix) : ls.dflt;
    }

    static List<LabelNode> switchLabels(AbstractInsnNode insn) {
        List<LabelNode> r = new ArrayList<>();
        if (insn instanceof TableSwitchInsnNode ts) { r.add(ts.dflt); r.addAll(ts.labels); }
        else { LookupSwitchInsnNode ls = (LookupSwitchInsnNode) insn; r.add(ls.dflt); r.addAll(ls.labels); }
        return r;
    }

    /** Instructions that can raise an exception (and so create an edge to a handler). */
    static boolean canThrow(AbstractInsnNode i) {
        int op = i.getOpcode();
        if (i instanceof MethodInsnNode || i instanceof InvokeDynamicInsnNode || i instanceof FieldInsnNode) return true;
        if (op == LDC) return ((LdcInsnNode) i).cst instanceof Type;
        return op == ATHROW || (op >= IALOAD && op <= SALOAD) || (op >= IASTORE && op <= SASTORE) || op == ARRAYLENGTH
                || op == NEW || op == NEWARRAY || op == ANEWARRAY || op == MULTIANEWARRAY || op == CHECKCAST
                || op == IDIV || op == IREM || op == LDIV || op == LREM || op == MONITORENTER || op == MONITOREXIT
                || (op >= IRETURN && op <= RETURN);
    }

    static void merge(Frame<CV>[] frames, int s, Frame<CV> f, ConstInterp in, Deque<Integer> work) throws AnalyzerException {
        if (frames[s] == null) { frames[s] = new Frame<>(f); work.add(s); }
        else if (frames[s].merge(f, in)) work.add(s);
    }

    /** Decide a conditional jump from constant operands. null = unknown. */
    static Boolean condition(AbstractInsnNode insn, Frame<CV> f) {
        int op = insn.getOpcode();
        int sz = f.getStackSize();
        if (op >= IFEQ && op <= IFLE) {
            if (!(f.getStack(sz - 1).c instanceof Integer v)) return null;
            return switch (op) { case IFEQ -> v == 0; case IFNE -> v != 0; case IFLT -> v < 0; case IFGE -> v >= 0; case IFGT -> v > 0; default -> v <= 0; };
        }
        if (op >= IF_ICMPEQ && op <= IF_ICMPLE) {
            if (!(f.getStack(sz - 2).c instanceof Integer a) || !(f.getStack(sz - 1).c instanceof Integer b)) return null;
            return switch (op) { case IF_ICMPEQ -> a.equals(b); case IF_ICMPNE -> !a.equals(b); case IF_ICMPLT -> a < b;
                case IF_ICMPGE -> a >= b; case IF_ICMPGT -> a > b; default -> a <= b; };
        }
        if (op == IFNULL || op == IFNONNULL) {
            CV v = f.getStack(sz - 1);
            if (v.c instanceof String || v.c instanceof byte[]) return op == IFNONNULL;
        }
        return null;
    }

    // ------------------------------------------------------------------ path-sensitive pass

    static boolean isDecryptCall(AbstractInsnNode i) {
        return i instanceof MethodInsnNode m && m.getOpcode() == INVOKESTATIC
                && (m.desc.equals("([BI)Ljava/lang/String;") || m.desc.equals("([B[BI)Ljava/lang/String;"));
    }

    static boolean hasEncrypted(MethodNode mn) {
        for (AbstractInsnNode i : mn.instructions) if (isDecryptCall(i)) return true;
        return false;
    }

    /** Frame identity for the path pass: sizes and constants only (inferred types never decide anything). */
    record FrameKey(List<CV> vals) {
        static FrameKey of(Frame<CV> f) {
            List<CV> v = new ArrayList<>(f.getLocals() + f.getStackSize() + 1);
            for (int i = 0; i < f.getLocals(); i++) v.add(norm(f.getLocal(i)));
            v.add(null); // locals | stack
            for (int i = 0; i < f.getStackSize(); i++) v.add(norm(f.getStack(i)));
            return new FrameKey(v);
        }
        static CV norm(CV c) { return c == null ? null : new CV(null, c.size, c.c); }
    }

    static String DEBUG = System.getProperty("pathdebug");
    static int PATH_CAP = Integer.getInteger("pathcap", 256);
    static final Object CONFLICT = new Object();

    /** Per-instruction agreement across every frame that reaches it: unset, a value, or CONFLICT. */
    static Object agree(Object prev, Object v) {
        if (prev == null) return v == null ? CONFLICT : v;
        return prev == CONFLICT || v == null || !CV.constEq(prev, v) ? CONFLICT : prev;
    }

    /**
     * Frame-splitting analysis: each instruction keeps every distinct frame that reaches it instead of
     * merging them (past PATH_CAP they are merged after all). The obfuscator joins paths that carry
     * different, individually constant keys - e.g. a normal exit and two catch handlers - into one
     * decrypt call. That call is folded when every path decrypts to the same string, and a branch is
     * folded when every path agrees on its direction.
     */
    @SuppressWarnings("unchecked")
    static boolean pathFold(ClassNode cn, MethodNode mn) {
        mn.maxStack = Math.max(mn.maxStack, 16) + 8;
        mn.maxLocals = Math.max(mn.maxLocals, maxLocalUsed(mn));
        InsnList insns = mn.instructions;
        int n = insns.size();
        ConstInterp in = new ConstInterp(cn.name);
        List<TryCatchBlockNode>[] handlers = handlers(mn);
        Map<FrameKey, Frame<CV>>[] states = new Map[n];
        Frame<CV>[] widened = new Frame[n];
        Object[] cond = new Object[n], value = new Object[n];
        Map<Integer, Set<Object>> siteResults = new HashMap<>();
        Map<Integer, Set<Integer>> switchTaken = new HashMap<>();
        boolean[] reached = new boolean[n];
        Deque<Object[]> work = new ArrayDeque<>();
        List<Integer> succ = new ArrayList<>();
        Set<Integer> keys = keyLocals(mn);
        Set<TryCatchBlockNode> entered = new HashSet<>();
        try {
            enqueue(states, widened, 0, entryFrame(cn.name, mn), in, work, keys);
            int guard = 0;
            while (!work.isEmpty()) {
                if (++guard > 3_000_000) throw new AnalyzerException(null, "path explosion");
                Object[] w = work.poll();
                int idx = (Integer) w[0];
                Frame<CV> f = (Frame<CV>) w[1];
                AbstractInsnNode insn = insns.get(idx);
                reached[idx] = true;
                succ.clear();
                Frame<CV> after = step(insns, idx, f, in, succ);
                int op = insn.getOpcode();
                if (op >= 0) {
                    if (insn instanceof JumpInsnNode && op != GOTO) cond[idx] = agree(cond[idx], condition(insn, f));
                    else if (insn instanceof TableSwitchInsnNode || insn instanceof LookupSwitchInsnNode) {
                        cond[idx] = agree(cond[idx], f.getStack(f.getStackSize() - 1).c instanceof Integer kv ? kv : null);
                        switchTaken.computeIfAbsent(idx, k -> new HashSet<>()).addAll(succ);
                    }
                    else if ((insn instanceof MethodInsnNode m && Type.getReturnType(m.desc).getSort() != Type.VOID) || op == ILOAD) {
                        Object c = after.getStack(after.getStackSize() - 1).c;
                        value[idx] = agree(value[idx], c instanceof Integer || c instanceof String ? c : null);
                        if (isDecryptCall(insn)) siteResults.computeIfAbsent(idx, k -> new LinkedHashSet<>()).add(c == null ? "<unknown key>" : c);
                    }
                }
                for (int s : succ) enqueue(states, widened, s, after, in, work, keys);
                if (handlers[idx] != null && op >= 0 && canThrow(insn)) for (TryCatchBlockNode t : handlers[idx]) {
                    entered.add(t);
                    enqueue(states, widened, insns.indexOf(t.handler), handlerFrame(f, t), in, work, keys);
                }
            }
        } catch (AnalyzerException | RuntimeException e) {
            log.add("PATH ABORT " + cn.name + "." + mn.name + mn.desc + " : " + e.getMessage());
            return false;
        }
        for (var e : siteResults.entrySet()) if (e.getValue().size() > 1)
            log.add("PATH split " + cn.name + "." + mn.name + mn.desc + " @" + e.getKey() + " -> " + e.getValue().size() + " results: "
                    + e.getValue().stream().limit(4).map(String::valueOf).collect(Collectors.joining(" | ")));

        boolean changed = false;
        AbstractInsnNode[] arr = insns.toArray();
        // handlers no exception edge enters go away with their code (their label may now sit on live code)
        changed |= mn.tryCatchBlocks.removeIf(t -> !entered.contains(t));
        // switch edges no path takes are pointed at one that is taken
        for (var e : switchTaken.entrySet()) {
            AbstractInsnNode sw = arr[e.getKey()];
            if (cond[e.getKey()] instanceof Integer) continue; // folded below
            Set<Integer> taken = e.getValue();
            LabelNode any = (LabelNode) arr[taken.iterator().next()];
            if (sw instanceof TableSwitchInsnNode ts) {
                if (!taken.contains(insns.indexOf(ts.dflt))) { ts.dflt = any; changed = true; }
                for (int k = 0; k < ts.labels.size(); k++) if (!taken.contains(insns.indexOf(ts.labels.get(k)))) { ts.labels.set(k, any); changed = true; }
            } else if (sw instanceof LookupSwitchInsnNode ls) {
                if (!taken.contains(insns.indexOf(ls.dflt))) { ls.dflt = any; changed = true; }
                for (int k = 0; k < ls.labels.size(); k++) if (!taken.contains(insns.indexOf(ls.labels.get(k)))) { ls.labels.set(k, any); changed = true; }
            }
        }
        for (int i = 0; i < n; i++) {
            AbstractInsnNode insn = arr[i];
            int op = insn.getOpcode();
            if (op < 0) continue;
            if (!reached[i]) { insns.remove(insn); stDead++; changed = true; continue; }
            if (insn instanceof JumpInsnNode j && op != GOTO && cond[i] instanceof Boolean c) {
                InsnList l = new InsnList();
                int pops = (op >= IF_ICMPEQ && op <= IF_ACMPNE) ? 2 : 1;
                for (int p = 0; p < pops; p++) l.add(new InsnNode(POP));
                if (c) l.add(new JumpInsnNode(GOTO, j.label));
                insns.insert(insn, l); insns.remove(insn);
                stFoldedJumps++; changed = true;
            } else if ((insn instanceof TableSwitchInsnNode || insn instanceof LookupSwitchInsnNode) && cond[i] instanceof Integer kv) {
                InsnList l = new InsnList(); l.add(new InsnNode(POP)); l.add(new JumpInsnNode(GOTO, switchTarget(insn, kv)));
                insns.insert(insn, l); insns.remove(insn);
                stFoldedJumps++; changed = true;
            } else if (value[i] != null && value[i] != CONFLICT) {
                Object c = value[i];
                if (insn instanceof MethodInsnNode m) {
                    InsnList l = new InsnList();
                    for (Type t : Type.getArgumentTypes(m.desc)) l.insert(new InsnNode(t.getSize() == 2 ? POP2 : POP));
                    if (m.getOpcode() != INVOKESTATIC) l.insert(new InsnNode(POP));
                    l.add(push(c));
                    insns.insert(insn, l); insns.remove(insn);
                    if (c instanceof String) { stStrings++; stPathStrings++; }
                    changed = true;
                } else if (op == ILOAD && c instanceof Integer) { insns.set(insn, push(c)); changed = true; }
            }
        }
        return changed;
    }

    /** pathFold + the normal cleanup, done on a copy so a cleanup failure keeps the folded-but-untidy version. */
    static void pathPass(ClassNode cn, MethodNode mn) {
        if (DEBUG != null && !(cn.name + "." + mn.name).endsWith(DEBUG)) return;
        MethodNode work = cloneMethod(mn);
        if (!pathFold(cn, work)) return;
        MethodNode tidy = cloneMethod(work);
        try { processMethod(cn, tidy); work = tidy; }
        catch (Throwable t) { log.add("PATH tidy failed " + cn.name + "." + mn.name + mn.desc + " : " + t); }
        mn.instructions = work.instructions; mn.tryCatchBlocks = work.tryCatchBlocks;
        mn.maxStack = work.maxStack; mn.maxLocals = work.maxLocals; mn.localVariables = null;
    }

    static MethodNode cloneMethod(MethodNode m) {
        MethodNode c = new MethodNode(ASM9, m.access, m.name, m.desc, m.signature, m.exceptions.toArray(new String[0]));
        m.accept(c);
        c.maxStack = m.maxStack; c.maxLocals = m.maxLocals;
        return c;
    }

    /**
     * Locals that carry the obfuscator's key: read straight into an opaque helper, a decryptor or an
     * (II)I key helper. Only these (and byte[] tables) stay concrete in the path pass; loop counters
     * and decrypted strings parked in locals would otherwise split the frames without bound.
     */
    static Set<Integer> keyLocals(MethodNode mn) {
        Set<Integer> r = new HashSet<>();
        for (AbstractInsnNode i : mn.instructions) {
            if (!(i instanceof VarInsnNode v) || v.getOpcode() != ILOAD) continue;
            AbstractInsnNode n = realNext(i);
            if (n instanceof MethodInsnNode m && m.getOpcode() == INVOKESTATIC
                    && (opaque.containsKey(m.owner + "." + m.name + m.desc) || isDecryptCall(m) || m.desc.equals("(II)I") && sandboxes.containsKey(m.owner)))
                r.add(v.var);
        }
        return r;
    }

    static void enqueue(Map<FrameKey, Frame<CV>>[] states, Frame<CV>[] widened, int s, Frame<CV> in0, ConstInterp in, Deque<Object[]> work, Set<Integer> keys) throws AnalyzerException {
        Frame<CV> f = new Frame<>(in0);
        for (int i = 0; i < f.getLocals(); i++) {
            CV v = f.getLocal(i);
            if (v.c != null && !(v.c instanceof byte[]) && !keys.contains(i)) f.setLocal(i, new CV(v.type, v.size, null));
        }
        if (widened[s] != null) { if (widened[s].merge(f, in)) work.add(new Object[]{s, widened[s]}); return; }
        if (states[s] == null) states[s] = new HashMap<>();
        FrameKey k = FrameKey.of(f);
        if (states[s].containsKey(k)) return;
        Frame<CV> copy = f;
        states[s].put(k, copy);
        if (states[s].size() <= PATH_CAP) { work.add(new Object[]{s, copy}); return; }
        Frame<CV> w = null;
        for (Frame<CV> x : states[s].values()) if (w == null) w = new Frame<>(x); else w.merge(x, in);
        widened[s] = w;
        if (DEBUG != null) {
            Frame<CV> first = states[s].values().iterator().next();
            StringBuilder d = new StringBuilder("widen @" + s + " differing locals:");
            for (int i = 0; i < w.getLocals(); i++) if (first.getLocal(i).isConst() && !w.getLocal(i).isConst()) {
                Set<Object> vals = new LinkedHashSet<>();
                for (Frame<CV> x : states[s].values()) vals.add(x.getLocal(i).c);
                d.append(" L").append(i).append("(").append(vals.size()).append(" vals e.g. ").append(vals.stream().limit(4).toList()).append(")");
            }
            System.err.println(d);
        }
        work.add(new Object[]{s, w});
    }

    // ------------------------------------------------------------------ key-dispatch unflattening

    /**
     * Once every string is decrypted the key only steers the obfuscator's own dispatch: opaque checks,
     * fix-up blocks and switches on opaque(key). Every real edge that runs into that junk is followed
     * concretely (the path pass knows the key on each path) to the first real instruction, and the edge
     * is pointed straight there; the junk then dies. All-or-nothing per method, verified on a copy.
     */
    static void unflattenPass(ClassNode cn, MethodNode mn) {
        if (hasEncrypted(mn) || keyLocals(mn).isEmpty()) return;
        if (DEBUG != null && !(cn.name + "." + mn.name).endsWith(DEBUG)) return;
        MethodNode work = cloneMethod(mn);
        String why;
        try { why = unflatten(cn, work); }
        catch (Throwable t) { why = String.valueOf(t); }
        if (why != null) { log.add("UNFLATTEN skip " + cn.name + "." + mn.name + mn.desc + " : " + why); return; }
        try {
            processMethod(cn, work);
            if (!computeMaxs(cn.name, work)) throw new IllegalStateException("does not analyse");
            new Analyzer<>(new BasicVerifier()).analyze(cn.name, work);
        } catch (Throwable t) { log.add("UNFLATTEN reverted " + cn.name + "." + mn.name + mn.desc + " : " + t); return; }
        mn.instructions = work.instructions; mn.tryCatchBlocks = work.tryCatchBlocks;
        mn.maxStack = work.maxStack; mn.maxLocals = work.maxLocals; mn.localVariables = null;
        stUnflattened++;
    }

    /** Returns null on success, otherwise why the method was left alone. */
    @SuppressWarnings("unchecked")
    static String unflatten(ClassNode cn, MethodNode mn) throws AnalyzerException {
        mn.maxStack = Math.max(mn.maxStack, 16) + 8;
        mn.maxLocals = Math.max(mn.maxLocals, maxLocalUsed(mn));
        Set<Integer> keys = keyLocals(mn);
        InsnList insns = mn.instructions;
        int n = insns.size();

        // 1. which instructions only compute / test / store the key
        Frame<SourceValue>[] src = new Analyzer<>(new SourceInterpreter()).analyze(cn.name, mn);
        Boolean[] kd = new Boolean[n];
        boolean[] junk = new boolean[n];
        for (int i = 0; i < n; i++) {
            AbstractInsnNode x = insns.get(i);
            int op = x.getOpcode();
            if (src[i] == null) continue;
            boolean sink = false;
            if (x instanceof VarInsnNode v && keys.contains(v.var) && op >= ISTORE && op <= ASTORE) {
                // The compiler can reuse an obfuscator state slot for an unrelated local after the
                // flattened dispatch. Only treat the store as part of the state machine when its
                // current value is actually derived from the state key.
                if (op == ISTORE && operandsKeyDerived(insns, src, i, kd, keys)) sink = true;
            } else if (x instanceof IincInsnNode v && keys.contains(v.var)) { junk[i] = true; continue; }
            else if ((x instanceof JumpInsnNode && op != GOTO && op != JSR) || x instanceof TableSwitchInsnNode || x instanceof LookupSwitchInsnNode)
                sink = operandsKeyDerived(insns, src, i, kd, keys);
            if (sink) markJunk(insns, src, i, junk);
        }
        for (int i = 0; i < n; i++) {
            AbstractInsnNode x = insns.get(i);
            if (src[i] != null && x instanceof VarInsnNode v && keys.contains(v.var) && x.getOpcode() == ILOAD
                    && !junk[i] && keyDerived(insns, src, i, kd, keys))
                return "key read by real code @" + i;
        }

        // 2. path-sensitive frames (key concrete) at every instruction
        ConstInterp in = new ConstInterp(cn.name);
        List<TryCatchBlockNode>[] handlers = handlers(mn);
        Map<FrameKey, Frame<CV>>[] states = new Map[n];
        Frame<CV>[] widened = new Frame[n];
        Deque<Object[]> work = new ArrayDeque<>();
        List<Integer> succ = new ArrayList<>();
        enqueue(states, widened, 0, entryFrame(cn.name, mn), in, work, keys);
        int guard = 0;
        while (!work.isEmpty()) {
            if (++guard > 3_000_000) return "path explosion";
            Object[] w = work.poll();
            int idx = (Integer) w[0];
            Frame<CV> f = (Frame<CV>) w[1];
            AbstractInsnNode insn = insns.get(idx);
            succ.clear();
            Frame<CV> after = step(insns, idx, f, in, succ);
            for (int s : succ) enqueue(states, widened, s, after, in, work, keys);
            if (handlers[idx] != null && insn.getOpcode() >= 0 && canThrow(insn)) for (TryCatchBlockNode t : handlers[idx])
                enqueue(states, widened, insns.indexOf(t.handler), handlerFrame(f, t), in, work, keys);
        }

        // 3. follow every real -> junk edge to its real exit
        Map<String, Integer> exit = new HashMap<>();      // edge id -> exit index
        Map<String, Object[]> edgeInfo = new HashMap<>(); // edge id -> {kind, from node / try block, to index}
        Map<TryCatchBlockNode, Integer> handlerExit = new HashMap<>();
        if (firstJunk(insns, junk, 0)) {
            Integer e = thread(insns, junk, entryFrame(cn.name, mn), 0, in);
            if (e == null) return "entry does not thread";
            exit.put("entry", e); edgeInfo.put("entry", new Object[]{"entry", null, 0});
        }
        for (int p = 0; p < n; p++) {
            AbstractInsnNode px = insns.get(p);
            if (px.getOpcode() < 0 || junk[p] || states[p] == null) continue;
            List<Frame<CV>> frames = new ArrayList<>(states[p].values());
            if (widened[p] != null) frames.add(widened[p]);
            for (Frame<CV> f : frames) {
                succ.clear();
                Frame<CV> after = step(insns, p, f, in, succ);
                for (int s : succ) {
                    if (!firstJunk(insns, junk, s)) continue;
                    String id = p + ">" + s;
                    Integer e = thread(insns, junk, after, s, in);
                    if (e == null) return "edge " + id + " does not thread";
                    Integer prev = exit.put(id, e);
                    if (prev != null && !prev.equals(e)) return "edge " + id + " exits differ";
                    edgeInfo.put(id, new Object[]{s == p + 1 && !(px instanceof JumpInsnNode j && insns.indexOf(j.label) == s) ? "fall" : "jump", px, s});
                }
                if (handlers[p] != null && canThrow(px)) for (TryCatchBlockNode t : handlers[p]) {
                    int h = insns.indexOf(t.handler);
                    if (!firstJunk(insns, junk, h)) continue;
                    Integer e = thread(insns, junk, handlerFrame(f, t), h, in);
                    if (e == null) return "handler @" + h + " does not thread";
                    Integer prev = handlerExit.put(t, e);
                    if (prev != null && !prev.equals(e)) return "handler @" + h + " exits differ";
                }
            }
        }
        if (exit.isEmpty() && handlerExit.isEmpty()) return "nothing to thread";

        // 4. rewrite: every such edge goes straight to its exit
        AbstractInsnNode[] arr = insns.toArray();
        Map<Integer, LabelNode> exitLabels = new HashMap<>();
        java.util.function.IntFunction<LabelNode> labelAt = e -> exitLabels.computeIfAbsent(e, k -> { LabelNode l = new LabelNode(); insns.insertBefore(arr[k], l); return l; });
        for (var en : exit.entrySet()) {
            Object[] info = edgeInfo.get(en.getKey());
            LabelNode target = labelAt.apply(en.getValue());
            switch ((String) info[0]) {
                case "entry" -> insns.insert(new JumpInsnNode(GOTO, target));
                case "fall" -> insns.insert((AbstractInsnNode) info[1], new JumpInsnNode(GOTO, target));
                default -> {
                    AbstractInsnNode px = (AbstractInsnNode) info[1];
                    LabelNode old = (LabelNode) arr[(Integer) info[2]];
                    if (px instanceof JumpInsnNode j && j.label == old) j.label = target;
                    if (px instanceof TableSwitchInsnNode ts) { if (ts.dflt == old) ts.dflt = target; ts.labels.replaceAll(l -> l == old ? target : l); }
                    if (px instanceof LookupSwitchInsnNode ls) { if (ls.dflt == old) ls.dflt = target; ls.labels.replaceAll(l -> l == old ? target : l); }
                }
            }
        }
        for (var en : handlerExit.entrySet()) en.getKey().handler = labelAt.apply(en.getValue());
        return null;
    }

    /** Whether the first real instruction at or after idx is junk. */
    static boolean firstJunk(InsnList insns, boolean[] junk, int idx) {
        while (idx < insns.size() && insns.get(idx).getOpcode() < 0) idx++;
        return idx < insns.size() && junk[idx];
    }

    /** Runs a concrete frame through junk until the first real instruction; null if a step is not decided. */
    static Integer thread(InsnList insns, boolean[] junk, Frame<CV> f, int idx, ConstInterp in) throws AnalyzerException {
        int height = f.getStackSize();
        List<Integer> succ = new ArrayList<>();
        for (int steps = 0; steps < 100_000; steps++) {
            if (idx >= insns.size()) { threadDebug("fell off end at " + idx); return null; }
            AbstractInsnNode x = insns.get(idx);
            if (x.getOpcode() >= 0 && x.getOpcode() != GOTO && !junk[idx]) {
                if (f.getStackSize() != height) threadDebug("stack height changed before real instruction @" + idx + ": " + height + " -> " + f.getStackSize());
                return f.getStackSize() == height ? idx : null;
            }
            succ.clear();
            f = step(insns, idx, f, in, succ);
            if (succ.size() != 1) {
                threadDebug("ambiguous edge at @" + idx + " opcode=" + x.getOpcode() + " successors=" + succ);
                return null;
            }
            idx = succ.get(0);
        }
        threadDebug("step limit exceeded");
        return null;
    }

    static void threadDebug(String message) {
        if (DEBUG != null) System.err.println("thread " + DEBUG + ": " + message);
    }

    /** Operands of insn i are all computed from key locals and constants only. */
    static boolean operandsKeyDerived(InsnList insns, Frame<SourceValue>[] src, int i, Boolean[] kd, Set<Integer> keys) {
        Frame<SourceValue> f = src[i];
        int k = pops(insns.get(i));
        if (k == 0 || k > f.getStackSize()) return false;
        for (int s = f.getStackSize() - k; s < f.getStackSize(); s++)
            for (AbstractInsnNode p : f.getStack(s).insns) if (!keyDerived(insns, src, insns.indexOf(p), kd, keys)) return false;
        return true;
    }

    static boolean keyDerived(InsnList insns, Frame<SourceValue>[] src, int i, Boolean[] kd, Set<Integer> keys) {
        if (kd[i] != null) return kd[i];
        kd[i] = false; // cycle guard
        AbstractInsnNode x = insns.get(i);
        int op = x.getOpcode();
        boolean r;
        if (x instanceof VarInsnNode v && op == ILOAD) r = keyDerivedLocal(insns, src, i, kd, keys, v.var);
        else if (intOf(x) != null) r = true;
        else if ((op >= IADD && op <= IXOR && (op - IADD) % 4 == 0) || op == ISHL || op == ISHR || op == IUSHR || op == IAND || op == IOR || op == IXOR
                || op == INEG || op == I2B || op == I2S || op == I2C
                || (x instanceof MethodInsnNode m && op == INVOKESTATIC && (opaque.containsKey(m.owner + "." + m.name + m.desc) || m.desc.equals("(II)I") && sandboxes.containsKey(m.owner))))
            r = src[i] != null && operandsKeyDerived(insns, src, i, kd, keys);
        else r = false;
        return kd[i] = r;
    }

    /**
     * Is this particular ILOAD still carrying the flattened state value? A local slot can be
     * reused for a real value later in the same method, so membership in keyLocals alone is not
     * enough. SourceInterpreter records the reaching ISTORE instructions on each local frame;
     * walk those definitions and require every one to store a key-derived expression.
     */
    static boolean keyDerivedLocal(InsnList insns, Frame<SourceValue>[] src, int loadIndex, Boolean[] kd, Set<Integer> keys, int local) {
        Frame<SourceValue> frame = src[loadIndex];
        if (frame == null || local >= frame.getLocals()) return false;
        SourceValue value = frame.getLocal(local);
        if (value.insns == null || value.insns.isEmpty()) return false;
        for (AbstractInsnNode definition : value.insns) {
            if (!(definition instanceof VarInsnNode store) || definition.getOpcode() != ISTORE) return false;
            int storeIndex = insns.indexOf(definition);
            if (storeIndex < 0 || !operandsKeyDerived(insns, src, storeIndex, kd, keys)) return false;
        }
        return true;
    }

    static void markJunk(InsnList insns, Frame<SourceValue>[] src, int i, boolean[] junk) {
        if (junk[i]) return;
        junk[i] = true;
        Frame<SourceValue> f = src[i];
        int k = pops(insns.get(i));
        for (int s = Math.max(0, f.getStackSize() - k); s < f.getStackSize(); s++)
            for (AbstractInsnNode p : f.getStack(s).insns) markJunk(insns, src, insns.indexOf(p), junk);
    }

    // ------------------------------------------------------------------ rewriting

    static boolean isJunkField(String name, String desc) {
        return name.equals("nothing_to_see_here") || (desc.equals("I") && name.matches("[A-Za-z0-9]{10}") && name.matches(".*[A-Z0-9].*"));
    }

    /** Drop junk-field init/assignments (Random(seed).nextInt(), ASCII-art arrays, xor'd instance junk). */
    static void stripJunkInit(ClassNode cn) {
        Set<String> junk = cn.fields.stream().filter(f -> isJunkField(f.name, f.desc)).map(f -> f.name).collect(Collectors.toSet());
        if (junk.isEmpty()) return;
        for (MethodNode mn : cn.methods) {
            for (AbstractInsnNode i = mn.instructions.getFirst(); i != null; ) {
                AbstractInsnNode next = i.getNext();
                if (i instanceof FieldInsnNode fi && fi.owner.equals(cn.name) && junk.contains(fi.name)) {
                    if (i.getOpcode() == PUTSTATIC) { mn.instructions.set(i, new InsnNode(POP)); stJunk++; }
                    else if (i.getOpcode() == PUTFIELD) { InsnList l = new InsnList(); l.add(new InsnNode(POP)); l.add(new InsnNode(POP)); mn.instructions.insert(i, l); mn.instructions.remove(i); stJunk++; }
                    else if (i.getOpcode() == GETSTATIC && fi.desc.equals("I")) { mn.instructions.set(i, new InsnNode(ICONST_0)); }
                    else if (i.getOpcode() == GETFIELD && fi.desc.equals("I")) { InsnList l = new InsnList(); l.add(new InsnNode(POP)); l.add(new InsnNode(ICONST_0)); mn.instructions.insert(i, l); mn.instructions.remove(i); }
                    else if (i.getOpcode() == GETSTATIC) {
                        // nothing_to_see_here[k] = "..."  ->  remove getstatic .. aastore
                        AbstractInsnNode e = i;
                        while (e != null && e.getOpcode() != AASTORE) e = e.getNext();
                        if (e != null) { next = e.getNext(); removeRange(mn.instructions, i, e); stJunk++; i = next; continue; }
                    }
                }
                i = next;
            }
        }
        cn.fields.removeIf(f -> junk.contains(f.name));
    }

    static void removeRange(InsnList l, AbstractInsnNode from, AbstractInsnNode to) {
        AbstractInsnNode i = from;
        while (true) { AbstractInsnNode n = i.getNext(); if (!(i instanceof LabelNode)) l.remove(i); if (i == to) break; i = n; }
    }

    static void processMethod(ClassNode cn, MethodNode mn) throws Exception {
        if (mn.instructions.size() == 0) return;
        for (int round = 0; round < 6; round++) {
            boolean changed = foldPass(cn, mn);
            changed |= fakeThrowPass(mn);
            changed |= peephole(mn);
            changed |= deadStores(mn);
            changed |= peephole(mn);
            if (!changed) break;
        }
        cleanupTryCatch(mn);
        for (int round = 0; round < 4; round++) {
            boolean changed = foldPass(cn, mn) | peephole(mn) | deadStores(mn);
            if (!Boolean.getBoolean("nostackify")) changed |= stackify(cn, mn);
            changed |= peephole(mn);
            if (!changed) break;
        }
        cleanupTryCatch(mn);
        normalizeHandlers(mn);
        mn.localVariables = null;
    }

    /**
     * Undo two handler disguises that break decompilers' finally/synchronized recovery:
     * a handler that is just `goto X` is pointed at X, and `catch (Throwable t)` whose handler stores t
     * and ends by rethrowing it (javac's finally / monitorexit shape) becomes a catch-all again.
     * Both are semantically identical rewrites.
     */
    static void normalizeHandlers(MethodNode mn) {
        for (TryCatchBlockNode t : mn.tryCatchBlocks) {
            for (int hop = 0; hop < 8; hop++) {
                AbstractInsnNode h = realNext(t.handler);
                if (!(h instanceof JumpInsnNode j) || h.getOpcode() != GOTO || j.label == t.handler) break;
                t.handler = j.label;
            }
            if (!"java/lang/Throwable".equals(t.type)) continue;
            AbstractInsnNode h = realNext(t.handler);
            if (!(h instanceof VarInsnNode st) || h.getOpcode() != ASTORE) continue;
            // straight-line handler body ending in `aload st.var; athrow`, without other uses of the exception
            boolean rethrows = false;
            for (AbstractInsnNode i = realNext(h); i != null; i = realNext(i)) {
                if (i.getOpcode() == ATHROW) { AbstractInsnNode p = realPrev(i); rethrows = p instanceof VarInsnNode v && p.getOpcode() == ALOAD && v.var == st.var; break; }
                if (i instanceof JumpInsnNode || i instanceof TableSwitchInsnNode || i instanceof LookupSwitchInsnNode
                        || (i.getOpcode() >= IRETURN && i.getOpcode() <= RETURN)) break;
                if (i instanceof VarInsnNode v && v.var == st.var && realNext(i) != null && realNext(i).getOpcode() != ATHROW) break;
            }
            if (rethrows) t.type = null;
        }
    }

    /** One analysis + rewrite using the computed constants. */
    static boolean foldPass(ClassNode cn, MethodNode mn) throws Exception {
        mn.maxStack = Math.max(mn.maxStack, 16) + 8;
        mn.maxLocals = Math.max(mn.maxLocals, maxLocalUsed(mn));
        Set<TryCatchBlockNode> entered = new HashSet<>();
        Frame<CV>[] fr = analyze(cn.name, mn, entered);
        AbstractInsnNode[] arr = mn.instructions.toArray();
        boolean changed = mn.tryCatchBlocks.removeIf(t -> !entered.contains(t));
        for (int i = 0; i < arr.length; i++) {
            AbstractInsnNode insn = arr[i];
            Frame<CV> f = fr[i];
            int op = insn.getOpcode();
            if (op < 0) continue;
            if (f == null) { // unreachable
                mn.instructions.remove(insn); stDead++; changed = true; continue;
            }
            Boolean cond = condition(insn, f);
            if (insn instanceof JumpInsnNode j && op != GOTO && cond != null) {
                InsnList l = new InsnList();
                int pops = (op >= IF_ICMPEQ && op <= IF_ACMPNE) ? 2 : 1;
                for (int p = 0; p < pops; p++) l.add(new InsnNode(POP));
                if (cond) l.add(new JumpInsnNode(GOTO, j.label));
                mn.instructions.insert(insn, l); mn.instructions.remove(insn);
                stFoldedJumps++; changed = true; continue;
            }
            if ((insn instanceof TableSwitchInsnNode || insn instanceof LookupSwitchInsnNode)
                    && f.getStack(f.getStackSize() - 1).c instanceof Integer kv) {
                LabelNode target;
                if (insn instanceof TableSwitchInsnNode ts) { int ix = kv - ts.min; target = ix >= 0 && ix < ts.labels.size() ? ts.labels.get(ix) : ts.dflt; }
                else { LookupSwitchInsnNode ls = (LookupSwitchInsnNode) insn; int ix = ls.keys.indexOf(kv); target = ix >= 0 ? ls.labels.get(ix) : ls.dflt; }
                InsnList l = new InsnList(); l.add(new InsnNode(POP)); l.add(new JumpInsnNode(GOTO, target));
                mn.instructions.insert(insn, l); mn.instructions.remove(insn);
                stFoldedJumps++; changed = true; continue;
            }
            // replace foldable calls / int loads with the constant result
            if (i + 1 < arr.length && fr[i + 1] != null && (insn instanceof MethodInsnNode || op == ILOAD)) {
                Frame<CV> nf = fr[i + 1];
                if (nf.getStackSize() == 0) continue;
                CV top = nf.getStack(nf.getStackSize() - 1);
                Object c = top.c;
                if (c == null || c instanceof byte[] || c instanceof Long) continue;
                if (insn instanceof MethodInsnNode m) {
                    if (Type.getReturnType(m.desc).getSort() == Type.VOID) continue;
                    InsnList l = new InsnList();
                    for (Type t : Type.getArgumentTypes(m.desc)) l.insert(new InsnNode(t.getSize() == 2 ? POP2 : POP));
                    l.add(push(c));
                    mn.instructions.insert(insn, l); mn.instructions.remove(insn);
                    if (c instanceof String) stStrings++;
                    changed = true;
                } else if (op == ILOAD && c instanceof Integer) {
                    mn.instructions.set(insn, push(c));
                    changed = true;
                }
            }
        }
        return changed;
    }

    static int maxLocalUsed(MethodNode mn) {
        int m = 0;
        for (AbstractInsnNode i : mn.instructions) {
            if (i instanceof VarInsnNode v) m = Math.max(m, v.var + 2);
            if (i instanceof IincInsnNode v) m = Math.max(m, v.var + 1);
        }
        return m;
    }

    static AbstractInsnNode push(Object c) {
        if (c instanceof Integer v) {
            if (v >= -1 && v <= 5) return new InsnNode(ICONST_0 + v);
            if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) return new IntInsnNode(BIPUSH, v);
            if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) return new IntInsnNode(SIPUSH, v);
        }
        return new LdcInsnNode(c);
    }

    static boolean isConstPush(AbstractInsnNode i) {
        int op = i.getOpcode();
        return (op >= ACONST_NULL && op <= SIPUSH) || (op == LDC && !(((LdcInsnNode) i).cst instanceof Long || ((LdcInsnNode) i).cst instanceof Double));
    }

    static Integer intOf(AbstractInsnNode i) {
        int op = i.getOpcode();
        if (op >= ICONST_M1 && op <= ICONST_5) return op - ICONST_0;
        if (op == BIPUSH || op == SIPUSH) return ((IntInsnNode) i).operand;
        if (op == LDC && ((LdcInsnNode) i).cst instanceof Integer v) return v;
        return null;
    }

    static boolean isSimple(AbstractInsnNode i) {
        return i != null && (intOf(i) != null || i.getOpcode() == ILOAD);
    }

    /** Calls with no side effects that the obfuscator leaves behind once their result is unused. */
    static boolean isPureCall(MethodInsnNode m) {
        String k = m.owner + "." + m.name + m.desc;
        return k.equals("java/nio/ByteBuffer.wrap([B)Ljava/nio/ByteBuffer;")
                || k.equals("java/nio/ByteBuffer.asCharBuffer()Ljava/nio/CharBuffer;")
                || k.equals("java/nio/CharBuffer.toString()Ljava/lang/String;")
                || (m.getOpcode() == INVOKESTATIC && m.desc.equals("()[B") && sandboxes.containsKey(m.owner));
    }

    static AbstractInsnNode realNext(AbstractInsnNode i) { do i = i.getNext(); while (i != null && i.getOpcode() < 0); return i; }
    static AbstractInsnNode realPrev(AbstractInsnNode i) { do i = i.getPrevious(); while (i != null && i.getOpcode() < 0 && !(i instanceof LabelNode)); return i; }

    static final Set<String> EXC_CTORS = Set.of("java/lang/RuntimeException", "java/io/IOException", "java/lang/IllegalAccessException",
            "java/lang/Exception", "java/lang/Throwable", "java/lang/IllegalStateException", "java/lang/IllegalArgumentException",
            "java/lang/NullPointerException", "java/lang/UnsupportedOperationException", "java/lang/ClassCastException",
            "java/lang/ArithmeticException", "java/lang/ArrayIndexOutOfBoundsException", "java/lang/Error");

    /** Labels nothing refers to (and line numbers / frames) only get in the way of pattern matching. */
    static void stripUnusedLabels(MethodNode mn) {
        Set<LabelNode> used = new HashSet<>();
        for (AbstractInsnNode i : mn.instructions) {
            if (i instanceof JumpInsnNode j) used.add(j.label);
            if (i instanceof TableSwitchInsnNode t) { used.add(t.dflt); used.addAll(t.labels); }
            if (i instanceof LookupSwitchInsnNode t) { used.add(t.dflt); used.addAll(t.labels); }
        }
        for (TryCatchBlockNode t : mn.tryCatchBlocks) { used.add(t.start); used.add(t.end); used.add(t.handler); }
        for (AbstractInsnNode i : mn.instructions.toArray())
            if (i instanceof LineNumberNode || i instanceof FrameNode || (i instanceof LabelNode ln && !used.contains(ln))) mn.instructions.remove(i);
    }

    static boolean peephole(MethodNode mn) {
        stripUnusedLabels(mn);
        boolean any = false, changed = true;
        InsnList l = mn.instructions;
        while (changed) {
            changed = false;
            for (AbstractInsnNode i = l.getFirst(); i != null; i = i.getNext()) {
                int op = i.getOpcode();
                AbstractInsnNode p = i.getPrevious();
                // const ; pop
                if (op == POP && p != null && (isConstPush(p) || p.getOpcode() == ILOAD || p.getOpcode() == ALOAD || p.getOpcode() == DUP)) {
                    l.remove(p); AbstractInsnNode n = i.getNext(); l.remove(i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue;
                }
                if (op == POP2 && p != null && (p.getOpcode() == LLOAD || p.getOpcode() == DLOAD || p.getOpcode() == LCONST_0 || p.getOpcode() == LCONST_1)) {
                    l.remove(p); AbstractInsnNode n = i.getNext(); l.remove(i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue;
                }
                // simple ; simple ; ixor ; pop  -> nothing
                if (op == POP && p != null && (p.getOpcode() == IXOR || p.getOpcode() == IADD || p.getOpcode() == ISUB)) {
                    AbstractInsnNode b1 = p.getPrevious(), b2 = b1 == null ? null : b1.getPrevious();
                    if (isSimple(b1) && isSimple(b2)) { AbstractInsnNode n = i.getNext(); removeRange(l, b2, i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue; }
                }
                // pure call whose result is discarded: unary -> keep receiver/arg and pop it; nullary -> drop
                if (op == POP && p instanceof MethodInsnNode pm && isPureCall(pm)) {
                    int argc = Type.getArgumentTypes(pm.desc).length + (pm.getOpcode() == INVOKESTATIC ? 0 : 1);
                    if (argc == 0) { AbstractInsnNode n = i.getNext(); l.remove(p); l.remove(i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue; }
                    if (argc == 1) { l.remove(p); changed = true; i = l.getFirst(); continue; }
                }
                // const ; anewarray/newarray ; pop
                if (op == POP && p != null && (p.getOpcode() == ANEWARRAY || p.getOpcode() == NEWARRAY) && p.getPrevious() != null && intOf(p.getPrevious()) != null) {
                    AbstractInsnNode n = i.getNext(); l.remove(p.getPrevious()); l.remove(p); l.remove(i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue;
                }
                // new Random(seed).nextInt() ; pop   (junk-field seeding)
                if (op == POP && p instanceof MethodInsnNode nx && nx.owner.equals("java/util/Random") && nx.name.equals("nextInt") && nx.desc.equals("()I")) {
                    AbstractInsnNode c1 = p.getPrevious(), c2 = c1 == null ? null : c1.getPrevious(), c3 = c2 == null ? null : c2.getPrevious(), c4 = c3 == null ? null : c3.getPrevious();
                    if (c1 instanceof MethodInsnNode ini && ini.name.equals("<init>") && ini.owner.equals("java/util/Random") && c2 != null && c2.getOpcode() == LDC
                            && c3 != null && c3.getOpcode() == DUP && c4 != null && c4.getOpcode() == NEW) {
                        AbstractInsnNode n = i.getNext(); removeRange(l, c4, i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue;
                    }
                }
                // pure byte[] generator call ; pop
                if (op == POP && p instanceof MethodInsnNode m && m.getOpcode() == INVOKESTATIC && m.desc.equals("()[B") && sandboxes.containsKey(m.owner)) {
                    l.remove(p); AbstractInsnNode n = i.getNext(); l.remove(i); i = n == null ? l.getLast() : n.getPrevious(); changed = true; if (i == null) break; continue;
                }
                // const const binop -> const ; const unary -> const
                if (p != null && intOf(p) != null) {
                    AbstractInsnNode pp = p.getPrevious();
                    Integer b = intOf(p);
                    if (pp != null && intOf(pp) != null && (op == IXOR || op == IADD || op == ISUB || op == IMUL || op == IAND || op == IOR || op == ISHL || op == ISHR || op == IUSHR)) {
                        int a = intOf(pp), r = switch (op) { case IXOR -> a ^ b; case IADD -> a + b; case ISUB -> a - b; case IMUL -> a * b;
                            case IAND -> a & b; case IOR -> a | b; case ISHL -> a << b; case ISHR -> a >> b; default -> a >>> b; };
                        AbstractInsnNode nn = push(r);
                        l.insert(i, nn); l.remove(pp); l.remove(p); l.remove(i); i = nn; changed = true; continue;
                    }
                    if (op == I2B || op == I2S || op == I2C || op == INEG) {
                        int r = switch (op) { case I2B -> (byte) (int) b; case I2S -> (short) (int) b; case I2C -> (char) (int) b; default -> -b; };
                        AbstractInsnNode nn = push(r);
                        l.insert(i, nn); l.remove(p); l.remove(i); i = nn; changed = true; continue;
                    }
                }
                // x ^ const ; pop  /  binop ; pop with one const side -> keep other side then pop
                if (op == POP && p != null && (p.getOpcode() == IXOR || p.getOpcode() == IADD || p.getOpcode() == ISUB)) {
                    AbstractInsnNode pp = p.getPrevious();
                    if (pp != null && intOf(pp) != null) { l.remove(pp); l.remove(p); changed = true; i = l.getFirst(); continue; }
                }
                // new Exc ; dup ; [ldc str] ; invokespecial <init> ; pop  -> nothing
                if (op == POP && p instanceof MethodInsnNode m && m.getOpcode() == INVOKESPECIAL && m.name.equals("<init>") && EXC_CTORS.contains(m.owner)) {
                    AbstractInsnNode a1 = p.getPrevious();
                    if (a1 != null && a1.getOpcode() == LDC && m.desc.equals("(Ljava/lang/String;)V")) a1 = a1.getPrevious();
                    if (a1 != null && a1.getOpcode() == DUP && a1.getPrevious() != null && a1.getPrevious().getOpcode() == NEW) {
                        AbstractInsnNode start = a1.getPrevious(), n = i.getNext();
                        removeRange(l, start, i); changed = true; i = n == null ? l.getLast() : n.getPrevious(); if (i == null) break; continue;
                    }
                }
                // new Exc(..) ; goto H   where H starts with pop  ->  goto past that pop
                if (op == GOTO && p instanceof MethodInsnNode m && m.getOpcode() == INVOKESPECIAL && m.name.equals("<init>") && EXC_CTORS.contains(m.owner)) {
                    AbstractInsnNode a1 = p.getPrevious();
                    if (a1 != null && a1.getOpcode() == LDC && m.desc.equals("(Ljava/lang/String;)V")) a1 = a1.getPrevious();
                    AbstractInsnNode tgt = realNext(((JumpInsnNode) i).label);
                    if ((m.desc.equals("()V") || m.desc.equals("(Ljava/lang/String;)V")) && a1 != null && a1.getOpcode() == DUP
                            && a1.getPrevious() != null && a1.getPrevious().getOpcode() == NEW && tgt != null && tgt.getOpcode() == POP) {
                        LabelNode after = new LabelNode();
                        l.insert(tgt, after);
                        AbstractInsnNode start = a1.getPrevious();
                        JumpInsnNode g = new JumpInsnNode(GOTO, after);
                        l.insertBefore(start, g);
                        removeRange(l, start, i);
                        i = g; changed = true; continue;
                    }
                }
                // goto to the very next real instruction
                if (op == GOTO) {
                    AbstractInsnNode t = ((JumpInsnNode) i).label, q = i.getNext();
                    boolean adjacent = false;
                    while (q != null && q.getOpcode() < 0) { if (q == t) { adjacent = true; break; } q = q.getNext(); }
                    if (adjacent) { AbstractInsnNode n = i.getNext(); l.remove(i); i = n.getPrevious() == null ? n : n.getPrevious(); changed = true; continue; }
                }
                if (op == NOP) { AbstractInsnNode n = i.getPrevious(); l.remove(i); i = n == null ? l.getFirst() : n; changed = true; if (i == null) break; }
            }
            any |= changed;
        }
        return any;
    }

    /** Stores to int locals that are never read again become pops. */
    static boolean deadStores(MethodNode mn) {
        Set<Integer> read = new HashSet<>();
        for (AbstractInsnNode i : mn.instructions) {
            if (i instanceof VarInsnNode v && v.getOpcode() >= ILOAD && v.getOpcode() <= ALOAD) read.add(v.var);
            if (i instanceof IincInsnNode v) read.add(v.var);
        }
        boolean changed = false;
        for (AbstractInsnNode i : mn.instructions.toArray()) {
            if (i instanceof VarInsnNode v && !read.contains(v.var)) {
                int op = v.getOpcode();
                if (op == ISTORE || op == FSTORE || op == ASTORE) { mn.instructions.set(i, new InsnNode(POP)); changed = true; }
                else if (op == LSTORE || op == DSTORE) { mn.instructions.set(i, new InsnNode(POP2)); changed = true; }
            }
        }
        return changed;
    }

    /**
     * `throw new X()` that is always caught by a local handler is turned into a goto to the handler.
     * Applies only when every instruction in the protected range is a known non-throwing one.
     */
    static boolean fakeThrowPass(MethodNode mn) {
        boolean changed = false;
        InsnList l = mn.instructions;
        for (AbstractInsnNode i : l.toArray()) {
            if (i.getOpcode() != ATHROW) continue;
            AbstractInsnNode init = realPrev(i);
            if (!(init instanceof MethodInsnNode m) || m.getOpcode() != INVOKESPECIAL || !EXC_CTORS.contains(m.owner)) continue;
            int idx = l.indexOf(i);
            for (TryCatchBlockNode t : mn.tryCatchBlocks) {
                if (l.indexOf(t.start) <= idx && idx < l.indexOf(t.end) && (t.type == null || catches(t.type, m.owner))) {
                    // the handler may first update the key (`const; istore k` pairs) before it drops the exception
                    List<AbstractInsnNode> prefix = new ArrayList<>();
                    AbstractInsnNode first = realNext(t.handler);
                    while (first != null && intOf(first) != null && realNext(first) != null && realNext(first).getOpcode() == ISTORE) {
                        prefix.add(first); prefix.add(realNext(first));
                        first = realNext(realNext(first));
                    }
                    AbstractInsnNode a1 = m.getPrevious();
                    if (a1 != null && a1.getOpcode() == LDC && m.desc.equals("(Ljava/lang/String;)V")) a1 = a1.getPrevious();
                    boolean simpleCtor = m.desc.equals("()V") || m.desc.equals("(Ljava/lang/String;)V");
                    boolean excUnused = first != null && (first.getOpcode() == POP || first.getOpcode() == ASTORE && !liveAfter(mn, first, ((VarInsnNode) first).var));
                    if (simpleCtor && excUnused
                            && a1 != null && a1.getOpcode() == DUP && a1.getPrevious() != null && a1.getPrevious().getOpcode() == NEW) {
                        // drop `new X(..)`, store a null where the handler would have stored the exception, skip the store
                        LabelNode after = new LabelNode();
                        l.insert(first, after);
                        AbstractInsnNode start = a1.getPrevious();
                        InsnList repl = new InsnList();
                        for (AbstractInsnNode x : prefix) repl.add(x.clone(Map.of()));
                        if (first.getOpcode() == ASTORE) { repl.add(new InsnNode(ACONST_NULL)); repl.add(new VarInsnNode(ASTORE, ((VarInsnNode) first).var)); }
                        repl.add(new JumpInsnNode(GOTO, after));
                        l.insertBefore(start, repl);
                        removeRange(l, start, i);
                    } else if (excUnused && prefix.isEmpty()) {
                        l.set(i, new JumpInsnNode(GOTO, t.handler));
                    } else if (excUnused) {
                        break;
                    } else {
                        break; // the handler uses the exception: a real throw (e.g. inside try-with-resources), keep it
                    }
                    stFakeThrows++; changed = true; break;
                }
            }
        }
        return changed;
    }

    /** Whether the value stored by `store` into var can be read on some path before var is overwritten. */
    static boolean liveAfter(MethodNode mn, AbstractInsnNode store, int var) {
        InsnList l = mn.instructions;
        List<TryCatchBlockNode>[] handlers = handlers(mn);
        Deque<Integer> work = new ArrayDeque<>();
        Set<Integer> seen = new HashSet<>();
        work.add(l.indexOf(store) + 1);
        while (!work.isEmpty()) {
            int idx = work.poll();
            if (idx >= l.size() || !seen.add(idx)) continue;
            AbstractInsnNode i = l.get(idx);
            int op = i.getOpcode();
            if (i instanceof VarInsnNode v && v.var == var) {
                if (op >= ILOAD && op <= ALOAD) return true;
                continue; // overwritten
            }
            if (i instanceof IincInsnNode v && v.var == var) return true;
            if (handlers[idx] != null) for (TryCatchBlockNode t : handlers[idx]) work.add(l.indexOf(t.handler));
            if (i instanceof JumpInsnNode j) { work.add(l.indexOf(j.label)); if (op == GOTO) continue; }
            else if (i instanceof TableSwitchInsnNode || i instanceof LookupSwitchInsnNode) { for (LabelNode ln : switchLabels(i)) work.add(l.indexOf(ln)); continue; }
            else if (op == ATHROW || (op >= IRETURN && op <= RETURN) || op == RET) continue;
            work.add(idx + 1);
        }
        return false;
    }

    static boolean loadsVar(MethodNode mn, int var) {
        for (AbstractInsnNode i : mn.instructions)
            if (i instanceof VarInsnNode v && v.var == var && v.getOpcode() >= ILOAD && v.getOpcode() <= ALOAD) return true;
        return false;
    }

    /**
     * The obfuscator spills every intermediate onto its own local (x = a; y = b; z = x * y).
     * When a local has exactly one store and one load in the same straight-line run, and the code
     * in between leaves the stack balanced above that value, the value can simply stay on the stack.
     */
    static boolean stackify(ClassNode cn, MethodNode mn) throws Exception {
        boolean any = false;
        for (int pass = 0; pass < 200; pass++) {
            InsnList l = mn.instructions;
            Map<Integer, List<VarInsnNode>> stores = new HashMap<>(), loads = new HashMap<>();
            Set<Integer> iinc = new HashSet<>();
            for (AbstractInsnNode i : l) {
                if (i instanceof VarInsnNode v) {
                    if (v.getOpcode() >= ISTORE && v.getOpcode() <= ASTORE) stores.computeIfAbsent(v.var, k -> new ArrayList<>()).add(v);
                    else if (v.getOpcode() >= ILOAD && v.getOpcode() <= ALOAD) loads.computeIfAbsent(v.var, k -> new ArrayList<>()).add(v);
                }
                if (i instanceof IincInsnNode v) iinc.add(v.var);
            }
            Set<LabelNode> targets = new HashSet<>();
            for (AbstractInsnNode i : l) {
                if (i instanceof JumpInsnNode j) targets.add(j.label);
                if (i instanceof TableSwitchInsnNode t) { targets.add(t.dflt); targets.addAll(t.labels); }
                if (i instanceof LookupSwitchInsnNode t) { targets.add(t.dflt); targets.addAll(t.labels); }
            }
            for (TryCatchBlockNode t : mn.tryCatchBlocks) { targets.add(t.start); targets.add(t.end); targets.add(t.handler); }
            int params = Type.getArgumentsAndReturnSizes(mn.desc) >> 2;
            if ((mn.access & ACC_STATIC) != 0) params--;
            Frame<CV>[] fr = analyze(cn.name, mn);
            List<int[]> chosen = new ArrayList<>();
            for (var e : stores.entrySet()) {
                int var = e.getKey();
                if (var < params || e.getValue().size() != 1 || iinc.contains(var)) continue;
                List<VarInsnNode> ld = loads.get(var);
                if (ld == null || ld.size() != 1) continue;
                VarInsnNode st = e.getValue().get(0), lo = ld.get(0);
                int p = l.indexOf(st), q = l.indexOf(lo);
                if (q <= p || fr[p] == null || fr[q] == null) continue;
                int base = fr[p].getStackSize() - 1; // depth once the value would stay
                boolean ok = fr[q].getStackSize() == base;
                for (int k = p + 1; ok && k < q; k++) {
                    AbstractInsnNode x = l.get(k);
                    if (x instanceof LabelNode ln && targets.contains(ln)) ok = false;
                    else if (x.getOpcode() >= 0 && (fr[k] == null || fr[k].getStackSize() - pops(x) < base)) ok = false;
                    else if (x instanceof JumpInsnNode || x instanceof TableSwitchInsnNode || x instanceof LookupSwitchInsnNode
                            || (x.getOpcode() >= IRETURN && x.getOpcode() <= RETURN) || x.getOpcode() == ATHROW) ok = false;
                }
                if (!ok) continue;
                boolean overlap = false;
                for (int[] c : chosen) if (!(q < c[0] || p > c[1])) { overlap = true; break; }
                if (!overlap) chosen.add(new int[]{p, q, var});
            }
            if (chosen.isEmpty()) break;
            AbstractInsnNode[] arr = l.toArray();
            for (int[] c : chosen) { l.remove(arr[c[0]]); l.remove(arr[c[1]]); }
            any = true;
        }
        return any;
    }

    /**
     * Upper bound on how many stack values an instruction reads (DUP-family counted at its deepest form).
     * stackify must check this, not just the height before the instruction: e.g. at height base+1 a DMUL
     * reads one value below base, which would be the kept value instead of its real operand.
     */
    static int pops(AbstractInsnNode i) {
        int op = i.getOpcode();
        if (i instanceof MethodInsnNode m) return Type.getArgumentTypes(m.desc).length + (op == INVOKESTATIC ? 0 : 1);
        if (i instanceof InvokeDynamicInsnNode d) return Type.getArgumentTypes(d.desc).length;
        if (i instanceof MultiANewArrayInsnNode m) return m.dims;
        switch (op) {
            case GETFIELD, PUTSTATIC, CHECKCAST, INSTANCEOF, NEWARRAY, ANEWARRAY, ARRAYLENGTH, ATHROW, MONITORENTER, MONITOREXIT,
                 IFEQ, IFNE, IFLT, IFGE, IFGT, IFLE, IFNULL, IFNONNULL, TABLESWITCH, LOOKUPSWITCH,
                 IRETURN, LRETURN, FRETURN, DRETURN, ARETURN, POP, DUP,
                 INEG, LNEG, FNEG, DNEG, I2L, I2F, I2D, L2I, L2F, L2D, F2I, F2L, F2D, D2I, D2L, D2F, I2B, I2C, I2S: return 1;
            case PUTFIELD, IF_ICMPEQ, IF_ICMPNE, IF_ICMPLT, IF_ICMPGE, IF_ICMPGT, IF_ICMPLE, IF_ACMPEQ, IF_ACMPNE,
                 IALOAD, LALOAD, FALOAD, DALOAD, AALOAD, BALOAD, CALOAD, SALOAD, LCMP, FCMPL, FCMPG, DCMPL, DCMPG,
                 POP2, DUP2, DUP_X1, SWAP: return 2;
            case IASTORE, LASTORE, FASTORE, DASTORE, AASTORE, BASTORE, CASTORE, SASTORE, DUP_X2, DUP2_X1: return 3;
            case DUP2_X2: return 4;
        }
        if (op >= ISTORE && op <= ASTORE) return 1;
        if (op >= IADD && op <= LXOR) return 2; // arithmetic / shift / logic binaries (negations handled above)
        return 0;                               // loads, constants, NEW, GETSTATIC, GOTO, IINC, RETURN, NOP
    }

    static boolean catches(String handlerType, String thrown) {
        if (handlerType.equals(thrown) || handlerType.equals("java/lang/Throwable") || handlerType.equals("java/lang/Exception")) return true;
        return handlerType.equals("java/lang/RuntimeException") && !thrown.equals("java/io/IOException") && !thrown.equals("java/lang/IllegalAccessException") && !thrown.equals("java/lang/Exception");
    }

    static void cleanupTryCatch(MethodNode mn) {
        InsnList l = mn.instructions;
        mn.tryCatchBlocks.removeIf(t -> {
            int s = l.indexOf(t.start), e = l.indexOf(t.end);
            if (s >= e) return true;
            for (int j = s; j < e; j++) {
                AbstractInsnNode i = l.get(j);
                int op = i.getOpcode();
                if (op < 0 || op == GOTO || isConstPush(i) || op == POP || op == DUP || op == NEW) continue;
                if (i instanceof MethodInsnNode m && m.getOpcode() == INVOKESPECIAL && EXC_CTORS.contains(m.owner)) continue;
                return false;
            }
            stFakeThrows++;
            return true;
        });
    }

    /** Remove decryptors / generators / helpers / static tables nothing references any more. */
    static void removeUnused(ClassNode cn) {
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<String> refs = new HashSet<>();
            for (ClassNode o : classes.values()) for (MethodNode m : o.methods) for (AbstractInsnNode i : m.instructions) {
                if (i instanceof MethodInsnNode mi && mi.owner.equals(cn.name)) refs.add(mi.name + mi.desc);
                if (i instanceof FieldInsnNode fi && fi.owner.equals(cn.name) && fi.getOpcode() != PUTSTATIC) refs.add(fi.name);
                if (i instanceof InvokeDynamicInsnNode d) for (Object b : d.bsmArgs) if (b instanceof Handle h && h.getOwner().equals(cn.name)) refs.add(h.getName() + h.getDesc());
            }
            for (Iterator<MethodNode> it = cn.methods.iterator(); it.hasNext(); ) {
                MethodNode m = it.next();
                if ((isDecryptor(m) || isByteArrayGen(m) || isIntHelper(m)) && (m.access & ACC_PRIVATE | ACC_STATIC) != 0 && !refs.contains(m.name + m.desc)) {
                    it.remove(); changed = true;
                }
            }
            for (Iterator<FieldNode> it = cn.fields.iterator(); it.hasNext(); ) {
                FieldNode f = it.next();
                if ((f.access & ACC_STATIC) != 0 && (f.desc.equals("[B") || f.desc.equals("Ljava/lang/String;") && f.name.matches("[a-z]{10}")) && !refs.contains(f.name)) {
                    it.remove(); changed = true;
                    for (MethodNode m : cn.methods) for (AbstractInsnNode i : m.instructions.toArray())
                        if (i instanceof FieldInsnNode fi && fi.owner.equals(cn.name) && fi.name.equals(f.name) && i.getOpcode() == PUTSTATIC) m.instructions.set(i, new InsnNode(POP));
                }
            }
        }
        for (MethodNode m : cn.methods) { try { for (int r = 0; r < 3; r++) if (!peephole(m) & !deadStores(m)) break; } catch (Throwable ignored) {} }
    }

    // ------------------------------------------------------------------ renaming / output

    /** Modules: first string passed to ModuleBase.<init> is the module name. */
    static Map<String, String> moduleRenames() {
        Map<String, String> r = new TreeMap<>();
        Set<String> used = new HashSet<>(classes.keySet());
        for (ClassNode cn : classes.values()) {
            if (!"need/clarity/modules/ModuleBase".equals(cn.superName)) continue;
            String simple = cn.name.substring(cn.name.lastIndexOf('/') + 1);
            if (simple.length() > 2) continue;
            for (MethodNode m : cn.methods) if (m.name.equals("<init>")) {
                String name = null;
                for (AbstractInsnNode i : m.instructions) {
                    if (i instanceof LdcInsnNode ld && ld.cst instanceof String s && name == null) name = s;
                    if (i instanceof MethodInsnNode mi && mi.name.equals("<init>") && mi.owner.equals(cn.superName)) break;
                }
                if (name == null) continue;
                String id = name.replaceAll("[^A-Za-z0-9]", "");
                if (id.isEmpty() || !Character.isJavaIdentifierStart(id.charAt(0))) id = "M" + id;
                String pkg = cn.name.substring(0, cn.name.lastIndexOf('/') + 1);
                String target = pkg + id;
                while (used.contains(target)) target += "_";
                used.add(target);
                r.put(cn.name, target);
                // nested/inner classes of it: keep as Outer$Inner
                for (ClassNode o : classes.values()) if (o.name.startsWith(cn.name + "$")) r.put(o.name, target + o.name.substring(cn.name.length()));
            }
        }
        return r;
    }

    /** Sets exact maxStack / maxLocals from a BasicInterpreter run. False if the method does not analyse cleanly. */
    static boolean computeMaxs(String owner, MethodNode mn) {
        if (mn.instructions.size() == 0) return true;
        int locals = Type.getArgumentsAndReturnSizes(mn.desc) >> 2;
        if ((mn.access & ACC_STATIC) != 0) locals--;
        for (AbstractInsnNode i : mn.instructions) {
            if (i instanceof VarInsnNode v) locals = Math.max(locals, v.var + (v.getOpcode() == LLOAD || v.getOpcode() == DLOAD || v.getOpcode() == LSTORE || v.getOpcode() == DSTORE ? 2 : 1));
            if (i instanceof IincInsnNode v) locals = Math.max(locals, v.var + 1);
        }
        mn.maxLocals = locals;
        mn.maxStack = 512;
        try {
            Frame<BasicValue>[] fr = new Analyzer<>(new BasicInterpreter()).analyze(owner, mn);
            int max = 0;
            for (Frame<BasicValue> f : fr) if (f != null) {
                int slots = 0;
                for (int i = 0; i < f.getStackSize(); i++) slots += f.getStack(i).getSize();
                max = Math.max(max, slots);
            }
            // the value an instruction leaves just before falling off into a return/throw is in the next frame,
            // but a value produced by the last instruction of a block that is never consumed is not: keep a margin of 1
            mn.maxStack = max + 1;
            return true;
        } catch (AnalyzerException e) {
            mn.maxStack = 64;
            return false;
        }
    }

    static void write(Path out, Map<String, String> renames) throws IOException {
        Remapper rm = new SimpleRemapper(renames);
        for (ClassNode cn : classes.values()) {
            ClassNode dst = new ClassNode();
            cn.accept(new ClassRemapper(dst, rm));
            boolean allExact = true;
            for (MethodNode m : dst.methods) allExact &= computeMaxs(dst.name, m);
            // ASM's COMPUTE_MAXS under-counts some handler-only stack slots, so exact values are used when we have them
            ClassWriter cw = new ClassWriter(allExact ? 0 : ClassWriter.COMPUTE_MAXS);
            byte[] b;
            try { dst.accept(cw); b = cw.toByteArray(); }
            catch (Throwable t) { log.add("WRITE FAIL " + cn.name + ": " + t); continue; }
            Path p = out.resolve(dst.name + ".class");
            Files.createDirectories(p.getParent());
            Files.write(p, b);
        }
        for (var e : resources.entrySet()) {
            Path p = out.resolve(e.getKey());
            Files.createDirectories(p.getParent());
            Files.write(p, e.getValue());
        }
    }
}
