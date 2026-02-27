import React, { useMemo, useState } from "react";
import {
  DynamicTable,
  Checkbox,
  Button,
  Select,
  Text,
  Link,
  Box,
  Tooltip,
  Modal,
  Inline,
  Stack,
  xcss
} from "@forge/react";
import LoadingSpinner from "./LoadingSpinner";
import { linkTypes, validityOptions } from "../utils/constants";
import { validity_dropdown } from "./styles";




const modalContentStyle = xcss({
  padding: "space.500"
});

const headerStyle = xcss({
  marginBottom: "space.400"
});

const rowSpacing = xcss({
  marginBottom: "space.300"
});
const modalWrapper = xcss({
  padding: "space.400",
  display: "flex",
  flexDirection: "column",
  gap: "space.300",
  width: "500px"
});

const rowStyle = xcss({
  display: "flex",
  flexDirection: "row",   // critical fix
  gap: "space.400",
  width: "100%"
});

const columnStyle = xcss({
  width: "50%",           // critical fix
  display: "flex",
  flexDirection: "column",
  gap: "space.050"
});

const labelStyle = xcss({
  color: "color.text.subtle",
  fontSize: "12px"
});
const head = {
  cells: [
    { key: "select", content: "Select" },
    { key: "link", content: "IBM Resource" },
    { key: "type", content: "Link Type" },
    { key: "validity", content: "Validity" },
    { key: "delete", content: "Delete" }
  ]
};

const truncateText = (text, maxLength = 50) =>
  text.length > maxLength ? `${text.substring(0, maxLength)}...` : text;

export default function RemoteLinksTable({
  remoteLinks,
  isLoading,
  onValidityChange,
  onDelete
}) {
  const [selectedLink, setSelectedLink] = useState(null);

  const rows = useMemo(
    () =>
      (remoteLinks || []).map((link) => ({
        key: link.url,
        cells: [
          { key: "select", content: <Checkbox /> },
          {
            key: "link",
            content: (
              <Box>
                <Tooltip content={link.title}>
                  <Link href={link.url} openNewTab>
                    {truncateText(link.title, 50)}
                  </Link>
                </Tooltip>
                <Button
                  appearance="subtle"
                  spacing="compact"
                  onClick={() => setSelectedLink(link)}
                >
                  View
                </Button>
              </Box>
            )
          },
          {
            key: "type",
            content: <Text>{linkTypes[link.link_type]}</Text>
          },
          {
            key: "validity",
            content: (
              <Box xcss={validity_dropdown}>
                <Select
                  spacing="compact"
                  appearance="subtle"
                  value={
                    validityOptions.find(
                      (v) => v.value === link.Validity
                    ) || validityOptions[0]
                  }
                  options={validityOptions}
                  onChange={(v) => onValidityChange?.(link, v)}
                />
              </Box>
            )
          },
          {
            key: "delete",
            content: (
              <Button
                appearance="danger"
                spacing="compact"
                onClick={() => onDelete?.(link)}
              >
                X
              </Button>
            )
          }
        ]
      })),
    [remoteLinks, onValidityChange, onDelete]
  );

  return (
    <Box>
      {isLoading ? (
        <LoadingSpinner message="Loading remote links" />
      ) : (
        <DynamicTable head={head} rows={rows} />
      )}
      {selectedLink && (
        <Modal onClose={() => setSelectedLink(null)}>
          <Box xcss={modalContentStyle}>

            <Box xcss={headerStyle}>
              <Text weight="bold" size="large">
                Artifact Preview
              </Text>
            </Box>

            {/* Row 1 */}
            <Box xcss={rowSpacing}>
              <Inline space="space.600">
                <Stack grow="fill">
                  <Text appearance="subtle">Title</Text>
                  <Text>{selectedLink.title}</Text>
                </Stack>

                <Stack grow="fill">
                  <Text appearance="subtle">Status</Text>
                  <Text>Approved</Text>
                </Stack>
              </Inline>
            </Box>

            {/* Row 2 */}
            <Box xcss={rowSpacing}>
              <Inline space="space.600">
                <Stack grow="fill">
                  <Text appearance="subtle">Approved By</Text>
                  <Text>Prajeesha P</Text>
                </Stack>

                <Stack grow="fill">
                  <Text appearance="subtle">Project</Text>
                  <Text>Vehicle Control Platform</Text>
                </Stack>
              </Inline>
            </Box>

            {/* Row 3 */}
            <Box xcss={rowSpacing}>
              <Inline space="space.600">
                <Stack grow="fill">
                  <Text appearance="subtle">Item Type</Text>
                  <Text>System Requirement</Text>
                </Stack>

                <Stack grow="fill">
                  <Text appearance="subtle">ID</Text>
                  <Text>REQ-10234</Text>
                </Stack>
              </Inline>
            </Box>

            <Button appearance="primary" onClick={() => setSelectedLink(null)}>
              Close
            </Button>

          </Box>
        </Modal>
      )}
    </Box>
  );
}