import { useEffect, useRef, useState } from "react";
import { sections, type Section } from "@/i18n/navigation";
import type { Locale } from "@/i18n/locales";

type Label = Record<Locale, string>;
export type School = { id: string; label: Label };
type Account = {
  id: string;
  label: Label;
  schools: School[];
  csrf: string;
  idleSeconds: number;
};

export type Dashboard = {
  accountId: string;
  school: School;
  capabilities: Section[];
  // Only supplied by browser test fixtures until authorized data sources exist.
  counts?: Partial<Record<Section, number>>;
};

function record(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function labeled(value: unknown): value is School {
  return record(value) && typeof value.id === "string" && /^[0-9a-f-]{36}$/.test(value.id)
    && record(value.label) && typeof value.label.km === "string" && typeof value.label.en === "string";
}

function validAccount(value: unknown): value is Account {
  return record(value) && Array.isArray(value.schools) && value.schools.every(labeled)
    && typeof value.csrf === "string" && value.csrf.length > 0
    && typeof value.idleSeconds === "number" && Number.isInteger(value.idleSeconds) && value.idleSeconds > 0 && labeled(value);
}

function validDashboard(value: unknown, user: Account, school: School): value is Dashboard {
  return record(value) && value.accountId === user.id && labeled(value.school) && value.school.id === school.id
    && Array.isArray(value.capabilities) && value.capabilities.every((key) => sections.includes(key))
    && (value.counts === undefined || (record(value.counts) && Object.values(value.counts)
      .every((count) => typeof count === "number" && Number.isSafeInteger(count) && count >= 0)));
}

type View =
  | { kind: "signedOut" | "failed" | "error" | "logoutError" | "closing"; user?: never }
  | { kind: "loading" | "empty" | "denied"; user?: Account }
  | { kind: "ready"; user: Account; data: Dashboard };

class HttpError extends Error {
  constructor(readonly status: number) { super(); }
}

async function get(path: string, signal: AbortSignal): Promise<unknown> {
  const response = await fetch(path, { signal, cache: "no-store", redirect: "error" });
  if (!response.ok) throw new HttpError(response.status);
  return response.json();
}

async function account(signal: AbortSignal) {
  const user = await get("/api/me", signal);
  if (!validAccount(user)) throw new Error("Invalid account");
  return user;
}

async function load(signal: AbortSignal, selected?: string): Promise<View> {
  try {
    const user = await account(signal);
    if (!user.schools.length) return { kind: "empty", user };
    const school = selected ? user.schools.find((item) => item.id === selected) : user.schools[0];
    if (!school) return { kind: "denied", user };
    try {
      const data = await get(`/api/schools/${school.id}/context`, signal);
      if (!validDashboard(data, user, school)) throw new Error("Mismatched school or account");
      return { kind: "ready", data, user };
    } catch (error) {
      if (error instanceof HttpError && [403, 404].includes(error.status)) {
        return { kind: "denied", user: await account(signal) };
      }
      throw error;
    }
  } catch (error) {
    if (error instanceof HttpError && error.status === 401) {
      return { kind: new URLSearchParams(location.search).has("failed") ? "failed" : "signedOut" };
    }
    return { kind: "error" };
  }
}

type Selection = { id?: string };
type Snapshot = { selection: Selection; route: string | null; view: View };

export function useDashboard(route: string | null) {
  const channel = useRef<BroadcastChannel | null>(null);
  const [selection, select] = useState<Selection>({});
  const [snapshot, setSnapshot] = useState<Snapshot>();
  const [exit, setExit] = useState<View>();
  const view: View = exit ?? (snapshot?.selection === selection && snapshot.route === route
    ? snapshot.view : { kind: "loading", user: snapshot?.view.user });

  useEffect(() => {
    if (exit) return;
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 15000);
    let active = true;
    let expiry: ReturnType<typeof setTimeout>;
    const started = Date.now();
    void load(controller.signal, selection.id).then((result) => {
      clearTimeout(timeout);
      if (!active) return;
      setSnapshot({ selection, route, view: result });
      if (result.user) {
        const remaining = result.user.idleSeconds * 1000 - (Date.now() - started);
        expiry = setTimeout(() => {
          setSnapshot(undefined);
          select({});
          setExit({ kind: "signedOut" });
        }, Math.max(0, remaining));
      }
    });
    return () => {
      active = false;
      controller.abort();
      clearTimeout(timeout);
      clearTimeout(expiry);
    };
  }, [selection, route, exit]);

  useEffect(() => {
    const bus = new BroadcastChannel("salaflow-session");
    channel.current = bus;
    function reset() {
      select({});
      setSnapshot(undefined);
      setExit({ kind: "signedOut" });
    }
    function recheck() {
      if (!document.hidden) {
        setSnapshot(undefined);
        select((previous) => ({ id: previous.id }));
      }
    }
    function restored(event: PageTransitionEvent) {
      if (event.persisted) recheck();
    }
    bus.onmessage = reset;
    document.addEventListener("visibilitychange", recheck);
    window.addEventListener("pageshow", restored);
    return () => {
      channel.current = null;
      bus.close();
      document.removeEventListener("visibilitychange", recheck);
      window.removeEventListener("pageshow", restored);
    };
  }, []);

  async function logout() {
    if (!view.user) return;
    const body = new URLSearchParams({ _csrf: view.user.csrf });
    setExit({ kind: "closing" });
    setSnapshot(undefined);
    select({});
    try {
      const response = await fetch("/auth/logout", {
        method: "POST", body, redirect: "error", signal: AbortSignal.timeout(15000),
      });
      setExit({ kind: response.status === 204 ? "signedOut" : "logoutError" });
    } catch {
      setExit({ kind: "logoutError" });
    } finally {
      channel.current?.postMessage("logout");
    }
  }

  return {
    view, logout,
    selected: view.kind === "ready" ? view.data.school.id : selection.id,
    switchSchool: (id: string) => select({ id }),
    retry: () => { setExit(undefined); select({}); },
  };
}
