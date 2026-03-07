package com.globaldocs;

// ============================================================
//  GlobalDocs Solutions — Patrón Factory Method
//  Framework: Vaadin 24  |  Java 21
//  UN SOLO ARCHIVO: MainView.java
// ============================================================

// ── Vaadin / Spring ──────────────────────────────────────────
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// ╔══════════════════════════════════════════════════════════════╗
// ║  ENUMS                                                       ║
// ╚══════════════════════════════════════════════════════════════╝
enum DocumentType {
    FACTURA_ELECTRONICA("Factura Electrónica", "📄"),
    CONTRATO_LEGAL("Contrato Legal", "📋"),
    REPORTE_FINANCIERO("Reporte Financiero", "📊"),
    CERTIFICADO_DIGITAL("Certificado Digital", "🏅"),
    DECLARACION_TRIBUTARIA("Declaración Tributaria", "🏛️");

    public final String label;
    public final String icon;

    DocumentType(String label, String icon) {
        this.label = label;
        this.icon  = icon;
    }

    @Override public String toString() { return icon + " " + label; }
}

enum DocumentFormat {
    PDF, DOC, DOCX, MD, CSV, TXT, XLSX, XML;

    public static DocumentFormat fromString(String ext) {
        try {
            return DocumentFormat.valueOf(ext.toUpperCase().replace(".", "").trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Formato no soportado: " + ext);
        }
    }
}

enum Country {
    COLOMBIA("Colombia", "🇨🇴", "#FCD116"),
    MEXICO("México",    "🇲🇽", "#006847"),
    ARGENTINA("Argentina","🇦🇷","#74ACDF"),
    CHILE("Chile",      "🇨🇱", "#D52B1E");

    public final String label;
    public final String flag;
    public final String color;

    Country(String label, String flag, String color) {
        this.label = label;
        this.flag  = flag;
        this.color = color;
    }

    @Override public String toString() { return flag + " " + label; }
}

// ╔══════════════════════════════════════════════════════════════╗
// ║  MODEL — ProcessingResult                                    ║
// ╚══════════════════════════════════════════════════════════════╝
class ProcessingResult {
    private final boolean success;
    private final String  message;
    private final String  documentId;
    private final String  timestamp;

    public ProcessingResult(boolean success, String message, String documentId) {
        this.success    = success;
        this.message    = message;
        this.documentId = documentId;
        this.timestamp  = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public boolean isSuccess()    { return success; }
    public String  getMessage()   { return message; }
    public String  getDocumentId(){ return documentId; }
    public String  getTimestamp() { return timestamp; }
    public String  getStatus()    { return success ? "✅ OK" : "❌ Error"; }
}

// ╔══════════════════════════════════════════════════════════════╗
// ║  PRODUCT — Document (abstract)                               ║
// ╚══════════════════════════════════════════════════════════════╝
abstract class Document {
    protected final String         id;
    protected final DocumentType   type;
    protected final DocumentFormat format;
    protected final String         country;

    protected Document(String id, DocumentType type,
                     DocumentFormat format, String country) {
        this.id      = id;
        this.type    = type;
        this.format  = format;
        this.country = country;
    }

    public abstract ProcessingResult validate();
    public abstract ProcessingResult process();

    public String getId()     { return id; }
    public DocumentType   getType()   { return type; }
    public DocumentFormat getFormat() { return format; }
    public String getCountry()        { return country; }

    protected ProcessingResult ok(String msg)  {
        return new ProcessingResult(true,  msg, id);
    }
    protected ProcessingResult err(String msg) {
        return new ProcessingResult(false, msg, id);
    }
}

// ── Concrete Products ────────────────────────────────────────
class FacturaElectronica extends Document {
    FacturaElectronica(String id, DocumentFormat fmt, String country) {
        super(id, DocumentType.FACTURA_ELECTRONICA, fmt, country);
    }
    @Override public ProcessingResult validate() {
        boolean v = EnumSet.of(DocumentFormat.PDF, DocumentFormat.XML,
                DocumentFormat.TXT).contains(format);
        return v ? ok("Factura válida — régimen " + country)
                : err("Formato " + format + " no permitido para facturas en " + country);
    }
    @Override public ProcessingResult process() {
        ProcessingResult v = validate();
        return v.isSuccess() ? ok("Factura Electrónica procesada y enviada a DIAN/SAT/AFIP/SII") : v;
    }
}

class ContratoLegal extends Document {
    ContratoLegal(String id, DocumentFormat fmt, String country) {
        super(id, DocumentType.CONTRATO_LEGAL, fmt, country);
    }
    @Override public ProcessingResult validate() {
        boolean v = EnumSet.of(DocumentFormat.PDF, DocumentFormat.DOCX,
                DocumentFormat.DOC).contains(format);
        return v ? ok("Contrato válido") : err("Contratos requieren PDF/DOCX/DOC");
    }
    @Override public ProcessingResult process() {
        ProcessingResult v = validate();
        return v.isSuccess() ? ok("Contrato Legal firmado digitalmente — " + country) : v;
    }
}

class ReporteFinanciero extends Document {
    ReporteFinanciero(String id, DocumentFormat fmt, String country) {
        super(id, DocumentType.REPORTE_FINANCIERO, fmt, country);
    }
    @Override public ProcessingResult validate() {
        boolean v = EnumSet.of(DocumentFormat.XLSX, DocumentFormat.CSV).contains(format);
        return v ? ok("Reporte válido") : err("Reportes requieren XLSX o CSV");
    }
    @Override public ProcessingResult process() {
        ProcessingResult v = validate();
        return v.isSuccess() ? ok("Reporte Financiero consolidado para " + country) : v;
    }
}

class CertificadoDigital extends Document {
    CertificadoDigital(String id, DocumentFormat fmt, String country) {
        super(id, DocumentType.CERTIFICADO_DIGITAL, fmt, country);
    }
    @Override public ProcessingResult validate() {
        boolean v = format == DocumentFormat.PDF;
        return v ? ok("Certificado válido") : err("Certificados requieren formato PDF");
    }
    @Override public ProcessingResult process() {
        ProcessingResult v = validate();
        return v.isSuccess() ? ok("Certificado Digital emitido y sellado — " + country) : v;
    }
}

class DeclaracionTributaria extends Document {
    DeclaracionTributaria(String id, DocumentFormat fmt, String country) {
        super(id, DocumentType.DECLARACION_TRIBUTARIA, fmt, country);
    }
    @Override public ProcessingResult validate() {
        boolean v = EnumSet.of(DocumentFormat.PDF, DocumentFormat.XML,
                DocumentFormat.TXT).contains(format);
        return v ? ok("Declaración válida") : err("Declaraciones requieren PDF/XML/TXT");
    }
    @Override public ProcessingResult process() {
        ProcessingResult v = validate();
        return v.isSuccess() ? ok("Declaración Tributaria radicada — " + country) : v;
    }
}

// ╔══════════════════════════════════════════════════════════════╗
// ║  FACTORY METHOD — Abstract Creator                           ║
// ╚══════════════════════════════════════════════════════════════╝
abstract class DocumentFactory {

    /** ← FACTORY METHOD */
    public abstract Document createDocument(String id,
                                          DocumentType type,
                                          DocumentFormat format);

    public Document getDocument(String id, DocumentType type, String formatExt) {
        DocumentFormat fmt = DocumentFormat.fromString(formatExt);
        return createDocument(id, type, fmt);
    }

    public abstract String getCountry();
}

// ── Concrete Creators ────────────────────────────────────────
class ColombiaDocumentFactory extends DocumentFactory {
    @Override public String getCountry() { return "Colombia"; }
    @Override public Document createDocument(String id, DocumentType t, DocumentFormat f) {
        return switch (t) {
            case FACTURA_ELECTRONICA    -> new FacturaElectronica(id, f, "Colombia");
            case CONTRATO_LEGAL         -> new ContratoLegal(id, f, "Colombia");
            case REPORTE_FINANCIERO     -> new ReporteFinanciero(id, f, "Colombia");
            case CERTIFICADO_DIGITAL    -> new CertificadoDigital(id, f, "Colombia");
            case DECLARACION_TRIBUTARIA -> new DeclaracionTributaria(id, f, "Colombia");
        };
    }
}

class MexicoDocumentFactory extends DocumentFactory {
    @Override public String getCountry() { return "México"; }
    @Override public Document createDocument(String id, DocumentType t, DocumentFormat f) {
        return switch (t) {
            case FACTURA_ELECTRONICA    -> new FacturaElectronica(id, f, "México");
            case CONTRATO_LEGAL         -> new ContratoLegal(id, f, "México");
            case REPORTE_FINANCIERO     -> new ReporteFinanciero(id, f, "México");
            case CERTIFICADO_DIGITAL    -> new CertificadoDigital(id, f, "México");
            case DECLARACION_TRIBUTARIA -> new DeclaracionTributaria(id, f, "México");
        };
    }
}

class ArgentinaDocumentFactory extends DocumentFactory {
    @Override public String getCountry() { return "Argentina"; }
    @Override public Document createDocument(String id, DocumentType t, DocumentFormat f) {
        return switch (t) {
            case FACTURA_ELECTRONICA    -> new FacturaElectronica(id, f, "Argentina");
            case CONTRATO_LEGAL         -> new ContratoLegal(id, f, "Argentina");
            case REPORTE_FINANCIERO     -> new ReporteFinanciero(id, f, "Argentina");
            case CERTIFICADO_DIGITAL    -> new CertificadoDigital(id, f, "Argentina");
            case DECLARACION_TRIBUTARIA -> new DeclaracionTributaria(id, f, "Argentina");
        };
    }
}

class ChileDocumentFactory extends DocumentFactory {
    @Override public String getCountry() { return "Chile"; }
    @Override public Document createDocument(String id, DocumentType t, DocumentFormat f) {
        return switch (t) {
            case FACTURA_ELECTRONICA    -> new FacturaElectronica(id, f, "Chile");
            case CONTRATO_LEGAL         -> new ContratoLegal(id, f, "Chile");
            case REPORTE_FINANCIERO     -> new ReporteFinanciero(id, f, "Chile");
            case CERTIFICADO_DIGITAL    -> new CertificadoDigital(id, f, "Chile");
            case DECLARACION_TRIBUTARIA -> new DeclaracionTributaria(id, f, "Chile");
        };
    }
}

// ╔══════════════════════════════════════════════════════════════╗
// ║  PROCESSORS                                                  ║
// ╚══════════════════════════════════════════════════════════════╝
class DocumentProcessor {
    public ProcessingResult process(Document doc) {
        try {
            return doc.process();
        } catch (Exception e) {
            return new ProcessingResult(false, "Error inesperado: " + e.getMessage(), doc.getId());
        }
    }
}

class BatchProcessor {
    private final DocumentProcessor processor = new DocumentProcessor();

    public List<ProcessingResult> processBatch(List<Document> docs) {
        return docs.stream().map(processor::process).collect(Collectors.toList());
    }
}

// ╔══════════════════════════════════════════════════════════════╗
// ║  VAADIN VIEW — UI principal                                  ║
// ╚══════════════════════════════════════════════════════════════╝
@Route("")
@PageTitle("GlobalDocs Solutions")
public class MainView extends VerticalLayout {

    // ── State ────────────────────────────────────────────────
    private final List<Document>         queue   = new ArrayList<>();
    private final List<ProcessingResult> results = new ArrayList<>();
    private final BatchProcessor         batch   = new BatchProcessor();
    private final Map<String, DocumentFactory> factories = Map.of(
            "Colombia",  new ColombiaDocumentFactory(),
            "México",    new MexicoDocumentFactory(),
            "Argentina", new ArgentinaDocumentFactory(),
            "Chile",     new ChileDocumentFactory()
    );
    private int docCounter = 1;

    // ── UI components ────────────────────────────────────────
    private final Grid<Document>         queueGrid   = new Grid<>(Document.class, false);
    private final Grid<ProcessingResult> resultsGrid = new Grid<>(ProcessingResult.class, false);
    private final Span                   queueBadge  = new Span("0");
    private final Span                   okBadge     = new Span("0");
    private final Span                   errBadge    = new Span("0");
    private final ProgressBar            progressBar = new ProgressBar();

    // ── Form fields ──────────────────────────────────────────
    private final Select<Country>      countrySelect = new Select<>();
    private final Select<DocumentType> typeSelect    = new Select<>();
    private final ComboBox<String>     formatCombo   = new ComboBox<>("Formato");
    private final TextField            idField       = new TextField("ID Documento");

    // ────────────────────────────────────────────────────────
    public MainView() {
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle()
                .set("background", "linear-gradient(135deg,#0f0c29,#302b63,#24243e)")
                .set("min-height", "100vh")
                .set("font-family", "'Segoe UI', system-ui, sans-serif");

        add(buildHeader(), buildKpiBar(), buildMainContent());
    }

    // ── Header ───────────────────────────────────────────────
    private Component buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setPadding(true);
        header.getStyle()
                .set("background", "rgba(255,255,255,0.05)")
                .set("backdrop-filter", "blur(12px)")
                .set("border-bottom", "1px solid rgba(255,255,255,0.1)")
                .set("padding", "16px 32px");

        Div logo = new Div();
        logo.getStyle()
                .set("font-size", "22px")
                .set("font-weight", "700")
                .set("color", "#fff")
                .set("letter-spacing", "-0.5px");
        logo.add(new Span("🌐 "), new Span("GlobalDocs "),
                styledSpan("Solutions", "#60a5fa"));

        Span subtitle = new Span("Sistema de Procesamiento · Patrón Factory Method");
        subtitle.getStyle()
                .set("color", "rgba(255,255,255,0.45)")
                .set("font-size", "12px")
                .set("margin-left", "auto");

        header.add(logo, subtitle);
        return header;
    }

    // ── KPI Bar ──────────────────────────────────────────────
    private Component buildKpiBar() {
        HorizontalLayout bar = new HorizontalLayout();
        bar.setWidthFull();
        bar.setSpacing(false);
        bar.getStyle().set("padding", "16px 32px").set("gap", "16px");

        bar.add(
                kpiCard("📥 En Cola",     queueBadge, "#3b82f6"),
                kpiCard("✅ Exitosos",    okBadge,    "#22c55e"),
                kpiCard("❌ Con Error",   errBadge,   "#ef4444")
        );
        return bar;
    }

    private Component kpiCard(String title, Span badge, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setSpacing(false);
        card.setPadding(true);
        card.setWidth("160px");
        card.getStyle()
                .set("background", "rgba(255,255,255,0.06)")
                .set("border-radius", "12px")
                .set("border", "1px solid rgba(255,255,255,0.1)")
                .set("cursor", "default");

        badge.getStyle()
                .set("font-size", "28px")
                .set("font-weight", "800")
                .set("color", color);

        Span label = new Span(title);
        label.getStyle()
                .set("font-size", "11px")
                .set("color", "rgba(255,255,255,0.5)")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.5px");

        card.add(badge, label);
        return card;
    }

    // ── Main Content ─────────────────────────────────────────
    private Component buildMainContent() {
        HorizontalLayout main = new HorizontalLayout();
        main.setSizeFull();
        main.setPadding(false);
        main.setSpacing(false);
        main.getStyle().set("padding", "0 32px 32px").set("gap", "24px").set("overflow","auto");

        main.add(buildFormPanel(), buildRightPanel());
        return main;
    }

    // ── Form Panel ───────────────────────────────────────────
    private Component buildFormPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setWidth("360px");
        panel.setSpacing(true);
        panel.setPadding(true);
        panel.getStyle()
                .set("background", "rgba(255,255,255,0.06)")
                .set("border-radius", "16px")
                .set("border", "1px solid rgba(255,255,255,0.1)")
                .set("flex-shrink", "0")
                .set("align-self", "flex-start");

        H3 title = new H3("➕ Nuevo Documento");
        title.getStyle().set("color", "#fff").set("margin", "0 0 8px");

        // Country
        countrySelect.setLabel("País");
        countrySelect.setItems(Country.values());
        countrySelect.setItemLabelGenerator(c -> c.flag + " " + c.label);
        countrySelect.setWidthFull();
        styleField(countrySelect);

        // Type
        typeSelect.setLabel("Tipo de Documento");
        typeSelect.setItems(DocumentType.values());
        typeSelect.setItemLabelGenerator(t -> t.icon + " " + t.label);
        typeSelect.setWidthFull();
        styleField(typeSelect);

        // Format
        formatCombo.setItems("PDF","DOCX","DOC","XLSX","CSV","TXT","XML","MD");
        formatCombo.setWidthFull();
        styleField(formatCombo);

        // ID
        idField.setWidthFull();
        idField.setPlaceholder("Auto-generado si vacío");
        styleField(idField);

        // Buttons
        Button addBtn = new Button("Agregar a Cola", new Icon(VaadinIcon.PLUS));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.setWidthFull();
        addBtn.getStyle()
                .set("background", "linear-gradient(135deg,#3b82f6,#6366f1)")
                .set("border", "none")
                .set("height", "44px")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("cursor", "pointer");
        addBtn.addClickListener(e -> addToQueue());

        Button processBtn = new Button("⚡ Procesar Todo", new Icon(VaadinIcon.PLAY));
        processBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        processBtn.setWidthFull();
        processBtn.getStyle()
                .set("height", "44px")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("cursor", "pointer");
        processBtn.addClickListener(e -> processBatch());

        Button clearBtn = new Button("🗑️ Limpiar Todo");
        clearBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        clearBtn.setWidthFull();
        clearBtn.addClickListener(e -> clearAll());

        // Demo batch button
        Button demoBtn = new Button("🎯 Cargar Demo");
        demoBtn.setWidthFull();
        demoBtn.getStyle()
                .set("background", "rgba(251,191,36,0.15)")
                .set("color", "#fbbf24")
                .set("border", "1px solid rgba(251,191,36,0.3)")
                .set("height","40px")
                .set("border-radius","10px")
                .set("font-weight","600")
                .set("cursor","pointer");
        demoBtn.addClickListener(e -> loadDemo());

        Hr sep = new Hr();
        sep.getStyle().set("border-color","rgba(255,255,255,0.1)").set("margin","8px 0");

        panel.add(title, countrySelect, typeSelect, formatCombo, idField,
                addBtn, sep, processBtn, clearBtn, demoBtn);
        return panel;
    }

    // ── Right Panel ──────────────────────────────────────────
    private Component buildRightPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setSizeFull();
        panel.setSpacing(true);
        panel.setPadding(false);
        panel.getStyle().set("min-width","0");

        panel.add(buildQueueSection(), buildResultsSection());
        return panel;
    }

    private Component buildQueueSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(false);
        section.setPadding(true);
        section.getStyle()
                .set("background", "rgba(255,255,255,0.06)")
                .set("border-radius", "16px")
                .set("border", "1px solid rgba(255,255,255,0.1)");

        H4 title = new H4("📥 Cola de Procesamiento");
        title.getStyle().set("color","#fff").set("margin","0 0 12px");

        queueGrid.addColumn(Document::getId)         .setHeader("ID")       .setWidth("120px");
        queueGrid.addColumn(d -> d.getType().label)  .setHeader("Tipo")     .setAutoWidth(true);
        queueGrid.addColumn(d -> d.getFormat().name()).setHeader("Formato")  .setWidth("90px");
        queueGrid.addColumn(Document::getCountry)    .setHeader("País")     .setWidth("110px");
        queueGrid.setHeight("200px");
        styleGrid(queueGrid);

        section.add(title, queueGrid);
        return section;
    }

    private Component buildResultsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSizeFull();
        section.setSpacing(false);
        section.setPadding(true);
        section.getStyle()
                .set("background", "rgba(255,255,255,0.06)")
                .set("border-radius", "16px")
                .set("border", "1px solid rgba(255,255,255,0.1)");

        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setWidthFull();

        H4 title = new H4("📊 Resultados de Procesamiento");
        title.getStyle().set("color","#fff").set("margin","0");

        progressBar.setWidthFull();
        progressBar.setVisible(false);
        progressBar.getStyle().set("margin","8px 0 0");

        header.add(title);
        header.setFlexGrow(1, title);

        resultsGrid.addColumn(ProcessingResult::getDocumentId).setHeader("ID")       .setWidth("120px");
        resultsGrid.addColumn(ProcessingResult::getStatus)    .setHeader("Estado")   .setWidth("90px");
        resultsGrid.addColumn(ProcessingResult::getMessage)   .setHeader("Mensaje")  .setAutoWidth(true);
        resultsGrid.addColumn(ProcessingResult::getTimestamp) .setHeader("Hora")     .setWidth("90px");
        resultsGrid.setSizeFull();
        styleGrid(resultsGrid);

        section.add(header, progressBar, resultsGrid);
        return section;
    }

    // ── Actions ──────────────────────────────────────────────
    private void addToQueue() {
        Country      country = countrySelect.getValue();
        DocumentType type    = typeSelect.getValue();
        String       fmt     = formatCombo.getValue();

        if (country == null || type == null || fmt == null || fmt.isBlank()) {
            notify("⚠️ Completa País, Tipo y Formato", NotificationVariant.LUMO_WARNING);
            return;
        }

        String id = idField.isEmpty() || idField.getValue().isBlank()
                ? country.name().substring(0,3) + "-" + String.format("%03d", docCounter++)
                : idField.getValue().trim();

        try {
            DocumentFactory factory = factories.get(country.label);
            Document doc = factory.getDocument(id, type, fmt);
            queue.add(doc);
            queueGrid.setItems(queue);
            queueBadge.setText(String.valueOf(queue.size()));
            idField.clear();
            notify("✅ Documento " + id + " agregado a la cola", NotificationVariant.LUMO_SUCCESS);
        } catch (IllegalArgumentException ex) {
            notify("❌ " + ex.getMessage(), NotificationVariant.LUMO_ERROR);
        }
    }

    private void processBatch() {
        if (queue.isEmpty()) {
            notify("⚠️ La cola está vacía", NotificationVariant.LUMO_WARNING);
            return;
        }

        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);

        List<ProcessingResult> newResults = batch.processBatch(new ArrayList<>(queue));
        results.addAll(newResults);
        queue.clear();

        queueGrid.setItems(queue);
        resultsGrid.setItems(results);

        long ok  = results.stream().filter(ProcessingResult::isSuccess).count();
        long err = results.size() - ok;

        queueBadge.setText("0");
        okBadge .setText(String.valueOf(ok));
        errBadge.setText(String.valueOf(err));

        progressBar.setIndeterminate(false);
        progressBar.setValue(ok / (double) results.size());

        notify("⚡ Procesados " + newResults.size() + " documentos — "
                + ok + " OK / " + err + " errores",
                err > 0 ? NotificationVariant.LUMO_WARNING : NotificationVariant.LUMO_SUCCESS);
    }

    private void clearAll() {
        queue.clear();
        results.clear();
        queueGrid.setItems(queue);
        resultsGrid.setItems(results);
        queueBadge.setText("0");
        okBadge   .setText("0");
        errBadge  .setText("0");
        progressBar.setVisible(false);
        notify("🗑️ Datos limpiados", NotificationVariant.LUMO_CONTRAST);
    }

    private void loadDemo() {
        Object[][] demo = {
                {Country.COLOMBIA,  DocumentType.FACTURA_ELECTRONICA,    "PDF"},
                {Country.COLOMBIA,  DocumentType.DECLARACION_TRIBUTARIA,  "XML"},
                {Country.MEXICO,    DocumentType.FACTURA_ELECTRONICA,    "XML"},
                {Country.MEXICO,    DocumentType.CONTRATO_LEGAL,         "DOCX"},
                {Country.ARGENTINA, DocumentType.REPORTE_FINANCIERO,     "XLSX"},
                {Country.ARGENTINA, DocumentType.CERTIFICADO_DIGITAL,    "PDF"},
                {Country.CHILE,     DocumentType.FACTURA_ELECTRONICA,    "PDF"},
                {Country.CHILE,     DocumentType.CONTRATO_LEGAL,         "CSV"},   // ← error intencional
        };

        for (Object[] row : demo) {
            Country      c   = (Country) row[0];
            DocumentType t   = (DocumentType) row[1];
            String       fmt = (String) row[2];
            String       id  = c.name().substring(0,3) + "-" + String.format("%03d", docCounter++);
            try {
                Document doc = factories.get(c.label).getDocument(id, t, fmt);
                queue.add(doc);
            } catch (Exception ignored) {}
        }

        queueGrid.setItems(queue);
        queueBadge.setText(String.valueOf(queue.size()));
        notify("🎯 Demo cargado — " + queue.size() + " documentos listos",
                NotificationVariant.LUMO_SUCCESS);
    }

    // ── Helpers ──────────────────────────────────────────────
    private void notify(String msg, NotificationVariant variant) {
        Notification n = Notification.show(msg, 3000, Notification.Position.BOTTOM_END);
        n.addThemeVariants(variant);
    }

    private Span styledSpan(String text, String color) {
        Span s = new Span(text);
        s.getStyle().set("color", color);
        return s;
    }

    private void styleField(com.vaadin.flow.component.Component c) {
        c.getElement().getStyle()
                .set("--vaadin-input-field-background", "rgba(255,255,255,0.08)")
                .set("--vaadin-input-field-border-color", "rgba(255,255,255,0.15)")
                .set("color", "#fff");
    }

    private <T> void styleGrid(Grid<T> grid) {
        grid.getStyle()
                .set("--lumo-base-color",       "transparent")
                .set("--lumo-tint-5pct",        "rgba(255,255,255,0.04)")
                .set("--lumo-primary-color",    "#3b82f6")
                .set("background",              "rgba(255,255,255,0.03)")
                .set("border-radius",           "10px")
                .set("border",                  "1px solid rgba(255,255,255,0.08)");
        grid.setAllRowsVisible(false);
    }
}
