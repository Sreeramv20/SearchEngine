package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import edu.usfca.cs272.InvertedIndex.SearchResult;

/**
 * Outputs several simple data structures in "pretty" JSON format where newlines
 * are used to separate elements and nested elements are indented using spaces.
 *
 * Warning: This class is not thread-safe. If multiple threads access this class
 * concurrently, access must be synchronized externally.
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class JsonWriter {
	/**
	 * Indents the writer by the specified number of times. Does nothing if the
	 * indentation level is 0 or less.
	 *
	 * @param writer the writer to use
	 * @param indent the number of times to indent
	 * @throws IOException if an IO error occurs
	 */
	public static void writeIndent(Writer writer, int indent) throws IOException {
		while (indent-- > 0) {
			writer.write("  ");
		}
	}

	/**
	 * Indents and then writes the String element.
	 *
	 * @param element the element to write
	 * @param writer  the writer to use
	 * @param indent  the number of times to indent
	 * @throws IOException if an IO error occurs
	 */
	public static void writeIndent(String element, Writer writer, int indent) throws IOException {
		writeIndent(writer, indent);
		writer.write(element);
	}

	/**
	 * Indents and then writes the text element surrounded by {@code " "} quotation
	 * marks.
	 *
	 * @param element the element to write
	 * @param writer  the writer to use
	 * @param indent  the number of times to indent
	 * @throws IOException if an IO error occurs
	 */
	public static void writeQuote(String element, Writer writer, int indent) throws IOException {
		writeIndent(writer, indent);
		writer.write('"');
		writer.write(element);
		writer.write('"');
	}

	/**
	 * Writes the elements as a pretty JSON array.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer to use
	 * @param indent   the initial indent level; the first bracket is not indented,
	 *                 inner elements are indented by one, and the last bracket is
	 *                 indented at the initial indentation level
	 * @throws IOException if an IO error occurs
	 *
	 * @see Writer#write(String)
	 * @see #writeIndent(Writer, int)
	 * @see #writeIndent(String, Writer, int)
	 */
	public static void writeArray(Collection<? extends Number> elements, Writer writer, int indent) throws IOException {

		var iterator = elements.iterator();
		writer.write("[");
		writer.write("\n");
		if (iterator.hasNext()) {
			writeIndent(writer, indent + 1);
			writer.write(iterator.next().toString());
		}
		while (iterator.hasNext()) {
			writer.write(",\n");
			writeIndent(writer, indent + 1);
			writer.write(iterator.next().toString());
		}
		writer.write("\n");
		writeIndent(writer, indent);
		writer.write("]");

	}

	/**
	 * Writes the elements as a pretty JSON array to file.
	 *
	 * @param elements the elements to write
	 * @param path     the file path to use
	 * @throws IOException if an IO error occurs
	 *
	 * @see Files#newBufferedReader(Path, java.nio.charset.Charset)
	 * @see StandardCharsets#UTF_8
	 * @see #writeArray(Collection, Writer, int)
	 */
	public static void writeArray(Collection<? extends Number> elements, Path path) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			writeArray(elements, writer, 0);
		}
	}

	/**
	 * Returns the elements as a pretty JSON array.
	 *
	 * @param elements the elements to use
	 * @return a {@link String} containing the elements in pretty JSON format
	 *
	 * @see StringWriter
	 * @see #writeArray(Collection, Writer, int)
	 */
	public static String writeArray(Collection<? extends Number> elements) {
		try {
			StringWriter writer = new StringWriter();
			writeArray(elements, writer, 0);
			return writer.toString();
		} catch (IOException e) {
			return null;
		}
	}

	/**
	 * Writes the elements as a pretty JSON object.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer to use
	 * @param indent   the initial indent level; the first bracket is not indented,
	 *                 inner elements are indented by one, and the last bracket is
	 *                 indented at the initial indentation level
	 * @throws IOException if an IO error occurs
	 *
	 * @see Writer#write(String)
	 * @see #writeIndent(Writer, int)
	 * @see #writeIndent(String, Writer, int)
	 */
	public static void writeObject(Map<String, ? extends Number> elements, Writer writer, int indent)
			throws IOException {
		writer.write("{");
		var iterator = elements.entrySet().iterator();

		if (iterator.hasNext()) {
			var val = iterator.next();
			writer.write("\n");
			writeIndent(writer, indent + 1);
			writer.write('"' + val.getKey() + '"' + ": " + val.getValue());
		}
		while (iterator.hasNext()) {
			var val = iterator.next();
			writer.write(",\n");
			writeIndent(writer, indent + 1);
			writer.write('"' + val.getKey() + '"' + ": " + val.getValue());
		}
		writer.write("\n");
		writer.write("}");
	}

	/**
	 * Writes the elements as a pretty JSON object to file.
	 *
	 * @param elements the elements to write
	 * @param path     the file path to use
	 * @throws IOException if an IO error occurs
	 *
	 * @see Files#newBufferedReader(Path, java.nio.charset.Charset)
	 * @see StandardCharsets#UTF_8
	 * @see #writeObject(Map, Writer, int)
	 */
	public static void writeObject(Map<String, ? extends Number> elements, Path path) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			writeObject(elements, writer, 0);
		}
	}

	/**
	 * Returns the elements as a pretty JSON object.
	 *
	 * @param elements the elements to use
	 * @return a {@link String} containing the elements in pretty JSON format
	 *
	 * @see StringWriter
	 * @see #writeObject(Map, Writer, int)
	 */
	public static String writeObject(Map<String, ? extends Number> elements) {
		try {
			StringWriter writer = new StringWriter();
			writeObject(elements, writer, 0);
			return writer.toString();
		} catch (IOException e) {
			return null;
		}
	}

	/**
	 * Writes the elements as a pretty JSON object with nested arrays. The generic
	 * notation used allows this method to be used for any type of map with any type
	 * of nested collection of number objects.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer to use
	 * @param indent   the initial indent level; the first bracket is not indented,
	 *                 inner elements are indented by one, and the last bracket is
	 *                 indented at the initial indentation level
	 * @throws IOException if an IO error occurs
	 *
	 * @see Writer#write(String)
	 * @see #writeIndent(Writer, int)
	 * @see #writeIndent(String, Writer, int)
	 * @see #writeArray(Collection)
	 */
	public static void writeObjectArrays(Map<String, ? extends Collection<? extends Number>> elements, Writer writer,
			int indent) throws IOException {
		writer.write("{");
		writer.write("\n");
		var iterator = elements.keySet().iterator();
		if (iterator.hasNext()) {
			var key = iterator.next();
			writeIndent(writer, indent + 1);
			writer.write('"' + key + '"' + ": ");
			writeArray(elements.get(key), writer, indent + 1);
		}
		while (iterator.hasNext()) {
			var key = iterator.next();
			writer.write(",\n");
			writeIndent(writer, indent + 1);
			writer.write('"' + key + '"' + ": ");
			writeArray(elements.get(key), writer, indent + 1);
		}
		writer.write("\n");
		writeIndent("}", writer, indent);
	}

	/**
	 * Writes the elements as a pretty JSON object with nested arrays to file.
	 *
	 * @param elements the elements to write
	 * @param path     the file path to use
	 * @throws IOException if an IO error occurs
	 *
	 * @see Files#newBufferedReader(Path, java.nio.charset.Charset)
	 * @see StandardCharsets#UTF_8
	 * @see #writeObjectArrays(Map, Writer, int)
	 */
	public static void writeObjectArrays(Map<String, ? extends Collection<? extends Number>> elements, Path path)
			throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			writeObjectArrays(elements, writer, 0);
		}
	}

	/**
	 * Returns the elements as a pretty JSON object with nested arrays.
	 *
	 * @param elements the elements to use
	 * @return a {@link String} containing the elements in pretty JSON format
	 *
	 * @see StringWriter
	 * @see #writeObjectArrays(Map, Writer, int)
	 */
	public static String writeObjectArrays(Map<String, ? extends Collection<? extends Number>> elements) {
		try {
			StringWriter writer = new StringWriter();
			writeObjectArrays(elements, writer, 0);
			return writer.toString();
		} catch (IOException e) {
			return null;
		}
	}

	/**
	 * Writes the elements as a pretty JSON array with nested objects. The generic
	 * notation used allows this method to be used for any type of collection with
	 * any type of nested map of String keys to number objects.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer to use
	 * @param indent   the initial indent level; the first bracket is not indented,
	 *                 inner elements are indented by one, and the last bracket is
	 *                 indented at the initial indentation level
	 * @throws IOException if an IO error occurs
	 *
	 * @see Writer#write(String)
	 * @see #writeIndent(Writer, int)
	 * @see #writeIndent(String, Writer, int)
	 * @see #writeObject(Map)
	 */
	public static void writeArrayObjects(Collection<? extends Map<String, ? extends Number>> elements, Writer writer,
			int indent) throws IOException {
		writer.write("[");
		writer.write("\n");
		writeIndent(writer, indent + 1);
		var iterator = elements.iterator();
		if (iterator.hasNext()) {
			var element = iterator.next();
			writeObject(element, writer, indent + 1);
		}
		while (iterator.hasNext()) {
			var element = iterator.next();
			writer.write(",\n");
			writeIndent(writer, indent + 1);
			writeObject(element, writer, indent + 1);

		}
		writer.write("\n");
		writeIndent("]", writer, indent);
	}

	/**
	 * Writes the elements as a pretty JSON array with nested objects to file.
	 *
	 * @param elements the elements to write
	 * @param path     the file path to use
	 * @throws IOException if an IO error occurs
	 *
	 * @see Files#newBufferedReader(Path, java.nio.charset.Charset)
	 * @see StandardCharsets#UTF_8
	 * @see #writeArrayObjects(Collection)
	 */
	public static void writeArrayObjects(Collection<? extends Map<String, ? extends Number>> elements, Path path)
			throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			writeArrayObjects(elements, writer, 0);
		}
	}

	/**
	 * Returns the elements as a pretty JSON array with nested objects.
	 *
	 * @param elements the elements to use
	 * @return a {@link String} containing the elements in pretty JSON format
	 *
	 * @see StringWriter
	 * @see #writeArrayObjects(Collection)
	 */
	public static String writeArrayObjects(Collection<? extends Map<String, ? extends Number>> elements) {
		try {
			StringWriter writer = new StringWriter();
			writeArrayObjects(elements, writer, 0);
			return writer.toString();
		} catch (IOException e) {
			return null;
		}
	}

	/**
	 * Writes the elements as a pretty JSON object with nested arrays. The generic
	 * notation used allows this method to be used for any type of map with any type
	 * of nested collection of number objects.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer to use
	 * @param indent   the initial indent level; the first bracket is not indented,
	 *                 inner elements are indented by one, and the last bracket is
	 *                 indented at the initial indentation level
	 * @throws IOException if an IO error occurs
	 *
	 * @see Writer#write(String)
	 * @see #writeIndent(Writer, int)
	 * @see #writeIndent(String, Writer, int)
	 * @see #writeArray(Collection)
	 */
	public static void writeInvertedIndex(Map<String, ? extends Map<String, ? extends Set<Integer>>> elements,
			Writer writer, int indent) throws IOException {
		writer.write("{");
		var iterator = elements.keySet().iterator();

		if (iterator.hasNext()) {
			writeInvertedIndexEntry(elements, writer, indent, iterator);
		}
		while (iterator.hasNext()) {
			writer.write(",");
			writeInvertedIndexEntry(elements, writer, indent, iterator);
		}
		writer.write("\n");
		writer.write("}");
	}

	/**
	 * Writes the elements as a pretty JSON array with nested objects to file.
	 *
	 * @param elements the elements to write
	 * @param writer   the writer
	 * @param indent   the indent
	 * @param iterator the iterator
	 * @throws IOException if an IO error occurs
	 *
	 */
	public static void writeInvertedIndexEntry(Map<String, ? extends Map<String, ? extends Set<Integer>>> elements,
			Writer writer, int indent, Iterator<String> iterator) throws IOException {
		var val = iterator.next();
		writer.write("\n");
		writeIndent(writer, indent + 1);
		writer.write('"' + val + '"' + ": ");
		writeObjectArrays(elements.get(val), writer, indent + 1);
	}

	/**
	 * Writes the elements as a pretty JSON array with nested objects to file.
	 *
	 * @param elements the elements to write
	 * @param path     the file path to use
	 * @throws IOException if an IO error occurs
	 *
	 * @see Files#newBufferedReader(Path, java.nio.charset.Charset)
	 * @see StandardCharsets#UTF_8
	 * @see #writeArrayObjects(Collection)
	 */
	public static void writeInvertedIndex(Map<String, ? extends Map<String, ? extends Set<Integer>>> elements,
			Path path) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			writeInvertedIndex(elements, writer, 0);
		}
	}

	/**
	 * Returns the elements as a pretty JSON array with nested objects.
	 *
	 * @param elements the elements to use
	 * @return a {@link String} containing the elements in pretty JSON format
	 *
	 * @see StringWriter
	 * @see #writeArrayObjects(Collection)
	 */
	public static String writeInvertedIndex(Map<String, ? extends Map<String, ? extends Set<Integer>>> elements) {
		try {
			StringWriter writer = new StringWriter();
			writeInvertedIndex(elements, writer, 0);
			return writer.toString();
		} catch (IOException e) {
			return null;
		}
	}
	/**
	 * write single search result
	 *
	 * @param result the result
	 * @param writer   the writer
	 * @param indent   the indent
	 * @throws IOException when IOException occurs
	 *
	 */
	public static void writeSearchResult(SearchResult result, Writer writer, int indent) throws IOException {
		writeIndent(writer, indent + 2);
		writer.write("{\n");
		writeIndent(writer, indent + 3);
		writer.write('"' + "count" + '"' + ": " + result.getCount() + ",\n");
		writeIndent(writer, indent + 3);
		writer.write('"' + "score" + '"' + ": " + String.format("%.8f", result.getScore()) + ",\n");
		writeIndent(writer, indent + 3);
		writer.write('"' + "where" + '"' + ": " + '"' + result.getWhere() + '"' + "\n");
		writeIndent(writer, indent + 2);
		writer.write("}");
	}

	/**
	 * writes colllection of search results
	 * @param results the result
	 * @param writer   the writer
	 * @param indent   the indent
	 * @throws IOException when IOException occurs
	 *
	 */
	public static void writeSearchResults(Collection<SearchResult> results, Writer writer, int indent)
			throws IOException {
		writeIndent(writer, indent);
		writer.write("[\n");
		int i = 0;
		for (SearchResult result : results) {
			writeSearchResult(result, writer, indent);
			if (i == results.size() - 1) {
				writer.write("\n");
			} else {
				writer.write(",\n");
			}
			i++;
		}
		writeIndent(writer, indent + 1);
		writer.write("]");
	}

	/**
	 * write map of search results
	 *
	 * @param map the result map
	 * @param writer   the writer
	 * @param indent   the indent
	 * @throws IOException when IOException occurs
	 *
	 */
	public static void writeSearchMap(Map<String, ? extends Collection<SearchResult>> map, Writer writer, int indent)
			throws IOException {
		writeIndent(writer, indent);
		writer.write("{\n");
		int i = 0;
		for (Map.Entry<String, ? extends Collection<SearchResult>> entry : map.entrySet()) {
			writeIndent(writer, indent + 1);
			writer.write('"' + entry.getKey() + '"' + ": ");
			writeSearchResults(entry.getValue(), writer, indent);
			if (i == map.size() - 1) {
				writer.write("\n");
			} else {
				writer.write(",\n");
			}
			i++;
		}
		writeIndent(writer, indent);
		writer.write("}\n");
	}

	/**
	 * calls write
	 * @param map  the map
	 * @param path  the path
	 * @throws IOException when IOException occurs
	 *
	 */
	public static void writeSearch(Map<String, ? extends Collection<SearchResult>> map, Path path) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
			writeSearchMap(map, writer, 0);
		}
	}
}