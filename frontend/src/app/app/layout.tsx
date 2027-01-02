import type { Metadata } from "next";
import type { ReactNode } from "react";
import { ApplicationShell } from "@/components/navigation/shell";

export const metadata: Metadata = {
  title: "SalaFlow · ម៉ឺនុយ / Navigation",
  robots: { index: false },
};

export default function ApplicationLayout({ children }: { children: ReactNode }) {
  return <ApplicationShell>{children}</ApplicationShell>;
}
