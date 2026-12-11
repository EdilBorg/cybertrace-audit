# CyberTrace — Auditoria Técnica: Sistema de Relatórios e Localização para Português

## 1. Arquitetura do Sistema de Relatórios

### 1.1 Extensão Principal: `ExtensionReports`
**Caminho:** `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ExtensionReports.java:76`

```java
public class ExtensionReports extends ExtensionAdaptor {
    // Template Engine: Thymeleaf
    // PDF Renderer: Flying Saucer (iText)
    // Templates: Baseados em arquivos YAML + Thymeleaf (.html/.xml/.md)
}
```

### 1.2 Componentes Principais

| Componente | Arquivo | Responsabilidade |
|------------|---------|------------------|
| `ExtensionReports` | `ExtensionReports.java` | Entry point, hook, API, ReportDialog, geração |
| `Template` | `Template.java` | Definição de template (YAML + recursos) |
| `ReportData` | `ReportData.java` | Dados do relatório (filtros, seções, alertas) |
| `ReportParam` | `ReportParam.java` | Opções persistidas (diretório templates, tema) |
| `ReportDialog` | `ReportDialog.java` | UI de seleção/geração de relatório |
| `ReportApi` | `ReportApi.java` | Endpoints REST para geração |
| `ReportHelper` | `ReportHelper.java` | Helpers Thymeleaf (formatação, encoding) |
| `ReportMessageResolver` | `ReportMessageResolver.java` | Resolução i18n nos templates |

---

## 2. Templates de Relatório

### 2.1 Estrutura de Template
```
<templates-dir>/
├── traditional-html/
│   ├── template.yaml          # Metadados + seções
│   ├── report.html            # Template Thymeleaf principal
│   ├── resources/             # CSS, JS, imagens
│   └── sections/              # Partials por seção
├── traditional-json/
│   ├── template.yaml
│   └── report.json
├── traditional-xml/
│   ├── template.yaml
│   └── report.xml
├── traditional-md/
│   ├── template.yaml
│   └── report.md
└── sarif/
    ├── template.yaml
    └── report.sarif
```

### 2.2 template.yaml — Metadados
```yaml
name: "Traditional HTML Report"
configName: "traditional-html"
format: "HTML"
description: "Traditional HTML report with all sections"
sections:
  - "overview"
  - "alerts"
  - "statistics"
  - "history"
theme: "default"
```

### 2.3 Templates Built-in (Core)
| Template | Config Name | Formato | Descrição |
|----------|-------------|---------|-----------|
| Traditional HTML | `traditional-html` | HTML | Completo, navegável, com CSS/JS |
| Traditional JSON | `traditional-json` | JSON | Estruturado para parsing |
| Traditional XML | `traditional-xml` | XML | Legado, compatibilidade |
| Traditional Markdown | `traditional-md` | MD | Documentação técnica |
| SARIF | `sarif` | SARIF | Standard para SIEM/DevSecOps |

### 2.4 Carregamento de Templates
```java
// ExtensionReports.loadTemplateDir(File templateDir)
// Varre subdiretórios procurando template.yaml
// Template constructor lê YAML + valida arquivos
// Templates customizados em: Options → Reports → Template Directory
```

---

## 3. Geração de Relatório — Fluxo

```java
// 1. Seleção de template
Template template = extensionReports.getTemplateByConfigName("traditional-html");

// 2. Construção ReportData
ReportData reportData = new ReportData(templateName);
reportData.setTitle("Relatório de Segurança - Exemplo.com");
reportData.setDescription("Análise completa de vulnerabilidades");
reportData.setSites(List.of("https://exemplo.com"));        // Filtro por site
reportData.setContexts(List.of(contexto));                   // Filtro por contexto
reportData.setTheme("default");
reportData.setSections(template.getSections());
reportData.setIncludeAllConfidences(true);
reportData.setIncludeAllRisks(true);

// 3. Filtro de alertas (ExtensionReports.isIncluded)
AlertNode alertTreeRoot = extensionReports.getFilteredAlertTree(reportData);
reportData.setAlertTreeRootNode(alertTreeRoot);

// 4. Contexto Thymeleaf
Context context = new Context();
context.setVariable("alertTree", alertTreeRoot);
context.setVariable("reportTitle", reportData.getTitle());
context.setVariable("description", reportData.getDescription());
context.setVariable("helper", new ReportHelper());
context.setVariable("alertCounts", getAlertCountsByRisk(alertTreeRoot));
context.setVariable("alertCountsByRule", getAlertCountsByRule(alertTreeRoot));
context.setVariable("reportData", reportData);
context.setVariable("stats", stats); // ExtensionStats se disponível
context.setVariable("generatedString", "10 Dec 2026 14:30:00");
context.setVariable("created", Instant.now().toString());
context.setVariable("zapVersion", "2.15.0");
context.setVariable("programName", "ZAP");

// 5. Processamento Thymeleaf
TemplateEngine engine = new TemplateEngine();
FileTemplateResolver resolver = new FileTemplateResolver();
resolver.setTemplateMode(template.getMode()); // HTML, XML, TEXT, JAVASCRIPT
engine.setTemplateResolver(resolver);
engine.setMessageResolver(new ReportMessageResolver(template)); // i18n!

// 6. Output
Writer writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8);
engine.process(template.getReportTemplateFile().getAbsolutePath(), context, writer);

// 7. PDF (se template.format == "PDF")
// Gera HTML intermediário → Flying Saucer (ITextRenderer) → PDF
```

---

## 4. Filtros de Dados no Relatório

### 4.1 `ExtensionReports.isIncluded(ReportData, AlertNode)`
**Caminho:** `ExtensionReports.java:202`

```java
public static boolean isIncluded(ReportData reportData, AlertNode alertNode) {
    Alert alert = alertNode.getUserObject();
    if (alert == null) return false;
    
    // 1. Validação básica
    if (alert.getMessage() == null || alert.getUri().isEmpty()) return false;
    
    // 2. Filtro por Contexto
    String uri = alert.getUri();
    boolean include = true;
    if (reportData.getContexts() != null && !reportData.getContexts().isEmpty()) {
        include = false;
        for (Context ctx : reportData.getContexts()) {
            if (ctx.isIncluded(uri)) { include = true; break; }
        }
    }
    if (!include) return false;
    
    // 3. Filtro por Site (prefixo URL)
    if (reportData.getSites() != null && !reportData.getSites().isEmpty()) {
        include = false;
        for (String site : reportData.getSites()) {
            if (uri.startsWith(site)) { include = true; break; }
        }
    }
    if (!include) return false;
    
    // 4. Filtro por Confiança
    if (!reportData.isIncludeConfidence(alert.getConfidence())) return false;
    
    // 5. Filtro por Risco
    if (!reportData.isIncludeRisk(alert.getRisk())) return false;
    
    return true;
}
```

### 4.2 ReportData — Opções de Filtro
```java
reportData.setSites(List<String>);              // Prefixos de URL
reportData.setContexts(List<Context>);          // Contextos
reportData.setIncludeConfidence(int confidence); // true/false por nível
reportData.setIncludeRisk(int risk);            // true/false por nível
reportData.setSections(List<String>);           // Seções do template
```

---

## 5. API de Relatórios

### 5.1 Endpoints Core (CoreAPI.java — deprecated, migre para ReportApi)
| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/OTHER/xmlreport/` | GET | Relatório XML (deprecated) |
| `/OTHER/htmlreport/` | GET | Relatório HTML (deprecated) |
| `/OTHER/jsonreport/` | GET | Relatório JSON (deprecated) |
| `/OTHER/mdreport/` | GET | Relatório Markdown (deprecated) |

### 5.2 Endpoints Modernos (ReportApi.java)
```java
// ReportApi extends ApiImplementor (prefix: "reports")
reports.action.generate(
    template=traditional-html,
    title=Meu Relatório,
    description=Desc,
    theme=default,
    sites=https://exemplo.com,
    contexts=Default Context,
    risks=0,1,2,3,
    confidences=1,2,3,4,
    sections=overview,alerts,statistics,
    fileName=relatorio.html,
    display=false
)
```

---

## 6. Internacionalização (i18n) no Sistema de Relatórios

### 6.1 MessageResolver Personalizado
**Caminho:** `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportMessageResolver.java`

```java
public class ReportMessageResolver implements ITemplateMessageResolver {
    private final Template template;
    private final ResourceBundle bundle; // Messages.properties do core + add-ons
    
    @Override
    public String resolveMessage(...) {
        // Chaves no template: #{reports.title}, #{alert.label.risk}, etc.
        // Resolve via Constant.messages.getString(key)
    }
}
```

### 6.2 Uso nos Templates Thymeleaf
```html
<!-- Template traditional-html/report.html -->
<h1 th:text="#{reports.title}">Report Title</h1>
<p th:text="#{reports.generatedOn} + ' ' + ${generatedString}">Generated on...</p>

<!-- Alertas -->
<th th:text="#{alert.label.risk}">Risk</th>
<th th:text="#{alert.label.confidence}">Confidence</th>
<th th:text="#{alert.label.name}">Name</th>
<th th:text="#{alert.label.url}">URL</th>
<th th:text="#{alert.label.param}">Parameter</th>
<th th:text="#{alert.label.evidence}">Evidence</th>
<td th:text="${alert.riskDesc}">High</td> <!-- riskDesc = MSG_RISK[risk] + " (" + MSG_CONFIDENCE[confidence] + ")" -->
```

### 6.3 Chaves i18n Principais para Relatórios
| Categoria | Chaves (prefixo) |
|-----------|------------------|
| Relatório | `reports.title`, `reports.generatedOn`, `reports.description`, `reports.scope` |
| Alertas | `alert.label.risk`, `alert.label.confidence`, `alert.label.name`, `alert.label.url`, `alert.label.param`, `alert.label.evidence`, `alert.label.solution`, `alert.label.reference`, `alert.label.cweid`, `alert.label.wascid`, `alert.label.source`, `alert.label.tags`, `alert.label.inputvector` |
| Riscos | `alert.risk.0` (Informational), `alert.risk.1` (Low), `alert.risk.2` (Medium), `alert.risk.3` (High) |
| Confiança | `alert.confidence.0` (False Positive), `alert.confidence.1` (Low), `alert.confidence.2` (Medium), `alert.confidence.3` (High), `alert.confidence.4` (Confirmed) |
| Fontes | `alert.source.active`, `alert.source.passive`, `alert.source.manual`, `alert.source.tool`, `alert.source.unknown` |

---

## 7. Tradução para Português — Estado Atual

### 7.1 Arquivos de Tradução Existentes
| Localização | Arquivos |
|-------------|----------|
| Core ZAP | `zap/src/main/dist/lang/Messages_pt_BR.properties`, `Messages_pt_PT.properties` |
| Add-on Reports | `zap-extensions/addOns/reports/src/main/resources/org/zaproxy/addon/reports/resources/Messages_pt_BR.properties`, `Messages_pt_PT.properties` |
| Add-on Alert | `zap-extensions/addOns/alert/.../Messages_pt_*.properties` |
| Add-on Spider | `zap-extensions/addOns/spider/.../Messages_pt_*.properties` |
| Add-on ActiveScan | `zap-extensions/addOns/ascan/.../Messages_pt_*.properties` |
| Add-on PassiveScan | `zap-extensions/addOns/pscan/.../Messages_pt_*.properties` |
| Scan Rules (pscanrules/ascanrules) | Cada regra tem suas chaves em `Messages_pt_*.properties` do respectivo add-on |

### 7.2 Cobertura Atual (Estimativa)
- **Core (Messages.properties)**: ~3100 chaves → pt_BR/pt_PT ~95% traduzido
- **Reports add-on**: ~150 chaves → pt_BR/pt_PT ~90% traduzido
- **Scan Rules (150+ regras)**: Cada regra tem `name`, `description`, `solution`, `reference`, `otherInfo` — cobertura variável (~60-80%)
- **UI Menus/Dialogs**: Cobertura alta (~90%)

### 7.3 Gaps Identificados para CyberTrace

| Área | Status | Ação Necessária |
|------|--------|-----------------|
| Títulos de seções de relatório | Parcial | Verificar `reports.sections.*` |
| Descrições de scan rules | Variável | Priorizar top 20 regras (XSS, SQLi, SSRF, etc.) |
| Níveis de risco/confiança | **Completo** | `alert.risk.*`, `alert.confidence.*` já traduzidos |
| Fontes de alerta | **Completo** | `alert.source.*` já traduzidos |
| Mensagens de erro da API | Parcial | `api.error.*` |
| Labels de UI nova (CyberTrace) | **Inexistente** | Criar `cybertrace.*` namespace |

---

## 8. Personalização para Português — CyberTrace

### 8.1 Namespace Próprio: `cybertrace.*`
Criar arquivo `Messages_pt_BR.properties` no projeto CyberTrace:
```properties
# Dashboard
cybertrace.dashboard.title=Painel Principal
cybertrace.dashboard.sitesAnalyzed=Sites Analisados
cybertrace.dashboard.vulnerabilities=Vulnerabilidades
cybertrace.dashboard.highRisk=Risco Alto
cybertrace.dashboard.completedScans=Análises Concluídas

# Nova Análise
cybertrace.newAnalysis.title=Nova Análise de Segurança
cybertrace.newAnalysis.urlLabel=Endereço do Site
cybertrace.newAnalysis.urlPlaceholder=https://exemplo.com
cybertrace.newAnalysis.startButton=Iniciar Análise
cybertrace.newAnalysis.scopeWarning=⚠ Confirme que tem autorização para testar este alvo

# Seções
cybertrace.nav.cybertrace=CyberTrace
cybertrace.nav.activeProtection=Proteção Ativa
cybertrace.nav.dashboard=Painel Principal
cybertrace.nav.analyze=Analisar Site
cybertrace.nav.sites=Sites
cybertrace.nav.vulnerabilities=Vulnerabilidades
cybertrace.nav.history=Histórico
cybertrace.nav.reports=Relatórios
cybertrace.nav.settings=Configurações

# Relatórios
cybertrace.report.title=Relatório de Análise de Segurança
cybertrace.report.executiveSummary=Resumo Executivo
cybertrace.report.technicalDetails=Detalhes Técnicos
cybertrace.report.recommendations=Recomendações
```

### 8.2 Integração com I18N Existente
```java
// No código CyberTrace (Java)
String title = Constant.messages.getString("cybertrace.dashboard.title");
// Fallback automático para chave se tradução não existir
```

### 8.3 Tradução de Dados Dinâmicos (Alertas)
**Problema:** `Alert.description`, `Alert.solution`, `Alert.reference` vêm das scan rules — não são chaves i18n, são strings livres.

**Soluções:**
1. **Override via Alert Overrides File** (`AlertParam.setOverridesFilename()`) — XML/JSON com traduções por `pluginId`/`alertRef`
2. **Scan Rules Traduzidas** — Usar versões pt_BR das rules (pscanrules/ascanrules já têm)
3. **Pós-processamento no Template** — `ReportHelper` com mapa de traduções para regras conhecidas

---

## 9. Formatos de Relatório Disponíveis

| Formato | Template Config | Content-Type | Uso |
|---------|----------------|--------------|-----|
| HTML | `traditional-html` | `text/html` | Visualização navegador, compartilhamento |
| PDF | `traditional-html` (PDF) | `application/pdf` | Entrega formal, arquivamento |
| JSON | `traditional-json` | `application/json` | Integração SIEM, parsing automático |
| XML | `traditional-xml` | `application/xml` | Legado, ferramentas antigas |
| Markdown | `traditional-md` | `text/markdown` | Documentação, Git, wikis |
| SARIF | `sarif` | `application/sarif+json` | DevSecOps, GitHub Code Scanning, Azure DevOps |

### 9.1 Geração via API (Exemplo)
```bash
# HTML
curl -G "http://localhost:8080/OTHER/htmlreport/" \
  -d "template=traditional-html" \
  -d "title=Relatório Exemplo" \
  -d "sites=https://exemplo.com" \
  -d "risks=0,1,2,3" \
  -o relatorio.html

# JSON
curl -G "http://localhost:8080/JSON/reports/action/generate/" \
  -d "template=traditional-json" \
  -d "fileName=relatorio.json" \
  -o relatorio.json
```

---

## 10. Extensibilidade — ReportDataHandler
**Caminho:** `ExtensionReports.java:508`

```java
public interface ReportDataHandler {
    void handle(ReportData reportData);
}

// Uso: Adicionar dados customizados ao contexto Thymeleaf
extensionReports.addReportDataHandler(reportData -> {
    reportData.getReportObjects().put("customMetric", calcularMetricaCustom());
    reportData.getReportObjects().put("cybertraceVersion", "1.0.0");
});
```

---

## 11. Referências de Código

| Funcionalidade | Arquivo | Linha |
|----------------|---------|-------|
| ExtensionReports | `ExtensionReports.java` | 76 |
| Template | `Template.java` | - |
| ReportData | `ReportData.java` | - |
| ReportDialog | `ReportDialog.java` | - |
| ReportApi | `ReportApi.java` | - |
| ReportHelper | `ReportHelper.java` | - |
| ReportMessageResolver | `ReportMessageResolver.java` | - |
| CoreAPI (deprecated reports) | `CoreAPI.java` | 182 (OTHER_XML_REPORT, etc.) |
| isIncluded filter | `ExtensionReports.java` | 202 |
| generateReport | `ExtensionReports.java` | 318, 342, 370 |
| Thymeleaf processing | `ExtensionReports.java` | 374 |
| PDF generation | `ExtensionReports.java` | 451 |
| PT_BR core | `zap/src/main/dist/lang/Messages_pt_BR.properties` | - |
| PT_BR reports | `zap-extensions/addOns/reports/.../Messages_pt_BR.properties` | - |