/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.api;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import com.ibm.security.appscan.altoromutual.model.Account;
import com.ibm.security.appscan.altoromutual.model.Transaction;
import com.ibm.security.appscan.altoromutual.model.User;
import com.ibm.security.appscan.altoromutual.util.DBUtil;
import com.ibm.security.appscan.altoromutual.util.OperationsUtil;


@Path("/account")
public class AccountAPI extends AltoroAPI {

	// For the get method return all accounts
	/**
	 * Lists the requesting user's bank accounts.
	 *
	 * @param request the HTTP request identifying the user
	 * @return a JSON account list or an error response
	 */
	@GET
	public Response getAccounts(@Context HttpServletRequest request) {

		// HttpSession session = request.getSession(true);
		String response;
	
		
		try {
			Account[] account = (OperationsUtil.getUser(request)).getAccounts();
			// System.out.println("We got so far!");
			response = "{\"Accounts\":\n[\n";
			for (int index = 0; index < account.length; index++) {
				response = response + "{ \"Name\" : \"" + account[index].getAccountName()
						+ "\", \"id\": \"" + account[index].getAccountId() + "\"}";
				if (index < account.length - 1)
					response = response + ",\n";
			}
			response = response + "\n]}";

		} catch (Exception exception) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + exception.getLocalizedMessage()).build();
		}

		return Response.status(Response.Status.OK).entity(response).type(MediaType.APPLICATION_JSON_TYPE).build();
	}

	// Method to return details about a specific account
	/**
	 * Retrieves a balance and recent activity for an account.
	 *
	 * @param accountNumber the account number from the URL
	 * @param request the HTTP request supplied by the REST framework
	 * @return a JSON balance and transaction summary or an error response
	 */
	@GET
	@Path("/{accountNo}")
	public Response getAccountBalance(@PathParam("accountNo") String accountNumber,
			@Context HttpServletRequest request) {

		// Check that the user is logged in
		// System.out.println(accountNo);
		String response;

		// not checking the account number, side privilege escalation possible
		try {
			// Get the account balance
			double unformattedBalance = Account.getAccount(accountNumber).getBalance();
			String format = (unformattedBalance < 1) ? "$0.00" : "$.00";
			String balance = new DecimalFormat(format).format(unformattedBalance);
			response = "{\"balance\" : \"" + balance + "\" ,\n";
			// Get the last 10 transactions

			// return Response.status(200).entity(balance).build();
		} catch (Exception exception) {
			return Response
					.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("{Error : " + exception.getLocalizedMessage())
					.build();
		}

		// Get the last 10 transactions
		String lastTenTransactions;
		lastTenTransactions = this.getLastTenTransactions(accountNumber);
		if (lastTenTransactions.equals("Error")) {
			return Response
					.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("{Error : Unexpected error during transfer}")
					.build();
		}
		response = response + lastTenTransactions;

		JSONObject responseJson = new JSONObject();
		try {

			response = response
					+ "\"credits\":[{\"account\":\"1001160140\", \"date\":\"2004-12-29\", \"description\":\"Paycheck\", \"amount\":\"1200\"},{\"account\":\"1001160140\", \"date\":\"2005-01-12\", \"description\":\"Paycheck\", \"amount\":\"1200\"},{\"account\":\"1001160140\", \"date\":\"2005-01-29\", \"description\":\"Paycheck\", \"amount\":\"1200\"},{\"account\":\"1001160140\", \"date\":\"2005-02-12\", \"description\":\"Paycheck\", \"amount\":\"1200\"},{\"account\":\"1001160140\", \"date\":\"2005-03-01\", \"description\":\"Paycheck\", \"amount\":\"1200\"},{\"account\":\"1001160140\", \"date\":\"2005-03-15\", \"description\":\"Paycheck\", \"amount\":\"1200\"}],";
			response = response
					+ "\"debits\":[{\"account\":\"1001160140\", \"date\":\"2005-01-17\", \"description\": \"Withdrawal\" , \"amount\":\"2.85\"},{\"account\":\"1001160140\", \"date\":\"2005-01-25\", \"description\": \"Rent\" , \"amount\":\"800\"},{\"account\":\"1001160140\", \"date\":\"2005-01-27\", \"description\": \"Electric Bill\" , \"amount\":\"45.25\"},{\"account\":\"1001160140\", \"date\":\"2005-01-28\", \"description\": \"Heating\" , \"amount\":\"29.99\"},{\"account\":\"1001160140\", \"date\":\"2005-01-29\", \"description\": \"Transfer to Savings\" , \"amount\":\"321\"},{\"account\":\"1001160140\", \"date\":\"2005-01-29\", \"description\": \"Groceries\" , \"amount\":\"19.6\"}]}";
			responseJson =new JSONObject(response);
			responseJson.put("accountId", accountNumber);
			return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
		}catch (JSONException exception) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("An error has occurred: " + exception.getLocalizedMessage()).build();
		}
	}

	// Methods for getting the transactions

	// Get the last 10 transactions
	/**
	 * Retrieves the most recent transactions for an account.
	 *
	 * @param accountNumber the account number from the URL
	 * @param request the HTTP request supplied by the REST framework
	 * @return a response containing up to ten recent transactions or an error
	 */
	@GET
	@Path("/{accountNo}/transactions")
	public Response showLastTenTransactions(
			@PathParam("accountNo") String accountNumber,
			@Context HttpServletRequest request) {
		String response;

		response = "{";
		// Get the last 10 transactions
		String lastTenTransactions;
		lastTenTransactions = this.getLastTenTransactions(accountNumber);
		if (lastTenTransactions.equals("Error")) {
			return Response
					.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("{Error : Unexpected error during transfer}")
					.build();
		}
		response = response + lastTenTransactions;
		response = response + "}";

		try {
			JSONObject responseJson = new JSONObject();
			responseJson =new JSONObject(response);
			return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
		} catch (JSONException exception) {
			return Response
					.status(Response.Status.OK)
					.entity("{ \"Error\" : \"Unexpected error occured retrieving transactions.\"} " + exception.getLocalizedMessage())
					.build();
		}
	}

	// Get transactions between two dates
	/**
	 * Looks up transactions over a date range for a bank account.
	 *
	 * @param accountNumber the account number from the URL
	 * @param requestBody the JSON body with startDate and endDate strings
	 * @param request the HTTP request identifying the user
	 * @return a JSON transaction list or an error response
	 */
	@POST
	@Path("/{accountNo}/transactions")
	public Response getTransactions(@PathParam("accountNo") String accountNumber,
			String requestBody, @Context HttpServletRequest request) throws SQLException {

		/*if (!this.loggedIn(request)) {
			return Response.status(401).entity("{\"loggedIn\" : \"false\"}")
					.build();
		}*/
		User user = OperationsUtil.getUser(request);
		String startString;
		String endString;
		
		JSONObject responseJson = new JSONObject();
		try {
			responseJson =new JSONObject(requestBody);
			startString = (String) responseJson.get("startDate");
			endString = (String) responseJson.get("endDate");
		} catch (JSONException exception) {
			return Response.status(Response.Status.BAD_REQUEST)
					.entity("{Error : Unexpected request format}").build();
		}

		Transaction[] transactions = new Transaction[0];

		try {
			Account[] account = new Account[1];
			account[0] = user.lookupAccount(Long.parseLong(accountNumber));

			transactions = user.getUserTransactions(startString, endString,
					account);
		} catch (SQLException exception) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("{Error : Database failed to return requested data} " + exception.getLocalizedMessage())
					.build();
		}

		String response = "{\"transactions\":[";
		
		for (int index = 0; index < transactions.length; index++) {
			// limit to 100 entries
			if (index == 100)
				break;

			double unformattedAmount = transactions[index].getAmount();
			String format = (unformattedAmount < 1) ? "$0.00" : "$.00";
			String amount = new DecimalFormat(format).format(unformattedAmount);
			String date = new SimpleDateFormat("yyyy-MM-dd HH:mm")
					.format(transactions[index].getDate());

			response += "{\"id\":" + "\"" + transactions[index].getTransactionId()
					+ "\"," + "\"date\":" + "\"" + date + "\","
					+ "\"account\":\"" + transactions[index].getAccountId() + "\","
					+ "\"type\":\"" + transactions[index].getTransactionType()+
					"\"," + "\"amount\":\"" + amount + "\"}";
			if(index<transactions.length-1) response+=",";
		}
		response += "]}";

		try {
			responseJson =new JSONObject(response);
			return Response.status(Response.Status.OK).entity(responseJson.toString()).type(MediaType.APPLICATION_JSON_TYPE).build();
		} catch (JSONException exception) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("An error has occurred: " + exception.getLocalizedMessage()).build();
		}
	}

	// utilities for the API
	private String getLastTenTransactions(String accountNumber) {
		String response = "";
		try {
			response = response + "\"last_10_transactions\" :\n[";
			Transaction[] transactions = DBUtil
					.getTransactions(null, null, new Account[] { DBUtil
							.getAccount(Long.valueOf(accountNumber)) }, 10);
			for (Transaction transaction : transactions) {
				double unformattedAmount = transaction.getAmount();
				String dollarFormat = (unformattedAmount < 1) ? "$0.00" : "$.00";
				String amount = new DecimalFormat(dollarFormat).format(unformattedAmount);
				String date = new SimpleDateFormat("yyyy-MM-dd")
						.format(transaction.getDate());
				response = response + "{\"date\" : \"" + date
						+ "\", \"transaction_type\" : \""
						+ transaction.getTransactionType()
						+ "\", \"ammount\" : \"" + amount + "\" },\n";
			}
			response = response + "],\n";
		} catch (Exception exception) {
			return "Error: " + exception.getLocalizedMessage();
		}

		return response;

	}

}
