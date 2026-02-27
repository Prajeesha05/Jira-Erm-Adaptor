import { useState, useCallback } from "react";
import { invoke } from "@forge/bridge";

export function useProjects() {
  const [projects, setProjects] = useState([]);
  const [linkTypes, setLinkTypes] = useState([]);
  const [associated, setAssociated] = useState([]);

  const loadProjects = useCallback(async (jiraProjectId) => {
    const result = await invoke("associatedProjects", { projectId: jiraProjectId });
    setAssociated(result || []);

    const unique = new Map();
    result?.forEach(p => {
      if (!unique.has(p.url)) {
        unique.set(p.url, { label: p.name, value: p.url });
      }
    });

    setProjects([{ label: "Select Project", value: "" }, ...unique.values()]);
  }, []);

  const loadLinkTypes = useCallback(async (jiraProject,ibmProject) => {
    const result = await invoke("get-link-types", { jiraProject,ibmProject });
    // const types = associated
    //   .filter(p => p.url === url)
    //   .map(p => p.linkType)
    //   .filter(Boolean);
    setLinkTypes(Object.keys(result).map(t => ({ label: t, value: result[t] })));
  }, [associated]);

  return { projects, linkTypes, loadProjects, loadLinkTypes };
}