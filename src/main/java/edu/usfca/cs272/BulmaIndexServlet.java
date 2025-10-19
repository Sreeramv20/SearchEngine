package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.text.StringSubstitutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * An alternative implemention of the {@MessageServlet} class but using the
 * Bulma CSS framework. This servlet handles the index page.
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class BulmaIndexServlet extends HttpServlet {
	/** Class version for serialization, in [YEAR][TERM] format (unused). */
	private static final long serialVersionUID = 202301;

	/** The logger to use for this servlet. */
	private static final Logger log = LogManager.getLogger();

	/** Format used for all date output. */
	public static final String longDateFormat = "hh:mm a 'on' EEEE, MMMM dd yyyy";

	/** Used to format dates (already thread-safe). */
	public static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(longDateFormat);

	/** Base path with HTML templates. */
	public static final Path base = Path.of("src", "main", "resources", "html");

	/** Template for starting HTML. **/
	private final String headTemplate;

	/** Template for ending HTML. **/
	private final String footTemplate;

	/** Inverted index containing information for search */
	private final ThreadSafeInvertedIndex index;

	/**
	 * Initializes the index page output.
	 * 
	 * 
	 * @param index Inverted index containing information for search
	 * @throws IOException if unable to read templates
	 */
	public BulmaIndexServlet(ThreadSafeInvertedIndex index) throws IOException {
		super();
		this.index = index;
		// load templates
		headTemplate = Files.readString(base.resolve("bulma-head.html"), UTF_8);
		footTemplate = Files.readString(base.resolve("bulma-count-foot.html"), UTF_8);
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		log.info("{} handling: {}", this.hashCode(), request);

		StringBuilder indexBuilder = new StringBuilder();
		for (String word : index.getWords()) {
			indexBuilder.append(String.format("<h1>Word: <strong>%s</strong></h2>", word));
			for (String location : index.getLocations(word)) {
				indexBuilder.append(String.format("<h1><a href = %s target = _blank>%s</a></h2>", location, location));
				indexBuilder.append(String.format("Position Count: %d", index.getPositions(word, location).size()));
			}
			indexBuilder.append("<br></br>");
		}

		Map<String, String> values = new HashMap<>();
		values.put("title", "Index Browser");
		values.put("thread", Thread.currentThread().getName());
		values.put("updated", BulmaIndexServlet.dateFormatter.format(LocalDateTime.now()));
		values.put("method", "POST");
		values.put("action", request.getServletPath());

		// generate html from template
		StringSubstitutor replacer = new StringSubstitutor(values);
		String head = replacer.replace(headTemplate);
		String foot = replacer.replace(footTemplate);

		// output generated html
		PrintWriter out = response.getWriter();

		out.println(head);
		out.println("<div class=\"container\">");
		out.println("Inverted Index:");
		out.println("<ul>");
		out.println(indexBuilder);
		out.println("</ul>");
		out.println("</div>");
		out.println(foot);
		out.flush();
		// prepare response
		response.setContentType("text/html");
		response.setStatus(HttpServletResponse.SC_OK);
	}
}
