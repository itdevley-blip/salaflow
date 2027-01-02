"use client";

import Image from "next/image";
import { useSelectedLayoutSegment } from "next/navigation";
import { useEffect, useRef, useState, type ReactNode } from "react";
import { ChevronDown, Menu, School, X } from "lucide-react";
import logo from "@/app/icon.svg";
import { Button, Field, TextLink } from "@/components/ui/controls";
import { Notice } from "@/components/ui/feedback";
import { navigation, sections } from "@/i18n/navigation";
import { useLocale } from "@/i18n/use-locale";
import { LanguagePicker, memberships, SchoolPicker, type Membership, type SchoolId } from "./choices";
import { CopyContext, Navigation } from "./sections";

const iconButton = "grid size-11 shrink-0 place-items-center rounded-control hover:bg-mint";

function Brand() {
  return (
    <span lang="en" className="flex items-center gap-2 text-xl font-bold tracking-tight lg:text-2xl">
      <Image alt="" src={logo} width={34} height={34} unoptimized />
      SalaFlow
    </span>
  );
}

export function ApplicationShell({ children }: { children: ReactNode }) {
  const [locale, setLocale] = useLocale();
  const text = navigation[locale];
  const [membership, setMembership] = useState<Membership>("multiple");
  const [selected, setSelected] = useState<SchoolId>("lotus");
  const schools: readonly SchoolId[] = memberships[membership];
  const school = schools.find((id) => id === selected) ?? schools.at(0);
  const segment = useSelectedLayoutSegment();
  const section = sections.find((key) => key === segment);
  const title = section && school ? text.links[section][0] : text.home;
  const drawer = useRef<HTMLDialogElement>(null);
  const account = useRef<HTMLDialogElement>(null);
  const main = useRef<HTMLElement>(null);

  useEffect(() => {
    const desktop = window.matchMedia("(min-width: 64rem)");
    function onResize() {
      if (desktop.matches && drawer.current?.open) {
        drawer.current.close();
        main.current?.focus();
      }
    }
    desktop.addEventListener("change", onResize);
    return () => desktop.removeEventListener("change", onResize);
  }, []);

  const schoolPicker = <SchoolPicker schools={schools} current={school} onChange={setSelected} />;
  const languagePicker = <LanguagePicker locale={locale} onChange={setLocale} />;
  const badge = <span className="rounded-full bg-accent px-2 py-1 text-xs leading-6 font-semibold sm:px-3 sm:text-sm text-ink">{text.demo}</span>;
  const initials = school ? "SA" : "G";
  const avatar = (
    <span aria-hidden className="grid size-10 shrink-0 place-items-center rounded-full bg-mint text-sm font-bold text-primary">
      {initials}
    </span>
  );
  const identity = (
    <div className="flex items-center gap-3">
      {avatar}
      <div>
        <p className="font-semibold">{text.account}</p>
        <p className="text-sm leading-6 text-muted">{school ? text.administrator : text.visitor}</p>
      </div>
    </div>
  );

  return (
    <CopyContext.Provider value={text}>
      <div lang={locale} className="min-h-dvh lg:grid lg:grid-cols-[16rem_minmax(0,1fr)]">
        <TextLink href="#content" className="sr-only z-10 bg-surface focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:p-3">
          {text.skip}
        </TextLink>
        <aside className="sticky top-0 hidden h-dvh flex-col gap-7 overflow-y-auto border-r border-line bg-surface px-4 py-5 lg:flex">
          <div className="px-3"><Brand /></div>
          <Navigation hasSchool={!!school} />
          <div className="border-t border-line px-3 pt-5">{identity}</div>
        </aside>
        <div>
          <header className="border-b border-line bg-surface">
            <div className="flex min-h-18 flex-wrap items-center gap-2 px-gutter py-3 lg:gap-3 xl:gap-5">
              <button type="button" className={`${iconButton} -ml-2 lg:hidden`} aria-label={text.open}
                aria-haspopup="dialog" aria-controls="drawer" onClick={() => drawer.current?.showModal()}>
                <Menu aria-hidden />
              </button>
              <div className="lg:hidden"><Brand /></div>
              <div className="hidden w-52 lg:block xl:w-64">{schoolPicker}</div>
              <span className="hidden border-l border-line pl-3 font-semibold lg:block xl:pl-5">{title}</span>
              <div className="ml-auto hidden flex-wrap items-center gap-2 lg:flex xl:gap-4">
                {badge}
                {languagePicker}
              </div>
              <button type="button" aria-label={`${initials} · ${text.account}`} aria-haspopup="dialog" aria-controls="account"
                className="ml-auto flex min-h-11 min-w-11 items-center justify-center gap-2 rounded-control hover:bg-canvas lg:ml-0 lg:border-l lg:border-line lg:pl-3 xl:pl-5"
                onClick={() => account.current?.showModal()}>
                {avatar}
                <ChevronDown aria-hidden size={16} className="hidden lg:block" />
              </button>
            </div>
            <div className="flex flex-wrap items-center justify-between gap-2 px-gutter pb-3 lg:hidden">
              <div className="min-w-0 flex-[1_1_11rem]">{schoolPicker}</div>
              {badge}
            </div>
          </header>
          <main ref={main} id="content" tabIndex={-1} aria-labelledby="title"
            className="mx-auto grid max-w-7xl grid-cols-1 gap-6 p-gutter focus:outline-none">
            <p className="sr-only" role="status" aria-atomic="true">
              {school ? `${text.school} · ${text.schools[school]}` : text.noSchool}
            </p>
            <div className="relative overflow-hidden rounded-panel bg-linear-to-r from-banner-start to-banner-end">
              <div className="p-inset pb-0 sm:flex sm:min-h-40 sm:w-[56%] sm:flex-col sm:justify-center sm:p-7">
                <p className="mb-2 flex items-center gap-2 font-medium text-primary-strong">
                  <School aria-hidden className="size-5 shrink-0" />{school ? text.schools[school] : text.demo}
                </p>
                <h1 id="title" className="text-heading font-bold">
                  {school ? (section ? title : text.welcome) : text.noSchool}
                </h1>
              </div>
              <Image src="/school.png" alt="" width={560} height={205} unoptimized
                className="ml-auto w-4/5 max-w-xs mask-l-from-85% sm:absolute sm:right-0 sm:bottom-0 sm:w-[44%] sm:max-w-[26rem]" />
            </div>
            {school ? <div key={school}>{children}</div> : (
              <Notice tone="info" title={text.account}>{text.noSchoolHint}</Notice>
            )}
          </main>
        </div>

        <dialog ref={drawer} id="drawer" aria-label={text.navigation} closedby="any"
          className="fixed inset-0 m-0 h-dvh max-h-none w-80 max-w-[90vw] bg-surface text-ink backdrop:bg-ink/45">
          <div className="flex min-h-full flex-col gap-5 p-4">
            <div className="flex flex-wrap items-center justify-between border-b border-line pb-3">
              <Brand />
              <button type="button" className={iconButton} aria-label={text.close} onClick={() => drawer.current?.close()}>
                <X aria-hidden />
              </button>
            </div>
            <div>
              <p className="mb-1 text-sm text-muted">{text.school}</p>
              {schoolPicker}
            </div>
            <Navigation hasSchool={!!school} onNavigate={() => drawer.current?.close()} />
            <div className="flex flex-wrap items-center justify-between border-t border-line pt-3">
              <span className="font-medium">{text.language}</span>
              {languagePicker}
            </div>
            {identity}
          </div>
        </dialog>

        <dialog ref={account} id="account" aria-labelledby="account-title" closedby="any"
          className="m-auto w-96 max-w-[92vw] rounded-panel bg-surface p-inset text-ink backdrop:bg-ink/45">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
            <h2 id="account-title" className="text-section font-bold">{text.account}</h2>
            {badge}
          </div>
          <p className="mb-5 flex items-center gap-3">{avatar}{school ? text.administrator : text.visitor}</p>
          <Field as="select" label={text.memberships} value={membership}
            onChange={(event) => {
              const value = event.target.value;
              if (value === "none" || value === "single" || value === "multiple") {
                setMembership(value);
                setSelected("lotus");
              }
            }}>
            <option value="multiple">{text.multiple}</option>
            <option value="single">{text.single}</option>
            <option value="none">{text.none}</option>
          </Field>
          <Button className="mt-6 w-full" onClick={() => account.current?.close()}>{text.close}</Button>
        </dialog>
      </div>
    </CopyContext.Provider>
  );
}
