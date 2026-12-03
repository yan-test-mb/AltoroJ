/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.util;

import java.nio.charset.Charset;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.StringTokenizer;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringEscapeUtils;
import com.ibm.security.appscan.altoromutual.model.Account;
import com.ibm.security.appscan.altoromutual.model.User;

public class OperationsUtil {

	/**
	 * Processes a transfer requested through the REST API.
	 *
	 * @param request the HTTP request identifying the user
	 * @param creditAccountId the destination account number
	 * @param debitAccountId the source account number
	 * @param amount the amount to transfer
	 * @return a confirmation or error message
	 */
	public static String doApiTransfer(HttpServletRequest request, long creditAccountId, long debitAccountId,
			double amount) {
		
		try {
			User user = OperationsUtil.getUser(request);
			String userName = user.getUsername();
			String message = DBUtil.transferFunds(userName, creditAccountId, debitAccountId, amount);
			if (message != null){
				message = "ERROR: " + message;
			} else {
				message = amount + " was successfully transferred from Account " + debitAccountId + " into Account " + creditAccountId + " at " + new SimpleDateFormat().format(new Date()) + ".";
			}
			
			return message;
			
		} catch (SQLException exception) {
			return "ERROR - failed to transfer funds: " + exception.getLocalizedMessage();
		}
	}
	
	
	/**
	 * Processes a transfer requested through the web form.
	 *
	 * @param request the HTTP request providing the session and cookies
	 * @param creditAccountId the destination account number
	 * @param accountIdString the source account number or name
	 * @param amount the amount to transfer
	 * @return a confirmation or error message
	 */
	public static String doServletTransfer(HttpServletRequest request, long creditAccountId, String accountIdString,
			double amount) {
		
		long debitAccountId = 0;

		User user = ServletUtil.getUser(request);
		String userName = user.getUsername();
		
		try {
			Long accountId = -1L;
			Cookie[] cookies = request.getCookies();
			
			Cookie altoroCookie = null;
			
			for (Cookie cookie: cookies){
				if (ServletUtil.ALTORO_COOKIE.equals(cookie.getName())){
					altoroCookie = cookie;
					break;
				}
			}
			
			Account[] cookieAccounts = null;
			if (altoroCookie == null)
				cookieAccounts = user.getAccounts();			
			else
				cookieAccounts = Account.fromBase64List(altoroCookie.getValue());
			
			
			
			try {
				accountId = Long.parseLong(accountIdString);
			} catch (NumberFormatException exception) {
				//do nothing here. continue processing
			}
			
			if (accountId > 0) {
				for (Account account: cookieAccounts){
					if (account.getAccountId() == accountId){
						debitAccountId = account.getAccountId();
						break;
					}
				}
			} else {
				for (Account account: cookieAccounts){
					if (account.getAccountName().equalsIgnoreCase(accountIdString)){
						debitAccountId = account.getAccountId();
						break;
					}
				}
			}
			
		} catch (Exception exception){
			//do nothing
		}
		
		//we will not send an error immediately, but we need to have an indication when one occurs...
		String message = null;
		if (creditAccountId < 0){
			message = "Destination account is invalid";
		} else if (debitAccountId < 0) {
			message = "Originating account is invalid";
		} else if (amount < 0){
			message = "Transfer amount is invalid";
		}
		
		//if transfer amount is zero then there is nothing to do
		if (message == null && amount > 0){
			//Notice that available balance is not checked
			message = DBUtil.transferFunds(userName, creditAccountId, debitAccountId, amount);
		}
		
		if (message != null){
			message = "ERROR: " + message;
		} else {
			message = amount + " was successfully transferred from Account " + debitAccountId + " into Account " + creditAccountId + " at " + new SimpleDateFormat().format(new Date()) + ".";
		}
		
		return message;
	}

	/**
	 * Stores a feedback submission when retention is enabled.
	 *
	 * @param name the submitter's name
	 * @param email the submitter's email address
	 * @param subject the feedback subject
	 * @param comments the feedback message
	 * @return the storage result as a string, or null if retention is disabled
	 */
	public static String sendFeedback(String name, String email,
			String subject, String comments) {
		
		if (ServletUtil.isAppPropertyTrue("enableFeedbackRetention")) {
			email = StringEscapeUtils.escapeSql(email);
			subject = StringEscapeUtils.escapeSql(subject);
			comments = StringEscapeUtils.escapeSql(comments);

			long feedbackId = DBUtil.storeFeedback(name, email, subject, comments);
			return String.valueOf(feedbackId);
		}

		return null;
	}
	
	/**
	 * Loads the user identified by a REST request.
	 *
	 * @param request the HTTP request bearing the authorization token
	 * @return the user record, or null if not found
	 */
	public static User getUser(HttpServletRequest request) throws SQLException{
		
		String accessToken = request.getHeader("Authorization").replaceAll("Bearer ", "");
		
		//Get username password and date 
		String decodedToken = new String(Base64.decodeBase64(accessToken));
		StringTokenizer tokenizer = new StringTokenizer(decodedToken,":");
		String username = new String(Base64.decodeBase64(tokenizer.nextToken()));
		return DBUtil.getUserInfo(username);
		
	}
	
	/**
	 * Generates random bytes and decodes them as UTF-8.
	 *
	 * @return the string decoded from the seven generated bytes
	 */
	public static String makeRandomString() {
	    byte[] array = new byte[7]; // length is bounded by 7
	    new Random().nextBytes(array);
	    String generatedString = new String(array, Charset.forName("UTF-8"));
	 
	    return generatedString;
	}
	
 }
