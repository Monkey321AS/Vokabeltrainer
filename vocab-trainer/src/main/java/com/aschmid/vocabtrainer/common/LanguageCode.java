package com.aschmid.vocabtrainer.common;

/**
 * ISO 639-3 Language Codes with Display Names
 */
public enum LanguageCode {
  // Germanische Sprachen
  DEU("deu", "Deutsch"),
  ENG("eng", "English"),
  NLD("nld", "Nederlands"),
  SWE("swe", "Svenska"),
  DAN("dan", "Dansk"),
  NOR("nor", "Norsk"),

  // Romanische Sprachen
  FRA("fra", "Français"),
  SPA("spa", "Español"),
  ITA("ita", "Italiano"),
  POR("por", "Português"),
  RON("ron", "Română"),

  // Slawische Sprachen
  RUS("rus", "Русский"),
  POL("pol", "Polski"),
  CZE("ces", "Čeština"),
  SVK("slk", "Slovenčina"),

  // Andere indoeuropäische Sprachen
  GRE("ell", "Ελληνικά"),

  // Asiatische Sprachen
  CHI("cmn", "中文"), // Mandarin Chinese
  JPN("jpn", "日本語"),
  KOR("kor", "한국어"),
  THA("tha", "ไทย"),
  VIE("vie", "Tiếng Việt"),

  // Semitische Sprachen
  ARA("ara", "العربية"),
  HEB("heb", "עברית"),

  // Andere
  TUR("tur", "Türkçe"),
  FIN("fin", "Suomi"),
  HUN("hun", "Magyar"),

  // Fallback for undetermined or unknown languages
  UND("und", "Undetermined");

  private final String code;
  private final String displayName;

  LanguageCode(String code, String displayName) {
    this.code = code;
    this.displayName = displayName;
  }

  public static LanguageCode fromCode(String code) {
    if (code == null || code.trim().isEmpty()) {
      return UND;
    }

    String normalizedCode = code.toLowerCase().trim();
    for (LanguageCode lang : values()) {
      if (lang.code.equals(normalizedCode)) {
        return lang;
      }
    }
    return UND;
  }

  public String getCode() {
    return code;
  }

  public String getDisplayName() {
    return displayName;
  }

  @Override
  public String toString() {
    return code;
  }
}
