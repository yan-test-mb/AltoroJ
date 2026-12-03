<%-- Copyright (c) 2026 Cass
--%><%@ page language="java" contentType="text/html; charset=ISO-8859-1"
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
    
<jsp:include page="/header.jspf"/>

<div id="wrapper" style="width: 99%;">
	<jsp:include page="membertoc.jspf"/>
    <td valign="top" colspan="3" class="border-bottom">
    	<%@page import="com.ibm.security.appscan.altoromutual.model.Account"%>
		
		<%
					com.ibm.security.appscan.altoromutual.model.User user = (com.ibm.security.appscan.altoromutual.model.User)request.getSession().getAttribute("user");
				%>
				
		<script type="text/javascript">
		
			/**
			 * Checks the account selection and amount on the page.
			 *
			 * @param {HTMLFormElement} transferForm The submitting form; its fields are read from the page by ID.
			 * @returns {boolean} Whether the accounts differ and the amount is greater than zero.
			 */
			function confirminput(transferForm) {
				var sourceAccount=document.getElementById("fromAccount").value;
				var destinationAccount=document.getElementById("toAccount").value;
				var transferAmount=document.getElementById("transferAmount").value;
				
				if (sourceAccount == destinationAccount) {
					alert("From Account and To Account fields cannot be the same.");
					return false;
				}
				else if (!(transferAmount > 0)){
					alert("Transfer Amount must be a number greater than 0.");
					return false;
				}
		
				return true;
			}

		</script>
		
		<div class="float-left" style="width: 99%;">
		
		<form id="tForm" name="tForm" method="post" action="doTransfer" onsubmit="return (confirminput(tForm));">
		
		<h1>Transfer Funds</h1>
		
		<table cellSpacing="0" cellPadding="1" width="100%" border="0">
		  <tr>
		    <td><strong>From Account:</strong>
		    </td>
		    <td>
			  <select size="1" id="fromAccount" name="fromAccount">
				<% 
				for (Account account: user.getAccounts()){
					out.println("<option value=\""+account.getAccountId()+"\" >" + account.getAccountId() + " " + account.getAccountName() + "</option>");
				}
				%>
			  </select>
		    </td>
		  </tr>
		  <tr>
		    <td><strong>To Account:</strong></td>
		    <td>
			  <select size="1" id="toAccount" name="toAccount">
				<% 
				for (Account account: user.getAccounts()){
					out.println("<option value=\""+account.getAccountId()+"\">" + account.getAccountId() + " " + account.getAccountName() + "</option>");
				}
				%>
			  </select>
		    </td>
		  </tr>
		  <tr>
		    <td><strong> Amount to Transfer:</strong>
		    </td>
		    <td><input type="text" id="transferAmount" name="transferAmount"></td>
		  </tr>
		  <tr>
		    <td colspan="2" align="center"><input type="submit" name="transfer" value="Transfer Money" ID="transfer"></td>
		  </tr>
		  <tr>
		    <td colspan="2">&nbsp;</td>
		  </tr>
		  <tr>
		    <td colspan="2" align="center">
		    <span id="_ctl0__ctl0_Content_Main_postResp" align="center"><span style='color: Red'><%=(request.getAttribute("message")==null)?"":request.getAttribute("message") %></span></span>
		    <span id="soapResp" name="soapResp" align="center" />
		    </td>
		  </tr>
		</table>
		</form>
		
		</div>       
    </td>	
</div>

<jsp:include page="/footer.jspf"/>  