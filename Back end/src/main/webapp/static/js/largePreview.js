
let currentRmUser=window.parent.document.getElementsByClassName("user-name")[0].textContent;
//let currentRmUser="Krishna";
		
function renderData(data) {
	console.log("Render data function large preview page js 2");
	console.log(data)
	if (data.fields) {
		const item = data.fields;

	

	

		const excludedTitles = ["uri", "comments", "iBMSample", "version", "iBMOSLCResources", "name", "children"];
		const dataContainer = document.getElementById("data-container");
		const projectContainer = document.getElementById("project-container");
		const descriptionContainer=document.getElementById("description-container");
				dataContainer.innerHTML = "";
				descriptionContainer.innerHTML="";

				projectContainer.innerHTML = "";
				
		const includedObjectFields = ["priority","description", "project", "issuetype", "status", "reporter", "assignee"];

			
		dataContainer.innerHTML += `
  <div class="data-item">
    <strong>Issue Key:</strong> <span>${data.key}</span>
  </div>
`;
		

		const renameMap = {
		    // summary: "Summary",
		    issuetype: "Issue Type",
		    created: "Created",
		    project: "Project",
		    updated: "Updated",
		    priority: "Priority",
		    status: "Status",
		    reporter: "Reporter",
		    assignee: "Assignee",
            description:"Description"
		};

		if (data.fields) {
		    Object.entries(data.fields).forEach(([key, value]) => {
				
				if (key === "project" && value && typeof value === "object") {
							     projectContainer.innerHTML = `
							         <div class="data-item project-item">
							              <strong>Project:</strong> <span>${value.name}</span><br><br>
							         </div>
							         
							     `;
							     return;
							 }

							 if(key==="description"){
								descriptionContainer.innerHTML = `
								<div class="data-item project-item">
									 <strong>Description:</strong> <span>${value}</span><br><br>
								</div>
								<div></div>
								
							`;
							return;
							 }
							  if(key==="comment"){
								dataContainer.innerHTML = `
								<div class="data-item">
									 <strong>Comments:</strong> <span>${value.total}</span><br><br>
								</div>
								<div></div>
								
							`;
							
							 }

		        // 1️⃣ Handle included object fields
		        if (includedObjectFields.includes(key) && value && typeof value === "object") {

		            const displayKey = renameMap[key] || key; 
					let displayValue=value;   // use mapped
																// name

																if (value && typeof value === "object") {
																	displayValue = value.name ?? value.displayName ?? "";
																  }
                   
		            dataContainer.innerHTML += `
		                <div class="data-item">
		                    <strong>${displayKey}:</strong> <span>${displayValue}</span>
		                </div>
		            `;
		            return;
		        }
				else {

					const requiredFields=["Project","Issue Type","Timespent","Description","Workratio","LastViewed","Creator","Created","Reporter","Priority","Duedate",
						"Comment","Updated","Status"
					]
					
					const rawKey = renameMap[key] || key; 
					const displayKey = capitalizeFirst(rawKey);
					let displayValue=value;

					if (value && typeof value === "object") {
						displayValue = value.name ?? value.displayName ?? "";
					  }

					  if ((key === "created" || key === "updated" ||key==="lastViewed") && typeof value === "string") {
						displayValue = formatDateTimeOnly(value);
					  }


					  if (!requiredFields.includes(displayKey)) {
						return;
					  }
				  
					dataContainer.innerHTML += `
					  <div class="data-item">
						<strong>${displayKey}:</strong> <span>${displayValue}</span>
					  </div>
					`;
					return;
				  }
				  

		      
		        if (
		            excludedTitles.includes(key) ||
		            value === null ||
		            typeof value === 'object' ||
		            Array.isArray(value)
		        ) {
		            return;
		        }

		        // 3️⃣ Apply rename map for simple fields
		        const displayKey = renameMap[key] || key;
				let displayValue = value;

		        // Exclusions
		        if (["customfield_10019","summary" ,"statuscategorychangedate", "workratio", "lastViewed"].includes(key)) {
		            return;
		        }
				if (key === "created" || key === "updated") {
					displayValue = formatDateTimeOnly(value);
			}

		        // 4️⃣ Render simple values
		        dataContainer.innerHTML += `
		            <div class="data-item">
		                <strong>${displayKey}:</strong> <span>${displayValue}</span>
		            </div>
		        `;
				
		    });
		}


	}
	else{
		console.log("Item is not present")
	}
}

function capitalizeFirst(str) {
	if (!str) return str;
	return str.charAt(0).toUpperCase() + str.slice(1);
  }

function formatDateOnly(input) {
	if (!input) return "";
  
	// Expected input: 2026-01-12T17:53:42.506+0530
	const datePart = input.split("T")[0]; // 2026-01-12
	return datePart;
  }
  

function convertDateTime(input) {
    const inputDate = new Date(input); // Parse the date string

    // Extract the local timezone offset from the input date (in minutes)
    const timeZoneOffset = inputDate.getTimezoneOffset(); 

    // Convert the offset to milliseconds
    const localTime = new Date(inputDate.getTime() - timeZoneOffset * 60000);

    // Format the date as required
    const options = { 
        year: "numeric", 
        month: "short", 
        day: "2-digit", 
        hour: "2-digit", 
        minute: "2-digit",
        hour12: false 
    };

    const formattedDate = new Intl.DateTimeFormat("en-US", options).format(localTime);

    return formattedDate.replace(",", "").replace(" at", "");
}


async function jiraLogin(event){
	    console.log("Getting new user ")
	    console.log(event.target.user.value);
		const formData = event.target;
		

		const jiraCredentials = { "user": formData.user.value, "password": formData.password.value };
		// authcheck(jiraCredentials);
		let response = await fetch(`/oslc/services/jira/login?ibmUser=${currentRmUser}`, {
			"method": "POST",
			"headers":
			{
				"Content-Type": "application/json"
			},
			"body": JSON.stringify(jiraCredentials)
		});

		let responseText = await response.text();

		if (response.status === 200) {
			console.log("login success show the issues")
		} else {
			document.getElementById("cbError").innerText = responseText;
		}

}

window.onload = async function() {
	console.log("Hello");
	const isLoggedIn = await checkLogin();
	document.getElementById("cbError").innerText = "";

	if (!isLoggedIn) {
		document.getElementById("cbLogin").style.display = "flex";
		document.getElementById("cbBody").style.display = "none";
	} else {
		document.getElementById("cbLogin").style.display = "none";
		
		fetchData()
	}

};

function setSessionCookie(name, value) {
	document.cookie = `${name}=${encodeURIComponent(value)}; path=/`;
}

function getCookie(name) {
	const value = `; ${document.cookie}`;
	const parts = value.split(`; ${name}=`);
	if (parts.length === 2) return decodeURIComponent(parts.pop().split(';').shift());
	return null;
}

function deleteCookie(name) {
	document.cookie = `${name}=; path=/; expires=Thu, 01 Jan 1970 00:00:00 UTC`;
}

async function fetchData() {
	try {
		const response = await
			fetch(`${contextPath}/services/jira/item-details?issueId=${itemId}&ibmUser=${currentRmUser}`);
		const data = await response.json();
		if (response.status === 200) {
			renderData(data);
		} else {
			const container = document.getElementById("data-container");
			container.innerHTML = `<h5>${data["error"]}</h5>`;
			container.style.backgroundColor = "rgba(0,0,0,0.3)";
		}
	} catch (error) {
		console.error("Error fetching data:", error);
	}
}

async function checkLogin() {
	let url = `/oslc/services/jira/mapped-user?ibmUser=${currentRmUser}`;
	try {
		const response = await fetch(url, {
			method: "GET", headers: { "Accept": "application/json" }
		});
		
		if (response.status === 401) {
			const data = await response.json();
			document.body.innerHTML = `<div><p style="color:red;">${data.error}</p></div>`;
		}
		
		if(response.status === 200){
			return true;
		}else{
			return false;
		}
		
	} catch (error) {
		console.error("Error fetching user data:", error);
		return false;
	}
	
}

function formatDateTimeOnly(input) {
	if (!input) return "";
  
	// Normalize +0530 → +05:30 for safe parsing
	const normalized = input.replace(/([+-]\d{2})(\d{2})$/, "$1:$2");
  
	const date = new Date(normalized);
  
	const yyyy = date.getFullYear();
	const mm = String(date.getMonth() + 1).padStart(2, "0");
	const dd = String(date.getDate()).padStart(2, "0");
  
	const hh = String(date.getHours()).padStart(2, "0");
	const min = String(date.getMinutes()).padStart(2, "0");
	const ss = String(date.getSeconds()).padStart(2, "0");
  
	return `${yyyy}-${mm}-${dd} ${hh}:${min}:${ss}`;
  }
  
