package org.gh7035.ieumson.domain.auth.controller.dto;

import jakarta.validation.constraints.NotNull;

public record DeleteAccountRequest(

        @NotNull
        String password
        )
{ }
