package edu.usfca.cs272;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * An alternative implemention of the {@MessageServlet} class but using the
 * Bulma CSS framework. This servlet handles the index page. This handles index
 * download.
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class DownloadServlet extends HttpServlet {
	/** Class version for serialization, in [YEAR][TERM] format (unused). */
	private static final long serialVersionUID = 202301;

	/** Inverted index containing information for search */
	private final ThreadSafeInvertedIndex index;

	/**
	 * Initializes the index download as json file.
	 * 
	 * 
	 * @param index Inverted index containing information for search
	 * @throws IOException if unable to read templates
	 */
	public DownloadServlet(ThreadSafeInvertedIndex index) throws IOException {
		super();
		this.index = index;
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("application/json");
		response.setHeader("Content-Disposition", "attachment; filename=\"InvertedIndex.json\"");
		PrintWriter out = response.getWriter();
		BufferedWriter writer = new BufferedWriter(out);
		writer.write(index.downloadJson());
		writer.close();
	}
}