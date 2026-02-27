import { useState, useCallback } from "react";
import { invoke } from "@forge/bridge";

export function useRemoteLinks(credentials) {
  const [links, setLinks] = useState([]);
  const [loading, setLoading] = useState(false);

  const fetchLinks = useCallback(async (projectId, issueId) => {
    setLoading(true);
    console.log(credentials);
    try {
      const res = await invoke("getJiraRemoteLinks", {
        projectId,
        issueId,
        credentials
      });
      setLinks(Array.isArray(res) ? res : []);
    } finally {
      setLoading(false);
    }
  }, [credentials]);

  return { links, loading, fetchLinks };
}