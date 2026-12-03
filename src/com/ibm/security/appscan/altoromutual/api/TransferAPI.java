/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.api;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.wink.json4j.*;

import com.ibm.security.appscan.altoromutual.util.OperationsUtil;

@Path("transfer")
public class TransferAPI extends AltoroAPI {
	
	/**
	 * Processes a transfer between accounts.
	 *
	 * @param requestBody the JSON body containing fromAccount, toAccount, and transferAmount
	 * @param request the HTTP request identifying the user
	 * @return a success or error response
	 */
	@POST
	public Response trasnfer(String requestBody,
			@Context HttpServletRequest request) {
		
		JSONObject responseJson = new JSONObject();
		Long creditAccountId;
		Long fromAccount;
		double amount;
		String message;
		
		try {
			responseJson =new JSONObject(requestBody);
			//Get the transaction parameters
			creditAccountId = Long.parseLong(responseJson.get("toAccount").toString());
			fromAccount = Long.parseLong(responseJson.get("fromAccount").toString());
			amount = Double.parseDouble(responseJson.get("transferAmount").toString());
			message = OperationsUtil.doApiTransfer(request,creditAccountId,fromAccount,amount);
		} catch (JSONException exception) {
			return Response.status(Response.Status.BAD_REQUEST).entity("An error has occurred: " + exception.getLocalizedMessage()).build();
		}
			
		if(message.startsWith("ERROR")){
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("\"error\":\"" + message+"\"}").build();
		}
		
		return Response.status(Response.Status.OK).entity("{\"success\":\""+message+"\"}").type(MediaType.APPLICATION_JSON_TYPE).build();
	}
}
