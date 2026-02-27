async function jiraLogin(event) {
	event.preventDefault();
	console.log(event.target.user.value);
	const formData = event.target;
	const jiraCredentials = { "user": formData.user.value, "password": formData.password.value };
	let response = await fetch(`${contextPath}/services/jira/register?jazzHost=${jazzHost}&jiraHost=${formData.address.value}`, {
		"method": "POST",
		"headers":
		{
			"Content-Type": "application/json"
		},
		"body": JSON.stringify(jiraCredentials)
	});

	let responseText = await response.text();

	if (response.status === 200) {
		document.getElementById("cbLogin").style.display = "none";
		document.getElementById("cbBody").style.display = "flex";
	} else {
		document.getElementById("cbError").innerText = responseText;
}
}


//async function jiraLogin(event){
//	    console.log("Provisonal Key page")
//	    console.log(event.target.user.value);
//		const formData = event.target;
//		console.log(formData)
		
		//let currentRmUser=window.parent.document.getElementsByClassName("user-name")[0].textContent;
		//let currentRmUser="admin";
		

//		const jiraCredentials = { "user": formData.user.value, "password": formData.password.value };
		//authcheck(jiraCredentials);
//		let response = await fetch(`${contextPath}/services/cb/register?jazzHost=${jazzHost}`, {
//			"method": "POST",
//			"headers":
//			{
//				"Content-Type": "application/json"
//			},
//			"body": JSON.stringify(jiraCredentials)
//		});

//		let responseText = await response.text();


//		if (response.status === 200) {
//			document.getElementById("cbLogin").style.display = "none";
//			document.getElementById("cbBody").style.display = "flex";
//		} else {
		//	document.getElementById("cbError").innerText = responseText;
		//}

//}