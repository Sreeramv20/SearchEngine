package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;

/**
 * This class demonstrates how to use a {@link DirectoryStream} to create a
 * recursive file listing.
 *
 * @see java.nio.file.Path
 * @see java.nio.file.Files
 * @see java.nio.file.DirectoryStream
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Spring 2023
 */
public class DirectoryTraverser {
	/**
	 * Traverses through the directory and its subdirectories adding all files to a
	 * list.
	 *
	 * @param directory directory we are traversing
	 * @param files The list of paths to traverse
	 * @throws IOException if an I/O error occurs
	 */
	public static void traverseDirectory(Collection<Path> files, Path directory) throws IOException {
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(directory)) {
			for (Path path : listing) {
				if (Files.isDirectory(path)) {
					traverseDirectory(files, path);
				} else if (isText(path)) {
					files.add(path);
				}
			}
		}
	}

	/**
	 * Checks the path and returns true if it is a text file, false if it is not.
	 *
	 * @return True if its a text file. False if it is not.
	 * @param path The path we are checking.
	 */
	public static boolean isText(Path path) {
		String lower = path.getFileName().toString().toLowerCase();
		return (lower.endsWith(".txt") || lower.endsWith(".text"));	
	}

	/**
	 * Returns an arraylist of all the files
	 * 
	 * @return ArrayList with the paths
	 * @param start the path we are traversing
	 * @throws IOException if an I/O error occurs
	 */
	public static ArrayList<Path> getTextFiles(Path start) throws IOException {
		ArrayList<Path> files = new ArrayList<>();
		traverseDirectory(files, start);
		return files;
	}

}