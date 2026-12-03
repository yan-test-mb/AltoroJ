/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.api;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.wink.json4j.*;

import com.ibm.security.appscan.altoromutual.util.OperationsUtil;
import com.ibm.security.appscan.altoromutual.util.ServletUtil;
import com.ibm.security.appscan.altoromutual.model.Feedback;

@Path("/feedback")
public class FeedbackAPI extends AltoroAPI{
	
	/**
	 * Processes a feedback submission.
	 *
	 * @param requestBody the JSON body containing name, email, subject, and message
	 * @param request the HTTP request supplied by the REST framework
	 * @return a JSON acknowledgment with a feedback ID, the submitted details if retention is disabled, or an error response
	 */
	@POST
	@PermitAll
	@Path("/submit")
	public Response sendFeedback(String requestBody, @Context HttpServletRequest request) throws JSONException{
		//Retrieve properties file
		//ServletUtil.initializeAppProperties(request.getServletContext());
		
		String response="";
		JSONObject responseJson = new JSONObject();
		try{
		responseJson =new JSONObject(requestBody);
		}catch (Exception exception){
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("{Error: Request is not in JSON format}").build();
		}
		
		//Get the feedback details
		String name;
		String email;
		String subject;
		String comments;
		
		try{
			name = (String) responseJson.get("name");
			email = (String) responseJson.get("email");
			subject = (String) responseJson.get("subject");
			comments = (String) responseJson.get("message");
		}catch(JSONException exception){
			return Response.status(Response.Status.BAD_REQUEST).entity("{\"Error\": \"Body does not contain all the correct attributes\"}").build();
		}
		


		String feedbackId = OperationsUtil.sendFeedback(name, email, subject, comments);
		
		if(feedbackId!=null){
			response="{\"status\":\"Thank you!\",\"feedbackId\":\""+feedbackId+"\"}";
			try{
				responseJson = new JSONObject(response);
				return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
			}
			catch(JSONException exception){
				return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("{\"Error\":\"Unknown internal error:" + exception.getLocalizedMessage() + "\"}").build();
			}
		}
		else{
			responseJson = new JSONObject();
			responseJson.put("name", name);
			responseJson.put("email",email);
			responseJson.put("subject",subject);
			responseJson.put("comments",comments);
			return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
		}
		
		//return Response.status(200).entity("bodyJSON").build();
	}
	
	/**
	 * Retrieves a stored feedback submission.
	 *
	 * @param feedbackId the numeric feedback ID from the URL
	 * @param request the HTTP request supplied by the REST framework
	 * @return a JSON response containing the feedback details
	 */
	@GET
	@Path("/{feedbackId}")
	public Response getFeedback(@PathParam("feedbackId") String feedbackId, @Context HttpServletRequest request){		
		Feedback feedbackDetails = ServletUtil.getFeedback(Long.parseLong(feedbackId));
		String response="";
		response+="{\"name\":\""+feedbackDetails.getName()+"\","+
				   "\n\"email\":\""+feedbackDetails.getEmail()+"\","+
				   "\n\"subject\":\""+feedbackDetails.getSubject()+"\","+
				   "\n\"message\":\""+feedbackDetails.getMessage()+"\"}";
		
		return Response.status(Response.Status.OK).entity(response).type(MediaType.APPLICATION_JSON_TYPE).build();
		
	}
	
}
