package edu.usfca.cs272;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import opennlp.tools.stemmer.Stemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM;

/**
 * Builds TreeMaps for count and indexes. Traverses Directory if needed.
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */

public class InvertedIndexBuilder {
	/**
	 * Builds TreeMaps for count and indexes. Traverses Directory if needed.
	 *
	 * @param path  the path we are processing
	 * @param index the Map we are adding to
	 * @throws IOException          if an I/O error occurs
	 * @throws NullPointerException if a NullPointer occurs
	 */
	public static void build(Path path, InvertedIndex index) throws IOException, NullPointerException {
		if (Files.isDirectory(path)) {
			ArrayList<Path> files = DirectoryTraverser.getTextFiles(path);
			for (Path file : files) {
				processFile(file, index);
			}
		} else {
			processFile(path, index);
		}
	}

	/**
	 * Adds the words to the TreeMaps and calls add
	 * 
	 * @param file  the path we are processing
	 * @param index the Map we are adding to
	 * @throws IOException if an I/O error occurs
	 *
	 */
	public static void processFile(Path file, InvertedIndex index) throws IOException {
		int position = 1;
		Stemmer stemmer = new SnowballStemmer(ALGORITHM.ENGLISH);
		String location = file.toString();
		try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			String currentline;
			currentline = br.readLine();
			while (currentline != null) {
				String[] parsed = FileStemmer.parse(currentline);
				for (String word : parsed) {
					String stemmed = stemmer.stem(word).toString();
					index.addWord(stemmed, location, position);
					position++;
				}
				currentline = br.readLine();
			}
		}
	}
}