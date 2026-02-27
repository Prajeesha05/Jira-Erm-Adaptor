import { DCTERMS, JP, JP06, RDF_NAMESPACE } from "./constants";

export function parseGCStreams(xml) {
  try {
    const doc = new DOMParser().parseFromString(xml, "text/xml");
    const gcStreams = [...doc.getElementsByTagNameNS(RDF_NAMESPACE, "Description")]
    const streams = gcStreams.map(d => {
        const title = d.getElementsByTagNameNS(DCTERMS, "title")[0];
        if (!title) return null;
        return {
          uri: d.getAttributeNS(RDF_NAMESPACE,"about"),
          title: title.textContent.trim()
        };
      })
      .filter(Boolean);
    return streams;
  } catch {
    return [];
  }
}

export function parseGCResult(xml) {
  try {
    const doc = new DOMParser().parseFromString(xml, "text/xml");
    const areas = [...doc.getElementsByTagNameNS(JP06, "project-area")];

    let gcEnabled = false;
    const projects = areas.map(pa => {
      const name = pa.getAttributeNS(JP06, "name");
      const url = pa.getElementsByTagNameNS(JP06, "url")[0]?.textContent;
      const gc = pa.getElementsByTagNameNS(JP, "configuration-management-enabled")[0];
      gcEnabled = gc?.textContent === "true";
      return name && url ? { name, url } : null;
    }).filter(Boolean);

    return { projects, gcEnabled };
  } catch {
    return { projects: [], gcEnabled: false };
  }
}

export function getProjectComponents(xml) {
  try {
    const doc = new DOMParser().parseFromString(xml, "text/xml");
    const projectComponents = [...doc.getElementsByTagNameNS(JP06, "project-area")];

    console.log(projectComponents);
    const components = projectComponents.map(pc => {
      const name = pc.getAttributeNS(JP06, "name");
      const url = pc.getElementsByTagNameNS(JP06, "url")[0]?.textContent;
      return name && url ? { label: name, value: url } : null;
    }).filter(Boolean);

    return components;
  } catch {
    return [];
  }
}
