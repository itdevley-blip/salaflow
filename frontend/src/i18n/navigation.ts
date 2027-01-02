import type { Locale } from "./locales";

export const sections = ["students", "teachers", "classes", "attendance", "reports", "help"] as const;
export type Section = (typeof sections)[number];

const en = {
  skip: "Skip to content",
  navigation: "Main navigation",
  open: "Open navigation",
  close: "Close",
  home: "Home",
  school: "Current school",
  language: "Language",
  account: "Account",
  demo: "Sample data",
  administrator: "School administrator",
  visitor: "Guest",
  memberships: "Sample school memberships",
  multiple: "Two schools",
  single: "One school",
  none: "No schools",
  schools: { lotus: "Lotus School", sunrise: "Sunrise School" },
  noSchool: "No school membership",
  noSchoolHint: "This sample account has no school. Open Account to try a different membership.",
  welcome: "Welcome to SalaFlow",
  shortcuts: "Quick links",
  previewHint: "This section is a placeholder. It contains no school records or actions.",
  back: "Back to home",
  helpSchool: "Use Current school to switch schools. Change the sample membership in Account.",
  helpLanguage: "Change the language in the header or mobile menu. Your selected school stays the same.",
  helpKeyboard: "Press Tab to move between controls and Escape to close an open panel.",
  links: {
    students: ["Students", "Student directory"],
    teachers: ["Teachers", "Teaching staff"],
    classes: ["Classes", "Grades and classes"],
    attendance: ["Attendance", "Daily attendance"],
    reports: ["Reports", "School reports"],
    help: ["Help", "Using SalaFlow"],
  },
};

const km: typeof en = {
  skip: "រំលងទៅមាតិកា",
  navigation: "ម៉ឺនុយចម្បង",
  open: "បើកម៉ឺនុយ",
  close: "បិទ",
  home: "ទំព័រដើម",
  school: "សាលាបច្ចុប្បន្ន",
  language: "ភាសា",
  account: "គណនី",
  demo: "ទិន្នន័យគំរូ",
  administrator: "អ្នកគ្រប់គ្រងសាលា",
  visitor: "ភ្ញៀវ",
  memberships: "សមាជិកភាពសាលាគំរូ",
  multiple: "សាលាពីរ",
  single: "សាលាមួយ",
  none: "គ្មានសាលា",
  schools: { lotus: "សាលាឈូក", sunrise: "សាលាអរុណរះ" },
  noSchool: "គ្មានសមាជិកភាពសាលា",
  noSchoolHint: "គណនីគំរូនេះមិនទាន់ជាសមាជិកសាលាណាមួយទេ។ សូមបើកគណនី ដើម្បីសាកល្បងសមាជិកភាពផ្សេង។",
  welcome: "សូមស្វាគមន៍មកកាន់ SalaFlow",
  shortcuts: "តំណរហ័ស",
  previewHint: "ផ្នែកនេះសម្រាប់បង្ហាញទីតាំងក្នុងម៉ឺនុយប៉ុណ្ណោះ។ មិនមានទិន្នន័យ ឬប្រតិបត្តិការសាលាទេ។",
  back: "ត្រឡប់ទៅទំព័រដើម",
  helpSchool: "ប្រើជម្រើស «សាលាបច្ចុប្បន្ន» ដើម្បីប្ដូរសាលា។ អ្នកអាចប្ដូរសមាជិកភាពគំរូនៅក្នុងគណនី។",
  helpLanguage: "ប្ដូរភាសានៅផ្នែកខាងលើ ឬក្នុងម៉ឺនុយទូរសព្ទ។ សាលាដែលបានជ្រើសរើសនឹងនៅដដែល។",
  helpKeyboard: "ចុច Tab ដើម្បីផ្លាស់ទីរវាងប៊ូតុង និងជម្រើស។ ចុច Escape ដើម្បីបិទផ្ទាំងដែលកំពុងបើក។",
  links: {
    students: ["សិស្ស", "បញ្ជីឈ្មោះសិស្ស"],
    teachers: ["គ្រូបង្រៀន", "បញ្ជីឈ្មោះគ្រូបង្រៀន"],
    classes: ["ថ្នាក់រៀន", "កម្រិតថ្នាក់ និងថ្នាក់រៀន"],
    attendance: ["វត្តមាន", "វត្តមានប្រចាំថ្ងៃ"],
    reports: ["របាយការណ៍", "របាយការណ៍របស់សាលា"],
    help: ["ជំនួយ", "របៀបប្រើ SalaFlow"],
  },
};

export const navigation = { km, en } satisfies Record<Locale, typeof en>;
export type NavigationCopy = typeof en;
