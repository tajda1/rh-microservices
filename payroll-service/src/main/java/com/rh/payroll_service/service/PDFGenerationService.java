package com.rh.payroll_service.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.rh.payroll_service.dto.EmployeeDTO;
import com.rh.payroll_service.model.FichePaie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;

@Service
@Slf4j
public class PDFGenerationService {

    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");

    public byte[] generateFichePaiePDF(FichePaie fiche, EmployeeDTO employee) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Titre
            Paragraph title = new Paragraph("FICHE DE PAIE")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Période
            Paragraph periode = new Paragraph(getMoisLabel(fiche.getMois()) + " " + fiche.getAnnee())
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(periode);

            // Informations employé
            document.add(new Paragraph("Informations Employé").setBold().setFontSize(12));
            Table employeeTable = new Table(2);
            employeeTable.setWidth(UnitValue.createPercentValue(100));
            employeeTable.addCell(createCell("Nom complet:", true));
            employeeTable.addCell(createCell(employee.getFirstName() + " " + employee.getLastName(), false));
            employeeTable.addCell(createCell("Email:", true));
            employeeTable.addCell(createCell(employee.getEmail(), false));
            document.add(employeeTable);
            document.add(new Paragraph("\n"));

            // Détails de la paie
            document.add(new Paragraph("Détails de la Paie").setBold().setFontSize(12));
            Table paieTable = new Table(2);
            paieTable.setWidth(UnitValue.createPercentValue(100));

            // Salaires
            paieTable.addCell(createCell("Salaire de base", true));
            paieTable.addCell(createCell(formatCurrency(fiche.getSalaireBase()), false));
            paieTable.addCell(createCell("Primes", true));
            paieTable.addCell(createCell(formatCurrency(fiche.getPrimes()), false));
            paieTable.addCell(createCell("Déductions", true));
            paieTable.addCell(createCell("-" + formatCurrency(fiche.getDeductions()), false));
            
            // Salaire brut
            Cell brutLabel = createCell("SALAIRE BRUT", true);
            brutLabel.setBackgroundColor(ColorConstants.LIGHT_GRAY);
            Cell brutValue = createCell(formatCurrency(fiche.getSalaireBrut()), false);
            brutValue.setBackgroundColor(ColorConstants.LIGHT_GRAY);
            paieTable.addCell(brutLabel);
            paieTable.addCell(brutValue);

            // Cotisations
            paieTable.addCell(createCell("Cotisation CNSS", true));
            paieTable.addCell(createCell("-" + formatCurrency(fiche.getCotisationCNSS()), false));
            paieTable.addCell(createCell("Cotisation AMO", true));
            paieTable.addCell(createCell("-" + formatCurrency(fiche.getCotisationAMO()), false));
            paieTable.addCell(createCell("Impôt sur le revenu", true));
            paieTable.addCell(createCell("-" + formatCurrency(fiche.getImpotRevenu()), false));

            // Salaire net
            Cell netLabel = createCell("SALAIRE NET À PAYER", true);
            netLabel.setBackgroundColor(ColorConstants.GREEN).setBold();
            Cell netValue = createCell(formatCurrency(fiche.getSalaireNet()) + " MAD", false);
            netValue.setBackgroundColor(ColorConstants.GREEN).setBold();
            paieTable.addCell(netLabel);
            paieTable.addCell(netValue);

            document.add(paieTable);

            // Footer
            document.add(new Paragraph("\n\nCe document est généré automatiquement.")
                    .setFontSize(8)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setItalic());

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF", e);
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    private Cell createCell(String content, boolean isHeader) {
        Cell cell = new Cell().add(new Paragraph(content));
        if (isHeader) {
            cell.setBold();
        }
        return cell;
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        return amount != null ? CURRENCY_FORMAT.format(amount) : "0.00";
    }

    private String getMoisLabel(Integer mois) {
        String[] moisLabels = {"", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return mois != null && mois > 0 && mois <= 12 ? moisLabels[mois] : "";
    }
}
