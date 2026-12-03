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
package com.ibm.security.appscan.altoromutual.filter;

import javax.servlet.Filter;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.ibm.security.appscan.altoromutual.model.User;
import com.ibm.security.appscan.altoromutual.model.User.Role;
import com.ibm.security.appscan.altoromutual.util.ServletUtil;

import java.io.IOException;

/**
 * This filter class controls access to administrator sections of the application  
 * @author Alexei
 *
 */
public class AdminFilter implements Filter {
	/**
	 * Creates an administration access filter.
	 */
	public AdminFilter() {
		super();
	}

	/**
	 * Receives the filter configuration; no initialization is needed.
	 * Does not return a value.
	 *
	 * @param config the configuration supplied by the servlet container
	 */
	public void init(FilterConfig config) throws ServletException {
		// do nothing
	}

	/**
	 * Passes eligible administrative requests down the chain or redirects the caller.
	 * Does not return a value.
	 *
	 * @param servletRequest the incoming servlet request
	 * @param servletResponse the response used for redirects
	 * @param chain the remaining filter chain
	 */
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
		if (servletRequest instanceof HttpServletRequest){
			//someone logged in through admin-only section of the site
			HttpServletRequest request = (HttpServletRequest)servletRequest;
			Object adminSessionAttribute = request.getSession().getAttribute(ServletUtil.SESSION_ATTR_ADMIN_KEY);
						
			Object user = request.getSession().getAttribute(ServletUtil.SESSION_ATTR_USER);
				
			if ((user != null && ((User)user).getRole() == Role.Admin) 
						|| (adminSessionAttribute != null && adminSessionAttribute instanceof String && ((String)adminSessionAttribute).equals(ServletUtil.SESSION_ATTR_ADMIN_VALUE))){
				chain.doFilter(servletRequest, servletResponse);
				return;
			} else if (request.getRequestURL().toString().endsWith("/admin/login.jsp") || request.getRequestURL().toString().endsWith("/admin/doAdminLogin")){
				chain.doFilter(servletRequest, servletResponse);
				return;
			} else if (user == null || !(user instanceof User)){
				((HttpServletResponse)servletResponse).sendRedirect(request.getContextPath()+"/login.jsp");
				return;
			} else {
				((HttpServletResponse)servletResponse).sendRedirect(request.getContextPath()+"/bank/main.jsp");
				return;
			}
		}
	}

	/**
	 * Receives the shutdown callback; no cleanup is needed.
	 * Does not return a value.
	 */
	public void destroy() {
		// do nothing
	}

}