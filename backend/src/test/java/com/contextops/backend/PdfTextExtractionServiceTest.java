
package com.contextops.backend.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfTextExtractionServiceTest {

    @TempDir
    Path tempDir;

    private final PdfTextExtractionService service =
            new PdfTextExtractionService();

    @Test
    void shouldExtractTextFromPdf() throws Exception {

        Path pdfPath = tempDir.resolve("test.pdf");

        // Create a sample PDF containing text
        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {

                content.beginText();
                content.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                content.newLineAtOffset(50, 700);
                content.showText("ContextOps PDF extraction test");
                content.endText();
            }

            document.save(pdfPath.toFile());
        }

        // Extract text using our service
        String extractedText = service.extractText(pdfPath);

        // Verify the extracted text
        assertTrue(
                extractedText.contains("ContextOps PDF extraction test")
        );
    }
}
