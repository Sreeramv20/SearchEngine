package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Adds files and values to TreeMaps for both counts and index
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */
public class InvertedIndex {
	/**
	 * Stores file name and count in flag/value pairs.
	 */
	private final TreeMap<String, Integer> counts;

	/**
	 * Stores word, file name,and indexes in flag/value pairs.
	 */
	private final TreeMap<String, TreeMap<String, TreeSet<Integer>>> index;

	/**
	 * Initializes this map.
	 */
	public InvertedIndex() {
		index = new TreeMap<>();
		counts = new TreeMap<>();
	}

	/**
	 * Returns the counts TreeMap.
	 * 
	 * @return counts TreeMap
	 */
	public Map<String, Integer> getCounts() {
		return Collections.unmodifiableMap(counts);
	}

	/**
	 * Returns the words set
	 * 
	 * @return index keyset
	 */
	public Set<String> getWords() {
		return Collections.unmodifiableSet(index.keySet());
	}

	/**
	 * All the paths that are assigned to a word.
	 * 
	 * @param word the word we want to get the indexes of
	 * @return Treeset with all paths
	 */
	public Set<String> getLocations(String word) {
		var locations = index.get(word);
		if (locations != null) {
			return Collections.unmodifiableSet(locations.keySet());
		}
		return Collections.emptySet();
	}

	/**
	 * Set of index positions for a given word and location.
	 * 
	 * @param word     the word we want to get the indexes of
	 * @param location the file we want to check
	 * @return Treeset with index positions
	 */
	public Set<Integer> getPositions(String word, String location) {
		var indexes = index.get(word).get(location);
		if (index.get(word) != null) {
			if (indexes != null) {
				return Collections.unmodifiableSet(index.get(word).get(location));
			}
		}
		return Collections.emptySet();
	}

	/**
	 * Word count of files.
	 * 
	 * @param location the location or file we want the count of
	 * 
	 * @return wordcount of file
	 */
	public int getCount(String location) {
		return counts.getOrDefault(location, 0);
	}

	/**
	 * Adds the words, file names, and indexes to the index TreeMap by calling
	 * listStems.
	 *
	 * @param word     the word we are adding
	 * @param location the file
	 * @param position the position of the word
	 */
	public void addWord(String word, String location, int position) {
		TreeMap<String, TreeSet<Integer>> innermap = index.get(word);
		if (innermap == null) {
			innermap = new TreeMap<>();
			index.put(word, innermap);
		}
		TreeSet<Integer> positions = innermap.get(location);

		if (positions == null) {
			positions = new TreeSet<Integer>();
			innermap.put(location, positions);
		}
		boolean modified = positions.add(position);
		if (modified) {
			counts.put(location, counts.getOrDefault(location, 0) + 1);
		}
	}

	/**
	 * Add all from one index to another using the addWord function.
	 *
	 * @param other the new index
	 */
	public void addAll(InvertedIndex other) {
		for (var entry : other.index.entrySet()) {
			String otherWord = entry.getKey();
			TreeMap<String, TreeSet<Integer>> otherValue = entry.getValue();
			TreeMap<String, TreeSet<Integer>> thisValue = this.index.get(otherWord);
			if (thisValue == null) {
				this.index.put(otherWord, otherValue);
			} else {
				for (var locationEntry : otherValue.entrySet()) {
					String location = locationEntry.getKey();
					TreeSet<Integer> otherPositions = locationEntry.getValue();
					TreeSet<Integer> thisPositions = thisValue.get(location);
					if (thisPositions == null) {
						thisValue.put(location, otherPositions);
					} else {
						thisPositions.addAll(otherPositions);
					}
				}
			}
		}
		for (var entry : other.counts.entrySet()) {
			String location = entry.getKey();
			if (this.counts.containsKey(location)) {
				this.counts.put(location, counts.get(location) + entry.getValue());
			} else {
				this.counts.put(location, entry.getValue());
			}
		}
	}

	/**
	 * Json Format for word counts
	 *
	 * @param path the file we are processing
	 * @throws IOException if an I/O error occurs
	 *
	 */
	public void countsJson(Path path) throws IOException {
		JsonWriter.writeObject(counts, path);
	}

	/**
	 * Json Format for word index
	 *
	 * @param path the file we are processing
	 * @throws IOException if an I/O error occurs
	 * 
	 */
	public void indexJson(Path path) throws IOException {
		JsonWriter.writeInvertedIndex(index, path);
	}

	/**
	 * Json Format for word index as String
	 *
	 * @return String output for inverted index json.
	 * @throws IOException if an I/O error occurs
	 * 
	 */
	public String downloadJson() throws IOException {
		return JsonWriter.writeInvertedIndex(index);
	}

	/**
	 * ToString prints toString
	 *
	 * 
	 * @return returns index as a String
	 */
	@Override
	public String toString() {
		return index.toString();
	}

	/**
	 * Returns the size of the index
	 *
	 * 
	 * @return size of index
	 */
	public int indexSize() {
		return index.size();
	}

	/**
	 * Counts size
	 *
	 * 
	 * @return returns the size of counts
	 */
	public int countsSize() {
		return counts.size();
	}

	/**
	 * How many files is the word present in
	 * 
	 * @param word The word we want to check exists in how many files
	 * 
	 * @return the number of files that the word exists in
	 */
	public int numLocations(String word) {
		return getLocations(word).size();
	}

	/**
	 * index size
	 * 
	 * @param word     The word we want to check exists in how many files
	 * @param location the location we want to check
	 * 
	 * @return how many indexes are there
	 */
	public int indexSize(String word, String location) {
		return getPositions(word, location).size();
	}

	/**
	 * Check to see if the file is in counts index
	 * 
	 * @param location the location we are checking exists or not
	 * 
	 * @return True or false depending on if file is in counts
	 */
	public boolean hasCountsLocation(String location) {
		return counts.containsKey(location);
	}

	/**
	 * Check if word exists in index
	 * 
	 * @param word the word we are checking if exists
	 * 
	 * @return returns true or false depending on if word exists.
	 */
	public boolean hasWord(String word) {
		return index.containsKey(word);
	}

	/**
	 * Check to see if the location exists in index
	 * 
	 * @param word     the word we are checking
	 * @param location the file we are checking
	 * 
	 * @return returns true if location exists false if it doesnt
	 */
	public boolean hasLocation(String word, String location) {
		return getLocations(word).contains(location);
	}

	/**
	 * Check to see if position is in index
	 * 
	 * @param word     the word we want to check if exits
	 * @param location the file we want to check
	 * @param position the position we are checking
	 * @return True if position is in index
	 */
	public boolean hasPosition(String word, String location, int position) {
		return getPositions(word, location).contains(position);
	}

	/**
	 * Decides what search
	 * 
	 * @param queries the queries
	 * @param partial partial/exact search
	 * 
	 * @return ArrayList SearchResults
	 */
	public ArrayList<SearchResult> search(Set<String> queries, boolean partial) {
		return partial ? partialSearch(queries) : exactSearch(queries);
	}

	/**
	 * Helper to add to maps
	 * 
	 * @param lookup  lookup map
	 * @param results results map
	 * @param word    the word
	 *
	 */
	private void addHelper(HashMap<String, SearchResult> lookup, ArrayList<SearchResult> results, String word) {
		var locations = index.get(word);
		if (locations != null) {
			for (var entry : locations.entrySet()) {
				String location = entry.getKey();
				int count = entry.getValue().size();
				SearchResult result = lookup.get(location);
				if (result == null) {
					result = new SearchResult(location);
					lookup.put(location, result);
					results.add(result);
				}
				result.update(count);
			}
		}
	}

	/**
	 * All the paths that are assigned to a word
	 * 
	 * @param queryResults the words that we are querying
	 * 
	 * @return ArrayList SearchResults
	 */
	public ArrayList<SearchResult> exactSearch(Set<String> queryResults) {
		HashMap<String, SearchResult> lookup = new HashMap<String, SearchResult>();// used to keep track of search
																					// results for different paths
		ArrayList<SearchResult> results = new ArrayList<>();// used to store and return search results. Having both
															// allows you to efficiently store and retrieve search //
															// results.
		for (String word : queryResults) {
			addHelper(lookup, results, word);
		}
		Collections.sort(results);
		return results;
	}

	/**
	 * All the paths that are assigned to a partial word along with count and score
	 * 
	 * @param queryResults the words that we are querying
	 * 
	 * @return ArrayList SearchResults
	 */
	public ArrayList<SearchResult> partialSearch(Set<String> queryResults) {
		HashMap<String, SearchResult> lookup = new HashMap<String, SearchResult>();
		ArrayList<SearchResult> results = new ArrayList<>();
		for (String partialWord : queryResults) {
			for (var entry : index.tailMap(partialWord).entrySet()) {
				String word = entry.getKey();
				if (word.startsWith(partialWord)) {
					addHelper(lookup, results, word);
				} else {
					break;
				}
			}
		}
		Collections.sort(results);
		return results;
	}

	/**
	 * Keeps track of count score and where for queies
	 *
	 * @author Sreeram Veerapaneni
	 * @version Spring 2023
	 */
	public class SearchResult implements Comparable<SearchResult> {
		/**
		 * Count of words
		 */
		private int count;
		/**
		 * count/total words
		 */
		private double score;
		/**
		 * which file
		 */
		private final String where;

		/**
		 * Constructor for SearchResults
		 * 
		 *
		 * @param where the file
		 */
		public SearchResult(String where) {
			this.count = 0;
			this.score = 0;
			this.where = where;
		}

		/**
		 * Update score
		 * 
		 *
		 * @param count the count
		 */
		private void update(int count) {
			this.count += count;
			this.score = (double) this.count / counts.get(this.where);
		}

		/**
		 * Returns the count
		 * 
		 * @return count
		 */
		public int getCount() {
			return count;
		}

		/**
		 * Returns the score
		 * 
		 * @return score
		 */
		public double getScore() {
			return score;
		}

		/**
		 * Returns the file
		 * 
		 * @return file
		 */
		public String getWhere() {
			return where;
		}

		@Override
		/**
		 * comparator operator
		 * 
		 * @param o Searchresults we are comparing
		 */
		public int compareTo(SearchResult o) {
			int doubleCompare = Double.compare(o.score, this.score);
			int intCompare = Integer.compare(o.count, this.count);
			if (doubleCompare == 0) {
				if (intCompare == 0) {
					return this.where.compareTo(o.where);
				} else {
					return intCompare;
				}
			} else {
				return doubleCompare;
			}
		}
	}
}
