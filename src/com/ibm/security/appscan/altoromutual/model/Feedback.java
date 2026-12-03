/* Copyright (c) 2026 Cass */
package com.ibm.security.appscan.altoromutual.model;

/*
 * Submitted feedback bean
 */
public class Feedback {
	
	public static final long FEEDBACK_ALL = -999;
	
	private long feedbackID = -1;
	private String name = null;
	private String email = null;
	private String subject = null;
	private String message = null;

	/**
	 * Creates a feedback record.
	 *
	 * @param feedbackId the stored feedback ID
	 * @param name the submitter's name
	 * @param email the submitter's email address
	 * @param subject the feedback subject
	 * @param message the feedback message
	 */
	public Feedback(long feedbackId, String name, String email, String subject, String message){
		this.feedbackID = feedbackId;
		this.name = name;
		this.email = email;
		this.subject = subject;
		this.message = message;
	}
	
	/**
	 * Gets the feedback ID.
	 *
	 * @return the stored feedback ID
	 */
	public long getFeedbackID() {
		return feedbackID;
	}

	/**
	 * Gets the submitter's name.
	 *
	 * @return the name on the feedback record
	 */
	public String getName() {
		return name;
	}

	/**
	 * Gets the feedback message.
	 *
	 * @return the submitted message text
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Gets the feedback subject.
	 *
	 * @return the submitted subject text
	 */
	public String getSubject() {
		return subject;
	}

	/**
	 * Gets the submitter's email address.
	 *
	 * @return the email address on the feedback record
	 */
	public String getEmail() {
		return email;
	}

}
