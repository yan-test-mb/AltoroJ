/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import com.ibm.security.appscan.Log4AltoroJ;
import com.ibm.security.appscan.altoromutual.util.DBUtil;
import com.ibm.security.appscan.altoromutual.util.ServletUtil;

public class StartupListener implements ServletContextListener {

	/**
	 * Initializes application settings, logging, database access, and REST configuration.
	 * Does not return a value.
	 *
	 * @param event the startup event containing the servlet context
	 */
	@Override
	public void contextInitialized(ServletContextEvent event) {
		try {
		ServletUtil.initializeAppProperties(event.getServletContext());
		ServletUtil.initializeLogFile(event.getServletContext());
		DBUtil.isValidUser("bogus", "user");
		ServletUtil.initializeRestAPI(event.getServletContext());
		System.out.println("AltoroJ initialized");
		} catch (Exception exception) {
			Log4AltoroJ.getInstance().logError("Error during AltoroJ initialization:" + exception.getMessage());
//			e.printStackTrace();
		}
	}

	/**
	 * Receives the shutdown callback; no cleanup is needed.
	 * Does not return a value.
	 *
	 * @param event the shutdown event containing the servlet context
	 */
	@Override
	public void contextDestroyed(ServletContextEvent event) {
		// do nothing
	}

}
