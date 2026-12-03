import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Builds the 1.21.11 rename layer (#279): a tiny v2 file, official -> named, that gives 1.21.11 classes and
 * members their 26.x names on top of Mojang's official mappings, so the shared 26.x code compiles against 1.21.11.
 *
 * Usage: java scripts/RenameLayer.java <renames.txt> <client_mappings.txt> <client.jar> <output.tiny>
 *
 * The rename list uses 1.21.11's Mojang names, one rename per line ("#" starts a comment):
 *   class  net.minecraft.client.gui.GuiGraphics  net.minecraft.client.gui.GuiGraphicsExtractor
 *   method net.minecraft.client.gui.GuiGraphics  drawString  text          (every overload)
 *   method net.minecraft.client.gui.GuiGraphics  drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V  text
 *   field  net.minecraft.world.level.ChunkPos  x  x0
 * A method rename covers every class in the hierarchy that declares the same method, so overrides stay consistent.
 */
public class RenameLayer {
	record Member(String name, String desc) {
	}

	// Mojang (named) -> official class names, and per official class: official member -> named name.
	static final Map<String, String> namedToOfficial = new HashMap<>();
	static final Map<String, String> officialToNamed = new HashMap<>();
	static final Map<String, Map<Member, String>> methods = new HashMap<>();
	static final Map<String, Map<Member, String>> fields = new HashMap<>();
	// Official class -> its direct supertypes (official), read from the jar.
	static final Map<String, List<String>> supers = new HashMap<>();

	public static void main(String[] args) throws IOException {
		if (args.length != 4) {
			throw new IllegalArgumentException("Usage: java scripts/RenameLayer.java <renames.txt> <client_mappings.txt> <client.jar> <output.tiny>");
		}
		readProguard(Path.of(args[1]));
		readHierarchy(Path.of(args[2]));

		Map<String, String> classRenames = new TreeMap<>();
		// Official class -> official member -> new named name.
		Map<String, Map<Member, String>> methodRenames = new TreeMap<>();
		Map<String, Map<Member, String>> fieldRenames = new TreeMap<>();
		List<String> problems = new ArrayList<>();

		int lineNumber = 0;
		for (String raw : Files.readAllLines(Path.of(args[0]), StandardCharsets.UTF_8)) {
			lineNumber++;
			String line = raw.replaceAll("#.*", "").trim();
			if (line.isEmpty()) {
				continue;
			}
			String[] parts = line.split("\\s+");
			String where = "line " + lineNumber + " (" + line + ")";
			String owner = parts.length > 1 ? namedToOfficial.get(parts[1].replace('.', '/')) : null;
			if (owner == null) {
				problems.add(where + ": no 1.21.11 class " + (parts.length > 1 ? parts[1] : ""));
				continue;
			}
			switch (parts[0]) {
				case "class" -> {
					if (parts.length != 3) {
						problems.add(where + ": expected class <old> <new>");
						continue;
					}
					classRenames.put(owner, parts[2].replace('.', '/'));
				}
				case "method" -> {
					if (parts.length != 4) {
						problems.add(where + ": expected method <owner> <name>[(desc)] <new>");
						continue;
					}
					String name = parts[2];
					String desc = null;
					int paren = name.indexOf('(');
					if (paren >= 0) {
						desc = officialDesc(name.substring(paren));
						name = name.substring(0, paren);
					}
					int matched = 0;
					for (Map.Entry<Member, String> method : methods.getOrDefault(owner, Map.of()).entrySet()) {
						if (!method.getValue().equals(name) || desc != null && !method.getKey().desc().equals(desc)) {
							continue;
						}
						matched++;
						for (String declaring : overrideGroup(owner, method.getKey())) {
							methodRenames.computeIfAbsent(declaring, key -> new TreeMap<>(RenameLayer::compare)).put(method.getKey(), parts[3]);
						}
					}
					if (matched == 0) {
						problems.add(where + ": " + parts[1] + " has no method " + parts[2]);
					}
				}
				case "field" -> {
					if (parts.length != 4) {
						problems.add(where + ": expected field <owner> <name> <new>");
						continue;
					}
					int matched = 0;
					for (Map.Entry<Member, String> field : fields.getOrDefault(owner, Map.of()).entrySet()) {
						if (field.getValue().equals(parts[2])) {
							matched++;
							fieldRenames.computeIfAbsent(owner, key -> new TreeMap<>(RenameLayer::compare)).put(field.getKey(), parts[3]);
						}
					}
					if (matched == 0) {
						problems.add(where + ": " + parts[1] + " has no field " + parts[2]);
					}
				}
				default -> problems.add(where + ": unknown kind " + parts[0]);
			}
		}

		// A renamed method must not land on a name and descriptor the class already uses.
		for (Map.Entry<String, Map<Member, String>> entry : methodRenames.entrySet()) {
			Map<Member, String> declared = methods.getOrDefault(entry.getKey(), Map.of());
			for (Map.Entry<Member, String> rename : entry.getValue().entrySet()) {
				for (Map.Entry<Member, String> other : declared.entrySet()) {
					String otherName = entry.getValue().getOrDefault(other.getKey(), other.getValue());
					if (!other.getKey().equals(rename.getKey()) && otherName.equals(rename.getValue())
						&& other.getKey().desc().equals(rename.getKey().desc())) {
						problems.add("renaming " + officialToNamed.get(entry.getKey()) + "." + declared.get(rename.getKey())
							+ " to " + rename.getValue() + " clashes with an existing method");
					}
				}
			}
		}
		if (!problems.isEmpty()) {
			problems.forEach(System.err::println);
			System.exit(1);
		}

		// Nested classes move with their outer class unless the list renames them itself.
		Map<String, String> outerRenames = new TreeMap<>();
		classRenames.forEach((official, named) -> outerRenames.put(officialToNamed.get(official), named));
		for (Map.Entry<String, String> entry : officialToNamed.entrySet()) {
			String named = entry.getValue();
			int nest = named.indexOf('$');
			if (nest < 0 || classRenames.containsKey(entry.getKey())) {
				continue;
			}
			String newOuter = outerRenames.get(named.substring(0, nest));
			if (newOuter != null) {
				classRenames.put(entry.getKey(), newOuter + named.substring(nest));
			}
		}

		Set<String> classes = new TreeSet<>();
		classes.addAll(classRenames.keySet());
		classes.addAll(methodRenames.keySet());
		classes.addAll(fieldRenames.keySet());
		StringBuilder out = new StringBuilder("tiny\t2\t0\tofficial\tnamed\n");
		for (String official : classes) {
			out.append("c\t").append(official).append('\t').append(classRenames.getOrDefault(official, officialToNamed.get(official))).append('\n');
			fieldRenames.getOrDefault(official, Map.of()).forEach((field, name) ->
				out.append("\tf\t").append(field.desc()).append('\t').append(field.name()).append('\t').append(name).append('\n'));
			methodRenames.getOrDefault(official, Map.of()).forEach((method, name) ->
				out.append("\tm\t").append(method.desc()).append('\t').append(method.name()).append('\t').append(name).append('\n'));
		}
		Files.writeString(Path.of(args[3]), out, StandardCharsets.UTF_8);
		System.out.println("Wrote " + args[3] + ": " + classRenames.size() + " classes, "
			+ methodRenames.values().stream().mapToInt(Map::size).sum() + " methods, "
			+ fieldRenames.values().stream().mapToInt(Map::size).sum() + " fields renamed.");
	}

	static int compare(Member a, Member b) {
		int byName = a.name().compareTo(b.name());
		return byName != 0 ? byName : a.desc().compareTo(b.desc());
	}

	// Every class related to owner by inheritance that declares the same official method: they all must be renamed.
	static Set<String> overrideGroup(String owner, Member method) {
		Set<String> group = new HashSet<>();
		List<String> pending = new ArrayList<>(List.of(owner));
		while (!pending.isEmpty()) {
			String current = pending.removeLast();
			if (!group.add(current)) {
				continue;
			}
			for (String ancestor : ancestors(current)) {
				if (methods.getOrDefault(ancestor, Map.of()).containsKey(method)) {
					pending.add(ancestor);
				}
			}
			for (Map.Entry<String, Map<Member, String>> other : methods.entrySet()) {
				if (other.getValue().containsKey(method) && !group.contains(other.getKey()) && ancestors(other.getKey()).contains(current)) {
					pending.add(other.getKey());
				}
			}
		}
		return group;
	}

	static final Map<String, Set<String>> ancestorCache = new HashMap<>();

	static Set<String> ancestors(String type) {
		Set<String> cached = ancestorCache.get(type);
		if (cached != null) {
			return cached;
		}
		Set<String> result = new HashSet<>();
		for (String parent : supers.getOrDefault(type, List.of())) {
			result.add(parent);
			result.addAll(ancestors(parent));
		}
		ancestorCache.put(type, result);
		return result;
	}

	static void readProguard(Path path) throws IOException {
		List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
		for (String line : lines) {
			if (!line.startsWith(" ") && !line.startsWith("#") && line.endsWith(":")) {
				String[] parts = line.substring(0, line.length() - 1).split(" -> ");
				String named = parts[0].replace('.', '/');
				String official = parts[1].replace('.', '/');
				namedToOfficial.put(named, official);
				officialToNamed.put(official, named);
			}
		}
		String official = null;
		for (String line : lines) {
			if (line.startsWith("#")) {
				continue;
			}
			if (!line.startsWith(" ")) {
				official = line.endsWith(":") ? namedToOfficial.get(line.split(" -> ")[0].replace('.', '/')) : null;
				continue;
			}
			if (official == null || line.trim().startsWith("#")) {
				continue;
			}
			String[] parts = line.trim().split(" -> ");
			String left = parts[0].replaceFirst("^\\d+:\\d+:", "");
			String obfuscated = parts[1];
			int space = left.indexOf(' ');
			String type = left.substring(0, space);
			String rest = left.substring(space + 1);
			int paren = rest.indexOf('(');
			if (paren < 0) {
				fields.computeIfAbsent(official, key -> new LinkedHashMap<>()).put(new Member(obfuscated, typeDesc(type)), rest);
			} else {
				String name = rest.substring(0, paren);
				String params = rest.substring(paren + 1, rest.indexOf(')'));
				StringBuilder desc = new StringBuilder("(");
				if (!params.isEmpty()) {
					for (String param : params.split(",")) {
						desc.append(typeDesc(param));
					}
				}
				desc.append(')').append(typeDesc(type));
				methods.computeIfAbsent(official, key -> new LinkedHashMap<>()).put(new Member(obfuscated, desc.toString()), name);
			}
		}
	}

	// A Java type in Mojang names (int[], net.minecraft.Foo) as an official descriptor.
	static String typeDesc(String type) {
		String prefix = "";
		while (type.endsWith("[]")) {
			prefix += "[";
			type = type.substring(0, type.length() - 2);
		}
		String base = switch (type) {
			case "void" -> "V";
			case "boolean" -> "Z";
			case "byte" -> "B";
			case "char" -> "C";
			case "short" -> "S";
			case "int" -> "I";
			case "long" -> "J";
			case "float" -> "F";
			case "double" -> "D";
			default -> {
				String internal = type.replace('.', '/');
				yield "L" + namedToOfficial.getOrDefault(internal, internal) + ";";
			}
		};
		return prefix + base;
	}

	// A descriptor in Mojang names as an official descriptor.
	static String officialDesc(String desc) {
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < desc.length(); i++) {
			char c = desc.charAt(i);
			if (c == 'L') {
				int end = desc.indexOf(';', i);
				String internal = desc.substring(i + 1, end);
				out.append('L').append(namedToOfficial.getOrDefault(internal, internal)).append(';');
				i = end;
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	static void readHierarchy(Path jar) throws IOException {
		try (ZipFile zip = new ZipFile(jar.toFile())) {
			for (ZipEntry entry : zip.stream().toList()) {
				if (!entry.getName().endsWith(".class")) {
					continue;
				}
				try (InputStream in = zip.getInputStream(entry)) {
					readClass(new DataInputStream(in));
				}
			}
		}
	}

	// Reads just enough of a class file for its name, superclass and interfaces.
	static void readClass(DataInputStream in) throws IOException {
		in.readInt();
		in.readUnsignedShort();
		in.readUnsignedShort();
		int count = in.readUnsignedShort();
		String[] utf8 = new String[count];
		int[] classNames = new int[count];
		for (int i = 1; i < count; i++) {
			int tag = in.readUnsignedByte();
			switch (tag) {
				case 1 -> utf8[i] = in.readUTF();
				case 7 -> classNames[i] = in.readUnsignedShort();
				case 8, 16, 19, 20 -> in.readUnsignedShort();
				case 15 -> {
					in.readUnsignedByte();
					in.readUnsignedShort();
				}
				case 3, 4, 9, 10, 11, 12, 17, 18 -> in.readInt();
				case 5, 6 -> {
					in.readLong();
					i++;
				}
				default -> throw new IOException("Unknown constant pool tag " + tag);
			}
		}
		in.readUnsignedShort();
		String name = utf8[classNames[in.readUnsignedShort()]];
		int superIndex = in.readUnsignedShort();
		List<String> parents = new ArrayList<>();
		if (superIndex != 0) {
			parents.add(utf8[classNames[superIndex]]);
		}
		int interfaces = in.readUnsignedShort();
		for (int i = 0; i < interfaces; i++) {
			parents.add(utf8[classNames[in.readUnsignedShort()]]);
		}
		supers.put(name, parents);
	}
}
