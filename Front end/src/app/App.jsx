import React, { useEffect, useState, useCallback } from "react";
import {
  Box,
  Button,
  Text,
  Stack,
  useProductContext
} from "@forge/react";
import { invoke } from "@forge/bridge";

import { useAuth } from "../hooks/useAuth";
import { useProjects } from "../hooks/useProjects";
import { useGC } from "../hooks/useGC";
import { useModules } from "../hooks/useModules";
import { useRemoteLinks } from "../hooks/useRemoteLinks";

import RemoteLinksTable from "../components/RemoteLinksTable";
import LoginModal from "../components/LoginModal";
import RequirementLinkingModal from "../components/RequirementLinkingModal";
import DeleteConfirmationModal from "../components/DeleteConfirmationModal";
import LinkDetailsTooltip from "../components/LinkDetailsTooltip";
import { card, header, headerStyle, loginOverlay } from "../components/styles";
import LoadingSpinner from "../components/LoadingSpinner";
import { getProjectComponents } from "../utils/xmlParser";

export default function App() {
  /* ======================
     JIRA CONTEXT
  ======================= */
  const context = useProductContext();
  const issue = context?.extension?.issue;
  const project = context?.extension?.project;

  /* ======================
     HOOKS
  ======================= */
  const auth = useAuth();
  const projects = useProjects();
  const gc = useGC(auth.credentials);
  const modules = useModules(auth.credentials);
  const remote = useRemoteLinks(auth.credentials);

  /* ======================
     STATE
  ======================= */
  const [showLogin, setShowLogin] = useState(false);
  const [showModal, setShowModal] = useState(false);

  const [selectedProject, setSelectedProject] = useState(null);
  const [selectedGCStream, setSelectedGCStream] = useState(null);
  const [selectedLinkType, setSelectedLinkType] = useState(null);
  const [selectedModule, setSelectedModule] = useState(null);
  const [selectedRequirements, setSelectedRequirements] = useState([]);

  const [components, setComponents] = useState([]);
  const [selectedProjectComponent, setSelectedProjectComponent] = useState(null);

  const [hoveredLink, setHoveredLink] = useState(null);
  const [hoverPosition, setHoverPosition] = useState({ x: 0, y: 0 });

  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [linkToDelete, setLinkToDelete] = useState(null);

  /* ======================
     INITIAL LOAD
  ======================= */
  useEffect(() => {
    if (!project?.id || !issue?.id) return;

    projects.loadProjects(project.id);
    remote.fetchLinks(project.id, issue.key);
  }, [project?.id, issue?.id]);

  /* ======================
     HANDLERS (REQUESTED)
  ======================= */

  // 1 Project change
  const onProjectChange = useCallback(async (projectOption) => {

    const projectUrl = projectOption.value.replace("process/project-areas", "rm-projects")
    const components = await getProjectComponentsUrl(`${projectUrl}/components`);
    setSelectedProject(components?.[0].value);
    setSelectedProjectComponent(components?.[0].value)
    setComponents(components);
    setSelectedLinkType(null);
    setSelectedModule(null);
    setSelectedRequirements([]);

    projects.loadLinkTypes(project?.id, projectOption.value);
    modules.loadModules(components?.[0].value);
    gc.loadGC(projectUrl);
  }, [projects, gc, modules, components]);

  // 2 Component change
  const onProjectComponentChange = useCallback((componentOption) => {
    setSelectedProjectComponent(componentOption.value);
    setSelectedModule(null);
    setSelectedRequirements([]);
    modules.loadModules(componentOption.value);
  }, [modules]);

  // 3 GC Stream change
  const onGCStreamChange = useCallback((gcOption) => {
    setSelectedGCStream(gcOption.value);
    setSelectedModule(null);
    setSelectedRequirements([]);

    const requestUrl = `${selectedProjectComponent}&oslc_config.context=${gcOption.value}`;
    modules.loadModules(requestUrl);
    modules.loadRequirements(null);
  }, [projects, gc, modules]);

  // 4 Link type change
  const onLinkTypeChange = useCallback((linkType) => {
    setSelectedLinkType(linkType);
  }, []);

  // 5 Module change
  const onModuleChange = useCallback(async (module) => {
    setSelectedModule(module);
    setSelectedRequirements([]);
    await modules.loadRequirements(selectedGCStream ? `${module.value}&oslc_config.context=${selectedGCStream}` : module.value);
  }, [modules]);

  // 6 Requirement select
  const onRequirementSelect = useCallback((req, checked) => {
    setSelectedRequirements(prev =>
      checked
        ? [...prev, req]
        : prev.filter(r => r.value !== req.value)
    );
  }, []);

  // 7 Add link (MAIN ACTION)
  const onAddClick = useCallback(async () => {
    if (!selectedLinkType?.value) {
      alert("Please select a Link Type");
      return;
    }

    if (selectedRequirements.length === 0) {
      alert("No artifacts selected");
      return;
    }

    for (const req of selectedRequirements) {
      await invoke("updateLink", {
        data: {
          id: selectedGCStream ? `${req.value}?oslc_config.context=${selectedGCStream}` : req.value,
          projectId: project.id,
          issueId: issue.id,
          jiraIssueKey: issue.key,
          artifact_label: `${req.id} : ${req.label}`,
          linkType: selectedLinkType.value,
          issueSummary: issue.summary,
          credentials: auth.credentials,
          ibmProjectId: selectedProjectComponent
        }
      });
    }

    setShowModal(false);
    setSelectedProject(null);
    setSelectedProjectComponent(null)
    setComponents([]);
    setSelectedLinkType(null);
    setSelectedModule(null);
    modules.loadRequirements(null);
    setSelectedRequirements([]);
    await remote.fetchLinks(project.id, issue.key);
  }, [
    selectedLinkType,
    selectedRequirements,
    project,
    modules,
    issue,
    auth.credentials,
    remote
  ]);

  /* ======================
     DELETE FLOW
  ======================= */
  const onDeleteClick = (link) => {
    setLinkToDelete(link);
    setShowDeleteConfirm(true);
  };

  const confirmDelete = async () => {
    await invoke("deleteArtifact", {
      url: linkToDelete.url,
      issueId: issue.key,
      projectId: project.id,
      linkType: linkToDelete.link_type,
      credentials: auth.credentials
    });

    setShowDeleteConfirm(false);
    setLinkToDelete(null);
    await remote.fetchLinks(project.id, issue.key);
  };

  /* ======================
     HOVER TOOLTIP
  ======================= */
  const onLinkHover = (link, event) => {
    setHoveredLink(link);
    setHoverPosition({
      x: event.clientX + 20,
      y: event.clientY + 10
    });
  };

  const onLinkLeave = () => setHoveredLink(null);

  const getProjectComponentsUrl = async (projectUrl) => {
    const result = await invoke("get-info", { url: projectUrl, credentials: auth.credentials });
    return getProjectComponents(result);
  }

  const onValidityChange = async (link, validity) => {
    console.log(link);
    console.log(validity);
    const result = await invoke("jiraValidity", { "issueId": issue.key, "validity": validity.value, "artifact": link.url, "linkType": link["link_type"], "credentials": auth.credentials })
    remote.fetchLinks(project.id, issue.key, auth.credentials);
  }

  /* ======================
     GUARD
  ======================= */
  if (!context) {
    return <Text>Loading Jira context…</Text>;
  }

  if (auth.loading) {
    return <Text>Checking session...</Text>;
  }

  /* ======================
     RENDER
  ======================= */
  return (
    <>
      {/* Tooltip */}
      {hoveredLink && (
        <Box
          style={{
            position: "fixed",
            top: hoverPosition.y,
            left: hoverPosition.x,
            zIndex: 2000,
            pointerEvents: "none"
          }}
        >
          <LinkDetailsTooltip link={hoveredLink} />
        </Box>
      )}

      <Stack>
        <Box>
          {/* Left side */}
          <Button
            appearance="primary"
            onClick={() =>
              auth.isLoggedIn ? setShowModal(true) : setShowLogin(true)
            }
          >
            🔗 Add Link
          </Button>

          {/* Right side */}
          {auth.isLoggedIn && (
            <Box xcss={{ marginBottom: "8px", backgroundColor: "red" }}>
              <Button
                appearance="danger"
                onClick={() => {
                  localStorage.clear();
                  setShowLogin(true);
                }}
              >
                Logout
              </Button>
            </Box>
          )}
        </Box>

        <Box xcss={card}>
          {auth.isLoggedIn ? (
            <RemoteLinksTable
              remoteLinks={remote.links}
              isLoading={remote.loading}
              onValidityChange={onValidityChange}
              onDelete={onDeleteClick}
              onHover={onLinkHover}
              onLeave={onLinkLeave}
            />
          ) : (
            <>
              <Box xcss={loginOverlay}>
                {!auth.licensed ? (
                  <Text weight="bold" color="color.text.danger">
                    {auth.licenseError || "User does not have a valid license."}
                  </Text>
                ) : (
                  <>
                    <Text weight="bold">Login required to view links</Text>
                    <Button appearance="primary" onClick={() => setShowLogin(true)}>
                      Login
                    </Button>
                  </>
                )}
              </Box>
            </>
          )}
        </Box>
      </Stack>

      {/* Modals */}
      <LoginModal
        show={showLogin}
        loginError={auth.loginError}
        onLogin={async (user, pass) => {
          const success = await auth.login(user, pass);
          if (success) {
            setShowLogin(false);
          }
        }}
        onClose={() => setShowLogin(false)}
      />

      <RequirementLinkingModal
        showModal={showModal}
        onClose={() => setShowModal(false)}
        projectOptions={projects.projects}
        linkTypeOptions={projects.linkTypes}
        moduleOptions={modules.modules}
        requirements={modules.requirements}
        isRequirementLoading={modules.loading}
        onProjectChange={onProjectChange}
        onProjectComponentChange={onProjectComponentChange}
        onGCStreamChange={onGCStreamChange}
        onLinkTypeChange={onLinkTypeChange}
        onModuleChange={onModuleChange}
        onRequirementSelect={onRequirementSelect}
        onAddClick={onAddClick}
        gcStreamOptions={gc.streams}
        projectComponentOptions={components}
        isGcEnabled={gc.gcEnabled}
      />

      <DeleteConfirmationModal
        show={showDeleteConfirm}
        link={linkToDelete}
        onConfirm={confirmDelete}
        onCancel={() => setShowDeleteConfirm(false)}
      />
    </>
  );
}
