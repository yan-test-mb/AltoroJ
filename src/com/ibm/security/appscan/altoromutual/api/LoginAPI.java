/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.api;

import java.security.InvalidParameterException;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.codec.binary.Base64;
import org.apache.wink.json4j.*;
import com.ibm.security.appscan.altoromutual.util.DBUtil;
import com.ibm.security.appscan.altoromutual.util.OperationsUtil;

@Path("/login")
public class LoginAPI{

	/**
	 * Reports login status for a request that passed the API authentication filter.
	 *
	 * @param request the HTTP request supplied by the REST framework
	 * @return a JSON response reporting a logged-in status
	 */
	@GET
	public Response checkLogin(@Context HttpServletRequest request) throws JSONException {
		JSONObject responseJson = new JSONObject();
		responseJson.put("loggedin", "true");
		return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
	}

	/**
	 * Processes a login request.
	 *
	 * @param requestBody the JSON body containing username and password
	 * @param request the HTTP request supplied by the REST framework
	 * @return a JSON response containing login status and a token on success, or an error response
	 */
	@POST
	@PermitAll
	public Response login(String requestBody, @Context HttpServletRequest request) throws JSONException {

		JSONObject responseJson = new JSONObject();
		try {
			responseJson =new JSONObject(requestBody);
		} catch (Exception exception) {
			// e.printStackTrace();
			responseJson.clear();
			responseJson.put("error", "body is not JSON");
			return Response.status(Response.Status.BAD_REQUEST).entity(responseJson.toString()).build();
		}

		// Check username and password parameters are there
		if (!(responseJson.containsKey("username") && responseJson.containsKey("password"))) {
			responseJson.clear();
			responseJson.put("error", "username or password parameter missing");
			return Response.status(Response.Status.BAD_REQUEST).entity(responseJson.toString()).build();
		}

		String username, password;
		username = responseJson.get("username").toString().toLowerCase();
		password = responseJson.get("password").toString().toLowerCase();

		responseJson.clear();
		
		try {
			if (!DBUtil.isValidUser(username, password)) {
				throw new InvalidParameterException(
						"We're sorry, but this username or password was not found in our system.");
			}
		} catch (Exception exception) {
			if (exception instanceof InvalidParameterException)
				System.out.println("Invalid user error: " + exception.getLocalizedMessage());
			
			responseJson.put("error", exception.getLocalizedMessage());
			return Response.status(Response.Status.BAD_REQUEST).entity(responseJson.toString()).build();
		}

		try {
			responseJson.put("success", username + " is now logged in");
			
			//Generate a very basic auth token      			
			String authorizationToken = Base64.encodeBase64String(username.getBytes()) +":"+ Base64.encodeBase64String(password.getBytes()) +":"+OperationsUtil.makeRandomString();
			
			responseJson.put("Authorization",Base64.encodeBase64String(authorizationToken.getBytes()));
			return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
		} catch (Exception exception) {
			responseJson.put("failed", "Unexpected error occured. Please try again.");
			responseJson.put("error", exception.getLocalizedMessage());
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseJson.toString()).build();
		}
	}
}
