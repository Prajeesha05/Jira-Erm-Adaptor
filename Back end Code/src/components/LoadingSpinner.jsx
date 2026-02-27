import React, { useEffect, useState } from "react";
import { Stack, Text } from "@forge/react";

export default function LoadingSpinner({ message = "Loading..." }) {
  const [dots, setDots] = useState(0);

  useEffect(() => {
    const id = setInterval(() => setDots(d => (d + 1) % 4), 300);
    return () => clearInterval(id);
  }, []);

  return (
    <Stack align="center" space="small">
      <Text size="large" color="color.text.subtlest">
        {message}{".".repeat(dots)}
      </Text>
    </Stack>
  );
}