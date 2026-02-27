try {
	window.parent.document.getElementById('calm-dialog-newOrExisting').hidden = true;
	window.parent.document.getElementById('calm-dialog-newOrExisting').parentNode.children[0].getElementsByClassName("select-label")[0].textContent = "Jira Project";
} catch (e) {

}

let  jiraCredentials;
 let currentRmUser=window.parent.document.getElementsByClassName("user-name")[0].textContent;
//let currentRmUser="Krishna";
const parser = new DOMParser();
const typeMap = {
		"oslc_rm:validatedBy" : "http://open-services.net/ns/rm#validatedBy",
		"oslc_rm:trackedBy" : "http://open-services.net/ns/rm#trackedBy",
		"oslc_rm:affectedBy" : "http://open-services.net/ns/rm#affectedBy",
		"oslc_rm:implementedBy" : "http://open-services.net/ns/rm#implementedBy",
		"dcterms:references" : "http://purl.org/dc/terms/references"
	}

async function addLink(selectionUri) {

	const selectedItems = Array.from(
		document.querySelectorAll("#tracker-table-body input[type='checkbox']:checked")
	).map(chk => ({
		id: chk.value,
		name: chk.closest("tr").cells[2].textContent.trim()
	}));

	let oslcResponse = 'oslc-response:{"oslc:results": ['
	for (var i = 0; i < selectedItems.length; i++) {
		const cbItemId = selectedItems[i].id;
		let resourceLink = `${selectionUri}/services/jira/serviceProviders/${jiraProjectId}/resources/${cbItemId}`
		var text = selectedItems[i].id+":"+selectedItems[i].name;
		oslcResponse += `{"oslc:label": "${text}", "rdf:resource": "${resourceLink}"}`;
		try {
			let artifact = [];
			const path = window.parent.location.pathname;
			const appType = path.split("/")[1];
			artifact = await getArtifacURI(selectionUri, selectedItems[i].id);
			for (let j = 0; j < artifact.length; j++) {
				let response= await fetch(`${contextPath}/services/jira/post-issue?jiraProjectId=${jiraProjectId}&issueId=${selectedItems[i].id}&ibmUser=${currentRmUser}`,
					{
						method: "POST",
						headers: { "Content-Type": "application/json" },
						body: JSON.stringify(artifact[j])
					}
				);				
			}
		} catch (e) {
			console.warn(e);
		}
	}
	oslcResponse = oslcResponse + ']}'
	sendResponse(oslcResponse);
}
	

function sendResponse(oslcResponse) {
	console.log(window.location.hash);
	console.log("sendresponse function executed")
	if (window.location.hash == '#oslc-core-windowName-1.0') {
		console.log("respond with window name");
		respondWithWindowName(oslcResponse);
	} else if (window.location.hash == '#oslc-core-postMessage-1.0') {
		console.log("post message")
		respondWithPostMessage(oslcResponse);
	}
}

function sendRawResponse(jsonObj) {
	var oslcResponse = "oslc-response:"+ JSON.stringify(jsonObj, null, 2);
	if (window.location.hash == '#oslc-core-windowName-1.0') {
		respondWithWindowName(oslcResponse);
	} else if (window.location.hash == '#oslc-core-postMessage-1.0') {
		respondWithPostMessage(oslcResponse);
	}
}

async function updateResource(selectionUri, tag, cbItemId, resourceLink) {

	let ETag = "";

	const cbUrl = `${selectionUri}/services/jira/serviceProviders/${jiraProjectId}/resources/${cbItemId}`;
	const headers = { "Content-Type": "application/xml", "Accept": "application/rdf+xml" }
	console.log(cbUrl)
	if(!resourceLink.includes("oslc_config.context")){
		let resourceResponse = await fetch(`${resourceLink}`, { method: "GET", headers: { "Accept": "application/rdf+xml" } }).then(res => {
			ETag = res.headers.get("ETag");
			return res.text();
		});

		const [prefix, localName] = tag.split(":");

		const namespaces = {
			"rdf": "http://www.w3.org/1999/02/22-rdf-syntax-ns#",
			"oslc_cm": "http://open-services.net/ns/cm#",
			"oslc_rm": "http://open-services.net/ns/rm#",
			"oslc_qm": "http://open-services.net/ns/qm#"
		};

		const xmlDoc = parser.parseFromString(resourceResponse, "application/xml");

		const descriptions = xmlDoc.getElementsByTagNameNS(namespaces["rdf"], "Description");

		let tagElement = "";

		for (let desc of descriptions) {
			if (desc.getAttribute("rdf:about") === resourceLink.split("?")[0]) {
				tagElement = desc
			}
		}

		if (!tagElement) {
			throw new Error("Element not found");
		}

		const allTagNodes = xmlDoc.getElementsByTagNameNS(namespaces[prefix], tag);

		let linkNode;

		for (let node of allTagNodes) {
			const currentResource = node.getAttributeNS(namespaces["rdf"], "resource");
			if (currentResource === cbUrl) {
				linkNode = node;
			}
		}
		if (!linkNode) {
			const newElem = xmlDoc.createElementNS(namespaces[prefix], `${tag}`);
			newElem.setAttributeNS(namespaces["rdf"], "rdf:resource", cbUrl);
			tagElement.appendChild(newElem);
		}

		const serializer = new XMLSerializer();
		const result = serializer.serializeToString(xmlDoc);

		const path = window.parent.location.pathname;
		const appType = path.split("/")[1];
		if (appType === "rm") {
			headers["If-Match"] = ETag;
		}

		let response = await fetch(`${resourceLink}`, {
			method: "PUT",
			headers: headers,
			body: result
		});

		return response;
	}else{
		const url = window.parent.location.href.replace("#", "?");
		const componentURI = new URL(url).searchParams.get("componentURI");

		const oslcConf = new URL(resourceLink).searchParams.get("oslc_config.context")

		const linksCacheUrl = new URL(`${window.origin}/rm/linksCache`);
		linksCacheUrl.searchParams.set("sourceURL",`${window.origin}${new URL(resourceLink).pathname}`);
		linksCacheUrl.searchParams.set("targetURL", cbUrl);
		linksCacheUrl.searchParams.set("typeURL", typeMap[tag]);
		linksCacheUrl.searchParams.set("action", "create");
		let response = await fetch(linksCacheUrl, {
			method: "POST",
			headers: {...headers,"oslc.configuration" : oslcConf,"doorsrp-request-type":"private","net.jazz.jfs.owning-context":componentURI}
		});

		return response;
	}
}

function sendCancelResponse() {
	var oslcResponse = 'oslc-response:{ "oslc:results": [ ]}';

	if (window.location.hash == '#oslc-core-windowName-1.0') {
		respondWithWindowName(oslcResponse);
	} else if (window.location.hash == '#oslc-core-postMessage-1.0') {
		respondWithPostMessage(oslcResponse);
	}
}

function respondWithWindowName(/* string */response) {
	var returnURL = window.name;
	window.name = response;
	window.location.href = returnURL;

}

function respondWithPostMessage(response) {
    if (window.parent != null) {
        console.log("post method executing if");
        console.log(window.parent);
        window.parent.postMessage(response, "*");

        try {
            console.log("Parent origin:", window.parent.origin || "Cross-origin (cannot access)");
        } catch (e) {
            console.warn("Cannot access parent.location due to cross-origin restriction");
        }
    } else {
        console.log("post method executing else");
        window.postMessage(response, "*");
    }
}

function cancel() {
	sendCancelResponse();
}

async function getArtifacURI(selectionUri, cbItemId) {
	const sel_artifactIDs = window.parent.document.getElementsByClassName('linking-from')[0].getAttribute("title").split(',');

	let typeDirty = window.parent.document.querySelectorAll('.top-table-content-link-type')[0].querySelectorAll('span[role="option"]')[0].textContent;
	typeDirty = typeDirty.replaceAll(" ", '');
	let type = "oslc_rm:" + typeDirty.charAt(0).toLowerCase() + typeDirty.slice(1);
	if (type === "oslc_rm:references") {
		type = type.replace("oslc_rm", "dcterms");
	}
	let config = "";
	if (gcConf != "null") {
		config = `?oslc_config.context=${gcConf}`
	}

	let selectedArtifacts = [];

	for (let i = 0; i < sel_artifactIDs.length; i++) {
		const user = window.parent.document.getElementsByClassName("user-name")[0].textContent;
		let sel_artifactName = sel_artifactIDs[i];
		var sel_artifactURI = window.parent.document.querySelector('table[rowlabel$="' + sel_artifactIDs[i].split(":")[0] + '"]').getAttribute('objectid') + config;

		if (!type.includes("dcterms")) {
			await updateResource(selectionUri, type, cbItemId, sel_artifactURI);
		}
		let historyResponse = await fetch(`${window.origin}/rm/publish/revisions?resourceUri=${sel_artifactURI}&history=true`, { method: "GET" }).then(res => res.text());
		const url = window.parent.location.href.replace("#", "?");
		const componentURI = new URL(url).searchParams.get("componentURI");
		const parser = new DOMParser();
		const xmlDoc = parser.parseFromString(historyResponse, "application/xml");

		const namespace = "http://jazz.net/xmlns/alm/rm/revision/v0.1";
		const revisions = xmlDoc.getElementsByTagNameNS(namespace, "revision");

		let previewResponse = await fetch(`${sel_artifactURI}`, { method: "GET", headers: { "Accept": "application/x-oslc-compact+xml" } }).then(res => res.text());

		let artifact = { "name": { title: sel_artifactName, user: user }, "artifactURI": sel_artifactURI, "revision": revisions.length, "project": componentURI, "preview": getArtifactPreview(previewResponse), "type": typeMap[type] };

		selectedArtifacts.push(artifact);
	}


	return selectedArtifacts;
}

function getArtifactPreview(response) {
	const xmlDoc = parser.parseFromString(response, "application/xml");

	const namespace = "http://open-services.net/ns/core#";
	const rdfNamespace = "http://www.w3.org/1999/02/22-rdf-syntax-ns#";
	const nodeList = xmlDoc.getElementsByTagNameNS(namespace, "document");

	if (nodeList.length > 0) {
		const documentElement = nodeList[0];
		const rdfResource = documentElement.getAttributeNS(rdfNamespace, "resource");
		if (rdfResource) {
			return rdfResource;
		}
	}
	return null;
}

async function handleClick() {
	 
    let url = `${contextPath}/services/jira/type-issues?ibmUser=${currentRmUser}&projectId=${jiraProjectId}`;
 
    // Helper to truncate text and preserve full value for hover
    function formatCellText(text, maxLength = 80) {
        if (!text) {
            return { display: "", full: "" };
        }
 
        if (text.length > maxLength) {
            return {
                display: text.substring(0, maxLength) + "...",
                full: text
            };
        }
 
        return {
            display: text,
            full: text
        };
    }
 
    try {
        const response = await fetch(url, {
            method: "GET",
            headers: { "Accept": "application/json" }
        });
 
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
 
        const data = await response.json();
 
        let tableBody = document.getElementById("tracker-table-body");
        tableBody.innerHTML = "";
 
        data.forEach(item => {
            let row = document.createElement("tr");
 
            let checkboxCell = document.createElement("td");
            let checkbox = document.createElement("input");
            checkbox.type = "checkbox";
            checkbox.value = item.key;
            checkboxCell.appendChild(checkbox);
 
            let keyCell = document.createElement("td");
            keyCell.textContent = item.key;
 
            let nameCell = document.createElement("td");
            const nameText = formatCellText(item.name, 100);
            nameCell.textContent = nameText.display;
            nameCell.className = "td-key";
            nameCell.title = nameText.full; // full text on hover
 
            let statusCell = document.createElement("td");
            const statusText = formatCellText(item.status, 100);
            statusCell.textContent = statusText.display;
            statusCell.title = statusText.full;
 
            let issueTypeCell = document.createElement("td");
            const typeText = formatCellText(item.type, 100);
            issueTypeCell.textContent = typeText.display;
            issueTypeCell.title = typeText.full;
 
            row.appendChild(checkboxCell);
            row.appendChild(keyCell);
            row.appendChild(nameCell);
            row.appendChild(issueTypeCell);
            row.appendChild(statusCell);
 
            tableBody.appendChild(row);
        });
 
    } catch (error) {
        console.error("Error fetching tracker data:", error);
    }
}

function selectAll() {
	const selectAllCheckbox = document.getElementById("select-all");
	if (selectAllCheckbox) {
		const checkboxes = document.querySelectorAll("#tracker-table-body input[type='checkbox']");
		checkboxes.forEach(checkbox => {
			checkbox.checked = selectAllCheckbox.checked;
		});
	}
}

// check if is already mapped
async function checkLogin() {
	let url = `${contextPath}/services/jira/mapped-user?ibmUser=${currentRmUser}`;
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

async function jiraLogin(event){
		const formData = event.target;
	
		const jiraCredentials = { "user": formData.user.value, "password": formData.password.value };
		let response = await fetch(`${contextPath}/services/jira/login?ibmUser=${currentRmUser}`, {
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

window.onload = async function() {
	const isLoggedIn = await checkLogin();
	document.getElementById("cbError").innerText = "";

	if (!isLoggedIn) {
		console.log("user is not mapped with elm")
		document.getElementById("cbLogin").style.display = "flex";
		document.getElementById("cbBody").style.display = "none";
	} else {
		handleClick();
	}
};

document.addEventListener("DOMContentLoaded", function () {
    const searchInput = document.getElementById("search-bar");
    if (!searchInput) return;

    searchInput.addEventListener("input", function () {
        let filter = this.value.toLowerCase();
        let rows = document.querySelectorAll("#tracker-table-body tr");

        rows.forEach(row => {
            let text = row.textContent.toLowerCase();
            row.style.display = text.includes(filter) ? "" : "none";
        });
    });
});