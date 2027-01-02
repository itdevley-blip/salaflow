import type { Metadata } from "next";
import { ComponentPreview } from "./preview";

export const metadata: Metadata = {
  title: "SalaFlow · សមាសភាគ / Components",
  robots: { index: false },
};

export default function ComponentsPage() {
  return <ComponentPreview />;
}
