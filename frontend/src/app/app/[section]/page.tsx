import { notFound } from "next/navigation";
import { SectionPreview } from "@/components/navigation/sections";
import { sections } from "@/i18n/navigation";

export const dynamicParams = false;

export function generateStaticParams() {
  return sections.map((section) => ({ section }));
}

export default async function SectionPage({ params }: PageProps<"/app/[section]">) {
  const { section } = await params;
  const current = sections.find((key) => key === section);
  if (!current) notFound();
  return <SectionPreview section={current} />;
}
