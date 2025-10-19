package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import edu.usfca.cs272.InvertedIndex.SearchResult;

/**
 * SearchInterface
 * 
 * Interface that helps with single or multithreaded Search
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */
public interface SearchInterface {
	/**
	 * Runs the search on lines
	 * 
	 * @param query   the path
	 * @param partial partial/exact search
	 * @throws IOException when IOException occurs
	 */
	public default void runSearch(Path query, boolean partial) throws IOException {
		try (BufferedReader reader = Files.newBufferedReader(query, UTF_8)) {
			String line = reader.readLine();

			while (line != null) {
				runSearch(line, partial);
				line = reader.readLine();
			}
		}
	}

	/**
	 * Runs the search
	 * 
	 * @param line    line we are running
	 * @param partial partial/exact search
	 */
	public void runSearch(String line, boolean partial);

	/**
	 * write results
	 * 
	 * @param path the path
	 * @throws IOException when IOException Occurs
	 */
	public void resultsJson(Path path) throws IOException;

	/**
	 * getter for values
	 * 
	 * @param line the line we are querying
	 * 
	 * @return set of value
	 */
	public List<SearchResult> getValue(String line);

	/**
	 * getter for keys
	 * 
	 * @return set of keys
	 */
	public Set<String> getKeys();
}
