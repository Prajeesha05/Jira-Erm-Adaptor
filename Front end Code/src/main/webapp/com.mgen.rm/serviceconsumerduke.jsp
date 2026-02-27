<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %> 
<% String rmServiceURL = (String) request.getAttribute("rmServiceURL"); %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="ISO-8859-1">
	<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
	<title>Consumer Services</title>
  	<link href="<c:url value="/static/css/bootstrap-4.0.0-beta.min.css"/>" rel="stylesheet">
  	<script src="<c:url value="/static/js/bootstrap-4.0.0-beta.min.js"/>"></script>
</head>
<body onload="getRootcontext('<%= rmServiceURL %>')">
	<form id = "form" name = "form" method="get"  enctype="text/plain" >
  		<div style="box-shadow: 0 0 2px black;">
	  		<select id='serverSel' onchange="getProjects('<%= rmServiceURL %>')">
	    		<option>Select Server</option>
	    	</select>
  			<select id='projectSel' onchange="creationSeletionDialogDuke('<%= rmServiceURL %>')">
  				<option>Select Project</option>
    		</select>&nbsp;&nbsp;
			<p style="float: right;">Requirement Management&nbsp;&nbsp;</p>
		</div>
		<div id="configDiv" style="display:none" hidden>
			<label id="gc"><input type="radio" name="config" onclick="configSwitch()">Global Configuration</label>
			<label id="rm"><input type="radio" name="config" onclick="configSwitch()">Requirement Management</label> <br>
    		<iframe src="" id="configIframe" style="border:0px; width:800px; height:547px" ></iframe>
    	</div>
		<div id="delegateDiv" style="display:none">
			<label><input type="radio" name="dialog" onclick="delegateSwitch()">Existing</label>
			<label><input type="radio" name="dialog" onclick="delegateSwitch()">Create</label> <br>
			<iframe src="" id="delegatedIframe" style="border:0px; width:800px; height:547px"></iframe>
		</div>
	</form>
<script type="text/javascript">
var json_response = null;
var config_response = null;
var rmServiceURL;
var popup;

function getRootcontext(rmServiceURL){
	var xhttp = new XMLHttpRequest();
  	xhttp.onreadystatechange = function() {
		if (this.readyState == 4 && this.status == 200) {
			var raw_response = xhttp.responseText;
			var arr = JSON.parse(raw_response)
			var sel = document.getElementById("serverSel")
  			while (sel.options.length > 1) {                
				sel.remove(0);
			}
  			for(var i = 0; i < arr.length; i++) {
  			    var opt = document.createElement('option');
  			   	opt.innerHTML = arr[i]["root"];
  			   	opt.value = arr[i]["rootservices"];
  			    sel.appendChild(opt);   
  			}
		}
		if(this.readyState == 4 && this.status == 401){
			popup = window.open(xhttp.responseText, 'SomeAuthentication', 'width=800,height=600');
		}
	};
	xhttp.onerror= function(e) {
		alert("Error fetching " + rmServiceURL+"/rootservices= error "+e);
	};
	xhttp.open("GET", rmServiceURL+"/rootservices" , true);
	xhttp.send();
}

function getProjects(rmServiceURL){
	var selectedServer = document.getElementById("serverSel").value;
	var xhttp = new XMLHttpRequest();
  	xhttp.onreadystatechange = function() {
		if (this.readyState == 4 && this.status == 200) {
			var raw_response = xhttp.responseText;
			var arr = JSON.parse(raw_response)
			var sel = document.getElementById("projectSel")
  			while (sel.options.length > 1) {                
				sel.remove(0);
			}
  			for(var i = 0; i < arr.length; i++) {
  			    var opt = document.createElement('option');
  			   	opt.innerHTML = arr[i]["projectName"];
  			   	opt.value = arr[i]["xmlService"];
  			    sel.appendChild(opt);   
  			}
		}
		if(this.readyState == 4 && this.status == 401){
			popup = window.open(xhttp.responseText, 'SomeAuthentication', 'width=800,height=600');
		}
	};
	xhttp.onerror= function(e) {
		alert("Error fetching " + rmServiceURL+"/projects?rootservices="+selectedServer +" error "+e);
	};
	xhttp.open("GET", rmServiceURL+"/projects?rootservices="+selectedServer , true);
	xhttp.send();
}

function creationSeletionDialogDuke(rmServiceURL1){
	rmServiceURL = rmServiceURL1;
	var selectedProject = document.getElementById("projectSel").value;
	var selectedServer = document.getElementById("serverSel").value;
	if(selectedProject != ""){
	  	var xhttp = new XMLHttpRequest();
	  	xhttp.onreadystatechange = function() {
			if (this.readyState == 4 && this.status == 200) {
				var raw_response = xhttp.responseText;
				json_response = JSON.parse(raw_response);
				var selection = document.form.dialog;
				document.getElementById('delegatedIframe').src=json_response["selection"]+"#oslc-core-postMessage-1.0";
				selection[0].value = json_response["selection"]+"#oslc-core-postMessage-1.0";
				selection[1].value = json_response["creation"]+"#oslc-core-postMessage-1.0";
				selection[0].checked = true;
				document.getElementById('configIframe').src="";
				//https://localhost:9443/rm/oslc_rm/_1DxpELegEem1D5C3ka5CzA/services.xml
      			//https://localhost:9443/rm/pickers/com.ibm.rdm.web.RRCPicker?projectURL=https%3A%2F%2Flocalhost%3A9443%2Frm%2Frm-projects%2F_1DxpELegEem1D5C3ka5CzA
      			document.getElementById('configDiv').style.display = "none";
      			document.getElementById('delegateDiv').style.display = "block";
			}
			if(this.readyState == 4 && this.status == 401){
				popup = window.open(xhttp.responseText, 'SomeAuthentication', 'width=800,height=600');
			}
		};
		xhttp.onerror= function(e) {
			alert("Error fetching " + rmServiceURL+"/delegate?projectName="+selectedProject +" error "+e);
		};
		xhttp.open("GET", rmServiceURL+"/delegate?projectName="+selectedProject , true);
		xhttp.send();
	}
} 
	
window.addEventListener('message', function (e) {
	var HEADER = "oslc-response:";
   	if (e.source == document.getElementById("delegatedIframe").contentWindow	&& e.data.indexOf(HEADER) == 0) {
       	handleMessage(e.data.slice(HEADER.length));
   	}
   	if (e.source == document.getElementById("configIframe").contentWindow	&& e.data.indexOf(HEADER) == 0) {
   		getStream(e.data.slice(HEADER.length));
   	}  
}, false);

function handleMessage(message) {
   	var results = JSON.parse(message)["oslc:results"];
	if( window.parent != null ) {
 	    window.parent.postMessage(results, "*");
 	} else {
 	    window.postMessage(results, "*");
 	}
}
    
function getStream(stream){
	var stream;
    var results = JSON.parse(stream)["oslc:results"];
	for (var item in results) {
        stream = results[item]["rdf:resource"]
   	}
	if(stream.includes("gc")){
		getGCstream(stream)
	}
	else{
   		getDelegatePicker(stream);
		document.getElementById('configDiv').style.display = "none";
 		document.getElementById('delegateDiv').style.display = "block";
	}
}
	
function getGCstream(gcConfig){
	var selectedProject = document.getElementById("projectSel").value;
	var xhttp = new XMLHttpRequest();
  	xhttp.onreadystatechange = function() {
		if (this.readyState == 4 && this.status == 200) {
			var raw_response = xhttp.responseText;
			if(raw_response.startsWith("http")){
				getDelegatePicker(raw_response);
				document.getElementById('configDiv').style.display = "none";
		 		document.getElementById('delegateDiv').style.display = "block";
			}else{
				alert(raw_response);
			}
		}
		if(this.readyState == 4 && this.status == 401){
			popup = window.open(xhttp.responseText, 'SomeAuthentication', 'width=800,height=600');
		}
	};
	xhttp.onerror= function(e) {
		alert("Error fetching " + rmServiceURL+"/gcstream?gcConfig="+gcConfig  +" error "+e);
	};
	xhttp.open("GET", rmServiceURL+"/gcstream?gcConfig="+gcConfig+"&projectName="+selectedProject , true);
	xhttp.send();	
}

  
function getDelegatePicker(stream){
	var selectedProject = document.getElementById("projectSel").value;
	if(selectedProject != ""){
	  	var xhttp = new XMLHttpRequest();
	  	xhttp.onreadystatechange = function() {
			if (this.readyState == 4 && this.status == 200) {
				var raw_response = xhttp.responseText;
      			json_response = JSON.parse(raw_response);
      			var selection = document.form.dialog;
      			document.getElementById('delegatedIframe').src=json_response["selection"]+"#oslc-core-postMessage-1.0";
      			selection[0].value = json_response["selection"]+"&vvc.configuration="+stream+"#oslc-core-postMessage-1.0";
      			selection[1].value = json_response["creation"]+"&vvc.configuration="+stream+"#oslc-core-postMessage-1.0";
      			selection[0].checked = true;
      			document.getElementById('configIframe').src="";
			}
			if(this.readyState == 4 && this.status == 401){
				popup = window.open(xhttp.responseText, 'SomeAuthentication', 'width=800,height=600');
			}
		};
		xhttp.onerror= function(e) {
			alert("Error fetching " + delegateURL+"/delegate?projectName="+selectedProject +" error "+e);
		};
		xhttp.open("GET", rmServiceURL+"/delegate?projectName="+selectedProject , true);
		xhttp.send();
	}
 }
 
function configSwitch(){
	var configSelection = document.form.config;
	if(configSelection[0].checked){
		document.getElementById('configIframe').src=config_response["gcConfig"];	
	}
	else{
		document.getElementById('configIframe').src=config_response["rmConfig"];
	}
}

function delegateSwitch(){
	var selection = document.form.dialog;
	if(selection[0].checked)
		document.getElementById('delegatedIframe').src=json_response["selection"]+"#oslc-core-postMessage-1.0";
	else
		document.getElementById('delegatedIframe').src=json_response["creation"]+"#oslc-core-postMessage-1.0";
}	
  
</script>
</body>
</html>