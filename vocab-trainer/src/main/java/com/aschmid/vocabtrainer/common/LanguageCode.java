package com.aschmid.vocabtrainer.common;

import lombok.Getter;

/**
 * ISO 639-3 Language Codes with Display Names
 */
@Getter
public enum LanguageCode {
  // Germanic languages
  DEU("deu", "Deutsch"),
  ENG("eng", "English"),
  NLD("nld", "Nederlands"),
  SWE("swe", "Svenska"),
  DAN("dan", "Dansk"),
  NOR("nor", "Norsk"),

  // Romance languages
  FRA("fra", "Français"),
  SPA("spa", "Español"),
  ITA("ita", "Italiano"),
  POR("por", "Português"),
  RON("ron", "Română"),

  // Slavic languages
  RUS("rus", "Русский"),
  POL("pol", "Polski"),
  CZE("ces", "Čeština"),
  SVK("slk", "Slovenčina"),

  // Other Indo-European languages
  GRE("ell", "Ελληνικά"),

  // Asian languages
  CHI("cmn", "中文"), // Mandarin Chinese
  JPN("jpn", "日本語"),
  KOR("kor", "한국어"),
  THA("tha", "ไทย"),
  VIE("vie", "Tiếng Việt"),

  // Semitic languages
  ARA("ara", "العربية"),
  HEB("heb", "עברית"),

  // Other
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

  @Override
  public String toString() {
    return code;
  }
}
