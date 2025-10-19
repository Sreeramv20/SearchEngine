package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

/**
 * ThreadSafe inverted index
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */
public class ThreadSafeInvertedIndex extends InvertedIndex {
	/** lock */
	private final MultiReaderLock lock;

	/**
	 * Initializes this map.
	 */
	public ThreadSafeInvertedIndex() {
		super();
		lock = new MultiReaderLock();
	}

	/**
	 * Returns the counts TreeMap.
	 * 
	 * @return counts TreeMap
	 */
	@Override
	public Map<String, Integer> getCounts() {
		lock.readLock().lock();
		try {
			return super.getCounts();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Returns the words set
	 * 
	 * @return index keyset
	 */
	@Override
	public Set<String> getWords() {
		lock.readLock().lock();
		try {
			return super.getWords();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * All the paths that are assigned to a word
	 * 
	 * @param word the word we want to get the indexes of
	 * @return Treeset with all paths
	 */
	@Override
	public Set<String> getLocations(String word) {
		lock.readLock().lock();
		try {
			return super.getLocations(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * What index positions is the word at
	 * 
	 * @param word     the word we want to get the indexes of
	 * @param location the file we want to check
	 * @return Treeset with index positions
	 */
	@Override
	public Set<Integer> getPositions(String word, String location) {
		lock.readLock().lock();
		try {
			return super.getPositions(word, location);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Word count of files
	 * 
	 * @param location the location or file we want the count of
	 * 
	 * @return wordcount of file
	 */
	@Override
	public int getCount(String location) {
		lock.readLock().lock();
		try {
			return super.getCount(location);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public void addWord(String word, String location, int position) {
		lock.writeLock().lock();
		try {
			super.addWord(word, location, position);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public void addAll(InvertedIndex newindex) {
		lock.writeLock().lock();
		try {
			super.addAll(newindex);
		} finally {
			lock.writeLock().unlock();
		}
	}

	/**
	 * Json Format for word counts
	 *
	 * @param path the file we are processing
	 * @throws IOException if an I/O error occurs
	 *
	 */
	@Override
	public void countsJson(Path path) throws IOException {
		lock.readLock().lock();
		try {
			super.countsJson(path);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Json Format for word index
	 *
	 * @param path the file we are processing
	 * @throws IOException if an I/O error occurs
	 * 
	 */
	@Override
	public void indexJson(Path path) throws IOException {
		lock.readLock().lock();
		try {
			super.indexJson(path);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Json Format for word index as String
	 * 
	 * @return String output for inverted index json.
	 * @throws IOException if an I/O error occurs
	 * 
	 */
	@Override
	public String downloadJson() throws IOException {
		lock.readLock().lock();
		try {
			return super.downloadJson();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * 
	 * /** ToString prints toString
	 *
	 * 
	 * @return returns index as a String
	 */
	@Override
	public String toString() {
		lock.readLock().lock();
		try {
			return super.toString();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Returns the size of the index
	 *
	 * 
	 * @return size of index
	 */
	@Override
	public int indexSize() {
		lock.readLock().lock();
		try {
			return super.indexSize();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Counts size
	 *
	 * 
	 * @return returns the size of counts
	 */
	@Override
	public int countsSize() {
		lock.readLock().lock();
		try {
			return super.countsSize();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * How many files is the word present in
	 * 
	 * @param word The word we want to check exists in how many files
	 * 
	 * @return the number of files that the word exists in
	 */
	@Override
	public int numLocations(String word) {
		lock.readLock().lock();
		try {
			return super.numLocations(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * index size
	 * 
	 * @param word     The word we want to check exists in how many files
	 * @param location the location we want to check
	 * 
	 * @return how many indexes are there
	 */
	@Override
	public int indexSize(String word, String location) {
		lock.readLock().lock();
		try {
			return super.indexSize(word, location);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public boolean hasCountsLocation(String location) {
		lock.readLock().lock();
		try {
			return super.hasCountsLocation(location);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Check if word exists in index
	 * 
	 * @param word the word we are checking if exists
	 * 
	 * @return returns true or false depending on if word exists.
	 */
	@Override
	public boolean hasWord(String word) {
		lock.readLock().lock();
		try {
			return super.hasWord(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Check to see if the location exists in index
	 * 
	 * @param word     the word we are checking
	 * @param location the file we are checking
	 * 
	 * @return returns true if location exists false if it doesnt
	 */
	@Override
	public boolean hasLocation(String word, String location) {
		lock.readLock().lock();
		try {
			return super.hasLocation(word, location);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Check to see if position is in index
	 * 
	 * @param word     the word we want to check if exits
	 * @param location the file we want to check
	 * @param position the position we are checking
	 * @return True if position is in index
	 */
	@Override
	public boolean hasPosition(String word, String location, int position) {
		lock.readLock().lock();
		try {
			return super.hasPosition(word, location, position);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * All the paths that are assigned to a word
	 * 
	 * @param queryResults the words that we are querying
	 * 
	 * @return ArrayList SearchResults
	 */
	@Override
	public ArrayList<SearchResult> exactSearch(Set<String> queryResults) {
		lock.readLock().lock();
		try {
			return super.exactSearch(queryResults);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * All the paths that are assigned to a partial word along with count and score
	 * 
	 * @param queryResults the words that we are querying
	 * 
	 * @return ArrayList SearchResults
	 */
	@Override
	public ArrayList<SearchResult> partialSearch(Set<String> queryResults) {
		lock.readLock().lock();
		try {
			return super.partialSearch(queryResults);
		} finally {
			lock.readLock().unlock();
		}
	}
}
