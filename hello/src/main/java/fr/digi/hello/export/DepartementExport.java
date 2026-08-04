package fr.digi.hello.export;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import fr.digi.hello.services.GetDepartementService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Component
public class DepartementExport {

    public final GetDepartementService getDepartementService;

    public DepartementExport(GetDepartementService getDepartementService){
        this.getDepartementService = getDepartementService;
    }

    public void exportDepartementPdf(@PathVariable String code, HttpServletResponse response) throws Exception {
        Departement departement = getDepartementService.findByCode(code)
                .orElseThrow(() -> new FunctionalException("departement.notfound"));

        List<Ville> villes = departement.getVilles(); // ou charger via service si relation bidirectionnelle instanciée

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=departement_" + code + ".pdf");

        PdfWriter writer = new PdfWriter(response.getOutputStream());
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);
        PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        document.add(new Paragraph("Détails du département")
                .setBold().setFontSize(16).setMarginBottom(10));

        document.add(new Paragraph("Code : " + departement.getCode()));
        document.add(new Paragraph("Nom : " + departement.getNom()).setMarginBottom(15));

        Table table = new Table(new float[]{4, 2});
        table.addHeaderCell(new Cell()
                .add(new Paragraph("Nom de la ville").setFont(fontBold))
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell()
                .add(new Paragraph("Population").setFont(fontBold))
                .setTextAlignment(TextAlignment.CENTER));

        for (Ville ville : villes) {
            table.addCell(new Cell().add(new Paragraph(ville.getNom())));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(ville.getNbHabitants()))));
        }


        document.add(table);

        document.close();
        response.flushBuffer();
    }
}
