package com.koda.kodaweekly9.supportteam.exception;

public class SupportTeamNotFoundCodeException extends RuntimeException {
    public SupportTeamNotFoundCodeException(String code) {
        super(code + " was not found");
    }
}
