const parser = new DOMParser();
 const appInstance = `${window.origin}/dev-oslc/services`;
//const appInstance = `https://mgtechlpt422:8443/oslc/services`;
let licenseCount = 0

async function fetchData(url, options = {}) {
    try {
        const res = await fetch(url, options);
        if (!res.ok) throw new Error(`HTTP ${res.status} - ${res.statusText}`);
        return res;
    } catch (err) {
        console.error("Fetch error:", url, err);
        return null;
    }
}

async function getAllUsers() {
    const response = await fetchData(`https://devalm:9443/jts/service/com.ibm.team.repository.service.internal.IAdminRestService/contributors?searchTerm=%25&pageSize=500&sortBy=name&sortOrder=asc&hideAdmin=true&hideGuest=true&hideUnassigned=true&pageNum=0&hideArchivedUsers=true`,
        { headers: { Accept: "application/rdf+xml" } });

    let usersResponse = await response.text();

    const xmlDoc = parser.parseFromString(usersResponse, "text/xml");
    const userUrls = xmlDoc.getElementsByTagName("name");

    let allUsers = [];

    for (let i = 0; i < userUrls.length; i++) {
        allUsers.push(userUrls[i].textContent)
    }

    return allUsers;
}

function handleCheckboxChange() {
    const checkboxes = document.querySelectorAll('input[type="checkbox"]');
    const checkedCount = Array.from(checkboxes).filter(item => item.checked).length;
    document.getElementById("license-count").innerHTML = licenseCount - checkedCount;
    checkboxes.forEach(item => {
        if (!item.checked) {
            item.disabled = checkedCount >= licenseCount;
        }
    });
}

async function getLicenseCount() {
    let response = await fetchData(`${appInstance}/api/license-count`, { headers: { Accept: "application/rdf+xml" } });
    licenseCount = parseInt(await response.text());
}

async function saveLicensing(){
    const checkboxes = document.querySelectorAll('input[type="checkbox"]');
    const checkedUsers = Array.from(checkboxes).filter(item => item.checked).map(item => item.value);
    let response = await fetch(`${appInstance}/api/save-licensing`,{
        method : "POST",
        headers : {"Content-Type" : "application/json"},
        body : JSON.stringify(checkedUsers)
    })

    alert("Licenses saved.")
}

window.onload = async function () {
    await getLicenseCount();

    let licensedUsers = [];
    const licensedUsersRes = await fetchData(`${appInstance}/api/get-licensed-users`);
    if (licensedUsersRes) {
        licensedUsers = await licensedUsersRes.json();
    }

    let allUsers = await getAllUsers();

    const allUsersDiv = document.getElementById("all-users");
    const selectedUsersDiv = document.getElementById("selected-users");

    allUsers.forEach(user => {
        const isLicensed = licensedUsers.includes(user);

        const html = `
            <div class="user-input">
                <input
                    type="checkbox"
                    value="${user}"
                    ${isLicensed ? "checked" : ""}
                    onchange="handleCheckboxChange(event)"
                />
                <label>${user}</label>
            </div>
        `;

        if (isLicensed) {
            selectedUsersDiv.insertAdjacentHTML("beforeend", html);
        } else {
            allUsersDiv.insertAdjacentHTML("beforeend", html);
        }
    });

    updateLicenseCount();
};


function updateLicenseCount() {
    const selectedCount = document.querySelectorAll(
        '#selected-users input[type="checkbox"]'
    ).length;

    document.getElementById("license-count").innerText =
        licenseCount - selectedCount;

    const allCheckboxes = document.querySelectorAll(
        '#all-users input[type="checkbox"]'
    );

    allCheckboxes.forEach(cb => {
        cb.disabled = selectedCount >= licenseCount && !cb.checked;
    });
}

function handleCheckboxChange(event) {
    const checkbox = event.target;
    const wrapper = checkbox.closest(".user-input");

    if (checkbox.checked) {
        document.getElementById("selected-users").appendChild(wrapper);
    } else {
        document.getElementById("all-users").appendChild(wrapper);
    }

    updateLicenseCount();
}

function filterAllUsers() {
    const query = document.getElementById("user-search").value.toLowerCase();
    const container = document.getElementById("all-users");

    const userRows = container.querySelectorAll(".user-input");

    userRows.forEach(row => {
        const text = row.textContent.toLowerCase();

        if (text.includes(query)) {
            row.style.display = "flex";
        } else {
            row.style.display = "none";
        }
    });
}
