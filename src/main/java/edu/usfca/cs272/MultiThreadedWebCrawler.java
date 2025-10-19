package edu.usfca.cs272;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Web Crawler to build index by crawling websites.
 *
 * @author Sreeram Veerapaneni
 * @version Spring 2023
 */
public class MultiThreadedWebCrawler {
	/**
	 * Inverted Index with data.
	 */
	private final ThreadSafeInvertedIndex index;
	/**
	 * Set of crawled urls.
	 */
	private final HashSet<URL> urlSet;

	/**
	 * workQueue to keep track of tasks.
	 */
	private final WorkQueue queue;

	/**
	 * Total number of urls to crawl.
	 */
	private final int total;

	/**
	 * Constructor to initialize index and urlSet.
	 * 
	 * @param index inverted index with data
	 * @param queue the work queue to keep track of tasks
	 * @param total the total number of URLS to crawl
	 */
	public MultiThreadedWebCrawler(ThreadSafeInvertedIndex index, WorkQueue queue, int total) {
		this.index = index;
		this.urlSet = new HashSet<URL>();
		this.queue = queue;
		this.total = total;
	}

	/**
	 * Crawl to go through URL and add to index.
	 * 
	 * @param seed the intitial URL seed
	 */
	public void crawl(URL seed) {
		urlSet.add(seed);
		queue.execute(new Task(seed, total));
	}

	/**
	 * Create tasks to crawl each individual site and add data to Inverted Index.
	 * 
	 * @author Sreeram Veerapaneni
	 * @version Spring 2023
	 */
	private class Task implements Runnable {
		/**
		 * URL the initial URL to crawl.
		 */
		private final URL url;
		/**
		 * total number of URL's to crawl.
		 */
		private final int total;
		/**
		 * List of all valid URLS.
		 */
		private final ArrayList<URL> validUrls;

		/**
		 * Initializes this task.
		 * 
		 * @param url   the url to crawl.
		 * @param total total number to crawl.
		 *
		 */
		private Task(URL url, int total) {
			this.url = url;
			this.total = total;
			validUrls = new ArrayList<URL>();
		}

		@Override
		public void run() {
			try {
				String html = HtmlFetcher.fetch(url, 3);
				if (html != null) {
					html = HtmlCleaner.stripBlockElements(html);
					LinkFinder.findUrls(url, html, validUrls);// find all valid URL's and store them in validUrls
					synchronized (urlSet) {
						for (URL link : validUrls) {
							if (!urlSet.contains(link) && urlSet.size() < total) { // if link in validURL hasn't been crawled
								urlSet.add(link); // add to list of crawled links
								queue.execute(new Task(link, total)); // execute task to crawl
							}
						}
					}
					html = HtmlCleaner.stripHtml(html);
					ArrayList<String> stems = FileStemmer.listStems(html);
					int position = 1;
					InvertedIndex local = new InvertedIndex();//
					for (String stem : stems) {
						local.addWord(stem, LinkFinder.normalize(url).toString(), position);//add all stems to local index
						position++;
					}
					index.addAll(local);
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}
}