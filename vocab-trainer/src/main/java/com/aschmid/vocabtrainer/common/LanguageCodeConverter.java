package com.aschmid.vocabtrainer.common;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA Converter for LanguageCode Enum Converts LanguageCode to its String representation for database storage and vice
 * versa.
 */
@Converter(autoApply = true)
public class LanguageCodeConverter implements AttributeConverter<LanguageCode, String> {

  @Override
  public String convertToDatabaseColumn(LanguageCode languageCode) {
    if (languageCode == null) {
      return null;
    }
    return languageCode.getCode();
  }

  @Override
  public LanguageCode convertToEntityAttribute(String code) {
    if (code == null || code.trim().isEmpty()) {
      return null;
    }
    return LanguageCode.fromCode(code);
  }
}
