package edu.usfca.cs272;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Multithreaded index builder
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */
public class MultiThreadedInvertedIndexBuilder {
	/**
	 * Builds TreeMaps for count and indexes. Traverses Directory if needed.
	 * 
	 * @param path  the path we are processing
	 * @param index the Map we are adding to
	 * @param queue the queue
	 * @throws IOException          if an I/O error occurs
	 * @throws NullPointerException if a NullPointer occurs
	 */
	public static void build(Path path, ThreadSafeInvertedIndex index, WorkQueue queue)
			throws IOException, NullPointerException {
		try {
			if (Files.isDirectory(path)) {
				ArrayList<Path> files = DirectoryTraverser.getTextFiles(path);
				for (Path file : files) {
					queue.execute(new Task(file, index));
				}
			} else {
				queue.execute(new Task(path, index));
			}
		} finally {
			queue.finish();
		}
	}

	/**
	 * Create tasks
	 * 
	 * @author Sreeram Veerapaneni
	 * @version Spring 2023
	 */
	private static class Task implements Runnable {
		/** path */
		private final Path path;
		/** ThreadSafe inverted index to store data */
		private final ThreadSafeInvertedIndex index;

		/**
		 * Initializes this task.
		 *
		 * @param path  the path
		 * @param index the index
		 */
		private Task(Path path, ThreadSafeInvertedIndex index) {
			this.path = path;
			this.index = index;
		}

		@Override
		public void run() {
			try {
				InvertedIndex local = new InvertedIndex();
				InvertedIndexBuilder.processFile(path, local);
				index.addAll(local);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}
}