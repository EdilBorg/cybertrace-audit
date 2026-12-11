# CyberTrace — Auditoria Técnica: Origem dos Dados Reais, APIs, Estatísticas, Sessões e Histórico

## 1. Indicadores do Painel Principal — Mapeamento para Dados Reais

### 1.1 Sites Analisados

**Definição:** Número de hosts (domínios) efetivamente analisados — que tiveram pelo menos uma requisição HTTP processada (via proxy, spider ou scan) e estão em scope.

**Origem dos Dados:**
```java
// Via Session → SiteMap
SiteMap siteMap = Model.getSingleton().getSession().getSiteTree();
SiteNode root = siteMap.getRoot();

// Contar hosts únicos (filhos diretos da raiz) que estão em scope
int sitesAnalisados = 0;
for (int i = 0; i < root.getChildCount(); i++) {
    SiteNode hostNode = (SiteNode) root.getChildAt(i);
    if (hostNode.isIncludedInScope() && hostNode.getChildCount() > 0) {
        sitesAnalisados++;
    }
}
```

**API Correspondente:**
- `core.view.sites` — retorna lista de hosts (top-level nodes)
- `core.view.urls?baseurl=<host>` — URLs de um host específico

**Evitar Duplicatas:**
- Usar `SiteNode.getHierarchicNodeName(false)` (sem parâmetros) para comparação
- Filtrar por `isIncludedInScope()` — ignora hosts fora de scope
- Não contar nós de path/URL, apenas filhos diretos da raiz (hosts)

### 1.2 Vulnerabilidades (Total de Alertas)

**Definição:** Total de instâncias de alertas únicos (não tipos de alerta) na sessão atual, excluindo False Positives.

**Origem dos Dados:**
```java
// Via TableAlert (BD)
TableAlert tableAlert = Model.getSingleton().getDb().getTableAlert();
long sessionId = Model.getSingleton().getSession().getSessionId();

// Todos alertas da sessão (excluindo FALSE_POSITIVE)
List<Alert> alertas = tableAlert.getAlerts(sessionId).stream()
    .filter(a -> a.getConfidence() != Alert.CONFIDENCE_FALSE_POSITIVE)
    .toList();
int totalVulnerabilidades = alertas.size();
```

**API Correspondente:**
- `core.view.numberOfAlerts?baseurl=&riskId=` — total geral
- `core.view.alertsSummary?baseurl=` — breakdown por risco
- `alert.view.alerts?baseurl=&count=1000&start=0` — lista paginada

**Deduplicação:**
- `Alert.equals()` compara: pluginId, alertRef, risk, confidence, name, method, uri/nodeName, param, evidence, inputVector, attack
- `AlertParam.setMergeRelatedAlerts(true)` mescla em relatórios, mas contagem bruta usa instâncias
- Para CyberTrace: contar instâncias únicas (não tipos)

### 1.3 Risco Alto (High Risk)

**Definição:** Contagem de alertas com `risk == Alert.RISK_HIGH (3)` e `confidence != FALSE_POSITIVE`.

**Origem dos Dados:**
```java
int riscoAlto = alertas.stream()
    .filter(a -> a.getRisk() == Alert.RISK_HIGH)
    .toList().size();
```

**API Correspondente:**
- `core.view.numberOfAlerts?riskId=3` — filtra por HIGH
- `core.view.alertsSummary?baseurl=` → campo `high`

### 1.4 Análises Concluídas

**Definição:** Número de scans (Spider + Active Scan) que terminaram com status "Completed" na sessão atual.

**Origem dos Dados:**
```java
// Spider
ExtensionSpider2 extSpider = Control.getSingleton().getExtensionLoader().getExtension(ExtensionSpider2.class);
int spiderConcluidos = extSpider.getAllScans().stream()
    .filter(s -> s.getStatus() == SpiderScan.STATUS_COMPLETED)
    .toList().size();

// Active Scan
ExtensionActiveScan extAscan = Control.getSingleton().getExtensionLoader().getExtension(ExtensionActiveScan.class);
int ascanConcluidos = extAscan.getAllScans().stream()
    .filter(s -> s.getStatus() == ActiveScan.STATUS_COMPLETED)
    .toList().size();

int analisesConcluidas = spiderConcluidos + ascanConcluidos;
```

**API Correspondente:**
- `spider.view.fullResults?scanId=` — status por scan
- `ascan.view.scans` — lista todos com status
- `core.view.activeActions` — ações ativas (scans rodando)

**Status de Scan:**
| Scan Type | Status Constants |
|-----------|------------------|
| Spider | `SpiderScan.STATUS_RUNNING`, `STATUS_PAUSED`, `STATUS_COMPLETED`, `STATUS_STOPPED`, `STATUS_ERROR` |
| Active Scan | `ActiveScan.STATUS_RUNNING`, `STATUS_PAUSED`, `STATUS_COMPLETED`, `STATUS_STOPPED`, `STATUS_ERROR` |

---

## 2. Distinção: Análise em Execução vs. Concluída

### 2.1 Active Scan
```java
ActiveScan scan = extAscan.getScan(scanId);
int status = scan.getStatus();
// STATUS_RUNNING = 1, STATUS_PAUSED = 2, STATUS_COMPLETED = 3, STATUS_STOPPED = 4, STATUS_ERROR = 5

boolean emExecucao = (status == ActiveScan.STATUS_RUNNING);
boolean concluida = (status == ActiveScan.STATUS_COMPLETED);
boolean comFalha = (status == ActiveScan.STATUS_ERROR);
boolean interrompida = (status == ActiveScan.STATUS_STOPPED);
```

### 2.2 Spider
```java
SpiderScan scan = extSpider.getScan(scanId);
int status = scan.getStatus();
// Mesmos códigos de ActiveScan

boolean emExecucao = (status == SpiderScan.STATUS_RUNNING);
```

### 2.3 Progresso em Tempo Real
```java
// Active Scan
int progress = scan.getProgress(); // 0-100
int hostsCompleted = scan.getHostsCompleted();
int hostsTotal = scan.getHostsTotal();
List<Alert> alertsSoFar = scan.getAlerts(); // Alertas já encontrados

// Spider
int spiderProgress = scan.getProgress();
int urlsFound = scan.getUrlsFound();
int messagesProcessed = scan.getMessagesProcessed();
```

---

## 3. Tratamento de Análises Interrompidas/Falhadas

| Cenário | Comportamento ZAP | Dados Preservados |
|---------|-------------------|-------------------|
| **Stop manual** | `scan.stop()` → `STATUS_STOPPED` | Alertas já encontrados persistem no BD; progresso mantido |
| **Erro crítico** | Exception capturada → `STATUS_ERROR` | Log de erro + alertas parciais |
| **Crash ZAP** | Sessão não salva perde scans em memória | Alertas já persistidos no BD sobrevivem (HSQLDB write-ahead) |
| **Pause** | `scan.pause()` → `STATUS_PAUSED` | Retomável com `resume()` |
| **Sessão fechada** | `sessionAboutToChange()` → `stopAllScans()` | Alertas salvos; scans não persistem entre sessões |

**Persistência de Alertas:** Alertas são escritos no BD (`TableAlert`) em tempo real via `ExtensionAlert.raiseAlert()`, não dependem do scan terminar.

---

## 4. Preservação de Dados Entre Sessões

### 4.1 O que Persiste (Arquivo `.session`)
- `Session` metadata (nome, descrição, ID)
- `SiteMap` completo (hosts, paths, URLs, hierarquia)
- `HistoryReference` — todas mensagens HTTP (request/response)
- `Alerts` — todos alertas com evidências
- `Contexts` — include/exclude regex, auth, technology, parsers
- `Tags` — tags de mensagens e alertas
- `Session URLs` — exclusões proxy/scan/spider
- `StructuralNodeModifiers` — data-driven nodes

### 4.2 O que NÃO Persiste
- Scans ativos em andamento (Spider/Active Scan) — perdidos ao fechar
- Filas de scan passivo não processadas
- Estado de UI (abas abertas, layouts, seleções)
- Cache em memória (HttpMessage bodies não salvos se low-memory)

### 4.3 Snapshot vs Save
| Operação | Arquivo | Uso |
|----------|---------|-----|
| `saveSession` | `<name>.session` | Sobrescreve sessão atual |
| `snapshotSession` | `<name>-<timestamp>.session` | Cópia ponto-a-ponto (histórico) |

---

## 5. APIs para Consulta de Métricas (CyberTrace Dashboard)

### 5.1 Endpoints Recomendados

| Métrica | Endpoint | Exemplo Response |
|---------|----------|------------------|
| Sites analisados | `GET /JSON/core/view/sites/` | `{"sites": ["https://exemplo.com", "https://api.exemplo.com"]}` |
| Vulnerabilidades total | `GET /JSON/core/view/numberOfAlerts/` | `{"numberOfAlerts": "42"}` |
| Vulnerabilidades por risco | `GET /JSON/core/view/alertsSummary/` | `{"high": "5", "medium": "12", "low": "18", "info": "7"}` |
| Scans ativos | `GET /JSON/core/view/activeActions/` | `{"activeActions": ["Active Scan: exemplo.com", "Spider: api.exemplo.com"]}` |
| Scans concluídos (session) | `GET /JSON/ascan/view/scans/` + `GET /JSON/spider/view/scans/` | Lista com status |
| Progresso scan atual | `GET /JSON/ascan/view/status/?scanId=1` | `{"status": "Running", "progress": 45, "hostsCompleted": 3, "hostsTotal": 7}` |

### 5.2 Polling vs Push
- **Polling:** Cliente faz `GET` periódico (ex: a cada 2s) — simples, funciona com REST
- **Push (WebSocket):** ZAP não tem WebSocket nativo para progresso; usar polling
- **EventBus interno:** Apenas para Java; não exposto via API

---

## 6. Atualização de Indicadores Sem Bloquear UI

### 6.1 Padrão ZAP (Swing EDT)
```java
// Em thread de scan (NÃO EDT)
SwingUtilities.invokeLater(() -> {
    // Atualiza componente Swing
    dashboard.updateKpi("vulnerabilidades", count);
});

// Ou via EventQueue.invokeAndWait() se precisa retorno síncrono
```

### 6.2 Para CyberTrace (Nova UI)
- **Opção A: Polling REST** — Frontend faz `fetch()` periódico para API ZAP
- **Opção B: WebSocket Proxy** — Middleware expõe EventBus via WebSocket
- **Opção C: Server-Sent Events (SSE)** — Endpoint `/api/events` com stream

**Recomendação:** Polling REST simples (2-5s) para MVP; SSE para tempo real futuro.

---

## 7. Evitar Métricas Falsas

| Armadilha | Problema | Solução |
|-----------|----------|---------|
| Contar todos `SiteNode` | Inclui paths/URLs, não só hosts | Contar apenas `root.getChildren()` (hosts) |
| Contar `Alert` types | Mesma vuln em 10 URLs = 1 tipo | Contar instâncias (`TableAlert.getAlerts()`) |
| Incluir `FALSE_POSITIVE` | Inflando contagem | Filtrar `confidence != 0` |
| Incluir fora de scope | Hosts não autorizados | Filtrar `isIncludedInScope()` |
| Contar scans parados | "Análises concluídas" ≠ scans parados | Filtrar `STATUS_COMPLETED` apenas |
| Duplicar Spider + Active | Mesmo host scanado 2x = 2 sites | Unificar por host (base URL) |

---

## 8. Sessões — Criação, Abertura, Armazenamento, Recuperação

### 8.1 Fluxo de Criação
```java
// Nova sessão limpa
Model.getSingleton().newSession();
// Cria Session novo + contexto default "Default Context"
// Abre BD untitled (zapdb.copyN)

// Ou via API
core.action.newSession?name=minha_sessao&overwrite=true
```

### 8.2 Fluxo de Abertura
```java
// Via Model
Model.getSingleton().openSession("/path/to/sessao.session");
// Carrega config.xml + BD HSQLDB + reconstrói SiteMap + History + Alerts + Contexts

// Via API
core.action.loadSession?name=/path/to/sessao.session
```

### 8.3 Armazenamento Físico
```
~/.ZAP/
├── config.xml                    # Configurações globais
├── session/
│   ├── minha_sessao.session      # XML metadata
│   ├── minha_sessao.data         # HSQLDB data
│   ├── minha_sessao.script       # HSQLDB schema
│   ├── minha_sessao.properties   # HSQLDB props
│   ├── minha_sessao.backup       # Backup
│   └── minha_sessao.lobs         # Large objects (BLOBs)
├── contexts/
│   └── context_<id>.context      # Contextos exportados
└── policies/
    └── policy_<name>.policy      # Scan policies
```

### 8.4 Recuperação de Dados Históricos
```java
// Listar sessões salvas
File sessionDir = new File(Constant.getInstance().FOLDER_SESSION);
File[] sessions = sessionDir.listFiles((d, n) -> n.endsWith(".session"));

// Para cada, ler metadata sem abrir BD completo
ZapXmlConfiguration config = new ZapXmlConfiguration(sessionFile);
String name = config.getString("sessionName");
long id = config.getLong("sessionId");
String desc = config.getString("sessionDesc");
```

---

## 9. Histórico — Mensagens HTTP

### 9.1 Consulta via Model
```java
TableHistory tableHistory = Model.getSingleton().getDb().getTableHistory();
long sessionId = Model.getSingleton().getSession().getSessionId();

// IDs de mensagens proxied + user
List<Integer> historyIds = tableHistory.getHistoryIdsOfHistType(
    sessionId,
    HistoryReference.TYPE_PROXIED,
    HistoryReference.TYPE_ZAP_USER
);

// Carregar mensagens (lazy)
for (int id : historyIds) {
    HistoryReference ref = new HistoryReference(id);
    HttpMessage msg = ref.getHttpMessage(); // Carrega do BD
    // msg.getRequestHeader(), msg.getResponseBody(), etc.
}
```

### 9.2 Consulta via API
```
GET /JSON/core/view/messages/?baseurl=https://exemplo.com&start=0&count=100
GET /JSON/core/view/message/?id=123
GET /JSON/core/view/messagesById/?ids=123,124,125
GET /JSON/core/other/messagesHar/?baseurl=https://exemplo.com
```

### 9.3 Filtros Comuns
- Por URL base (`baseurl`)
- Por tipo histórico (`historyType` — não exposto diretamente na API core, mas via `messages` filtrando `method`/`url`)
- Por tag (via `TableTag`)

---

## 10. Referências de Código

| Funcionalidade | Arquivo | Linha/Classe |
|----------------|---------|--------------|
| Session lifecycle | `Session.java` | 181, 306, 630, 707 |
| SiteMap / Sites | `SiteMap.java` / `SiteNode.java` | - |
| TableAlert | `TableAlert.java` | - |
| TableHistory | `TableHistory.java` | - |
| Alert model | `Alert.java` | 95 |
| SpiderScan status | `SpiderScan.java` | - |
| ActiveScan status | `ActiveScan.java` | - |
| ExtensionSpider2 | `ExtensionSpider2.java` | 674 (getAllScans) |
| ExtensionActiveScan | `ExtensionActiveScan.java` | 786 (getAllScans) |
| CoreAPI views | `CoreAPI.java` | 369 (VIEW_SITES, VIEW_ALERTS, etc.) |
| AlertAPI | `AlertAPI.java` | - |
| SpiderAPI | `SpiderAPI.java` | - |
| ActiveScanAPI | `ActiveScanAPI.java` | - |
| Model.getDb() | `Model.java` | 250 |
| Session.getSiteTree() | `Session.java` | 249 |