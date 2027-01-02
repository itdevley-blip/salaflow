import { defaultLocale } from "@/i18n/locales";
import type { Metadata } from "next";
import type { ReactNode } from "react";
import "@fontsource-variable/inter";
import "@fontsource-variable/kantumruy-pro";
import "./globals.css";

export const metadata: Metadata = {
  title: "SalaFlow",
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang={defaultLocale}>
      <body>{children}</body>
    </html>
  );
}
