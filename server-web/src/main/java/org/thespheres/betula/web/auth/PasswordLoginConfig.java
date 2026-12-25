package org.thespheres.betula.web.auth;

import java.util.function.Function;

public final class PasswordLoginConfig {

    private PasswordLoginConfig() {
    }

    public static boolean isConfigured() {
        return isConfigured(System::getenv);
    }

    static boolean isConfigured(Function<String, String> environment) {
        return hasText(environment.apply("ISERV_IMAP_HOST")) || isLdapConfigured(environment);
    }

    static boolean isLdapConfigured() {
        return isLdapConfigured(System::getenv);
    }

    static boolean isLdapConfigured(Function<String, String> environment) {
        return hasText(environment.apply("LDAP_URL"))
                && hasText(environment.apply("LDAP_CALLER_BASE_DN"))
                && hasText(environment.apply("LDAP_BIND_USER"))
                && hasText(environment.apply("LDAP_PASSWORD"));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
