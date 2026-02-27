import React from "react";
import {
  Modal,
  ModalTransition,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Button,
  Select,
  DynamicTable,
  Text,
  Stack,
  Inline,
  Checkbox,
  Box,
  Image
} from "@forge/react";
import { dropdownBox } from "./styles";
import { logoBase64 } from "../utils/constants";

const head = {
  cells: [
    { key: "select", content: "Select" },
    { key: "id", content: "ID" },
    { key: "name", content: "Artifact" }
  ]
};

export default function RequirementLinkingModal({
  showModal,
  onClose,
  projectOptions,
  linkTypeOptions,
  moduleOptions,
  requirements,
  isRequirementLoading,
  onProjectChange,
  onProjectComponentChange,
  onGCStreamChange,
  onLinkTypeChange,
  onModuleChange,
  onRequirementSelect,
  onAddClick,
  gcStreamOptions,
  projectComponentOptions,
  isGcEnabled
}) {
  if (!showModal) return null;

  const rows = (requirements || []).map(req => ({
    key: req.value,
    cells: [
      {
        key: "select",
        content: (
          <Checkbox onChange={e => onRequirementSelect(req, e.target.checked)} />
        )
      },
      { key: "id", content: <Text size="small">{req.id}</Text> },
      { key: "name", content: <Text weight={req.isHeading ? "bold" : "regular"} size={req.isHeading ? "large" : "small"}>{req.isHeading ? req.section + " " : ""}{req.label}</Text> }
    ]
  }));

  return (
    <ModalTransition>
      <Modal width="xlarge" onClose={onClose}>
        <ModalHeader>
          <Inline alignInline="center" space="space.50">
            <Image
              src={logoBase64}
              alt="Logo"
              width="50px"
              height="32px"
            />
            <Text weight="bold">Create Jira Link</Text>
          </Inline>
        </ModalHeader>

        <ModalBody>
          <Stack space="large">
            <Inline space="space.200">
              <Box xcss={dropdownBox}>
                <Text>Select Project</Text>
                <Select options={projectOptions} onChange={onProjectChange} />
              </Box>
              {isGcEnabled &&
                <>
                  {projectComponentOptions.length > 1 &&
                    <Box xcss={dropdownBox}>
                      <Text>Select Project Component</Text>
                      <Select options={projectComponentOptions} onChange={onProjectComponentChange} />
                    </Box>}
                  <Box xcss={dropdownBox}>
                    <Text>Select GC Streams</Text>
                    <Select options={gcStreamOptions} onChange={onGCStreamChange} />
                  </Box>
                </>
              }
              <Box xcss={dropdownBox}>
                <Text>Select Linktype</Text>
                <Select options={linkTypeOptions} onChange={onLinkTypeChange} />
              </Box>
            </Inline>

            <Box xcss={dropdownBox}>
              <Text>Select Module</Text>
              <Select options={moduleOptions} onChange={onModuleChange} />
            </Box>

            {isRequirementLoading
              ? <Text>Loading requirements…</Text>
              : rows.length > 0 ? (
                <DynamicTable head={head} rows={rows} />
              ) : (
                <Text size="small" color="color.text.subtlest">
                  No artifacts found for this module.
                </Text>
              )
            }
          </Stack>
        </ModalBody>

        <ModalFooter>
          <Inline space="space.100">
            <Button appearance="primary" onClick={onAddClick}>Create Link</Button>
            <Button appearance="subtle" onClick={onClose}>Cancel</Button>
          </Inline>
        </ModalFooter>
      </Modal>
    </ModalTransition>
  );
}