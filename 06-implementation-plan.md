# CyberTrace — Plano Técnico de Implementação

## 1. Visão Geral da Abordagem

**Princípio Fundamental:** O CyberTrace **não substitui** o motor do ZAP. Ele cria uma **nova camada de apresentação** (frontend) que consome o backend existente via:
- API REST nativa do ZAP (`/JSON/...`, `/OTHER/...`)
- Acesso direto ao `Model`/`Control` (para versão embedded/desktop)
- EventBus para atualizações em tempo real

**Arquitetura Alvo:**
```
┌─────────────────────────────────────────────────────────────┐
│                    CyberTrace Frontend                        │
│  (Nova UI: Sidebar + Dashboard + Fluxo Simplificado)         │
├─────────────────────────────────────────────────────────────┤
│              Camada de Integração (Adapter/Facade)           │
│  - ZapApiClient (REST)                                       │
│  - ModelFacade (acesso direto Model/Control)                 │
│  - EventBusListener (progresso real-time)                    │
├─────────────────────────────────────────────────────────────┤
│                    OWASP ZAP Core (Intacto)                   │
│  - Proxy, Spider, Active/Passive Scan, Alerts, Sessions      │
│  - Extensões, Add-ons, API, Database, i18n                   │
└─────────────────────────────────────────────────────────────┘
```

---

## 2. Fases de Implementação

### FASE 1 — Fundação e Infraestrutura (Semanas 1-2)

#### 1.1 Branch e Build Isolado
- [ ] Manter branch `audit/cybertrace-zap-analysis` para documentação
- [ ] Criar branch `feature/cybertrace-ui` para implementação
- [ ] Configurar módulo Gradle separado: `zap-cybertrace-ui`
- [ ] Isolar dependências de UI (JavaFX ou Swing customizado)

#### 1.2 Camada de Acesso a Dados (Data Access Layer)
```java
// Nova package: org.zaproxy.cybertrace.data

interface ZapDataProvider {
    // Sessão
    SessionInfo getCurrentSession();
    List<SessionInfo> listSessions();
    void newSession(String name);
    void openSession(Path path);
    void saveSession(Path path);
    void snapshotSession(Path path);
    
    // Sites / Scope
    List<SiteSummary> getSitesInScope();
    List<SiteSummary> getAllSites();
    
    // Alertas
    AlertSummary getAlertSummary();
    List<Alert> getAlerts(AlertFilter filter);
    Alert getAlert(int alertId);
    
    // Scans
    List<ScanSummary> getActiveScans();
    List<ScanSummary> getRecentScans(ScanType type, int limit);
    ScanProgress getScanProgress(String scanId);
    
    // Histórico
    List<HistorySummary> getRecentHistory(HistoryFilter filter);
    HttpMessage getMessage(int historyId);
    
    // Relatórios
    List<TemplateInfo> getTemplates();
    File generateReport(ReportRequest request);
}

// Implementação REST (para daemon/remote)
class RestZapDataProvider implements ZapDataProvider { ... }

// Implementação Direta (para desktop embedded)
class DirectZapDataProvider implements ZapDataProvider { ... }
```

#### 1.3 Configuração e Inicialização
- [ ] `CyberTraceBootstrap` — entry point opcional (ou integração no `GuiBootstrap`)
- [ ] Carregar configuração CyberTrace (`cybertrace.yaml`)
- [ ] Inicializar `ZapDataProvider` adequado (REST vs Direct)
- [ ] Registrar `EventBus` listeners para updates real-time

---

### FASE 2 — Dashboard e KPIs (Semanas 2-3)

#### 2.1 Painel Principal (Dashboard)
**Componentes:**
- [ ] Sidebar fixa (azul #111827) com navegação
- [ ] Área principal (clara #F8FAFC)
- [ ] 4 Cards KPI com ícones:
  - **Sites Analisados** — `getSitesInScope().size()`
  - **Vulnerabilidades** — `getAlertSummary().total`
  - **Risco Alto** — `getAlertSummary().high`
  - **Análises Concluídas** — `getRecentScans(COMPLETED).size()`

#### 2.2 Atualização de Dados
- [ ] Polling REST a cada 3s (MVP) → SSE/WebSocket (futuro)
- [ ] `EventBus` listener para `AlertRaised`, `ScanProgress`, `SiteAdded`
- [ ] Loading states e error handling

#### 2.3 Internacionalização
- [ ] `Messages_pt_BR.properties` com namespace `cybertrace.*`
- [ ] Seletor de idioma (PT/EN) persistido

---

### FASE 3 — Fluxo "Nova Análise" (Semanas 3-4)

#### 3.1 Tela "Analisar Site"
```
┌─────────────────────────────────────────┐
│ Nova Análise de Segurança               │
├─────────────────────────────────────────┤
│ Introduza o endereço do site que        │
│ pretende testar.                        │
│                                         │
│ [ https://exemplo.com              ]    │
│                                         │
│ ☑ Confirmo que tenho autorização        │
│   escrita para testar este alvo.        │
│                                         │
│ [ Iniciar Análise ]  (verde #5EEAD4)    │
└─────────────────────────────────────────┘
```

#### 3.2 Validação e Preparação
```java
// 1. Validar URL
URI uri = new URI(url);
if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) 
    throw InvalidUrlException();

// 2. Verificar/criar sessão
if (session.isNewState()) 
    provider.newSession("CyberTrace-" + dateFormat);

// 3. Criar/selecionar contexto
Context ctx = session.getContext("CyberTrace Auto");
if (ctx == null) {
    ctx = session.getNewContext("CyberTrace Auto");
    ctx.addIncludeInContextRegex(url + ".*");
    ctx.setInScope(true);
}

// 4. Definir alvo
Target target = new Target(uri); // ou Target(context)
```

#### 3.3 Execução do Fluxo de Análise
**Opção A: Spider + Active Scan Sequencial (Recomendado para MVP)**
```
1. Spider Scan (recurse=true, subtreeOnly=true)
   → Aguardar conclusão (polling status)
2. Active Scan (policy="Default", inScopeOnly=true)
   → Aguardar conclusão
3. Navegar para "Vulnerabilidades" com resultados
```

**Opção B: Paralelo (Avançado)**
- Spider + Active Scan simultâneos (modo Attack)
- Requer coordenação de progresso

#### 3.4 Acompanhamento de Progresso
```java
// Tela de progresso unificada
class AnalysisProgressView {
    SpiderProgress spider;
    ActiveScanProgress activeScan;
    
    // Polling combinado
    void update() {
        spider = provider.getScanProgress(spiderId);
        activeScan = provider.getScanProgress(ascanId);
        render();
    }
}
```

---

### FASE 4 — Listagens: Sites, Vulnerabilidades, Histórico (Semanas 4-5)

#### 4.1 Sites (`/sites`)
- [ ] Tabela: Host | URLs | Em Scope | Último Acesso | Ações
- [ ] Filtro: Todos / Em Scope / Fora de Scope
- [ ] Drill-down → URLs do host → Histórico de mensagens

#### 4.2 Vulnerabilidades (`/vulnerabilities`)
- [ ] Tabela agrupada: Nome | Risco | Confiança | Ocorrências | Sites Afetados
- [ ] Filtros: Risco (High/Med/Low/Info), Confiança, Site, Contexto
- [ ] Drill-down → Instâncias → Request/Response com Evidence Highlight

#### 4.3 Histórico (`/history`)
- [ ] Tabela: Tempo | Método | URL | Status | Tamanho | Tags
- [ ] Filtros: Site, Método, Status Code, Intervalo de tempo
- [ ] Detalhe → Request/Response completo (HttpPanel reutilizado)

---

### FASE 5 — Relatórios em Português (Semanas 5-6)

#### 5.1 Integração com ExtensionReports
- [ ] Listar templates disponíveis (`provider.getTemplates()`)
- [ ] UI de seleção: Template, Sites, Contextos, Riscos, Confianças, Seções
- [ ] Geração assíncrona com progresso
- [ ] Download/abertura automática (HTML/PDF)

#### 5.2 Personalização PT-BR
- [ ] Verificar cobertura `Messages_pt_BR.properties` nos templates
- [ ] Criar overrides para scan rules top-20
- [ ] Template customizado CyberTrace (branding, seções específicas)

#### 5.3 Format Support
| Formato | Prioridade |
|---------|------------|
| HTML | Alta (MVP) |
| PDF | Alta |
| JSON | Média (API) |
| SARIF | Média (DevSecOps) |
| Markdown | Baixa |

---

### FASE 6 — Configurações e Ferramentas Avançadas (Semanas 6-7)

#### 6.1 Configurações (`/settings`)
**Aba Proxy:** Porta, certificado, upstream proxy
**Aba API:** Chave, porta, host binding
**Aba Scan:** Policy default, threads, delay, thresholds
**Aba Reports:** Template dir, tema default, idioma
**Aba Avançado:** (link para OptionsDialog completo do ZAP)

#### 6.2 Seção "Ferramentas Avançadas"
- [ ] Acesso ao `OptionsDialog` nativo
- [ ] Scan Policy Manager
- [ ] Scripts Console
- [ ] Fuzzer, Regex Tester, Encoding
- [ ] HUD, WebSocket, Compare

---

### FASE 7 — Polimento, Testes, Empacotamento (Semanas 7-8)

#### 7.1 Testes
- [ ] Unit: `ZapDataProvider` (mock REST + direct)
- [ ] Integração: Fluxo completo URL → Scan → Report
- [ ] UI: Acessibilidade, responsividade, i18n
- [ ] Carga: Sessões grandes (10k+ URLs, 1k+ alertas)

#### 7.2 Performance
- [ ] Virtual scrolling nas tabelas (Sites, Alertas, Histórico)
- [ ] Lazy loading de detalhes (Request/Response)
- [ ] Cache de contagens KPI

#### 7.3 Build e Distribuição
- [ ] Gradle task: `buildCyberTrace` → JAR standalone
- [ ] Installer: `.deb`, `.rpm`, `.exe`, `.dmg`, `.zip`
- [ ] Auto-update via add-on mechanism

---

## 3. Dependências Entre Fases

```
FASE 1 (Fundação)
    │
    ├──→ FASE 2 (Dashboard) ←── Requer: DataProvider, EventBus
    │
    ├──→ FASE 3 (Nova Análise) ←── Requer: DataProvider, Session Mgmt
    │
    ├──→ FASE 4 (Listagens) ←── Requer: DataProvider, Filtering
    │
    ├──→ FASE 5 (Relatórios) ←── Requer: ExtensionReports, Templates
    │
    ├──→ FASE 6 (Config) ←── Requer: OptionsParam, Proxy/Api config
    │
    └──→ FASE 7 (Polimento) ←── Requer: Todas anteriores
```

---

## 4. Reutilização de Código Existente

| Componente ZAP | Reutilização no CyberTrace |
|----------------|----------------------------|
| `HttpPanel` (Request/Response) | **Direta** — embed no WorkbenchPanel simplificado |
| `SiteMapPanel` tree logic | **Adapter** — expor `SiteMap` via DataProvider |
| `AlertPanel` tree logic | **Adapter** — expor alertas filtrados via DataProvider |
| `CustomScanDialog` / `SpiderDialog` | **Refatorar** — unificar em fluxo single-page |
| `ReportDialog` | **Substituir** — nova UI, mesmo `ExtensionReports.generateReport()` |
| `OptionsDialog` | **Link** — botão "Avançado" abre dialog nativo |
| `PolicyManagerDialog` | **Link** — acessível via Configurações → Avançado |
| `ExtensionStats` | **Consumir** — KPIs de performance no dashboard |

---

## 5. Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| **API REST instável/mudando** | Baixa | Alto | Usar `DirectZapDataProvider` como primary; REST como fallback |
| **Threading (EDT vs background)** | Média | Alto | Sempre `SwingUtilities.invokeLater` para UI; `ExecutorService` para polling |
| **Memória com sessões grandes** | Média | Médio | Low-memory mode; virtual scrolling; lazy loading HttpMessage |
| **i18n incompleto scan rules** | Alta | Médio | Overrides file + top-20 rules priorizadas |
| **Quebra de compatibilidade add-ons** | Baixa | Alto | Não remover extensões; apenas ocultar UI |
| **Performance polling** | Média | Baixo | SSE/WebSocket na fase 2+; polling 3-5s aceitável MVP |

---

## 6. Estrutura de Módulo Sugerida

```
zap-cybertrace-ui/
├── src/main/java/org/zaproxy/cybertrace/
│   ├── bootstrap/
│   │   └── CyberTraceBootstrap.java
│   ├── data/
│   │   ├── ZapDataProvider.java
│   │   ├── RestZapDataProvider.java
│   │   ├── DirectZapDataProvider.java
│   │   ├── model/ (SessionInfo, SiteSummary, AlertSummary, ScanSummary, ...)
│   │   └── filter/
│   ├── ui/
│   │   ├── dashboard/
│   │   ├── analyze/
│   │   ├── sites/
│   │   ├── vulnerabilities/
│   │   ├── history/
│   │   ├── reports/
│   │   ├── settings/
│   │   ├── components/ (Sidebar, KpiCard, DataTable, ProgressView, ...)
│   │   └── theme/ (CyberTraceLookAndFeel, Colors, Icons)
│   ├── event/
│   │   ├── EventBusAdapter.java
│   │   └── listeners/
│   └── i18n/
│       └── CyberTraceMessages.java
├── src/main/resources/
│   ├── org/zaproxy/cybertrace/ui/theme/
│   │   ├── cyberTrace.css (ou L&F Java)
│   │   └── icons/
│   └── org/zaproxy/cybertrace/i18n/
│       ├── Messages.properties
│       ├── Messages_pt_BR.properties
│       └── Messages_pt_PT.properties
└── cyberTrace.gradle.kts
```

---

## 7. Critérios de Aceite por Fase

| Fase | Critério Mínimo (Done) |
|------|------------------------|
| 1 | `DirectZapDataProvider` retorna sessão, sites, alertas, scans; build isolado passa |
| 2 | Dashboard mostra 4 KPIs atualizados em tempo real (polling 3s); sidebar navega |
| 3 | Fluxo: URL → Validação → Spider → Active Scan → Resultados; erros tratados |
| 4 | 3 listagens funcionais com filtros, paginação, drill-down para detalhes |
| 5 | Gera relatório HTML/PDF em PT-BR com template customizado |
| 6 | Configurações básicas funcionam; link para OptionsDialog abre nativo |
| 7 | Testes passam; installer gera artefatos; docs de usuário atualizadas |

---

## 8. Estimativa de Esforço Total

| Fase | Semanas | Desenvolvedores |
|------|---------|-----------------|
| 1. Fundação | 2 | 1-2 |
| 2. Dashboard | 2 | 1-2 |
| 3. Nova Análise | 2 | 2 |
| 4. Listagens | 2 | 1-2 |
| 5. Relatórios PT-BR | 2 | 1 |
| 6. Config/Avançado | 2 | 1 |
| 7. Polimento | 2 | 1-2 |
| **Total** | **14-16** | **2-3** |

---

## 9. Referências de Código para Implementação

| Funcionalidade | Arquivo ZAP | Método/Classe Chave |
|----------------|-------------|---------------------|
| Nova sessão | `Model.java` | `newSession()`, `openSession()` |
| Spider start | `ExtensionSpider2.java` | `startScan(Target)` |
| Active Scan start | `ExtensionActiveScan.java` | `startScan(Target)` |
| Scan status | `SpiderScan` / `ActiveScan` | `getStatus()`, `getProgress()` |
| Alertas | `ExtensionAlert.java` / `TableAlert.java` | `getAlerts()`, `raiseAlert()` |
| Sites | `Session.java` | `getSiteTree()`, `getNodesInScopeFromSiteTree()` |
| Histórico | `TableHistory.java` | `getHistoryIdsOfHistType()` |
| Relatórios | `ExtensionReports.java` | `generateReport()` |
| API REST | `CoreAPI.java` + `*API.java` | `handleApiAction()`, `handleApiView()` |
| EventBus | `ZAP.java` | `getEventBus()` |
| i18n | `I18N.java` | `getString(key, params)` |
| Proxy config | `OptionsParam.java` | `getConnectionParam()` |