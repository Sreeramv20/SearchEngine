
package edu.usfca.cs272;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletHandler;
import org.eclipse.jetty.servlet.ServletHolder;

/**
 * Demonstrates how to create a simple message board using Jetty and servlets,
 * as well as how to initialize servlets when you need to call its constructor.
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class BulmaServer {
	/** The hard-coded port to run this server. */
	public static final int PORT = 8080;

	/**
	 * Sets up a Jetty server with different servlet instances.
	 *
	 * @param port  Port to Run server
	 * @param index The Inverted index that stores information
	 * @throws Exception if unable to start and run server
	 */
	public void serverStart(int port, ThreadSafeInvertedIndex index) throws Exception {
		Server server = new Server(port);
		ServletHandler handler = new ServletHandler();

		// must use servlet holds when need to call a constructor
		handler.addServletWithMapping(new ServletHolder(new BulmaServlet(index)), "/search");
		handler.addServletWithMapping(new ServletHolder(new BulmaCountsServlet(index)), "/counts");
		handler.addServletWithMapping(new ServletHolder(new BulmaIndexServlet(index)), "/index");
		handler.addServletWithMapping(new ServletHolder(new BulmaSubIndexServlet(index)), "/subindex");
		handler.addServletWithMapping(new ServletHolder(new DownloadServlet(index)), "/download");
		server.setHandler(handler);
		server.start();
		System.out.println("SERVER UP");
		server.join();
	}
}