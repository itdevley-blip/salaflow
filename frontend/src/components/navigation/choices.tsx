import { ChevronDown, Globe, School } from "lucide-react";
import { useContext } from "react";
import { languages, locales, type Locale } from "@/i18n/locales";
import { CopyContext } from "./sections";

// Synthetic memberships only. These choices are never credentials or permission grants.
export const memberships = {
  multiple: ["lotus", "sunrise"],
  single: ["lotus"],
  none: [],
} as const;

export type Membership = keyof typeof memberships;
export type SchoolId = (typeof memberships)[Membership][number];

const select = "col-start-1 row-start-1 min-h-11 w-full appearance-none rounded-control py-2 pr-9 pl-11 font-medium";
const arrow = "pointer-events-none absolute right-3 size-4 text-muted";

export function SchoolPicker({ schools, current, onChange }: {
  schools: readonly SchoolId[];
  current?: SchoolId;
  onChange: (id: SchoolId) => void;
}) {
  const text = useContext(CopyContext);
  return (
    <label className="relative grid min-w-0 items-center">
      <School aria-hidden className="pointer-events-none absolute left-3 size-5 text-primary" />
      <select aria-label={text.school} value={current ?? ""} disabled={schools.length < 2}
        className={`${select} border border-line bg-canvas enabled:hover:border-primary`}
        onChange={(event) => {
          const id = schools.find((school) => school === event.target.value);
          if (id) onChange(id);
        }}>
        {!current && <option value="">{text.none}</option>}
        {schools.map((id) => <option key={id} value={id}>{text.schools[id]}</option>)}
      </select>
      {schools.length > 1 && <ChevronDown aria-hidden className={arrow} />}
    </label>
  );
}

export function LanguagePicker({ locale, onChange }: {
  locale: Locale;
  onChange: (locale: Locale) => void;
}) {
  const text = useContext(CopyContext);
  return (
    <label className="relative grid items-center">
      <Globe aria-hidden className="pointer-events-none absolute left-3 size-5 text-muted" />
      <select aria-label={text.language} value={locale} className={`${select} hover:bg-canvas`}
        onChange={(event) => {
          const language = locales.find((code) => code === event.target.value);
          if (language) onChange(language);
        }}>
        {locales.map((code) => <option key={code} lang={code} value={code}>{languages[code]}</option>)}
      </select>
      <ChevronDown aria-hidden className={arrow} />
    </label>
  );
}
