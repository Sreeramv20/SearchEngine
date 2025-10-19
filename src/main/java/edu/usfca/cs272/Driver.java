package edu.usfca.cs272;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;

/**
 * Class responsible for running this project based on the provided command-line
 * arguments. See the README for details.
 *
 * @author Sreeram Veerapaneni
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class Driver {
	/**
	 * Initializes the classes necessary based on the provided command-line
	 * arguments. This includes (but is not limited to) how to build or search an
	 * inverted index.
	 *
	 * @param args flag/value pairs used to start this program
	 * 
	 */
	public static void main(String[] args) {
		ArgumentParser parser = new ArgumentParser(args);
		InvertedIndex index;
		SearchInterface builder;
		ThreadSafeInvertedIndex safe = null;
		WorkQueue queue = null;
		int threads = 0;
		int total = 0;
		MultiThreadedWebCrawler crawler = null;

		if (parser.hasFlag("-threads") || parser.hasFlag("-server") || parser.hasFlag("-html")) {
			if (parser.hasValue("-threads") && parser.getInteger("-threads") >= 1) {
				threads = parser.getInteger("-threads");
			} else {
				threads = 5;
			}
			queue = new WorkQueue(threads);
			safe = new ThreadSafeInvertedIndex();
			builder = new MultiThreadedQueryBuilder(safe, queue);
			index = safe;
		} else {
			index = new InvertedIndex();
			builder = new QueryBuilder(index);
		}

		if (parser.hasFlag("-html")) {
			String seed = parser.getString("-html");

			if (parser.hasFlag("-crawl")) {
				total = parser.getInteger("-crawl");
			} else {
				total = 1;
			}
			crawler = new MultiThreadedWebCrawler(safe, queue, total);
			try {
				crawler.crawl(new URL(seed));
				queue.finish();
			} catch (Exception e) {
				System.out.println("Error with WebCrawler");
			}
		}

		if (parser.hasFlag("-text")) {
			Path path = parser.getPath("-text");
			try {
				if (safe != null && queue != null) {
					MultiThreadedInvertedIndexBuilder.build(path, safe, queue);
				} else {
					InvertedIndexBuilder.build(path, index);
				}
			} catch (IOException | NullPointerException e) {
				System.out.println("Error with Building Inverted Index");
			}
		}

		if (parser.hasFlag("-query")) {
			Path query = parser.getPath("-query");
			try {
				builder.runSearch(query, parser.hasFlag("-partial"));
			} catch (Exception e) {
				System.out.println("Error with search");
			}
		}

		if (queue != null) {
			queue.shutdown();
		}

		if (parser.hasFlag("-results")) {
			Path json = parser.getPath("-results", Path.of("results.json"));
			try {
				builder.resultsJson(json);
			} catch (Exception e) {
				System.out.println("Error with outputting results");
			}
		}

		if (parser.hasFlag("-counts")) {
			Path json = parser.getPath("-counts", Path.of("counts.json"));

			try {
				index.countsJson(json);
			} catch (Exception e) {
				System.out.println("Unable to write the counts to JSON file at: " + json);
			}
		}

		if (parser.hasFlag("-index")) {
			Path json = parser.getPath("-index", Path.of("index.json"));

			try {
				index.indexJson(json);
			} catch (Exception e) {
				System.out.println("Error with writing to index.");
			}
		}

		if (parser.hasFlag("-server")) {
			int port;
			if (parser.hasValue("-server")) {
				port = parser.getInteger("-server");
			} else {
				port = 8080;
			}
			try {
				BulmaServer server = new BulmaServer();
				server.serverStart(port, safe);
			} catch (Exception e) {
				System.out.println("Error with starting server.");
			}
		}
	}
}
