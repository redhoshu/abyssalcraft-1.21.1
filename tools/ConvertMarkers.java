import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * 纯 JDK 的 NBT 读写 + 标记回填工具（不依赖 Minecraft 类）。
 *
 * 背景：本仓奥莫托城市模板在早期转换时把 structure_block 的 block entity 数据整块丢了，
 * 于是原作靠 metadata 驱动的「晶簇 / 能量基座 / 箱子战利品 / 遗迹商人」全部失效。
 * 本工具把 1.12.2 原版模板里的 metadata 按坐标回填进 1.21 模板；坐标上没有方块时补一个
 * structure_block 占位（palette 里没有该条目就追加）。
 *
 * 用法：
 *   java ConvertMarkers dump    <file>
 *   java ConvertMarkers markers <origDir>
 *   java ConvertMarkers inject  <origDir> <ourDir>
 */
public final class ConvertMarkers {

    static final String STRUCTURE_BLOCK = "minecraft:structure_block";

    // ---------------- NBT model ----------------
    static final class Tag {
        byte type;
        Object value;

        Tag(byte type, Object value) { this.type = type; this.value = value; }

        @SuppressWarnings("unchecked")
        Map<String, Tag> asCompound() { return (Map<String, Tag>) value; }

        @SuppressWarnings("unchecked")
        List<Tag> asList() { return (List<Tag>) value; }

        String asString() { return (String) value; }
    }

    static final class In {
        final DataInputStream in;
        In(InputStream is) { this.in = new DataInputStream(new BufferedInputStream(is)); }

        Tag readRoot() throws IOException {
            byte t = in.readByte();
            in.readUTF();
            return readTag(t);
        }

        Tag readTag(byte type) throws IOException {
            switch (type) {
                case 0: return new Tag((byte) 0, null);
                case 1: return new Tag(type, in.readByte());
                case 2: return new Tag(type, in.readShort());
                case 3: return new Tag(type, in.readInt());
                case 4: return new Tag(type, in.readLong());
                case 5: return new Tag(type, in.readFloat());
                case 6: return new Tag(type, in.readDouble());
                case 7: {
                    int len = in.readInt(); byte[] b = new byte[len]; in.readFully(b);
                    return new Tag(type, b);
                }
                case 8: return new Tag(type, in.readUTF());
                case 9: {
                    byte elem = in.readByte();
                    int len = in.readInt();
                    List<Tag> list = new ArrayList<>(len);
                    for (int i = 0; i < len; i++) list.add(readTag(elem));
                    return new Tag(type, list);
                }
                case 10: {
                    Map<String, Tag> map = new LinkedHashMap<>();
                    while (true) {
                        byte t = in.readByte();
                        if (t == 0) break;
                        String name = in.readUTF();
                        map.put(name, readTag(t));
                    }
                    return new Tag(type, map);
                }
                case 11: {
                    int len = in.readInt(); int[] a = new int[len];
                    for (int i = 0; i < len; i++) a[i] = in.readInt();
                    return new Tag(type, a);
                }
                case 12: {
                    int len = in.readInt(); long[] a = new long[len];
                    for (int i = 0; i < len; i++) a[i] = in.readLong();
                    return new Tag(type, a);
                }
                default: throw new IOException("unknown tag type " + type);
            }
        }
    }

    static final class Out {
        final DataOutputStream out;
        Out(OutputStream os) { this.out = new DataOutputStream(new BufferedOutputStream(os)); }

        void writeTag(Tag tag, String name) throws IOException {
            out.writeByte(tag.type);
            if (tag.type == 0) return;
            out.writeUTF(name);
            writePayload(tag);
        }

        @SuppressWarnings("unchecked")
        void writePayload(Tag tag) throws IOException {
            switch (tag.type) {
                case 1: out.writeByte((Byte) tag.value); break;
                case 2: out.writeShort((Short) tag.value); break;
                case 3: out.writeInt((Integer) tag.value); break;
                case 4: out.writeLong((Long) tag.value); break;
                case 5: out.writeFloat((Float) tag.value); break;
                case 6: out.writeDouble((Double) tag.value); break;
                case 7: {
                    byte[] b = (byte[]) tag.value;
                    out.writeInt(b.length); out.write(b); break;
                }
                case 8: out.writeUTF((String) tag.value); break;
                case 9: {
                    List<Tag> list = (List<Tag>) tag.value;
                    byte elem = list.isEmpty() ? 0 : list.get(0).type;
                    out.writeByte(elem);
                    out.writeInt(list.size());
                    for (Tag t : list) writePayload(t);
                    break;
                }
                case 10: {
                    Map<String, Tag> map = (Map<String, Tag>) tag.value;
                    for (Map.Entry<String, Tag> e : map.entrySet()) writeTag(e.getValue(), e.getKey());
                    out.writeByte(0);
                    break;
                }
                case 11: {
                    int[] a = (int[]) tag.value;
                    out.writeInt(a.length);
                    for (int v : a) out.writeInt(v);
                    break;
                }
                case 12: {
                    long[] a = (long[]) tag.value;
                    out.writeInt(a.length);
                    for (long v : a) out.writeLong(v);
                    break;
                }
                default: throw new IOException("unknown tag type " + tag.type);
            }
        }
    }

    static Tag readFile(Path p) throws IOException {
        try (InputStream is = new GZIPInputStream(Files.newInputStream(p))) {
            return new In(is).readRoot();
        }
    }

    static void writeFile(Path p, Tag root) throws IOException {
        try (OutputStream os = new GZIPOutputStream(Files.newOutputStream(p))) {
            Out out = new Out(os);
            out.writeTag(root, "");
            out.out.flush();
        }
    }

    static String posKey(Tag pos) {
        if (pos == null) return "";
        if (pos.type == 11) {
            int[] a = (int[]) pos.value;
            return a[0] + "," + a[1] + "," + a[2];
        }
        if (pos.type == 9) {
            List<Tag> l = pos.asList();
            return ((Integer) l.get(0).value) + "," + ((Integer) l.get(1).value) + "," + ((Integer) l.get(2).value);
        }
        return "";
    }

    static Tag intList(int x, int y, int z) {
        List<Tag> l = new ArrayList<>(3);
        l.add(new Tag((byte) 3, x));
        l.add(new Tag((byte) 3, y));
        l.add(new Tag((byte) 3, z));
        return new Tag((byte) 9, l);
    }

    static Map<String, String> readMarkers(Path file) throws IOException {
        Map<String, String> markers = new LinkedHashMap<>();
        Map<String, Tag> o = readFile(file).asCompound();
        Tag ob = o.get("blocks");
        if (ob == null || ob.type != 9) return markers;
        for (Tag t : ob.asList()) {
            Map<String, Tag> bc = t.asCompound();
            Tag nbt = bc.get("nbt");
            if (nbt == null || nbt.type != 10) continue;
            Tag meta = nbt.asCompound().get("metadata");
            if (meta == null || meta.type != 8) continue;
            String m = meta.asString();
            if (m.isEmpty()) continue;
            markers.put(posKey(bc.get("pos")), m);
        }
        return markers;
    }

    // ---------------- modes ----------------
    public static void main(String[] args) throws Exception {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");
        if (args.length == 2 && args[0].equals("dump")) {
            dump(Paths.get(args[1]), out);
        } else if (args.length == 2 && args[0].equals("markers")) {
            markers(Paths.get(args[1]), out);
        } else if (args.length == 2 && args[0].equals("names")) {
            names(Paths.get(args[1]), out);
        } else if (args.length == 3 && args[0].equals("audit")) {
            audit(Paths.get(args[1]), Paths.get(args[2]), out);
        } else if (args.length == 3 && args[0].equals("inject")) {
            inject(Paths.get(args[1]), Paths.get(args[2]), out);
        } else {
            out.println("usage: dump <file> | markers <origDir> | inject <origDir> <ourDir>");
        }
    }

    static void dump(Path p, PrintStream out) throws IOException {
        Map<String, Tag> c = readFile(p).asCompound();
        out.println("file=" + p.getFileName() + " keys=" + c.keySet());
        Tag blocks = c.get("blocks");
        Tag palette = c.get("palette");
        if (blocks != null && blocks.type == 9) {
            List<Tag> l = blocks.asList();
            int withNbt = 0;
            String sample = null;
            for (Tag t : l) {
                Map<String, Tag> bc = t.asCompound();
                if (bc.containsKey("nbt")) {
                    withNbt++;
                    if (sample == null) sample = posKey(bc.get("pos")) + "->" + bc.get("nbt").asCompound().get("metadata").asString();
                }
            }
            out.println("  blocks=" + l.size() + " withNbt=" + withNbt + " sample=" + sample);
            if (!l.isEmpty()) {
                Map<String, Tag> b0 = l.get(0).asCompound();
                out.println("  block[0] keys=" + b0.keySet() + " posType=" + (b0.get("pos") == null ? "null" : String.valueOf(b0.get("pos").type)));
            }
        }
        if (palette != null && palette.type == 9) {
            List<Tag> pl = palette.asList();
            out.println("  palette=" + pl.size());
            for (int i = 0; i < Math.min(3, pl.size()); i++) {
                Tag e = pl.get(i);
                out.println("    [" + i + "] type=" + e.type + " " + (e.type == 8 ? e.asString() : e.asCompound().keySet().toString()));
            }
        }
    }

    static void markers(Path dir, PrintStream out) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, "*.nbt")) {
            for (Path f : ds) files.add(f);
        }
        Collections.sort(files);
        for (Path f : files) {
            Map<String, String> m = readMarkers(f);
            Map<String, Integer> counts = new TreeMap<>();
            for (String v : m.values()) counts.merge(v, 1, Integer::sum);
            out.println(f.getFileName() + " (" + m.size() + ") -> " + counts);
        }
    }

    /** 打印模板 palette 的全部方块名。 */
    static void names(Path file, PrintStream out) throws IOException {
        Map<String, Tag> c = readFile(file).asCompound();
        Tag palette = c.get("palette");
        if (palette == null || palette.type != 9) { out.println("no palette"); return; }
        List<Tag> pl = palette.asList();
        out.println(file.getFileName() + " palette=" + pl.size());
        for (int i = 0; i < pl.size(); i++) out.println("  [" + i + "] " + paletteName(pl.get(i)));
    }

    /** 检查原作标记在目标模板里对应的位置上现在是什么方块。 */
    static void audit(Path origDir, Path ourDir, PrintStream out) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(origDir, "*.nbt")) {
            for (Path f : ds) files.add(f);
        }
        Collections.sort(files);
        for (Path orig : files) {
            Path ours = ourDir.resolve(orig.getFileName().toString());
            Map<String, String> markers = readMarkers(orig);
            if (markers.isEmpty() || !Files.exists(ours)) continue;
            Tag root = readFile(ours);
            List<Tag> palette = root.asCompound().get("palette").asList();
            Map<String, Tag> byPos = new HashMap<>();
            for (Tag t : root.asCompound().get("blocks").asList()) byPos.put(posKey(t.asCompound().get("pos")), t);
            Map<String, Integer> summary = new TreeMap<>();
            for (String pos : markers.keySet()) {
                Tag blk = byPos.get(pos);
                String name;
                if (blk == null) {
                    name = "<absent>";
                } else {
                    int state = (Integer) blk.asCompound().get("state").value;
                    name = paletteName(palette.get(state));
                }
                summary.merge(name, 1, Integer::sum);
            }
            out.println(ours.getFileName() + " markers=" + markers.size() + " -> " + summary);
        }
    }

    static String paletteName(Tag entry) {
        if (entry.type == 8) return entry.asString();
        if (entry.type == 10) {
            Tag n = entry.asCompound().get("Name");
            return n == null ? "?" : n.asString();
        }
        return "?";
    }

    static void inject(Path origDir, Path ourDir, PrintStream out) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(origDir, "*.nbt")) {
            for (Path f : ds) files.add(f);
        }
        Collections.sort(files);
        int total = 0;
        for (Path orig : files) {
            Path ours = ourDir.resolve(orig.getFileName().toString());
            if (!Files.exists(ours)) {
                out.println("SKIP no-target " + orig.getFileName());
                continue;
            }
            Map<String, String> markers = readMarkers(orig);
            if (markers.isEmpty()) {
                out.println("no-markers " + orig.getFileName());
                continue;
            }
            Tag root = readFile(ours);
            Map<String, Tag> c = root.asCompound();
            Tag paletteTag = c.get("palette");
            Tag blocksTag = c.get("blocks");
            if (paletteTag == null || paletteTag.type != 9 || blocksTag == null || blocksTag.type != 9) {
                out.println("BAD-FORMAT " + ours.getFileName());
                continue;
            }
            List<Tag> palette = paletteTag.asList();
            List<Tag> blocks = blocksTag.asList();

            int structureState = -1;
            for (int i = 0; i < palette.size(); i++) {
                Tag e = palette.get(i);
                String name;
                if (e.type == 8) {
                    name = e.asString();
                } else if (e.type == 10) {
                    Tag n = e.asCompound().get("Name");
                    name = n == null ? "" : n.asString();
                } else {
                    continue;
                }
                if (STRUCTURE_BLOCK.equals(name)) { structureState = i; break; }
            }
            if (structureState < 0) {
                Map<String, Tag> entry = new LinkedHashMap<>();
                entry.put("Name", new Tag((byte) 8, STRUCTURE_BLOCK));
                entry.put("Properties", new Tag((byte) 10, new LinkedHashMap<String, Tag>()));
                palette.add(new Tag((byte) 10, entry));
                structureState = palette.size() - 1;
            }

            Map<String, Tag> byPos = new HashMap<>();
            for (Tag t : blocks) byPos.put(posKey(t.asCompound().get("pos")), t);

            int filled = 0, appended = 0;
            for (Map.Entry<String, String> e : markers.entrySet()) {
                Tag existing = byPos.get(e.getKey());
                if (existing != null) {
                    Map<String, Tag> bc = existing.asCompound();
                    if (bc.containsKey("nbt")) continue;
                    Map<String, Tag> be = new LinkedHashMap<>();
                    be.put("id", new Tag((byte) 8, STRUCTURE_BLOCK));
                    be.put("metadata", new Tag((byte) 8, e.getValue()));
                    bc.put("nbt", new Tag((byte) 10, be));
                    filled++;
                } else {
                    String[] xyz = e.getKey().split(",");
                    Map<String, Tag> bc = new LinkedHashMap<>();
                    bc.put("pos", intList(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2])));
                    bc.put("state", new Tag((byte) 3, structureState));
                    Map<String, Tag> be = new LinkedHashMap<>();
                    be.put("id", new Tag((byte) 8, STRUCTURE_BLOCK));
                    be.put("metadata", new Tag((byte) 8, e.getValue()));
                    bc.put("nbt", new Tag((byte) 10, be));
                    Tag added = new Tag((byte) 10, bc);
                    blocks.add(added);
                    byPos.put(e.getKey(), added);
                    appended++;
                }
            }
            if (filled + appended > 0) {
                writeFile(ours, root);
                out.println("inject " + ours.getFileName() + " filled=" + filled + " appended=" + appended);
                total += filled + appended;
            } else {
                out.println("NO-CHANGE " + ours.getFileName());
            }
        }
        out.println("total=" + total);
    }
}
