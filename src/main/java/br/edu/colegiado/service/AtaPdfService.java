package br.edu.colegiado.service;

import br.edu.colegiado.domain.PautaReuniao;
import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.Reuniao;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Emissão da Ata da reunião em PDF (bônus de qualidade).
 */
@Service
public class AtaPdfService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] gerarAta(Reuniao reuniao) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

        document.add(new Paragraph("ATA DE REUNIÃO DO COLEGIADO", titleFont));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Colegiado: " + (reuniao.getColegiado() != null ? reuniao.getColegiado().getNome() : "-"), normalFont));
        document.add(new Paragraph("Data/Hora: " + (reuniao.getDataHora() != null ? reuniao.getDataHora().format(DATE_TIME_FORMAT) : "-"), normalFont));
        document.add(new Paragraph("Coordenador: " + (reuniao.getCoordenador() != null ? reuniao.getCoordenador().getNome() : "-"), normalFont));
        document.add(new Paragraph("Encerrada em: " + (reuniao.getDataEncerramento() != null ? reuniao.getDataEncerramento().format(DATE_TIME_FORMAT) : "-"), normalFont));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Processos julgados:", boldFont));
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100f);
        table.setWidths(new float[]{1f, 3f, 2f, 2f});
        table.addCell(cell("Ordem", true));
        table.addCell(cell("Assunto / Aluno", true));
        table.addCell(cell("Relator", true));
        table.addCell(cell("Resultado", true));

        var pautaOrdenada = reuniao.getPauta().stream()
                .sorted(Comparator.comparingInt(PautaReuniao::getOrdemPauta))
                .collect(Collectors.toList());
        for (PautaReuniao item : pautaOrdenada) {
            Processo p = item.getProcesso();
            table.addCell(cell(String.valueOf(item.getOrdemPauta() + 1), false));
            String assuntoAluno = (p.getAssunto() != null ? p.getAssunto().getDescricao() : "") + " / " + (p.getAluno() != null ? p.getAluno().getNome() : "");
            table.addCell(cell(assuntoAluno, false));
            table.addCell(cell(p.getRelator() != null ? p.getRelator().getNome() : "-", false));
            String resultado = p.getResultadoFavoravel() != null ? (p.getResultadoFavoravel() ? "Favorável" : "Desfavorável") : "-";
            table.addCell(cell(resultado, false));
        }
        document.add(table);
        document.close();
        return out.toByteArray();
    }

    private static PdfPCell cell(String text, boolean header) {
        PdfPCell cell = new PdfPCell(new Phrase(text, header ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9) : FontFactory.getFont(FontFactory.HELVETICA, 9)));
        if (header) {
            cell.setBackgroundColor(new java.awt.Color(0.9f, 0.9f, 0.9f));
        }
        return cell;
    }
}
