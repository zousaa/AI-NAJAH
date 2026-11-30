export type Locale = "fr" | "ar";

const messages = {
  fr: {
    appName: "Najah",
    student: "Élève",
    parent: "Parent",
    teacher: "Professeur",
    school: "Établissement",
    studentHome: "Ton plan du jour, ta carte des lacunes et le tuteur IA.",
    parentHome: "Le rapport de la semaine, signé par le professeur.",
    teacherHome: "Tes classes virtuelles, la fiche pré-séance et les corrections à valider.",
    schoolHome: "Licences, classes, diagnostics et élèves à risque.",
    switchLanguage: "العربية",
  },
  ar: {
    appName: "نجاح",
    student: "التلميذ",
    parent: "ولي الأمر",
    teacher: "الأستاذ",
    school: "المؤسسة",
    studentHome: "برنامجك اليومي، خريطة الثغرات والمدرّس الذكي.",
    parentHome: "تقرير الأسبوع موقّع من طرف الأستاذ.",
    teacherHome: "أقسامك الافتراضية، بطاقة التحضير والتصحيحات للمصادقة.",
    schoolHome: "التراخيص، الأقسام، التشخيصات والتلاميذ المعرّضون للتعثر.",
    switchLanguage: "Français",
  },
} as const;

export type MessageKey = keyof (typeof messages)["fr"];

export function t(locale: Locale, key: MessageKey): string {
  return messages[locale][key];
}

export function direction(locale: Locale): "ltr" | "rtl" {
  return locale === "ar" ? "rtl" : "ltr";
}
