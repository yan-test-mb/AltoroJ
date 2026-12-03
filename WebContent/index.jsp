<%-- Copyright (c) 2026 Cass
--%><%@page import="java.io.BufferedReader"%>
<%@page import="java.io.InputStream"%>
<%@page import="java.io.InputStreamReader"%>
<%@page import="com.ibm.security.appscan.altoromutual.util.ServletUtil"%>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>

<%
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
%> 
    
<jsp:include page="header.jspf"/>

<div id="wrapper" style="width: 99%;">
	<jsp:include page="toc.jspf"/>
    <td valign="top" colspan="3" class="border-bottom">
		<%		
		java.lang.String content = request.getParameter("content");
		if (content == null)
			content = "default.htm";
		else
			content = request.getParameter("content");
		
		if (ServletUtil.isAppPropertyTrue("advancedStaticPageProcessing")){
			String path  = request.getSession().getServletContext().getRealPath("/static");

	        %>

	        <%  try { %>
	                <%
	                 String text = "";
	                 String command = "";
					 String shell = "";
					 String shellArgument = "";
					 
	                 if(System.getProperty("os.name").toLowerCase().contains("windows"))
	                 {
	                	 shell = "cmd";
                                 shellArgument = "/c";
	                	 command = "type \"" + path + "\\" + content + "\"";
	                 }
	                 else
	                 {
	                	 shell = "bash";
                                 shellArgument = "-c";
	                	 command = "cat '" + path + "/" + content +"'";
	                 }

	                 Process process = Runtime.getRuntime().exec(new String[] {shell, shellArgument, command});
	                 InputStream processOutput = null;
	                 int exitCode = 0;
	                 try
	                 {
	                         exitCode = process.exitValue();
	                 }
	                 catch(Exception exception){}

	                 if(exitCode != 0)
	                 {
	                         processOutput = process.getErrorStream();
	                 }
	                 else
	                 {
	                         processOutput = process.getInputStream();
	                 }

					InputStreamReader outputReader = new InputStreamReader(processOutput);
					BufferedReader bufferedReader = new BufferedReader(outputReader);
					String line;
					while ((line = bufferedReader.readLine()) != null) {
						text += line + "\n";
					}

				%>
				<%=text %>
			<%  } catch (Exception exception) { %>
				<p>Failed due to <%= ServletUtil.sanitzieHtmlWithRegex(exception.getLocalizedMessage()) %></p>
	 		<% } %>
		<% 
		} else {
			content = "static/"+content;
		%>
		
		<%  try { %>
			<jsp:include page="<%= content %>"/>
		<%  } catch (Exception exception) { %>
			<p>Failed due to <%= ServletUtil.sanitzieHtmlWithRegex(exception.getLocalizedMessage()) %></p>
 		<% } 
		}%>
    </td>
	
</div>

<jsp:include page="footer.jspf"/>