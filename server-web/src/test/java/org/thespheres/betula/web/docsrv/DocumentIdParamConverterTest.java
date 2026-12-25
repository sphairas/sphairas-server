package org.thespheres.betula.web.docsrv;

import java.lang.annotation.Annotation;
import jakarta.ws.rs.ext.ParamConverter;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.thespheres.betula.document.DocumentId;
import org.thespheres.betula.server.beans.clients.InternalParamConverterProvider;

public class DocumentIdParamConverterTest {

    @Test
    public void convertsLegacyAndValidDocumentIds() {
        final ParamConverter<DocumentId> converter = new InternalParamConverterProvider()
                .getConverter(DocumentId.class, DocumentId.class, new Annotation[0]);
        assertNotNull(converter);

        final String legacy = "legacy id/1@school";
        assertEquals(legacy, converter.toString(converter.fromString(legacy)));
        final String valid = "document/latest@school";
        assertEquals(valid, converter.toString(converter.fromString(valid)));
        assertThrows(IllegalArgumentException.class, () -> DocumentId.valueOf(legacy));
    }

    @Test
    public void restoresStrictParsingAfterConversionFailure() {
        final ParamConverter<DocumentId> converter = new InternalParamConverterProvider()
                .getConverter(DocumentId.class, DocumentId.class, new Annotation[0]);
        assertThrows(IllegalArgumentException.class, () -> converter.fromString("legacy id/1"));
        assertThrows(IllegalArgumentException.class, () -> DocumentId.valueOf("legacy id/1@school"));
    }
}
