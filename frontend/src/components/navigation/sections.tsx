"use client";

import Link from "next/link";
import { useSelectedLayoutSegment } from "next/navigation";
import { createContext, useContext } from "react";
import {
  ArrowLeft, BookOpen, CalendarCheck, ChartColumn, ChevronRight, CircleHelp,
  Globe, GraduationCap, Keyboard, LayoutGrid, School, Users,
} from "lucide-react";
import { Panel } from "@/components/ui/feedback";
import { navigation, sections, type Section } from "@/i18n/navigation";

export const CopyContext = createContext(navigation.km);

const tiles = {
  students: { Icon: GraduationCap, style: "bg-mint text-primary" },
  teachers: { Icon: Users, style: "bg-info-soft text-info" },
  classes: { Icon: BookOpen, style: "bg-warning-soft text-warning" },
  attendance: { Icon: CalendarCheck, style: "bg-mint text-primary" },
  reports: { Icon: ChartColumn, style: "bg-info-soft text-info" },
  help: { Icon: CircleHelp, style: "bg-warning-soft text-warning" },
};

const item = "flex min-h-control items-center gap-3 rounded-control px-4 py-2 font-medium text-muted hover:bg-canvas aria-[current=page]:bg-mint aria-[current=page]:font-bold aria-[current=page]:text-primary";

export function Navigation({ hasSchool, onNavigate }: { hasSchool: boolean; onNavigate?: () => void }) {
  const text = useContext(CopyContext);
  const active = useSelectedLayoutSegment();
  return (
    <nav aria-label={text.navigation} className="flex flex-1 flex-col gap-1">
      <p className="mb-2 px-4 text-sm font-medium text-muted">{text.navigation}</p>
      <Link href="/app" className={item} onNavigate={onNavigate}
        aria-current={!active || !hasSchool ? "page" : undefined}>
        <LayoutGrid aria-hidden size={21} />{text.home}
      </Link>
      {hasSchool && sections.map((section) => {
        const { Icon } = tiles[section];
        return (
          <Link key={section} href={`/app/${section}`} onNavigate={onNavigate}
            aria-current={active === section ? "page" : undefined}
            className={section === "help" ? `${item} mt-auto` : item}>
            <Icon aria-hidden size={21} />{text.links[section][0]}
          </Link>
        );
      })}
    </nav>
  );
}

export function QuickLinks() {
  const text = useContext(CopyContext);
  return (
    <section aria-labelledby="shortcuts">
      <h2 id="shortcuts" className="mb-4 text-section font-bold">{text.shortcuts}</h2>
      <ul className="grid gap-3 sm:grid-cols-2 sm:gap-5 xl:grid-cols-3">
        {sections.map((section) => {
          const { Icon, style } = tiles[section];
          const [name, description] = text.links[section];
          return (
            <li key={section}>
              <Link href={`/app/${section}`}
                className="group flex h-full items-center gap-4 rounded-panel border border-line bg-surface p-inset shadow-panel hover:border-primary motion-safe:transition-colors sm:flex-wrap sm:p-6">
                <span className={`rounded-control p-3 ${style}`}><Icon aria-hidden size={24} /></span>
                <span className="min-w-0 flex-1 sm:order-last sm:basis-full">
                  <span className="block text-lg leading-8 font-bold group-hover:text-primary">{name}</span>
                  <span className="block text-sm leading-6 text-muted">{description}</span>
                </span>
                <ChevronRight aria-hidden className="ml-auto shrink-0 text-muted group-hover:text-primary" size={20} />
              </Link>
            </li>
          );
        })}
      </ul>
    </section>
  );
}

export function SectionPreview({ section }: { section: Section }) {
  const text = useContext(CopyContext);
  const tips = [
    { Icon: School, label: text.school, hint: text.helpSchool },
    { Icon: Globe, label: text.language, hint: text.helpLanguage },
    { Icon: Keyboard, label: text.navigation, hint: text.helpKeyboard },
  ];
  return (
    <Panel>
      {section === "help" ? (
        <ul className="grid gap-5">
          {tips.map(({ Icon, label, hint }) => (
            <li className="flex items-start gap-3" key={label}>
              <Icon aria-hidden className="mt-1 shrink-0 text-primary" />
              <div>
                <h2 className="font-bold">{label}</h2>
                <p className="text-muted">{hint}</p>
              </div>
            </li>
          ))}
        </ul>
      ) : (
        <>
          <h2 className="text-section font-bold">{text.links[section][1]}</h2>
          <p className="mt-2 text-muted">{text.previewHint}</p>
        </>
      )}
      <Link href="/app" className="mt-5 inline-flex min-h-11 items-center gap-2 font-semibold text-primary hover:underline">
        <ArrowLeft aria-hidden size={18} />{text.back}
      </Link>
    </Panel>
  );
}
