package com.babel.employee.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Validated
@ConstructorBinding
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(@Valid @NotNull Credentials user,
                                 @Valid @NotNull Credentials admin) {

    public record Credentials(@NotBlank String username,
                              @NotBlank String password) {

        @Override
        public String toString() {
            return "Credentials[username=" + username + ", password=****]";
        }
    }
}
