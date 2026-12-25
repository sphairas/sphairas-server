package org.thespheres.betula.entities.config;

import jakarta.persistence.EntityManager;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.thespheres.betula.document.DocumentId;
import org.thespheres.betula.entities.UnitStringMapDocumentEntity;
import org.thespheres.betula.services.ProviderInfo;
import org.thespheres.betula.services.ws.CommonDocuments;

public class CommonDocumentsInitializerTest {

    @Test
    public void createsUnitStringMapForCommonNames() throws Exception {
        List<Object> persisted = initialize(null);

        assertEquals(1, persisted.size());
        assertTrue(persisted.get(0) instanceof UnitStringMapDocumentEntity);
        assertEquals(documentId(), ((UnitStringMapDocumentEntity) persisted.get(0)).getDocumentId());
    }

    @Test
    public void doesNotRecreateExistingCommonNames() throws Exception {
        List<Object> persisted = initialize(new UnitStringMapDocumentEntity(documentId(), null));

        assertTrue(persisted.isEmpty());
    }

    private List<Object> initialize(UnitStringMapDocumentEntity existing) throws Exception {
        List<Object> persisted = new ArrayList<>();
        EntityManager em = (EntityManager) Proxy.newProxyInstance(
                EntityManager.class.getClassLoader(), new Class<?>[]{EntityManager.class},
                (proxy, method, args) -> {
                    if ("find".equals(method.getName())) {
                        assertEquals(UnitStringMapDocumentEntity.class, args[0]);
                        assertEquals(documentId(), args[1]);
                        return existing;
                    }
                    if ("persist".equals(method.getName())) {
                        persisted.add(args[0]);
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        CommonDocuments documents = new CommonDocuments() {
            @Override
            public ProviderInfo getProviderInfo() {
                throw new UnsupportedOperationException();
            }

            @Override
            public DocumentId forName(String name) {
                return COMMON_NAMES_DOCID.equals(name) ? documentId() : null;
            }
        };
        CommonDocumentsInitializer initializer = new CommonDocumentsInitializer();
        inject(initializer, "em", em);
        inject(initializer, "cd", documents);
        initializer.ensureDocuments();
        return persisted;
    }

    private static DocumentId documentId() {
        return new DocumentId("test", "common-names", DocumentId.Version.LATEST);
    }

    private static void inject(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
