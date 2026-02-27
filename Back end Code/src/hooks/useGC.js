import { useState, useCallback } from "react";
import { invoke } from "@forge/bridge";
import { parseGCResult, parseGCStreams } from "../utils/xmlParser";

export function useGC(credentials) {
  const [components, setComponents] = useState([]);
  const [streams, setStreams] = useState([]);
  const [gcEnabled, setGcEnabled] = useState(false);

  const loadGC = useCallback(async (url) => {
    const res = await invoke("checkGlobalConfiguration", { url, credentials });
    const parsed = parseGCResult(res);

    setComponents(parsed.projects.map(p => ({ label: p.name, value: p.url })));

    setGcEnabled(parsed.gcEnabled);
    if (parsed.gcEnabled) {
      const origin = url.split("/rm/")[0];
      const streamXML = await invoke("checkGlobalConfiguration", {
        url: `${origin}/gc/configuration`,
        credentials
      });
      setStreams(parseGCStreams(streamXML).map(s => ({ label: s.title, value: s.uri })));
    } else {
      setStreams([]);
    }
  }, [credentials]);

  return { components, streams, gcEnabled, loadGC };
}