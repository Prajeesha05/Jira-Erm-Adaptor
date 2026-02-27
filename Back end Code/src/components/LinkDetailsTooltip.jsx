import React from "react";
import { Box, Text, Badge, Stack } from "@forge/react";

export default function LinkDetailsTooltip({ link }) {
  if (!link) return null;

  return (
    <Box
      style={{
        background: "white",
        padding: "16px",
        borderRadius: 6,
        boxShadow: "0 4px 16px rgba(0,0,0,0.15)",
        border: "1px solid #DFE1E6",
        maxWidth: "420px"
      }}
    >
      <Stack space="small">
        <Text weight="bold">Link Details</Text>

        <Box>
          <Text size="small" weight="semibold">Title</Text>
          <Text size="small">{link.title || "No title"}</Text>
        </Box>

        <Box>
          <Text size="small" weight="semibold">URL</Text>
          <Text size="small" style={{ wordBreak: "break-all" }}>
            {link.url}
          </Text>
        </Box>

        <Box>
          <Text size="small" weight="semibold">Validity</Text>
          <Badge appearance={
            link.Validity === "valid"
              ? "success"
              : link.Validity === "suspect"
                ? "warning"
                : "removed"
          }>
            {link.Validity || "Not set"}
          </Badge>
        </Box>
      </Stack>
    </Box>
  );
}