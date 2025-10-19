package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import edu.usfca.cs272.InvertedIndex.SearchResult;
import opennlp.tools.stemmer.Stemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM;

/**
 * stems and joins the Strings and stores the results from search
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */

public class QueryBuilder implements SearchInterface {
	/**
	 * Stores results
	 */
	private final TreeMap<String, ArrayList<SearchResult>> results;

	/**
	 * Pass in index
	 */
	private final InvertedIndex index;

	/**
	 * Stemmer
	 */
	private final Stemmer stemmer;

	/**
	 * Initializes Builder
	 * 
	 * @param index inverted index
	 */
	public QueryBuilder(InvertedIndex index) {
		results = new TreeMap<String, ArrayList<SearchResult>>();
		this.index = index;
		stemmer = new SnowballStemmer(ALGORITHM.ENGLISH);
	}

	/**
	 * Runs the search
	 * 
	 * @param line    line we are running
	 * @param partial partial/exact search
	 */
	@Override
	public void runSearch(String line, boolean partial) {
		TreeSet<String> queries = FileStemmer.uniqueStems(line, stemmer);

		if (queries.isEmpty()) {
			return;
		}
		String joinedString = String.join(" ", queries);
		if (results.containsKey(joinedString)) {
			return;
		}

		var current = index.search(queries, partial);

		results.put(joinedString, current);
	}

	/**
	 * getter for keys
	 * 
	 * @return set of keys
	 */
	@Override
	public Set<String> getKeys() {
		return Collections.unmodifiableSet(results.keySet());
	}

	/**
	 * getter for values
	 * 
	 * @param line the line we are querying
	 * 
	 * @return set of value
	 */
	@Override
	public List<SearchResult> getValue(String line) {
		TreeSet<String> queries = FileStemmer.uniqueStems(line, stemmer);
		String joinedString = String.join(" ", queries);

		if (results.containsKey(joinedString)) {
			return Collections.unmodifiableList(results.get(joinedString));
		}
		return Collections.emptyList();

	}

	/**
	 * write results
	 * 
	 * @param path the path
	 * @throws IOException when IOException Occurs
	 */
	@Override
	public void resultsJson(Path path) throws IOException {
		JsonWriter.writeSearch(results, path);
	}
}
