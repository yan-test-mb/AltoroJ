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
package com.ibm.security.appscan.altoromutual.model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.StringTokenizer;

import org.apache.commons.codec.binary.Base64;

import com.ibm.security.appscan.altoromutual.util.DBUtil;

/**
 * This class models user's account
 * @author Alexei
 */
public class Account {
	private long accountId = -1;
	private String accountName = null;
	private double balance = -1;
	
	/**
	 * Looks up an account by its textual account number.
	 *
	 * @param accountNumber the numeric account number as text
	 * @return the matching account, or null for a blank or unmatched number
	 */
	public static Account getAccount(String accountNumber) throws SQLException {
		if (accountNumber == null || accountNumber.trim().length() == 0)
			return null;

		long account = Long.parseLong(accountNumber);

		return getAccount(account);
	}
	
	/**
	 * Looks up an account by number.
	 *
	 * @param account the numeric account number
	 * @return the matching account, or null if it is not found
	 */
	public static Account getAccount(long account) throws SQLException {
		return DBUtil.getAccount(account);
	}
	
	/**
	 * Creates a bank account record.
	 *
	 * @param accountId the account number
	 * @param accountName the account's display name
	 * @param balance the opening balance
	 */
	public Account(long accountId, String accountName, double balance) {
		this.accountId = accountId;
		this.accountName = accountName;
		this.balance = balance;
	}
	
	/**
	 * Gets the account number.
	 *
	 * @return the account number
	 */
	public long getAccountId() {
		return accountId;
	}

	/**
	 * Updates the account number.
	 * Does not return a value.
	 *
	 * @param accountId the new account number
	 */
	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	/**
	 * Gets the balance.
	 *
	 * @return the current account balance
	 */
	public double getBalance() {
		return balance;
	}

	/**
	 * Updates the balance.
	 * Does not return a value.
	 *
	 * @param balance the new balance as a whole number
	 */
	public void setBalance(long balance) {
		this.balance = balance;
	}

	/**
	 * Gets the account name.
	 *
	 * @return the display name of the account
	 */
	public String getAccountName() {
		return accountName;
	}
	
	/**
	 * Decodes the list of account records.
	 *
	 * @param encodedAccounts the Base64-encoded account list
	 * @return the account records decoded from the list
	 */
	public static Account[] fromBase64List (String encodedAccounts){
                String accounts = new String(Base64.decodeBase64(encodedAccounts));
		
		StringTokenizer outerTokens = new StringTokenizer(accounts, "|");
		ArrayList<Account> accountList = new ArrayList<Account>();
		
		while (outerTokens.hasMoreTokens()){
			StringTokenizer tokens = new StringTokenizer(outerTokens.nextToken(), "~");
			
			long decodedAccountId = -1;
			String decodedAccountName = null;
			double decodedBalance = Double.MAX_VALUE;
			if (tokens.hasMoreTokens())
				decodedAccountId = Long.valueOf(tokens.nextToken());
			
			if (tokens.hasMoreTokens())
				decodedAccountName = tokens.nextToken();
			
			if (tokens.hasMoreTokens())
				decodedBalance = Double.valueOf(tokens.nextToken());
			
			if (decodedAccountId > -1 && decodedAccountName != null && decodedBalance != Double.MAX_VALUE){
				accountList.add(new Account(decodedAccountId, decodedAccountName, decodedBalance));
			}
		}
		
		return (accountList.toArray(new Account[accountList.size()]));
	}
	
	/**
	 * Encodes account records for storage in a cookie.
	 *
	 * @param accounts the account records to encode
	 * @return the Base64-encoded account list
	 */
	public static String toBase64List(Account[] accounts){
	
		StringBuffer accountList = new StringBuffer();
		
		for (Account account:accounts){
			accountList.append(account.getAccountId());
			accountList.append("~");
			accountList.append(account.getAccountName());
			accountList.append("~");
			accountList.append(account.getBalance());
			accountList.append("|");
		}
		
		return Base64.encodeBase64String(accountList.toString().getBytes());
		
	}
}
