import { useEffect, useState } from "react";
import { defaultLocale, type Locale } from "./locales";

export function useLocale() {
  const [locale, setLocale] = useState<Locale>(defaultLocale);
  useEffect(() => {
    const root = document.documentElement;
    const original = root.lang;
    root.lang = locale;
    return () => { root.lang = original; };
  }, [locale]);
  return [locale, setLocale] as const;
}
