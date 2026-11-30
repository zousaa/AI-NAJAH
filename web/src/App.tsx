import { useEffect, useState } from "react";
import { NavLink, Route, Routes } from "react-router-dom";
import { direction, t, type Locale, type MessageKey } from "./i18n";

const spaces: { path: string; label: MessageKey; intro: MessageKey }[] = [
  { path: "/eleve", label: "student", intro: "studentHome" },
  { path: "/parent", label: "parent", intro: "parentHome" },
  { path: "/professeur", label: "teacher", intro: "teacherHome" },
  { path: "/etablissement", label: "school", intro: "schoolHome" },
];

function Space({ locale, title, intro }: { locale: Locale; title: MessageKey; intro: MessageKey }) {
  return (
    <section className="space">
      <h1>{t(locale, title)}</h1>
      <p>{t(locale, intro)}</p>
    </section>
  );
}

export function App() {
  const [locale, setLocale] = useState<Locale>("fr");

  useEffect(() => {
    document.documentElement.lang = locale;
    document.documentElement.dir = direction(locale);
  }, [locale]);

  return (
    <div className="shell">
      <header className="topbar">
        <span className="brand">{t(locale, "appName")}</span>
        <nav aria-label="Espaces">
          {spaces.map((space) => (
            <NavLink key={space.path} to={space.path}>
              {t(locale, space.label)}
            </NavLink>
          ))}
        </nav>
        <button type="button" onClick={() => setLocale(locale === "fr" ? "ar" : "fr")}>
          {t(locale, "switchLanguage")}
        </button>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Space locale={locale} title="student" intro="studentHome" />} />
          {spaces.map((space) => (
            <Route
              key={space.path}
              path={space.path}
              element={<Space locale={locale} title={space.label} intro={space.intro} />}
            />
          ))}
        </Routes>
      </main>
    </div>
  );
}
