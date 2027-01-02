import type { NextConfig } from "next";

// Loopback production build for the opt-in local Spring profiles only.
const config: NextConfig = {
  async rewrites() {
    if (process.env.SF_DASHBOARD_LOCAL !== "1") return [];
    return [
      "/auth/login/keycloak",
      "/auth/callback/keycloak",
      "/auth/logout",
      "/api/me",
      "/api/schools/:school/context",
    ].map((source) => ({ source, destination: `http://127.0.0.1:8090${source}` }));
  },
};

export default config;
