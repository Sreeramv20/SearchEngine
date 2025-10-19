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
public class MultiThreadedQueryBuilder implements SearchInterface {
	/**
	 * Map to Store results.
	 */
	private final TreeMap<String, ArrayList<SearchResult>> results;
	/**
	 * ThreadSafeInvertedIndex to pass in.
	 */
	private final ThreadSafeInvertedIndex index;
	/**
	 * Work Queue to keep track of tasks.
	 */
	private final WorkQueue workQueue;

	/**
	 * Initializes Builder
	 * 
	 * @param index inverted index to store fata
	 * @param queue the work queue to keep track of tasks
	 */
	public MultiThreadedQueryBuilder(ThreadSafeInvertedIndex index, WorkQueue queue) {
		results = new TreeMap<String, ArrayList<SearchResult>>();
		this.index = index;
		this.workQueue = queue;
	}

	/**
	 * Runs the search on lines
	 * 
	 * @param query   the path
	 * @param partial partial/exact search
	 * @throws IOException when IOException occurs
	 */
	@Override
	public void runSearch(Path query, boolean partial) throws IOException {
		SearchInterface.super.runSearch(query, partial);
		workQueue.finish();
	}

	/**
	 * Runs the search
	 * 
	 * @param line    line we are running
	 * @param partial partial/exact search
	 */
	@Override
	public void runSearch(String line, boolean partial) {
		workQueue.execute(new Task(line, partial));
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
		TreeSet<String> queries = FileStemmer.uniqueStems(line);
		String joinedString = String.join(" ", queries);
		synchronized (results) {
			if (results.containsKey(joinedString)) {
				return Collections.unmodifiableList(results.get(joinedString));
			}
		}
		return Collections.emptyList();
	}

	/**
	 * getter for keys
	 * 
	 * @return set of keys
	 */
	@Override
	public Set<String> getKeys() {
		synchronized (results) {
			return Collections.unmodifiableSet(results.keySet());
		}
	}

	/**
	 * write results
	 * 
	 * @param path the path
	 * @throws IOException when IOException Occurs
	 */
	@Override
	public void resultsJson(Path path) throws IOException {
		synchronized (results) {
			JsonWriter.writeSearch(results, path);
		}
	}

	/**
	 * Create tasks
	 * 
	 * @author Sreeram Veerapaneni
	 * @version Spring 2023
	 */
	private class Task implements Runnable {
		/** path */
		private final String line;
		/** index */
		private final boolean isPartial;
		/** stemmer */
		private final Stemmer stemmer;

		/**
		 * Initializes this task.
		 *
		 * @param line    the line
		 * @param partial partial/exact
		 */
		private Task(String line, boolean partial) {
			this.line = line;
			this.isPartial = partial;
			this.stemmer = new SnowballStemmer(ALGORITHM.ENGLISH);
		}

		@Override
		public void run() {
			TreeSet<String> queries = FileStemmer.uniqueStems(line, stemmer);
			if (queries.isEmpty()) {
				return;
			}
			String joinedString = String.join(" ", queries);
			synchronized (results) {
				if (results.containsKey(joinedString)) {
					return;
				}
				results.put(joinedString, null);
			}
			var current = index.search(queries, isPartial);
			synchronized (results) {
				results.put(joinedString, current);
			}
		}
	}
}
