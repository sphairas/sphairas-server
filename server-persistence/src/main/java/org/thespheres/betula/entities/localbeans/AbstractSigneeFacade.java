package org.thespheres.betula.entities.localbeans;

import jakarta.annotation.Resource;
import java.util.List;
import jakarta.ejb.EJBAccessException;
import jakarta.ejb.SessionContext;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.thespheres.betula.document.Signee;
import org.thespheres.betula.entities.SigneeEntity;
import org.thespheres.betula.server.beans.config.ConfiguredModelException;
import org.thespheres.betula.server.beans.clients.ActingSubject;
import org.thespheres.betula.entities.config.MissingEntityException;
import org.thespheres.betula.services.AppPropertyNames;
import org.thespheres.betula.services.LocalProperties;

/**
 *
 * @author boris.heithecker
 */
public class AbstractSigneeFacade {

    @PersistenceContext(unitName = "betula0")
    protected EntityManager em;
    @Resource
    protected SessionContext context;
    @Inject
    private LocalProperties lp;
    @Inject
    protected ActingSubject actingSubject;

    public Signee getSigneePrincipal(final boolean requireSigneeEntity) {
        final Signee signee = currentSignee();
        final SigneeEntity se = em.find(SigneeEntity.class, signee);
        if (se != null) {
            return se.getSignee();
        } else if (requireSigneeEntity) {
            throw new MissingEntityException(signee);
        }
        return signee;
    }

    public SigneeEntity getCurrent() {
        final Signee signee = currentSignee();
        return em.find(SigneeEntity.class, signee);
    }

    private Signee currentSignee() throws ConfiguredModelException, IllegalStateException, EJBAccessException {
        if (!actingSubject.isCallerInRole(context, "signee")) {
            throw new EJBAccessException();
        }
        if (actingSubject.isAsserted()) {
            return actingSubject.getSignee();
        }
        final String prefix = context.getCallerPrincipal().getName();
        String suffix = System.getenv(AppPropertyNames.ENV_SIGNEE_SUFFIX);
        if (suffix == null) {//Legacy case
            suffix = lp.getProperty(AppPropertyNames.LP_DEFAULT_SIGNEE_SUFFIX);
        }
        if (suffix == null) {
            throw new ConfiguredModelException(AppPropertyNames.ENV_SIGNEE_SUFFIX);
        }
        return new Signee(prefix, suffix, true);
    }

    public Signee findSigneeByUsername(final String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String suffix = System.getenv(AppPropertyNames.ENV_SIGNEE_SUFFIX);
        if (suffix == null) {//Legacy case
            suffix = lp.getProperty(AppPropertyNames.LP_DEFAULT_SIGNEE_SUFFIX);
        }
        if (suffix == null) {
            throw new ConfiguredModelException(AppPropertyNames.ENV_SIGNEE_SUFFIX);
        }
        final List<SigneeEntity> l = em.createQuery("SELECT s FROM SigneeEntity s WHERE s.username = :username AND s.suffix = :suffix AND s.alias = true", SigneeEntity.class)
                .setParameter("username", username)
                .setParameter("suffix", suffix)
                .setMaxResults(2)
                .getResultList();
        //Ambiguous mappings must never authenticate anybody.
        return l.size() == 1 ? l.get(0).getSignee() : null;
    }

    public String getSigneeCommonName(final Signee signee) {
        final SigneeEntity se = em.find(SigneeEntity.class, signee);
        return se != null ? se.getCommonName() : null;
    }

    public String[] getSigneeGroups(final Signee signee) {
        final SigneeEntity se = em.find(SigneeEntity.class, signee);
        return se != null ? se.getGroups() : null;
    }
}
