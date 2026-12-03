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
import java.util.Date;

import com.ibm.security.appscan.altoromutual.util.DBUtil;

/**
 * This class models a user
 * @author Alexei
 *
 */
public class User implements java.io.Serializable{

	private static final long serialVersionUID = -4566649173574593144L;
	
	public static enum Role{User, Admin};
	
	private String username, firstName, lastName;
	private Role role = Role.User;
	
	private Date lastAccessDate = null;
	
	/**
	 * Creates a bank user record.
	 *
	 * @param username the user's login name
	 * @param firstName the user's given name
	 * @param lastName the user's family name
	 */
	public User(String username, String firstName, String lastName) {
		this.username = username;
		this.firstName = firstName;
		this.lastName = lastName;
		lastAccessDate = new Date();
	}
	
	/**
	 * Updates the user's role.
	 * Does not return a value.
	 *
	 * @param role the new role
	 */
	public void setRole(Role role){
		this.role = role;
	}
	
	/**
	 * Gets the user's role.
	 *
	 * @return the assigned role
	 */
	public Role getRole(){
		return role;
	}
	
	/**
	 * Gets the user's last access date.
	 *
	 * @return the stored last access date
	 */
	public Date getLastAccessDate() {
		return lastAccessDate;
	}

	/**
	 * Updates the user's last access date.
	 * Does not return a value.
	 *
	 * @param lastAccessDate the new last access date
	 */
	public void setLastAccessDate(Date lastAccessDate) {
		this.lastAccessDate = lastAccessDate;
	}

	/**
	 * Gets the user's login name.
	 *
	 * @return the username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Gets the user's given name.
	 *
	 * @return the stored first name
	 */
	public String getFirstName() {
		return firstName;
	}

	/**
	 * Gets the user's family name.
	 *
	 * @return the stored last name
	 */
	public String getLastName() {
		return lastName;
	}
	
	/**
	 * Loads the user's accounts.
	 *
	 * @return the account records, or null if they cannot be loaded
	 */
	public Account[] getAccounts(){
		try {
			return DBUtil.getAccounts(username);
		} catch (SQLException exception) {
			exception.printStackTrace();
			return null;
		}
	}
	
	/**
	 * Finds an account among the user's accounts.
	 *
	 * @param accountNumber the account number to match
	 * @return the matching account, or null if not found
	 */
	public Account lookupAccount(Long accountNumber) {
		for (Account account : getAccounts()) {
			if (account.getAccountId() == accountNumber)
				return account;
		}
		return null;
	}
	
	/**
	 * Finds the user's credit card account.
	 *
	 * @return the credit card account number, or -1 if none is found
	 */
	public long getCreditCardNumber(){
		for (Account account: getAccounts()){
			if (DBUtil.CREDIT_CARD_ACCOUNT_NAME.equals(account.getAccountName()))
				return account.getAccountId();
		}
		return -1L;
	}
	
	/**
	 * Retrieves transactions for the selected accounts and date range.
	 *
	 * @param startDate the optional lower date bound
	 * @param endDate the optional upper date bound
	 * @param accounts the accounts to search
	 * @return the matching transactions
	 */
	public Transaction[] getUserTransactions(String startDate, String endDate, Account[] accounts) throws SQLException {
		
		Transaction[] transactions = null;
		transactions = DBUtil.getTransactions(startDate, endDate, accounts, -1);
		return transactions; 
	}
}
