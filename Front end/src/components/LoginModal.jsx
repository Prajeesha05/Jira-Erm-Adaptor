import React, { useState } from "react";
import {
  Modal,
  ModalTransition,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Text,
  Textfield,
  Button,
  Stack,
  Inline,
  Checkbox,
  Box
} from "@forge/react";

export default function LoginModal({
  show,
  loginError,
  onLogin,
  onClose
}) {
  const [user, setUser] = useState("");
  const [pass, setPass] = useState("");

  if (!show) return null;

  return (
    <ModalTransition>
      <Modal onClose={onClose} width="large">
        {/* Header */}
        <ModalHeader>
          <Stack space="space.100">
            <Text size="large" weight="bold">
              Log in to IBM Engineering Lifecycle Management
            </Text>
            <Text>
              Provide your User ID and password to log in
            </Text>
          </Stack>
        </ModalHeader>

        {/* Body */}
        <ModalBody>
          <Stack space="space.300">
            {loginError && (
              <Box xcss={{ paddingBottom: "space.100" }}>
                <Text color="red">{loginError}</Text>
              </Box>
            )}

            <Box>
              <Text>User ID</Text>
              <Textfield
                value={user}
                onChange={e => setUser(e.target.value)}
              />
            </Box>

            <Box>
              <Text>Password</Text>
              <Textfield
                type="password"
                value={pass}
                onChange={e => setPass(e.target.value)}
                onKeyDown={e => e.key === "Enter" && onLogin(user, pass)}
              />
            </Box>
          </Stack>
        </ModalBody>

        {/* Footer */}
        <ModalFooter>
          <Inline
            align="space-between"
            xcss={{ width: "100%" }}
          >
            <Button appearance="subtle" onClick={onClose}>
              Cancel
            </Button>

            <Button
              appearance="primary"
              isDisabled={!user || !pass}
              onClick={() => onLogin(user, pass)}
              xcss={{
                backgroundColor: "#6A00FF",
                fontSize: "16px"
              }}
            >
              Log In
            </Button>
          </Inline>
        </ModalFooter>
      </Modal>
    </ModalTransition>
  );
}
