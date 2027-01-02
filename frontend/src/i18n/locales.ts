export const locales = ["km", "en"] as const;
export type Locale = (typeof locales)[number];
export const languages: Record<Locale, string> = { km: "ខ្មែរ", en: "English" };
export const defaultLocale: Locale = "km";
