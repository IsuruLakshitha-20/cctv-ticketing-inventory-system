package com.sisolution.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

@Component
public class CookieSettings {
    private final boolean secure;
    private final String sameSite;

    public CookieSettings(@Value("${app.security.cookie-secure}") boolean secure,
                          @Value("${app.security.cookie-same-site}") String sameSite,
                          Environment environment) {
        if (!sameSite.equalsIgnoreCase("Lax") && !sameSite.equalsIgnoreCase("Strict") && !sameSite.equalsIgnoreCase("None"))
            throw new IllegalStateException("COOKIE_SAME_SITE must be Lax, Strict, or None");
        if (sameSite.equalsIgnoreCase("None") && !secure)
            throw new IllegalStateException("COOKIE_SECURE must be true when COOKIE_SAME_SITE=None");
        boolean production = environment.acceptsProfiles(Profiles.of("prod", "production"));
        boolean localOrTest = environment.acceptsProfiles(Profiles.of("local", "test"));
        if (!secure && (production || !localOrTest))
            throw new IllegalStateException("Insecure cookies are allowed only in local or test profiles");
        this.secure = secure;
        this.sameSite = sameSite.equalsIgnoreCase("Lax") ? "Lax"
                : sameSite.equalsIgnoreCase("Strict") ? "Strict" : "None";
    }

    public boolean isSecure() { return secure; }
    public String sameSite() { return sameSite; }
}
