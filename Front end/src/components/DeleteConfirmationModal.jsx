import React from "react";
import {
  Modal,
  ModalTransition,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Text,
  Button,
  Inline,
  Stack
} from "@forge/react";

export default function DeleteConfirmationModal({
  show,
  link,
  onConfirm,
  onCancel
}) {
  if (!show) return null;

  return (
    <ModalTransition>
      <Modal onClose={onCancel} width="medium">
        <ModalHeader>
          <Text weight="bold">Confirm Delete</Text>
        </ModalHeader>

        <ModalBody>
          <Stack space="medium">
            <Text>Are you sure you want to delete the link to:</Text>
            <Text weight="semibold">
              {link?.title || link?.url || "Unknown artifact"}
            </Text>
            <Text color="color.text.warning">
              This action cannot be undone.
            </Text>
          </Stack>
        </ModalBody>

        <ModalFooter>
          <Inline space="space.100">
            <Button appearance="danger" onClick={onConfirm}>
              Delete
            </Button>
            <Button appearance="subtle" onClick={onCancel}>
              Cancel
            </Button>
          </Inline>
        </ModalFooter>
      </Modal>
    </ModalTransition>
  );
}