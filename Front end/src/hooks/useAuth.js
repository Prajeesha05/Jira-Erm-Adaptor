import { useState, useEffect, useCallback } from "react";
import { invoke } from "@forge/bridge";
import { ELM_HOST } from "../utils/constants";

const STORAGE_KEY = "elm-credentials";

export function useAuth() {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [credentials, setCredentials] = useState(null);
  const [licensed, setLicensed] = useState(true);
  const [licenseError, setLicenseError] = useState("");
  const [loginError, setLoginError] = useState("");
  const [loading, setLoading] = useState(false);

  // Load saved credentials from localStorage
  useEffect(() => {
    (async () => {
      try {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (saved) {
          // await validateEncrypted(saved);
          setCredentials(saved);
          setIsLoggedIn(true);
          setLicensed(true);
          setLoading(false);
        } else {
          setLoading(false);
        }
      } catch {
        setLoading(false);
      }
    })();
  }, []);

  const clearStored = () => {
    localStorage.removeItem(STORAGE_KEY);
  };

  const validateEncrypted = useCallback(async (encrypted) => {
    try {
      await invoke("get-info", {
        url: `${ELM_HOST}/rm/web`,
        credentials: encrypted
      });

      setCredentials(encrypted);
      setIsLoggedIn(true);
      setLicensed(true);
      setLoginError("");
      setLicenseError("");
      setLoading(false);
      return true;

    } catch (e) {
      let json = null;
      try {
        const idx = e.message.indexOf("{");
        if (idx !== -1) json = JSON.parse(e.message.substring(idx));
      } catch {}

      // License failure
      if (json?.error?.toLowerCase().includes("license")) {
        setCredentials(encrypted);
        setIsLoggedIn(false);
        setLicensed(false);
        setLicenseError(json.error);
        setLoading(false);
        return false;
      }

      // Auth failure
      clearStored();
      setCredentials(null);
      setIsLoggedIn(false);
      setLicensed(true);
      setLoading(false);
      return false;
    }
  }, []);

  const login = useCallback(async (username, password) => {
    try {
      const res = await invoke("validateLogin", { username, password });

      if (res?.status !== "success") {
        setLoginError("Invalid credentials");
        return false;
      }

      const encrypted = res.encrypted;
      const ok = await validateEncrypted(encrypted);

      if (!ok) {
        if (!licensed) {
          setLoginError("User does not have a valid license");
        }
        return false;
      }

      localStorage.setItem(STORAGE_KEY, encrypted);
      return true;

    } catch {
      setLoginError("Login failed");
      return false;
    }
  }, [validateEncrypted, licensed]);

  return {
    isLoggedIn,
    credentials,
    licensed,
    licenseError,
    loginError,
    loading,
    login
  };
}
