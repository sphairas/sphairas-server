package org.thespheres.betula.web.auth;

/**
 * OAuth2 login requires the provider URI, client ID and client secret.
 */
public final class OAuthConfig {

    private OAuthConfig() {
    }

    public static boolean isEnabled() {
        return isEnabled(System.getenv("OAUTH_PROVIDER_URI"),
                System.getenv("OAUTH_CLIENT_ID"), System.getenv("OAUTH_CLIENT_SECRET"));
    }

    static boolean isEnabled(String uri, String clientId, String clientSecret) {
        return hasText(uri) && hasText(clientId) && hasText(clientSecret);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
