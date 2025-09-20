package com.aschmid.vocabtrainer.exceptionHandler;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

public enum BusinessErrorCodes {

  NO_CODE(0, NOT_IMPLEMENTED, "No code"),
  ACCOUNT_LOCKED(302, FORBIDDEN, "Account locked"),
  INCORRECT_PASSWORD(300, BAD_REQUEST, "Incorrect password"),
  PASSWORD_DOES_NOT_MATCH(301, BAD_REQUEST, "Password does not match"),
  ACCOUNT_DISABLED(303, FORBIDDEN, "Account is disabled"),
  BAD_CREDENTIALS(304, FORBIDDEN, "Login or password is incorrect"),
  ;

  @Getter
  private final int code;
  @Getter
  private final String description;
  @Getter
  private final HttpStatus httpStatus;

  BusinessErrorCodes(int code, HttpStatus httpStatus, String description) {
    this.code = code;
    this.httpStatus = httpStatus;
    this.description = description;
  }
}
