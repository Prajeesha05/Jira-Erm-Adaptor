async function fetchData(cbCredentials) {
	try {
		const response = await fetch(`${contextPath}/services/license-mapping/get-all-users?cbCredentials=${cbCredentials}`, {
			method: "GET",
			headers: { "Accept": "application/json" }
		});
		const data = await response.json();
		loadCheckboxes(data);
	} catch (error) {
		console.error("Error fetching data:", error);
	}
}

function handleCheckboxChange() {
	const checkboxes = document.querySelectorAll('input[type="checkbox"]');
	const checkedCount = Array.from(checkboxes).filter(cb => cb.checked).length;
	document.getElementById("avalLic").innerHTML = licenseNumber - checkedCount;
	checkboxes.forEach(cb => {
		if (!cb.checked) {
			cb.disabled = checkedCount >= licenseNumber;
		}
	});
}

async function saveLicenses() {
	const checkboxes = document.querySelectorAll('input[type="checkbox"]:checked');
	const checked = Array.from(checkboxes).map(cb => cb.value);
	console.log(checked);
	let response = await fetch(`${contextPath}/license-mapping?mappings=[${checked}]`, { method: "POST" }).then(res => res);
	console.log(response);
}

function loadCheckboxes(users) {
	const container = document.getElementById("checkbox-container");
	document.getElementById("avalLic").innerHTML = licenseNumber - mappedUsers.length;
	users.forEach(user => {
		const label = document.createElement("label");
		const checkbox = document.createElement("input");
		checkbox.type = "checkbox";
		checkbox.name = "users";
		checkbox.value = user.id;
		checkbox.addEventListener('change', handleCheckboxChange);

		checkbox.checked = mappedUsers.includes(user.id);
		label.appendChild(checkbox);
		label.appendChild(document.createTextNode(`${user.name}`));
		container.appendChild(label);
		container.appendChild(document.createElement("br"));
	});
}

async function cbLogin(event) {
	event.preventDefault();
	const formData = event.target;
	const cbCredentials = { "user": formData.user.value, "password": formData.password.value };
	let response = await fetch(`${contextPath}/services/license-mapping/login`, {
		"method": "POST",
		"headers":
		{
			"Content-Type": "application/json"
		},
		"body": JSON.stringify(cbCredentials)
	});

	let responseText = await response.text();

	if (response.status === 200) {
		document.getElementById("cbLogin").style.display = "none";
		document.getElementById("details-container").style.display = "block";
		setSessionCookie("cbAdminCredentials", responseText);
		fetchData(responseText);
	} else {
		document.getElementById("cbError").innerText = responseText;
	}
}

window.onload = function() {

	let cbCredentials = getCookie("cbAdminCredentials");

	document.getElementById("cbError").innerText = "";

	if (cbCredentials == null) {
		document.getElementById("cbLogin").style.display = "flex";
		document.getElementById("details-container").style.display = "none";
	} else {
		fetchData(cbCredentials);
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