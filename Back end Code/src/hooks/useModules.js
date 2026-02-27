import { useState, useCallback } from "react";
import { invoke } from "@forge/bridge";
import { XMLParser } from "fast-xml-parser";

export function useModules(credentials) {

  const xmlParser = new XMLParser({
    ignoreAttributes: false,
    removeNSPrefix: true
  });

  const [modules, setModules] = useState([]);
  const [requirements, setRequirements] = useState([]);
  const [loading, setLoading] = useState(false);

  const loadModules = useCallback(async (url) => {
    const res = await invoke("getAdapterData", {
      rmProjectUrl: encodeURIComponent(url),
      credentials
    });
    setModules(res?.map(m => ({ label: m.label, value: m.value })) || []);
  }, [credentials]);

  const loadRequirements = useCallback(async (moduleUrl) => {
    setLoading(true);
    try {
      const res = await invoke("getRequirementsInModule", {
        moduleURI: encodeURIComponent(moduleUrl),
        credentials
      });

      const json = xmlParser.parse(res);
      console.log("JSON : " + json);
      const artifacts = json?.dataSource?.artifact ?? [];

      const projectUrl =
        artifacts[0]?.location?.project?.alternative ||
        artifacts[0]?.location?.project?.about;

      const projectId = projectUrl?.split("/").pop();

      const allArtifacts = artifacts.map(a => ({
        label: a.title?.["#text"] || "(No Title)",
        value: a.about,
        isHeading : a.moduleContext.contextBinding.isHeading,
        section : a.moduleContext.contextBinding.section,
        id : a.identifier?.["#text"],
        projectId
      }));

      setRequirements(allArtifacts || []);
    } catch {
      setRequirements([]);
    } finally {
      setLoading(false);
    }
  }, [credentials]);

  return { modules, requirements, loading, loadModules, loadRequirements };
}