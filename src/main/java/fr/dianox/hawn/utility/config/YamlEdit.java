package fr.dianox.hawn.utility.config;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Changes an option of a YAML file without writing the rest of it again (since 1.9.0): the comments, the order, the
 * blank lines and the quotes of the owner stay as they are. The YAML of Bukkit forgets the comments before 1.18.1.
 * <p>
 * Only the lines of the option are replaced, then the new text is read again: when it doesn't say exactly what it
 * should, the change is refused (IllegalStateException) and nothing is written.
 */
public final class YamlEdit {

	private static final Pattern PLAIN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
	private static final Pattern PLAIN_KEY = Pattern.compile("[A-Za-z_][A-Za-z0-9_-]*");
	private static final List<String> WORDS = Arrays.asList("y", "n", "yes", "no", "true", "false", "on", "off", "null");

	private final File file;
	private String text;
	private String eol = "\n";
	private boolean bom;

	private YamlEdit(File file, String content) {
		this.file = file;
		String t = content;
		if (t.startsWith("\uFEFF")) {
			bom = true;
			t = t.substring(1);
		}
		if (t.contains("\r\n")) {
			eol = "\r\n";
			t = t.replace("\r\n", "\n");
		}
		this.text = t;
	}

	/**
	 * The file as it is now on the disk. Refused when it is not UTF-8: its accents would be lost.
	 */
	public static YamlEdit read(File file) throws IOException {
		byte[] bytes = file.exists() ? Files.readAllBytes(file.toPath()) : new byte[0];
		return new YamlEdit(file, StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString());
	}

	static YamlEdit of(String content) {
		return new YamlEdit(null, content);
	}

	public String text() {
		return (bom ? "\uFEFF" : "") + (eol.equals("\n") ? text : text.replace("\n", eol));
	}

	/**
	 * Written beside the file, then moved over it: a crash never leaves half a file.
	 */
	public void save() throws IOException {
		Path target = file.toPath();
		Path temp = target.resolveSibling(file.getName() + ".tmp");
		Files.write(temp, text().getBytes(StandardCharsets.UTF_8));
		try {
			Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	/* ------------------------------------------------------------------ the changes */

	/**
	 * The option gets this value: a text, a number, true / false, a list or a section (Map). Added when it is missing.
	 */
	public YamlEdit set(Object value, String... path) {
		if (value == null) {
			return remove(path);
		}
		change(path, value, false);
		return this;
	}

	/**
	 * The option is taken out, with the comment written just above it. A section taken out leaves the comments above it:
	 * they often speak of the next ones too.
	 */
	public YamlEdit remove(String... path) {
		change(path, null, true);
		return this;
	}

	private void change(String[] path, Object value, boolean remove) {
		Object before;
		try {
			before = normal(new Yaml().load(text));
		} catch (RuntimeException e) {
			throw new IllegalStateException("the file has a YAML error", e);
		}
		Object expected = applied(before == null ? new LinkedHashMap<String, Object>() : before, path, 0, normal(value), remove);
		if (Objects.equals(before, expected)) {
			return;
		}

		String old = text;
		try {
			write(path, value, remove);
			Object after = normal(new Yaml().load(text));
			if (!Objects.equals(after == null ? new LinkedHashMap<String, Object>() : after, expected)) {
				throw new IllegalStateException("the option " + String.join(".", path) + " can't be changed safely");
			}
		} catch (IllegalStateException e) {
			text = old;
			throw e;
		} catch (RuntimeException e) {
			text = old;
			throw new IllegalStateException("the option " + String.join(".", path) + " can't be changed safely", e);
		}
	}

	// What the file must say after the change
	@SuppressWarnings("unchecked")
	private static Object applied(Object in, String[] path, int at, Object value, boolean remove) {
		if (at == path.length) {
			return value;
		}
		if (in != null && !(in instanceof Map)) {
			if (remove) return in;
			throw new IllegalStateException(String.join(".", Arrays.copyOf(path, at)) + " is not a section");
		}
		Map<String, Object> map = new LinkedHashMap<>(in == null ? Collections.<String, Object>emptyMap() : (Map<String, Object>) in);
		if (remove) {
			if (!map.containsKey(path[at])) return in;
			if (at == path.length - 1) {
				map.remove(path[at]);
				return map;
			}
		}
		map.put(path[at], applied(map.get(path[at]), path, at + 1, value, remove));
		return map;
	}

	private void write(String[] path, Object value, boolean remove) {
		Node node = new Yaml().compose(new StringReader(text));
		MappingNode parent = null;
		NodeTuple tuple = null;
		int depth = 0;
		while (depth < path.length && node instanceof MappingNode) {
			MappingNode map = (MappingNode) node;
			if (flow(map)) {
				// {a: 1, b: 2}: the whole section written again
				rewriteFlow(path, depth, value, remove);
				return;
			}
			NodeTuple next = find(map, path[depth]);
			parent = map;
			if (next == null) break;
			tuple = next;
			node = next.getValueNode();
			depth++;
		}

		if (depth == path.length) {
			if (remove) {
				delete(parent, tuple, path);
			} else {
				replace(tuple, value);
			}
			return;
		}
		if (remove) {
			return;
		}

		// Missing: the sections around it too when they are missing
		Object nested = value;
		for (int i = path.length - 1; i > depth; i--) {
			nested = Collections.singletonMap(path[i], nested);
		}
		if (node == null) {
			// An empty file, or only comments
			append(lines().size(), Collections.singletonMap(path[depth], nested), 0);
		} else if (node instanceof MappingNode) {
			MappingNode map = (MappingNode) node;
			append(last(map) + 1, Collections.singletonMap(path[depth], nested), column(map.getValue().get(0).getKeyNode().getStartMark()));
		} else if (tuple != null) {
			// "Items:" without anything under it
			replace(tuple, Collections.singletonMap(path[depth], nested));
		} else {
			throw new IllegalStateException("the file is not a list of options");
		}
	}

	@SuppressWarnings("unchecked")
	private void rewriteFlow(String[] path, int depth, Object value, boolean remove) {
		if (depth == 0) {
			throw new IllegalStateException("the file is written between { }");
		}
		Object section = normal(new Yaml().load(text));
		for (int i = 0; i < depth; i++) section = ((Map<String, Object>) section).get(path[i]);
		Object changed = applied(section, Arrays.copyOfRange(path, depth, path.length), 0, normal(value), remove);

		Node node = new Yaml().compose(new StringReader(text));
		NodeTuple tuple = null;
		for (int i = 0; i < depth; i++) {
			tuple = find((MappingNode) node, path[i]);
			node = tuple.getValueNode();
		}
		replace(tuple, changed);
	}

	private void append(int line, Map<String, ?> content, int indent) {
		List<String> lines = lines();
		// Not after the blank lines of the end of the file
		int at = Math.min(line, lines.size());
		if (at == lines.size()) {
			while (at > 0 && lines.get(at - 1).trim().isEmpty()) at--;
		}
		List<String> added = new ArrayList<>();
		block(added, content, indent);
		lines.addAll(at, added);
		text(lines);
	}

	private void delete(MappingNode parent, NodeTuple tuple, String[] path) {
		if (parent.getValue().size() == 1 && path.length > 1) {
			// The last option of a section: the section stays, empty
			Node node = new Yaml().compose(new StringReader(text));
			NodeTuple above = null;
			for (int i = 0; i < path.length - 1; i++) {
				above = find((MappingNode) node, path[i]);
				node = above.getValueNode();
			}
			replace(above, Collections.emptyMap());
			return;
		}
		List<String> lines = lines();
		int from = tuple.getKeyNode().getStartMark().getLine();
		int to = Math.max(from, last(tuple.getValueNode()));
		if (!(tuple.getValueNode() instanceof MappingNode)) {
			int indent = column(tuple.getKeyNode().getStartMark());
			// The comment of the option; the header of the file is not one
			int comment = from;
			while (comment > 0 && lines.get(comment - 1).trim().startsWith("#") && indent(lines.get(comment - 1)) == indent) comment--;
			if (comment > 0) from = comment;
		}
		lines.subList(from, to + 1).clear();
		text(lines);
	}

	private void replace(NodeTuple tuple, Object value) {
		List<String> lines = lines();
		Node old = tuple.getValueNode();
		int keyLine = tuple.getKeyNode().getStartMark().getLine();
		int keyIndent = column(tuple.getKeyNode().getStartMark());
		int startLine = old.getStartMark().getLine();
		int endLine = Math.max(keyLine, last(old));
		boolean oldBlock = startLine > keyLine && !(old instanceof ScalarNode);
		boolean newBlock = (value instanceof Collection && !((Collection<?>) value).isEmpty()) || (value instanceof Map && !((Map<?, ?>) value).isEmpty());

		if (oldBlock && old instanceof SequenceNode && !flow(old) && value instanceof Collection && newBlock
				&& replaceItems(lines, (SequenceNode) old, new ArrayList<Object>((Collection<?>) value))) {
			return;
		}

		List<String> added = new ArrayList<>();
		if (newBlock) {
			if (value instanceof Map) block(added, (Map<?, ?>) value, keyIndent + 2);
			else items(added, (Collection<?>) value, keyIndent);
		}

		if (oldBlock) {
			// What is written after the key (a comment) and under it stays
			lines.subList(startLine, endLine + 1).clear();
			if (newBlock) {
				lines.addAll(startLine, added);
			} else {
				int colon = colon(lines.get(keyLine), tuple);
				String key = lines.get(keyLine);
				lines.set(keyLine, key.substring(0, colon + 1) + " " + scalar(value) + key.substring(colon + 1));
			}
			text(lines);
			return;
		}

		if (startLine > keyLine) {
			// A text written under its key
			lines.subList(keyLine + 1, endLine + 1).clear();
			String key = lines.get(keyLine);
			int colon = colon(key, tuple);
			lines.set(keyLine, newBlock ? key : key.substring(0, colon + 1) + " " + scalar(value) + key.substring(colon + 1));
			lines.addAll(keyLine + 1, added);
			text(lines);
			return;
		}

		String line = lines.get(keyLine);
		int from = offset(line, old.getStartMark());
		// One line: what follows the value (a comment) stays
		String rest = endLine == keyLine && old.getEndMark().getLine() == keyLine ? line.substring(Math.min(line.length(), offset(line, old.getEndMark()))) : "";
		String start = line.substring(0, Math.min(from, line.length()));
		if (!newBlock) {
			start = (start.endsWith(" ") ? start : start + " ") + scalar(value);
		} else {
			start = rtrim(start);
		}
		if (!rest.isEmpty() && rest.charAt(0) != ' ' && !rest.trim().isEmpty()) rest = " " + rest;
		if (endLine > keyLine) lines.subList(keyLine + 1, endLine + 1).clear();
		lines.set(keyLine, rtrim(start + rest));
		lines.addAll(keyLine + 1, added);
		text(lines);
	}

	/**
	 * A list changed in one place (a line of a lore, an action): only the lines that differ are written.
	 */
	private boolean replaceItems(List<String> lines, SequenceNode old, List<Object> now) {
		List<Node> nodes = old.getValue();
		List<Object> before = new ArrayList<>();
		int dash = column(old.getStartMark());
		for (Node n : nodes) {
			String line = lines.get(n.getStartMark().getLine());
			// "-" alone on its line, or a list in a list: written again whole
			if (!(n instanceof ScalarNode) || indent(line) != dash || line.charAt(dash) != '-') return false;
			before.add(value((ScalarNode) n));
		}
		int start = 0;
		while (start < before.size() && start < now.size() && same(before.get(start), now.get(start))) start++;
		int end = 0;
		while (end < before.size() - start && end < now.size() - start
				&& same(before.get(before.size() - 1 - end), now.get(now.size() - 1 - end))) end++;

		int at;
		if (start < before.size() - end) {
			at = nodes.get(start).getStartMark().getLine();
			int to = last(nodes.get(before.size() - end - 1));
			lines.subList(at, to + 1).clear();
		} else {
			at = start < nodes.size() ? nodes.get(start).getStartMark().getLine() : last(nodes.get(nodes.size() - 1)) + 1;
		}
		List<String> added = new ArrayList<>();
		items(added, now.subList(start, now.size() - end), dash);
		lines.addAll(at, added);
		text(lines);
		return true;
	}

	private static Object value(ScalarNode n) {
		// The value of this item alone, as the YAML reads it (a number, true...)
		return n.getTag().getValue().endsWith(":str") ? n.getValue() : new Yaml().load(n.getValue());
	}

	private static boolean same(Object a, Object b) {
		return Objects.equals(a, b);
	}

	/* ------------------------------------------------------------------ where things are */

	private static NodeTuple find(MappingNode map, String key) {
		NodeTuple found = null;
		for (NodeTuple t : map.getValue()) {
			// The last one, as the YAML does when a key is written twice
			if (t.getKeyNode() instanceof ScalarNode && ((ScalarNode) t.getKeyNode()).getValue().equals(key)) found = t;
		}
		return found;
	}

	private boolean flow(Node n) {
		char c = at(n.getStartMark());
		return c == '{' || c == '[';
	}

	private char at(Mark mark) {
		List<String> lines = lines();
		if (mark.getLine() >= lines.size()) return '\n';
		String line = lines.get(mark.getLine());
		int offset = offset(line, mark);
		return offset < line.length() ? line.charAt(offset) : '\n';
	}

	// The last line written for this value (the end mark of a section is the start of the next one)
	private int last(Node n) {
		if (n instanceof MappingNode && !flow(n)) {
			int line = n.getStartMark().getLine();
			for (NodeTuple t : ((MappingNode) n).getValue()) {
				line = Math.max(line, Math.max(t.getKeyNode().getEndMark().getLine(), last(t.getValueNode())));
			}
			return line;
		}
		if (n instanceof SequenceNode && !flow(n)) {
			int line = n.getStartMark().getLine();
			for (Node item : ((SequenceNode) n).getValue()) line = Math.max(line, last(item));
			return line;
		}
		int line = n.getEndMark().getLine();
		char c = at(n.getStartMark());
		if (n instanceof ScalarNode && (c == '|' || c == '>')) {
			List<String> lines = lines();
			if (line >= lines.size() || n.getEndMark().getColumn() == 0) line--;
			while (line > n.getStartMark().getLine() && lines.get(line).trim().isEmpty()) line--;
		}
		return line;
	}

	private int column(Mark mark) {
		List<String> lines = lines();
		return mark.getLine() < lines.size() ? offset(lines.get(mark.getLine()), mark) : mark.getColumn();
	}

	// The columns of the YAML count an emoji as one
	private static int offset(String line, Mark mark) {
		int points = line.codePointCount(0, line.length());
		return line.offsetByCodePoints(0, Math.min(points, mark.getColumn()));
	}

	private static int colon(String line, NodeTuple tuple) {
		return line.indexOf(':', offset(line, tuple.getKeyNode().getEndMark()));
	}

	private static int indent(String line) {
		int i = 0;
		while (i < line.length() && line.charAt(i) == ' ') i++;
		return i;
	}

	private static String rtrim(String s) {
		int end = s.length();
		while (end > 0 && s.charAt(end - 1) == ' ') end--;
		return s.substring(0, end);
	}

	private List<String> lines() {
		List<String> lines = new ArrayList<>(Arrays.asList(text.split("\n", -1)));
		// The end of the last line is not a line
		if (lines.get(lines.size() - 1).isEmpty()) lines.remove(lines.size() - 1);
		return lines;
	}

	private void text(List<String> lines) {
		text = lines.isEmpty() ? "" : String.join("\n", lines) + "\n";
	}

	/* ------------------------------------------------------------------ how things are written */

	private static void block(List<String> out, Map<?, ?> map, int indent) {
		String space = spaces(indent);
		for (Map.Entry<?, ?> e : map.entrySet()) {
			Object v = e.getValue();
			String key = space + key(String.valueOf(e.getKey())) + ":";
			if (v instanceof Map && !((Map<?, ?>) v).isEmpty()) {
				out.add(key);
				block(out, (Map<?, ?>) v, indent + 2);
			} else if (v instanceof Collection && !((Collection<?>) v).isEmpty()) {
				out.add(key);
				items(out, (Collection<?>) v, indent);
			} else {
				out.add(v == null ? key : key + " " + scalar(v));
			}
		}
	}

	private static void items(List<String> out, Collection<?> list, int indent) {
		for (Object o : list) out.add(spaces(indent) + "- " + scalar(o));
	}

	private static String spaces(int n) {
		char[] c = new char[n];
		Arrays.fill(c, ' ');
		return new String(c);
	}

	private static String key(String key) {
		return PLAIN_KEY.matcher(key).matches() && !WORDS.contains(key.toLowerCase(Locale.ROOT)) ? key : quoted(key);
	}

	private static String scalar(Object v) {
		if (v == null) return "null";
		if (v instanceof Number || v instanceof Boolean) return v.toString();
		if (v instanceof Map) {
			List<String> parts = new ArrayList<>();
			for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) parts.add(key(String.valueOf(e.getKey())) + ": " + scalar(e.getValue()));
			return "{" + String.join(", ", parts) + "}";
		}
		if (v instanceof Collection) {
			List<String> parts = new ArrayList<>();
			for (Object o : (Collection<?>) v) parts.add(scalar(o));
			return "[" + String.join(", ", parts) + "]";
		}
		String s = v.toString();
		return PLAIN.matcher(s).matches() && !WORDS.contains(s.toLowerCase(Locale.ROOT)) ? s : quoted(s);
	}

	private static String quoted(String s) {
		boolean special = false;
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c < 0x20 || (c >= 0x7F && c < 0xA0) || c == '\u2028' || c == '\u2029' || c == '\uFEFF') special = true;
		}
		if (!special) {
			return "'" + s.replace("'", "''") + "'";
		}
		StringBuilder out = new StringBuilder("\"");
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '"' || c == '\\') out.append('\\').append(c);
			else if (c == '\n') out.append("\\n");
			else if (c == '\t') out.append("\\t");
			else if (c < 0x20 || (c >= 0x7F && c < 0xA0) || c == '\u2028' || c == '\u2029' || c == '\uFEFF') out.append(String.format("\\u%04x", (int) c));
			else out.append(c);
		}
		return out.append('"').toString();
	}

	// The keys as texts, as Bukkit reads them (1: becomes "1")
	private static Object normal(Object o) {
		if (o instanceof Map) {
			Map<String, Object> out = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : ((Map<?, ?>) o).entrySet()) out.put(String.valueOf(e.getKey()), normal(e.getValue()));
			return out;
		}
		if (o instanceof Collection) {
			List<Object> out = new ArrayList<>();
			for (Object v : (Collection<?>) o) out.add(normal(v));
			return out;
		}
		return o;
	}
}
