/* Copyright (c) 2026 Cass */
/**
 This application is for demonstration use only. It contains known application security
vulnerabilities that were created expressly for demonstrating the functionality of
application security testing tools. These vulnerabilities may present risks to the
technical environment in which the application is installed. You must delete and
uninstall this demonstration application upon completion of the demonstration for
which it is intended. 

IBM DISCLAIMS ALL LIABILITY OF ANY KIND RESULTING FROM YOUR USE OF THE APPLICATION
OR YOUR FAILURE TO DELETE THE APPLICATION FROM YOUR ENVIRONMENT UPON COMPLETION OF
A DEMONSTRATION. IT IS YOUR RESPONSIBILITY TO DETERMINE IF THE PROGRAM IS APPROPRIATE
OR SAFE FOR YOUR TECHNICAL ENVIRONMENT. NEVER INSTALL THE APPLICATION IN A PRODUCTION
ENVIRONMENT. YOU ACKNOWLEDGE AND ACCEPT ALL RISKS ASSOCIATED WITH THE USE OF THE APPLICATION.

IBM AltoroJ
(c) Copyright IBM Corp. 2008, 2013 All Rights Reserved.
 */

package com.ibm.security.appscan.altoromutual.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.wink.json4j.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.ibm.security.appscan.Log4AltoroJ;
import com.ibm.security.appscan.altoromutual.model.Account;
import com.ibm.security.appscan.altoromutual.model.Feedback;
import com.ibm.security.appscan.altoromutual.model.User;

/**
 * This is a utility class used by servlet classes and JSP pages
 * 
 * @author Alexei
 */
public class ServletUtil {

	public static final String SESSION_ATTR_USER = "user";
	public static final String SESSION_ATTR_ADMIN_VALUE = "altoroadmin";
	public static final String SESSION_ATTR_ADMIN_KEY = "admin";

	public static HashMap<String, String> demoProperties = null;
	public static File logFile = null;
	public static boolean swaggerInitialized = false;

	public static final String ALTORO_COOKIE = "AltoroAccounts";

	public static final String EMAIL_REGEXP = "^..*@..*\\...*$";

	public static final String LEGAL_EMAIL_REGEXP = "^[A-Za-z0-9_\\-\\.\\+]+@[A-Za-z0-9\\-\\.]+.[A-Za-z]+$";

	public static final Pattern XSS_REGEXP = Pattern
			.compile(
					".*(?:(<|\\%3c)(\\/|%2f|\\s|\\\u3000)*(script|img|javascript).*(>|%3e)|javascript(:|%3a)|(onblur|onchange|onfocus|onreset|onselect|onsubmit|onabort|onerror|onkeydown|onkeypress|onkeyup|onclick|ondblclick|onmousedown|onmousemove|onmouseout|onmouseover|onmouseup|onload|onunload|ondragdrop|onmove|onresize|style)=).*",
					Pattern.CASE_INSENSITIVE);

	/**
	 * Searches the article index for public titles that contain the query.
	 *
	 * @param query the case-sensitive text to find in article titles
	 * @param path the path to the XML article index
	 * @return matching titles, or null if none are found
	 */
	public static String[] searchArticles(String query, String path) {
		ArrayList<String> results = new ArrayList<String>();

		File file = new File(path);
		Document document;
		try {
			document = DocumentBuilderFactory.newInstance()
					.newDocumentBuilder().parse(file);
			// root node
			NodeList nodes = document.getElementsByTagName("news");

			if (nodes.getLength() == 1) {
				nodes = nodes.item(0).getChildNodes();
				for (int index = 0; index < nodes.getLength(); index++) {
					Node node = nodes.item(index);
					if ("publication".equals(node.getNodeName())) {
						NodeList innerNodes = node.getChildNodes();
						String title = null;
						Boolean isPublic = null;
						for (int childIndex = 0; childIndex < innerNodes.getLength(); childIndex++) {
							try {
								if ("title".equals(innerNodes.item(childIndex)
										.getNodeName())) {
									title = innerNodes.item(childIndex).getFirstChild()
											.getNodeValue();
								} else if ("isPublic".equals(innerNodes.item(childIndex)
										.getNodeName())) {
									isPublic = Boolean.parseBoolean(innerNodes
											.item(childIndex).getFirstChild()
											.getNodeValue());
								}

								if (title != null && isPublic != null) {
									if (isPublic && title.contains(query)) {
										results.add(title);
									}

									break;
								}
							} catch (Exception exception) {
								//do nothing
							}
						}
					}
				}
			}

		} catch (Exception exception) {
			//do nothing
		}

		if (results.size() == 0)
			return null;

		return results.toArray(new String[results.size()]);
	}

	/**
	 * Searches the demo site directory; matching file content is not implemented.
	 *
	 * @param query the text to search for
	 * @param rootDirectory the directory to walk
	 * @return the paths relative to the search directory, currently an empty array
	 */
	public static String[] searchSite(String query, String rootDirectory) {
		ArrayList<File> matches = searchFiles(query, new File(rootDirectory));
		String[] results = new String[matches.size()];

		for (int index = 0; index < results.length; index++) {
			String absolutePath = matches.get(index).getAbsolutePath();
			results[index] = absolutePath.substring(rootDirectory.length());
		}

		return results;
	}

	/*
	 * Recursive method to search a files in a directory
	 */
	private static ArrayList<File> searchFiles(String query, File rootFile) {
		// error checking
		if (!rootFile.canRead())
			return new ArrayList<File>();

		// if directory - recurse
		if (rootFile.isDirectory()) {
			ArrayList<File> results = new ArrayList<File>();
			File[] files = rootFile.listFiles();
			for (File file : files) {
				results.addAll(searchFiles(query, file));
			}
			return results;
		}

		if (rootFile.isFile()) {
			// !!! do nothing for this demo site
			// we would search file contents otherwise
			return new ArrayList<File>();
		}

		return new ArrayList<File>();
	}

	/**
	 * Adds a special bank user.
	 * Does not return a value.
	 *
	 * @param username the login name to create
	 * @param password the password to store
	 * @param firstName the user's given name
	 * @param lastName the user's family name
	 */
	public static void addSpecialBankUsers(String username, String password,
			String firstName, String lastName) {
		DBUtil.addSpecialUser(username, password, firstName, lastName);
	}
	
	/**
	 * Reads a configured application property.
	 *
	 * @param property the property key
	 * @return the property value, or an empty string if unavailable
	 */
	public static String getAppProperty(String property) {
		if (demoProperties != null){
			String value = demoProperties.get(property);
			if (value != null)
				return value;
		}
		return "";
	}
	
	/**
	 * Checks a boolean application property.
	 *
	 * @param property the property key
	 * @return true if the value represents true, otherwise false
	 */
	public static boolean isAppPropertyTrue(String property){
		String propertyValue = getAppProperty(property).toLowerCase();
		StringTokenizer tokenizer = new StringTokenizer(propertyValue, " \"'", false);
		if (tokenizer.countTokens() == 1 && tokenizer.nextToken().equals("true"))
			return true;

		return false;
	}
	
	/**
	 * Loads all stored feedback.
	 *
	 * @return the stored feedback records
	 */
	public static ArrayList<Feedback> getAllFeedback(){
		ArrayList<Feedback> feedbackList = DBUtil.getFeedback(Feedback.FEEDBACK_ALL);
		return feedbackList;
	}
	
	/**
	 * Loads a stored feedback entry.
	 *
	 * @param feedbackId the feedback ID to look up
	 * @return the first matching entry, or null if the ID is not positive
	 */
	public static Feedback getFeedback(long feedbackId){
		if (feedbackId <= 0)
			return null;
		
		ArrayList<Feedback> feedbackList = DBUtil.getFeedback(feedbackId);
		return feedbackList.get(0);
	}

	/**
	 * Lists the bank users.
	 *
	 * @return the stored usernames
	 */
	public static String[] getBankUsers() {
		return DBUtil.getBankUsernames();
	}

	/**
	 * Escapes text for HTML output.
	 *
	 * @param data the text to escape
	 * @return the HTML-escaped text
	 */
	public static String sanitizeWeb(String data) {
		return StringEscapeUtils.escapeHtml(data);
	}

	/**
	 * Checks input against the configured HTML screening pattern.
	 *
	 * @param input the text to check
	 * @return an empty string if the pattern matches, otherwise the original input
	 */
	public static String sanitzieHtmlWithRegex(String input) {
		if (XSS_REGEXP.matcher(input).matches()) {
			return "";
		}
		return input;
	}

	/**
	 * Loads application properties on first use.
	 * Does not return a value.
	 *
	 * @param servletContext the context used to read the properties resource
	 */
	public static void initializeAppProperties(ServletContext servletContext) {

		if (demoProperties != null)
			return;

		demoProperties = new HashMap<String, String>();

		InputStream propertyFileStream = servletContext.getResourceAsStream("/WEB-INF/app.properties");
		
		if (propertyFileStream == null)
			return ;
		
		BufferedReader propertyReader = null;
		
		try {
			propertyReader = new BufferedReader(new InputStreamReader(propertyFileStream));
			String line = null;
			int counter = 0;
			while ((line=propertyReader.readLine()) != null && counter < 99){
				counter++;
				int equalsIndex = line.indexOf("=");
				
				boolean isComment = line.startsWith("//") || line.startsWith("#");
				
				if (equalsIndex >= 0 && line.length()>=equalsIndex){
					String key = line.substring(0, equalsIndex);
					String value = line.substring(equalsIndex+1);
					demoProperties.put(key, value);
				} else if (!isComment && line.trim().length() > 0) {
					String error = "Failed to process property line: " + line + "\n Correct format is propertyName=propertyValue";
					Log4AltoroJ.getInstance().logError(error);
					System.out.println(error);
				}
			
			}
			propertyReader.close();
		} catch (IOException exception) {
			if (propertyReader != null)
				try { propertyReader.close(); } catch (IOException closeException) {}
			Log4AltoroJ.getInstance().logError("Failed to initialize demo properties with error: "+exception.getMessage());
			return;
		}
	}
	
	/**
	 * Seeds the application log if it is missing or empty.
	 * Does not return a value.
	 *
	 * @param servletContext the context used to read the seed log
	 */
	public static void initializeLogFile(ServletContext servletContext) {

		if (logFile != null)
			return;

		logFile = new File(Log4AltoroJ.getInstance().getLogFileLocation());

		if (logFile.exists() && logFile.length() > 0)
			return; 
		
		InputStream propertyFileStream = servletContext.getResourceAsStream("WEB-INF/init.log");
	
		
		if (propertyFileStream == null)
			return ;
		
		BufferedReader logReader = null;
		PrintWriter logWriter = null;
		try {
			logReader = new BufferedReader(new InputStreamReader(propertyFileStream));
			logWriter = new PrintWriter(logFile);
			String line = null;
			int counter = 0;
			while ((line=logReader.readLine()) != null && counter < 99){
				counter++;
				logWriter.println(line);
			}
		} catch (IOException exception) {
			Log4AltoroJ.getInstance().logError("Failed to initialize log file with error: "+exception.getMessage());
			return;
		} finally {
			if (logReader != null)
				try { logReader.close(); } catch (IOException closeException) {}
			if (logWriter != null)
				logWriter.close();
		}
	}

	/**
	 * Stores the authenticated user in the session and prepares the accounts cookie.
	 *
	 * @param username the login name of the user
	 * @param session the session to populate
	 * @return the accounts cookie, or null if account information cannot be loaded
	 */
	public static Cookie establishSession(String username, HttpSession session){
		try{
			User user = DBUtil.getUserInfo(username);
			Account[] accounts = user.getAccounts();
		    String accountStringList = Account.toBase64List(accounts);
		    Cookie accountCookie = new Cookie(ServletUtil.ALTORO_COOKIE, accountStringList);
			session.setAttribute(ServletUtil.SESSION_ATTR_USER, user);
		    return accountCookie;
		}
		catch(SQLException exception){
			exception.printStackTrace();
			return null;
		}
	}
	
	/**
	 * Checks whether the HTTP session has a user.
	 *
	 * @param request the request whose session is checked
	 * @return true if the session has a user, otherwise false
	 */
	static public boolean isLoggedin(HttpServletRequest request){
		try {
			// Check user is logged in
			User user = (User) request.getSession().getAttribute(
					ServletUtil.SESSION_ATTR_USER);
			if (user == null)
				return false;
		} catch (Exception exception) {
			exception.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	/**
	 * Reads the current user from the HTTP session.
	 *
	 * @param request the request whose session is read
	 * @return the session user, or null if absent
	 */
	static public User getUser(HttpServletRequest request){
		User user = (User)request.getSession().getAttribute(ServletUtil.SESSION_ATTR_USER);
		return user;
	}

	/**
	 * Updates the REST description's base path to match the deployed web application.
	 * Does not return a value.
	 *
	 * @param servletContext the context supplying the deployment path and REST description file
	 */
	static public void initializeRestAPI(ServletContext servletContext) {
		if (swaggerInitialized)
			return;

		try {
			//key describing base path of REST API
			final String basePath = "basePath";
			
			//read in current properties file
			InputStream swaggerInputStream = servletContext.getResourceAsStream("swagger/properties.json");
			JSONObject swaggerProperties = new JSONObject(swaggerInputStream);
			String newBasePath = servletContext.getContextPath()+"/api";
			
			//no update needed
			if (newBasePath.equals(swaggerProperties.getString(basePath)))
				return;
			
			//update base path and write it back out to the properties file
			swaggerProperties.remove(basePath);
			swaggerProperties.put(basePath, newBasePath);
			BufferedWriter swaggerWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(servletContext.getRealPath("swagger/properties.json"))));
			swaggerWriter.write(swaggerProperties.toString());
			swaggerWriter.close();
		} catch (Exception exception) {
			Log4AltoroJ.getInstance().logError("Can't automatically initialize Swagger proerties.\n "
												+ "Please set \"basePath\" property in /WebContent/swagger/properties.json file manually to match your context path with /api suffix\n"
												+ "For example: /AltoroJ/api if AltoroJ index page is at http://appscanvm/AltoroJ/index.html /n"
												+ "Error message: " + exception.getMessage());
//			e.printStackTrace();
		}
		
		//parse swagger properties
		swaggerInitialized = true;
	}
	
	
}	