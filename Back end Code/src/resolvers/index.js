import Resolver from "@forge/resolver";
import { XMLParser } from "fast-xml-parser";
import { storage } from "@forge/api";

const resolver = new Resolver();

/* ===========================
   CONFIG
=========================== */
// const BASE_URL = "https://mnmrvelmsvr.mahindra.com/oslc";
 const BASE_URL ="https://unpaneled-uncoquettish-chrystal.ngrok-free.dev/dev-oslc"

const xmlParser = new XMLParser({
  ignoreAttributes: false,
  removeNSPrefix: true
});

/* ===========================
   HELPERS
=========================== */
async function safeFetch(url, options = {}) {
  const res = await fetch(url, options);
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`HTTP ${res.status}: ${text}`);
  }
  return res;
}

function encode(value) {
  return encodeURIComponent(value ?? "");
}

/* ===========================
  AUTH RESOLVERS
=========================== */

resolver.define("saveCredentials", async ({ payload }) => {
  await storage.set("elm-credentials", payload.credentials);
  return { ok: true };
});

// Get credentials
resolver.define("getCredentials", async () => {
  return await storage.get("elm-credentials");
});

// Remove credentials
resolver.define("clearCredentials", async () => {
  await storage.delete("elm-credentials");
  return { ok: true };
});

/* ===========================
  IBM RESOLVERS
=========================== */

/* ---------- 1. Modules ---------- */
resolver.define("getAdapterData", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/erm/project-modules` +
    `?projectUri=${encode(payload.rmProjectUrl)}` +
    `&credentials=${encode(payload.credentials)}`;

  const res = await safeFetch(url);
  const xml = await res.text();
  const json = xmlParser.parse(xml);

  const artifacts = json?.dataSource?.artifact ?? [];

  return artifacts.map(a => ({
    label: a.title?.["#text"],
    value: a.about
  }));
});

/* ---------- 2. Requirements ---------- */
resolver.define("getRequirementsInModule", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/erm/module-requirement` +
    `?url=${encode(payload.moduleURI)}` +
    `&credentials=${encode(payload.credentials)}`;

  const res = await safeFetch(url, {
    headers: { Accept: "application/rdf+xml" }
  });

  const xml = await res.text();
  return xml;
});

/* ---------- 3. Create Link ---------- */
resolver.define("updateLink", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/add-artifact` +
    `?credentials=${encode(payload.data.credentials)}`;

  const res = await safeFetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json"
    },
    body: JSON.stringify(payload.data)
  });

  return await res.text();
});

/* ---------- 4. Get Jira Remote Links ---------- */
resolver.define("getJiraRemoteLinks", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/get-remoteJiraLink` +
    `?jiraProjectId=${encode(payload.projectId)}` +
    `&jiraIssueId=${encode(payload.issueId)}` +
    `&credentials=${encode(payload.credentials)}`;

  const res = await safeFetch(url, {
    headers: { Accept: "application/json" }
  });

  return await res.json();
});

/* ---------- 5. Update Validity ---------- */
resolver.define("jiraValidity", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/jira-Validity` +
    `?issueId=${encode(payload.issueId)}` +
    `&validity=${encode(payload.validity)}` +
    `&artifact=${encode(payload.artifact)}` +
    `&linkType=${encode(payload.linkType)}` +
    `&credentials=${encode(payload.credentials)}`;

  await safeFetch(url);
  return { status: "ok" };
});

/* ---------- 6. Delete Artifact ---------- */
resolver.define("deleteArtifact", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/delete-artifact` +
    `?url=${encode(payload.url)}` +
    `&issueId=${encode(payload.issueId)}` +
    `&credentials=${encode(payload.credentials)}` +
    `&projectId=${encode(payload.projectId)}` +
    `&link-type=${encode(payload.linkType)}`;

  await safeFetch(url);
  return { status: "deleted" };
});

/* ---------- 7. Associated Projects ---------- */
resolver.define("associatedProjects", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/get-ibm-project` +
    `?jiraProjectid=${encode(payload.projectId)}`;

  const res = await safeFetch(url);
  return await res.json();
});

/* ---------- 8. Login ---------- */
resolver.define("validateLogin", async ({ payload }) => {
  const res = await fetch(`${BASE_URL}/services/erm/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  const text = await res.text();

  if (res.status === 200) {
    return { status: "success", encrypted: text };
  }

  if (res.status === 401) {
    return { status: "fail", message: "Invalid Credentials" };
  }

  return { status: "error", message: "Internal Server Error" };
});

/* ---------- 9. Global Configuration ---------- */
resolver.define("checkGlobalConfiguration", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/erm/get-info` +
    `?url=${encode(payload.url)}` +
    `&credentials=${encode(payload.credentials)}`;

  const res = await safeFetch(url);
  return await res.text();
});

/* ---------- 10. Get Information from IBM ---------- */
resolver.define("get-info", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/erm/get-info` +
    `?url=${encode(payload.url)}` +
    `&credentials=${encode(payload.credentials)}`;

  const res = await safeFetch(url);
  return await res.text();
});

/* ---------- 11. Get LinkTypes from IBM ---------- */
resolver.define("get-link-types", async ({ payload }) => {
  const url =
    `${BASE_URL}/services/jira/get-ibm-project-links` +
    `?jiraProject=${payload.jiraProject}&ibmProject=${payload.ibmProject}`;

  const res = await safeFetch(url);
  return await res.json();
});

/* ===========================
   EXPORT
=========================== */
export const handler = resolver.getDefinitions();
