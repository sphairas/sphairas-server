package org.thespheres.betula.web.auth;

import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.w3c.dom.Node;

public class LoginConfigTest {

    @Test
    public void oauthRequiresEverySetting() {
        assertTrue(OAuthConfig.isEnabled("https://issuer.example", "client", "secret"));
        assertFalse(OAuthConfig.isEnabled(null, "client", "secret"));
        assertFalse(OAuthConfig.isEnabled("https://issuer.example", " ", "secret"));
        assertFalse(OAuthConfig.isEnabled("https://issuer.example", "client", ""));
    }

    @Test
    public void passwordLoginRequiresIservOrCompleteLdap() {
        Map<String, String> environment = new HashMap<>();
        assertFalse(PasswordLoginConfig.isConfigured(environment::get));
        environment.put("ISERV_IMAP_HOST", " ");
        assertFalse(PasswordLoginConfig.isConfigured(environment::get));
        environment.put("ISERV_IMAP_HOST", "imap.example");
        assertTrue(PasswordLoginConfig.isConfigured(environment::get));

        environment.remove("ISERV_IMAP_HOST");
        environment.put("LDAP_URL", "ldap://example");
        environment.put("LDAP_CALLER_BASE_DN", "dc=example");
        environment.put("LDAP_BIND_USER", "bind-user");
        assertFalse(PasswordLoginConfig.isConfigured(environment::get));
        environment.put("LDAP_PASSWORD", "secret");
        assertTrue(PasswordLoginConfig.isConfigured(environment::get));
        for (String key : new String[]{"LDAP_URL", "LDAP_CALLER_BASE_DN", "LDAP_BIND_USER", "LDAP_PASSWORD"}) {
            String value = environment.put(key, " ");
            assertFalse(PasswordLoginConfig.isConfigured(environment::get));
            environment.put(key, value);
        }
    }

    @Test
    public void loginControlsAreConditionallyRenderedInPanel() throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        var page = factory.newDocumentBuilder().parse("src/main/webapp/login.xhtml");
        var xpath = XPathFactory.newInstance().newXPath();
        Node panel = (Node) xpath.evaluate("//*[@id='loginPanel']", page, XPathConstants.NODE);
        Node passwordControls = (Node) xpath.evaluate(
                ".//*[@rendered='#{login.passwordLoginEnabled}']", panel, XPathConstants.NODE);
        Node submit = (Node) xpath.evaluate(".//*[@id='submit']", passwordControls, XPathConstants.NODE);
        Node oauthControls = (Node) xpath.evaluate(
                ".//*[@rendered='#{login.oauthEnabled}']", panel, XPathConstants.NODE);
        Node oauth = (Node) xpath.evaluate(".//*[@id='oauthLogin']", oauthControls, XPathConstants.NODE);
        assertTrue((submit.compareDocumentPosition(oauth) & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
    }
}
