package org.thespheres.betula.server.beans.clients;

import jakarta.ws.rs.ext.ParamConverter;
import org.thespheres.betula.document.DocumentId;
import org.thespheres.betula.document.util.Identities;

public class DocumentIdConverter implements ParamConverter<DocumentId> {

    @Override
    public DocumentId fromString(final String value) {
        try (var ignored = Identities.lenient()) {
            return DocumentId.valueOf(value);
        }
    }

    @Override
    public String toString(final DocumentId value) {
        return value.toString();
    }
}
