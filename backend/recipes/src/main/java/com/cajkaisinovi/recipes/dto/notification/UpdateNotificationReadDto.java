package com.cajkaisinovi.recipes.dto.notification;

import jakarta.validation.constraints.NotNull;

public class UpdateNotificationReadDto {

    @NotNull(message = "Read status is required.")
    private Boolean read;

    public UpdateNotificationReadDto() {
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
    }

}
