package com.koda.kodaweekly9.supportteam.exception;

public class SupportTeamNotFoundIdException extends RuntimeException {
    public SupportTeamNotFoundIdException(long id) {
        super(id+ " was not found");
    }
}
