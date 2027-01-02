"use client";

import Image from "next/image";
import {
  ArrowDown, ArrowUp, Bell, Check, ClipboardList, LockKeyhole, MousePointerClick,
  Palette, Pencil, Plus, RotateCcw, Save, Trash2, type LucideIcon,
} from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { Button, Field, TextLink } from "@/components/ui/controls";
import { Notice, Panel } from "@/components/ui/feedback";
import { messages, type Copy } from "@/i18n/components";
import { defaultLocale, languages, locales, type Locale } from "@/i18n/locales";
import logo from "../icon.svg";

function Heading({ icon: Icon, title }: { icon: LucideIcon; title: string }) {
  return (
    <h2 className="flex flex-wrap items-center gap-3 text-section font-bold">
      <span className="rounded-control bg-mint p-2 text-primary">
        <Icon aria-hidden className="size-5" />
      </span>
      <span className="min-w-0 flex-1">{title}</span>
    </h2>
  );
}

const actions = [
  ["primary", "add", Plus],
  ["secondary", "edit", Pencil],
  ["accent", "save", Save],
  ["danger", "remove", Trash2],
] as const;

function Buttons({ text }: { text: Copy }) {
  const [pressed, setPressed] = useState<(typeof actions)[number][1]>();
  return (
    <Panel className="@container">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <Heading icon={MousePointerClick} title={text.buttons} />
        <span role="status" className="text-sm leading-6 text-primary">
          {pressed && `${text.clicked} «${text[pressed]}»`}
        </span>
      </div>
      <div className="mt-5 grid grid-cols-1 gap-4 @min-[17rem]:grid-cols-2 @min-[28rem]:grid-cols-3 @min-[54rem]:grid-cols-6">
        {actions.map(([variant, action, Icon]) => (
          <div key={action} className="grid content-start gap-2 text-center">
            <Button variant={variant} icon={<Icon />} onClick={() => setPressed(action)}>
              {text[action]}
            </Button>
            <span className="text-sm leading-6 text-muted">{text[variant]}</span>
          </div>
        ))}
        <div className="grid content-start gap-2 text-center">
          <Button loading>{text.working}</Button>
          <span className="text-sm leading-6 text-muted">{text.loading}</span>
        </div>
        <div className="grid content-start gap-2 text-center">
          <Button icon={<LockKeyhole />} disabled>{text.next}</Button>
          <span className="text-sm leading-6 text-muted">{text.disabled}</span>
        </div>
      </div>
    </Panel>
  );
}

function Fields({ text }: { text: Copy }) {
  const year = useRef<HTMLSelectElement>(null);
  const [state, setState] = useState<"error" | "editing" | "valid">("error");
  return (
    <Panel>
      <Heading icon={ClipboardList} title={text.fields} />
      <form className="mt-5 grid grid-cols-1 gap-3" noValidate
        onReset={() => setState("editing")}
        onSubmit={(event) => {
          event.preventDefault();
          if (!year.current?.value) {
            setState("error");
            year.current?.focus();
          } else {
            setState("valid");
          }
        }}>
        <Field label={text.school} value={text.example} readOnly />
        <Field label={text.classroom} defaultValue="ថ្នាក់ទី ៧ក  /  Grade 7A"
          onChange={() => { if (state === "valid") setState("editing"); }} />
        <Field as="select" ref={year} label={text.year} required defaultValue=""
          onChange={() => setState("editing")}
          error={state === "error" ? text.yearError : undefined}>
          <option value="">{text.choose}</option>
          <option>2026 – 2027</option>
          <option>2027 – 2028</option>
        </Field>
        <div className="mt-1 flex flex-wrap items-center gap-3">
          <Button type="submit" icon={<Check />}>{text.check}</Button>
          <Button type="reset" variant="secondary" icon={<RotateCcw />}>{text.reset}</Button>
          <span role="status" className="text-primary">{state === "valid" && text.valid}</span>
        </div>
      </form>
    </Panel>
  );
}

function Feedback({ text }: { text: Copy }) {
  return (
    <Panel>
      <Heading icon={Bell} title={text.notices} />
      <div className="mt-5 grid grid-cols-1 gap-3">
        <Notice tone="success" title={text.success}>{text.successText}</Notice>
        <Notice tone="info" title={text.info}>{text.infoText}</Notice>
        <Notice tone="warning" title={text.warning}>{text.warningText}</Notice>
        <Notice tone="error" title={text.error}>{text.errorText}</Notice>
      </div>
    </Panel>
  );
}

const palette = [
  ["primary", "bg-primary text-surface", "#006B60"],
  ["accent", "bg-accent text-ink", "#FFBE47"],
  ["ink", "bg-ink text-surface", "#142F32"],
  ["canvas", "bg-canvas text-ink border border-line", "#F4F8F7"],
  ["surface", "bg-surface text-ink border border-line", "#FFFFFF"],
] as const;

function Foundations({ text }: { text: Copy }) {
  return (
    <Panel id="tokens" className="scroll-m-5">
      <Heading icon={Palette} title={text.tokens} />
      <dl className="my-5 grid grid-cols-[repeat(auto-fit,minmax(min(100%,8rem),1fr))] gap-3">
        {palette.map(([name, style, color]) => (
          <div key={name} className={`rounded-control p-3 sm:p-4 ${style}`}>
            <dt className="font-semibold">{text[name]}</dt>
            <dd className="text-sm leading-6">{color}</dd>
          </div>
        ))}
      </dl>
      <div className="grid gap-4 border-t border-line pt-5 sm:grid-cols-2">
        <div lang="en">
          <p className="text-sm text-muted">Kantumruy Pro</p>
          <p lang="km" className="mt-1 text-xl leading-9 font-semibold">សូមស្វាគមន៍មកកាន់សាលារៀនរបស់យើង</p>
        </div>
        <div lang="en">
          <p className="text-sm text-muted">Inter</p>
          <p className="mt-1 text-xl leading-9 font-semibold">Welcome to our school</p>
        </div>
      </div>
    </Panel>
  );
}

export function ComponentPreview() {
  const [locale, setLocale] = useState<Locale>(defaultLocale);
  const text = messages[locale];

  useEffect(() => {
    const root = document.documentElement;
    const original = root.lang;
    root.lang = locale;
    return () => { root.lang = original; };
  }, [locale]);

  return (
    <div id="top" lang={locale}>
      <header className="border-b border-line bg-surface">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-gutter py-3">
          <div className="flex items-center gap-2">
            <Image alt="" src={logo} width={36} height={36} unoptimized />
            <span lang="en" className="text-xl font-bold tracking-tight sm:text-2xl">SalaFlow</span>
            <span className="ml-3 hidden border-l border-line pl-5 font-medium text-muted sm:block">{text.system}</span>
          </div>
          <div role="group" aria-label={text.language} className="flex flex-wrap items-center justify-center rounded-panel bg-canvas p-1 sm:rounded-full">
            {locales.map((code) => (
              <button key={code} lang={code} aria-pressed={locale === code}
                className="min-h-11 rounded-full px-3 font-semibold text-muted hover:underline aria-pressed:bg-primary aria-pressed:text-surface sm:px-5"
                onClick={() => setLocale(code)}>
                {languages[code]}
              </button>
            ))}
          </div>
        </div>
      </header>
      <main className="mx-auto grid max-w-7xl grid-cols-1 gap-5 px-gutter py-6">
        <div className="relative overflow-hidden rounded-panel bg-linear-to-r from-banner-start to-banner-end">
          <div className="p-inset pb-0 sm:w-[55%] sm:p-7 lg:pl-9">
            <h1 className="text-heading font-bold">{text.title}</h1>
            <p className="mt-1 text-primary-strong">{text.intro}</p>
            <TextLink href="#tokens" className="mt-2">{text.tokens}<ArrowDown aria-hidden size={18} /></TextLink>
          </div>
          <Image src="/school.png" width={560} height={205} alt="" unoptimized
            className="ml-auto w-full max-w-lg mask-l-from-85% sm:absolute sm:right-0 sm:bottom-0 sm:w-[46%] sm:max-w-none" />
        </div>
        <Buttons text={text} />
        <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
          <Fields text={text} />
          <Feedback text={text} />
        </div>
        <Foundations text={text} />
        <TextLink className="justify-self-center" href="#top">{text.top}<ArrowUp aria-hidden size={18} /></TextLink>
      </main>
    </div>
  );
}
