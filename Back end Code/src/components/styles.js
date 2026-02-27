import { xcss } from "@forge/react";

export const card = xcss({
  backgroundColor: "color.background.neutral",
  padding: "space.200",
  borderRadius: "border.radius.200",
  boxShadow: "elevation.shadow.overflow"
});

export const headingWidth = xcss({
  width: "250px"
});

export const fixedButton = xcss({
  position: "absolute",
  left: "490px",
  top: "0"
});

export const loginOverlay = xcss({
  position: "absolute",
  inset: "0",
  backgroundColor: "color.background.overlay",
  display: "flex",
  flexDirection: "column",
  alignItems: "center",
  justifyContent: "center",
  zIndex: "layer.dialog"
});

export const tooltipBox = xcss({
  backgroundColor: "color.background.neutral",
  padding: "space.200",
  borderRadius: "border.radius.200",
  boxShadow: "elevation.shadow.overlay",
  maxWidth: "420px"
});

export const dropdownBox = xcss({
  padding: "space.200",
  backgroundColor: "color.background.input",
  borderRadius: "border.radius.100",
  width: "300px"
});

export const validity_dropdown = xcss({
  width: "70px"
})

export const headerStyle = xcss({
  display: "flex",
  alignItems: "center",
  justifyContent: "space-between",
  margin: "space.200"
})