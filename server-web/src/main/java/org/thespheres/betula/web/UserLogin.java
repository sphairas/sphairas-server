package org.thespheres.betula.web;

import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import org.thespheres.betula.services.web.WebUIConfiguration;
import org.thespheres.betula.web.auth.OAuthConfig;
import org.thespheres.betula.web.auth.PasswordLoginConfig;

@Named("login")
@ViewScoped
public class UserLogin implements Serializable {

//    private static final Logger LOGGER = Logger.getLogger(UserLogin.class.getName());
    private static final long serialVersionUID = 1L;

    @NotNull(message = "")
    private String username;
    @NotNull(message = "")
    private String password;
//    private String originalURL;

    @Inject
    private WebUIConfiguration webConfig;
    @Inject
    private SecurityContext securityContext;
    @Inject
    private FacesContext facesContext;

//    @PostConstruct
//    public void init() {
//        ExternalContext externalContext = facesContext.getExternalContext();
//        String url = (String) externalContext.getRequestMap().get(RequestDispatcher.FORWARD_REQUEST_URI);
//
//        if (url != null) {
//            String originalQuery = (String) externalContext.getRequestMap().get(RequestDispatcher.FORWARD_QUERY_STRING);
//            if (originalQuery != null) {
//                url += "?" + originalQuery;
//            }
//            this.originalURL = url;
//        }
//    }
    @PostConstruct
    public void init() {
        if ("denied".equals(facesContext.getExternalContext().getRequestParameterMap().get("oauthError"))) {
            addErrorMessage("login.oauth.denied");
        }
    }

    public boolean isOauthEnabled() {
        return OAuthConfig.isEnabled();
    }

    public boolean isPasswordLoginEnabled() {
        return PasswordLoginConfig.isConfigured();
    }

    public String getHeaderLabel() {
        return facesContext.getApplication()
                .getResourceBundle(facesContext, "bundle")
                .getString("login.panel.header")
                .replace("{0}", webConfig.getLoginProviderDisplayLabel());
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void doLogin() throws IOException {
//        FacesContext facesContext = FacesContext.getCurrentInstance();
        final ExternalContext externalContext = facesContext.getExternalContext();
        final HttpServletRequest request = (HttpServletRequest) externalContext.getRequest();
        final HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        final UsernamePasswordCredential credential = new UsernamePasswordCredential(username, password);
        final AuthenticationStatus status = securityContext.authenticate(
                request,
                response,
                AuthenticationParameters.withParams().credential(credential)
        );

        final String redirect = externalContext.getRequestContextPath() + "/ui/index.xhtml";

        switch (status) {
            case SUCCESS:
                externalContext.redirect(redirect);
                facesContext.responseComplete();
                break;
            case SEND_FAILURE:
                addErrorMessage("login.iserv.notauthorized");
                password = null;
                break;
            case SEND_CONTINUE:
                // SEND_CONTINUE means the mechanism already wrote its redirect response
                // (LoginToContinue redirected to the saved original URL).
                // Do NOT issue a second redirect – just tell JSF the response is done.
                facesContext.responseComplete();
                break;
                case NOT_DONE:
                    // No authentication was attempted (e.g. unprotected resource) – nothing to do.
                    break;
        }
    }

//    private void redirectAfterLogin(ExternalContext externalContext) {
//        try {
//            String redirectURL = externalContext.getRequestContextPath() + "/ui/main.xhtml";// determineRedirectURL(externalContext);
//            externalContext.redirect(redirectURL);
    ////            FacesContext.getCurrentInstance().responseComplete();
//        } catch (IOException e) {
//            LOGGER.log(Level.SEVERE, "Redirect failed after login", e);
//            addErrorMessage("login.redirect.failed");
//        }
//    }
//
//    private String determineRedirectURL(ExternalContext externalContext) {
//        if (originalURL != null && !originalURL.isEmpty()) {
//            return originalURL;
//        }
//        // Default to main page
//        return externalContext.getRequestContextPath() + "/ui/main.xhtml";
//    }

    private void addErrorMessage(String bundleKey) {
        String message = facesContext.getApplication()
                .getResourceBundle(facesContext, "bundle")
                .getString(bundleKey);
        facesContext.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }

}
