# CyberTrace — Auditoria Técnica: Motor de Segurança (Spider, Passive Scan, Active Scan, Alertas)

## 1. Spider — Descoberta de URLs

### 1.1 Arquitetura
**Add-on:** `zap-extensions/addOns/spider/`
**Classe principal:** `ExtensionSpider2.java` (`org.zaproxy.addon.spider`)

| Componente | Arquivo | Responsabilidade |
|------------|---------|------------------|
| `ExtensionSpider2` | `ExtensionSpider2.java:60` | Entry point, hook, API, UI, ScanController |
| `SpiderScanController` | `SpiderScanController.java` | Gerencia múltiplos scans concorrentes |
| `SpiderScan` | `SpiderScan.java` | Representa um scan individual |
| `SpiderThread` | `SpiderThread.java` | Thread de execução do crawl |
| `SpiderParser` | `parser/SpiderParser.java` | Interface para parsers de conteúdo |
| `FetchFilter` | `filters/FetchFilter.java` | Decide se URL deve ser requisitada |
| `ParseFilter` | `filters/ParseFilter.java` | Decide se conteúdo deve ser parseado |

### 1.2 Fluxo de Descoberta

```
SpiderScan.start()
    ↓
SpiderThread.run()  [Thread dedicada]
    ↓
Seed URLs (Target: SiteNode, Context, ou URI customizada)
    ↓
FetchFilter.accept(uri) → Sim?
    ↓
HttpSender.sendAndReceive(HttpMessage)  [Via Proxy]
    ↓
Response recebida → HistoryReference criado → SiteMap.addPath()
    ↓
ParseFilters.accept(response) → Sim?
    ↓
Parsers (Html, Script, CSS, JSON, XML, Sitemap, robots.txt, etc.)
    ↓
Novas URLs extraídas → Fila de trabalho (BFS)
    ↓
Repete até fila vazia ou stop/pause
```

### 1.3 Parsers Implementados
| Parser | Arquivo | Tipo de Conteúdo |
|--------|---------|------------------|
| `SpiderHtmlParser` | `parser/SpiderHtmlParser.java` | HTML (links, forms, iframes, meta refresh) |
| `SpiderScriptParser` | `parser/SpiderScriptParser.java` | JavaScript (URLs em strings, fetch, axios) |
| `SpiderCssParser` | `parser/SpiderCssParser.java` | CSS (@import, url()) |
| `SpiderJsonParser` | `parser/SpiderJsonParser.java` | JSON (valores de string que parecem URLs) |
| `SpiderXmlParser` | `parser/SpiderXmlParser.java` | XML genérico |
| `SpiderSitemapXmlParser` | `parser/SpiderSitemapXmlParser.java` | sitemap.xml |
| `SpiderRobotstxtParser` | `parser/SpiderRobotstxtParser.java` | robots.txt |
| `SpiderRedirectParser` | `parser/SpiderRedirectParser.java` | Headers Location, meta refresh |
| `DsStoreParser` | `parser/DsStoreParser.java` | .DS_Store |
| `SvgHrefParser` | `parser/SvgHrefParser.java` | SVG xlink:href |

### 1.4 Filtros
| Filtro | Arquivo | Função |
|--------|---------|--------|
| `HttpPrefixFetchFilter` | `filters/HttpPrefixFetchFilter.java` | Limita a sub-árvore (prefixo URI) |
| `DefaultFetchFilter` | `filters/DefaultFetchFilter.java` | Scope, exclusões, max depth, max children |
| `MaxChildrenFetchFilter` | `filters/MaxChildrenFetchFilter.java` | Limite de filhos por nó |
| `DefaultParseFilter` | `filters/DefaultParseFilter.java` | Content-Type, tamanho, exclusões |
| `MaxChildrenParseFilter` | `filters/MaxChildrenParseFilter.java` | Limite de parse por nó |

### 1.5 Configuração: `SpiderParam.java`
- `maxDepth`, `maxChildren`, `threadCount`, `delayInMs`
- `parseComments`, `parseRobotsTxt`, `parseSitemapXml`, `parseSVNEntries`, `parseGitEntries`
- `requestWaitTime`, `randomOrder`, `followRedirects`
- `excludeRegexs` (session-level + custom)

### 1.6 API: `SpiderAPI.java`
Endpoints principais:
- `spider.action.scan(url, contextName, userName, recurse, subtreeOnly)`
- `spider.action.scanAsUser(...)`
- `spider.action.stop(scanId)`, `spider.action.pause(scanId)`, `spider.action.resume(scanId)`
- `spider.view.status(scanId)`, `spider.view.results(scanId)`, `spider.view.fullResults(scanId)`
- `spider.view.excludedFromSpider`, `spider.action.addExcludedFromSpider(regex)`

### 1.7 Integração com Sessão
- `Session.getExcludeFromSpiderRegexs()` / `addExcludeFromSpiderRegex()`
- `Target` encapsula: `SiteNode` inicial, `Context`, `User`, `recurse`, `customConfigurations`
- `StructuralSiteNode` para nós da árvore estrutural

---

## 2. Passive Scan — Análise Passiva

### 2.1 Arquitetura
**Pacote:** `org.zaproxy.zap.extension.pscan`
**Classe principal:** `ExtensionPassiveScan.java` (`ExtensionPassiveScan.java:39`)

| Componente | Arquivo | Responsabilidade |
|------------|---------|------------------|
| `ExtensionPassiveScan` | `ExtensionPassiveScan.java` | Gerencia regras, controller, API, policy panel |
| `PassiveScanRuleManager` | `PassiveScanRuleManager.java` | Registry de `PassiveScanner` / `PluginPassiveScanner` |
| `PassiveController` | `PassiveController.java` | Fila de mensagens para scan passivo |
| `PassiveScanThread` | `PassiveScanThread.java` | Threads de execução (pool) |
| `PassiveScanTask` | `PassiveScanTask.java` | Unidade de trabalho (mensagem + regras) |
| `PluginPassiveScanner` | `PluginPassiveScanner.java` | Wrapper para regras plugáveis (add-ons) |
| `PassiveScanner` | `PassiveScanner.java` | Interface base para regras customizadas |

### 2.2 Fluxo de Análise Passiva

```
ProxyListener (ordem: ProxyListenerLog + 1)
    ↓
onHttpResponseSend(HttpMessage msg)
    ↓
PassiveController.queue(msg)  [Adiciona à fila]
    ↓
PassiveScanThread (pool) consome fila
    ↓
Para cada PluginPassiveScanner habilitado:
    scanner.scanHttpResponseReceive(msg, sourceHistoryId)
    ↓
Se alerta gerado → ExtensionAlert.raiseAlert(Alert)
    ↓
Alerta persistido em TableAlert + associado ao HistoryReference
```

### 2.3 Regras de Passive Scan (pscanrules add-on)
**Localização:** `zap-extensions/addOns/pscanrules/src/main/java/org/zaproxy/zap/extension/pscanrules/`

Exemplos (80+ regras):
- `ContentSecurityPolicyScanRule` — CSP headers
- `CookieSecureFlagScanRule` — Cookie Secure flag
- `CookieHttpOnlyScanRule` — Cookie HttpOnly flag
- `CookieSameSiteScanRule` — Cookie SameSite
- `CrossDomainMisconfigurationScanRule` — crossdomain.xml
- `DirectoryBrowsingScanRule` — Directory listing
- `InformationDisclosureDebugErrorsScanRule` — Stack traces, errors
- `HashDisclosureScanRule` — Hashes em resposta
- `HeartBleedScanRule` — OpenSSL Heartbleed
- `ServerLeaksVersionScanRule` — Server header version

### 2.4 Configuração: `PassiveScanParam.java`
- `enabled` (global)
- `alertThreshold` por regra: `OFF`, `LOW`, `MEDIUM`, `HIGH`, `DEFAULT`
- `maxAlertsPerRule`, `maxBodySizeToScan`
- `scanResponseHeaders`, `scanRequestHeaders`, `scanResponseBody`

### 2.5 API: `PassiveScanAPI.java`
- `pscan.action.scan(url, recurse, inScopeOnly, scanPolicyName, contextName, userName)`
- `pscan.action.enableAllScanners()`, `pscan.action.disableAllScanners()`
- `pscan.action.enableScanner(id)`, `pscan.action.disableScanner(id)`
- `pscan.action.setScannerAlertThreshold(id, threshold)`
- `pscan.view.recordsToScan`, `pscan.view.scanners`

---

## 3. Active Scan — Testes Ativos de Vulnerabilidades

### 3.1 Arquitetura
**Pacote:** `org.zaproxy.zap.extension.ascan`
**Classe principal:** `ExtensionActiveScan.java` (`ExtensionActiveScan.java:65`)

| Componente | Arquivo | Responsabilidade |
|------------|---------|------------------|
| `ExtensionActiveScan` | `ExtensionActiveScan.java` | Hook, UI, ScanController, PolicyManager, API |
| `ActiveScanController` | `ActiveScanController.java` | Gerencia scans ativos concorrentes |
| `ActiveScan` | `ActiveScan.java` | Representa um scan ativo individual |
| `AttackModeScanner` | `AttackModeScanner.java` | Scan contínuo no modo Attack |
| `HostProcess` | `org/parosproxy/paros/core/scanner/HostProcess.java` | Processa um host (threads por host) |
| `Scanner` | `org/parosproxy/paros/core/scanner/Scanner.java` | Orquestra plugins de scan por host |
| `Plugin` | `org/parosproxy/paros/core/scanner/Plugin.java` | Interface base para scan rules |
| `Variant` | `org/parosproxy/paros/core/scanner/Variant*.java` | Vetores de ataque (query, body, header, cookie, JSON, XML, etc.) |

### 3.2 Fluxo de Active Scan

```
ExtensionActiveScan.startScan(Target)
    ↓
ActiveScanController.startScan(name, target, user, contextObjects)
    ↓
ActiveScan criado → ActiveScanPanel.scannerStarted() [UI]
    ↓
ActiveScan.run() [Thread dedicada]
    ↓
Target → StructuralNode(s) → SiteNode(s) em scope
    ↓
Para cada nó (URL + método + parâmetros):
    HostProcess.processHost()
    ↓
Scanner.scanHost()
    ↓
Para cada Variant (vetor de ataque):
    Variant.getVariants(HttpMessage) → Lista de mensagens mutadas
    ↓
Para cada Plugin (scan rule) habilitado na política:
    Plugin.scan(Scanner, HttpMessage, parent)
    ↓
Plugin envia requests mutados → Analisa respostas
    ↓
Se vulnerabilidade → Alert.raiseAlert(Alert)
    ↓
Alerta → ExtensionAlert → TableAlert + HistoryReference
```

### 3.3 Variants (Vetores de Ataque)
| Variant | Arquivo | Alvo |
|---------|---------|------|
| `VariantURLQuery` | `VariantURLQuery.java` | Query string parameters |
| `VariantFormQuery` | `VariantFormQuery.java` | POST form body |
| `VariantJSONQuery` | `VariantJSONQuery.java` | JSON body |
| `VariantXMLQuery` | `VariantXMLQuery.java` | XML body |
| `VariantHeader` | `VariantHeader.java` | HTTP Headers |
| `VariantCookie` | `VariantCookie.java` | Cookies |
| `VariantURLPath` | `VariantURLPath.java` | Path segments |
| `VariantMultipartFormParameters` | `VariantMultipartFormParameters.java` | Multipart form |
| `VariantGWTQuery` | `VariantGWTQuery.java` | GWT RPC |
| `VariantODataIdQuery` / `VariantODataFilterQuery` | `VariantOData*.java` | OData |
| `VariantScript` | `VariantScript.java` | Scripts customizados |

### 3.4 Scan Rules (Active) — ascanrules add-on
**Localização:** `zap-extensions/addOns/ascanrules/src/main/java/org/zaproxy/zap/extension/ascanrules/`

150+ regras organizadas por categoria:
- **Injection**: SQLi, XSS, Command Injection, LDAP, XPath, NoSQL
- **Broken Auth**: Weak passwords, session fixation, credential stuffing
- **Sensitive Data**: PII, credit cards, keys in code
- **XXE**: XML External Entity
- **SSRF**: Server-Side Request Forgery
- **RCE**: Deserialization, template injection, SpEL, OGNL
- **Security Headers**: CSP, HSTS, X-Frame-Options, Referrer-Policy
- **Crypto**: Weak SSL/TLS, weak hashes, padding oracle

Cada regra estende `Plugin` / `AbstractAppParamPlugin` / `AbstractHostPlugin` e implementa `scan()`.

### 3.5 Políticas de Scan: `ScanPolicy.java` + `PolicyManager.java`
- `ScanPolicy` define: regras habilitadas, thresholds, parâmetros por regra
- `PolicyManager` gerencia políticas (template, custom, import/export)
- `PluggableScanPolicyManager` permite provedores externos de políticas
- UI: `PolicyManagerDialog`, `PolicyDialog`, `CustomScanDialog`

### 3.6 Configuração: `ScannerParam.java` + `OptionsScannerPanel.java`
- `maxThreadsPerHost`, `maxScanningThreads`, `delayInMs`
- `handleAntiCSRFTokens`, `injectPluginIdInHeader`
- `attackStrength` (LOW/MEDIUM/HIGH/INSANE), `alertThreshold`
- `defaultPolicy`, `promptForPolicy`

### 3.7 Modos de Operação (`Control.Mode`)
| Modo | Active Scan Permitido? |
|------|------------------------|
| `safe` | **Não** — lança `InvalidParameterException` |
| `protected` | Apenas alvos **em scope** |
| `standard` | Sim |
| `attack` | Sim + `AttackModeScanner` contínuo |

### 3.8 API: `ActiveScanAPI.java`
- `ascan.action.scan(url, recurse, inScopeOnly, scanPolicyName, method, postData, contextName, userName)`
- `ascan.action.scanAsUser(...)`
- `ascan.action.stop(scanId)`, `pause(scanId)`, `resume(scanId)`, `remove(scanId)`
- `ascan.view.status(scanId)`, `ascan.view.scans()`, `ascan.view.results(scanId)`
- `ascan.view.excludedFromScan`, `ascan.action.addExcludedFromScan(regex)`
- `ascan.action.importScanPolicy(file)`, `ascan.action.exportScanPolicy(name, file)`

---

## 4. Alertas e Vulnerabilidades

### 4.1 Modelo: `Alert.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java:95`

```java
public class Alert implements Comparable<Alert> {
    // Identificação
    int alertId;           // PK no BD
    int pluginId;          // ID da regra que gerou
    String alertRef;       // Ref única (pluginId + qualificador)
    String name;           // Nome da vulnerabilidade
    
    // Classificação
    int risk;              // INFO=0, LOW=1, MEDIUM=2, HIGH=3
    int confidence;        // FALSE_POSITIVE=0, LOW=1, MEDIUM=2, HIGH=3, USER_CONFIRMED=4
    Source source;         // ACTIVE, PASSIVE, MANUAL, TOOL, UNKNOWN
    
    // Detalhes técnicos
    String uri;            // URL afetada
    String param;          // Parâmetro vulnerável
    String attack;         // Payload/ataque usado
    String evidence;       // Evidência na resposta
    String inputVector;    // Vetor de entrada (query, body, header, etc.)
    int cweId;             // CWE ID (ex: 79 para XSS)
    int wascId;            // WASC ID
    
    // Descrição e remediação
    String description;
    String solution;
    String reference;
    String otherInfo;
    
    // Contexto
    int historyId;         // Link para HistoryReference
    HistoryReference historyRef;
    String method;         // HTTP method
    String nodeName;       // Nome do nó no SiteMap
    Map<String, String> tags;  // Tags customizadas (ex: CWE-79 URL)
    Boolean systemic;      // Se é alerta sistêmico
}
```

### 4.2 Criação de Alertas

**Via Passive Scan:**
```java
// Em PluginPassiveScanner.scanHttpResponseReceive()
Alert alert = new AlertBuilder()
    .setPluginId(this.getPluginId())
    .setRisk(Alert.RISK_HIGH)
    .setConfidence(Alert.CONFIDENCE_MEDIUM)
    .setName("Cross Site Scripting (Reflected)")
    .setDescription("...")
    .setUri(msg.getRequestHeader().getURI().toString())
    .setParam(paramName)
    .setAttack(payload)
    .setEvidence(evidence)
    .setSolution("...")
    .setReference("https://owasp.org/...")
    .setCweId(79)
    .setWascId(8)
    .setSource(Alert.Source.PASSIVE)
    .setHistoryRef(msg.getHistoryRef())
    .build();
ExtensionAlert.raiseAlert(alert);
```

**Via Active Scan:**
```java
// Em Plugin.scan()
Alert alert = new Alert(pluginId, risk, confidence, name);
alert.setDetail(description, uri, param, attack, otherInfo, solution, reference, evidence, cweId, wascId, msg);
ExtensionAlert.raiseAlert(alert);
```

### 4.3 Persistência: `RecordAlert.java` + `TableAlert.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/db/RecordAlert.java:1`

Tabela `ALERTS`:
| Coluna | Tipo | Descrição |
|--------|------|-----------|
| ALERT_ID | INTEGER PK | Auto-increment |
| SESSION_ID | BIGINT | FK para SESSIONS |
| PLUGIN_ID | INTEGER | ID da regra |
| ALERT_REF | VARCHAR | Referência única |
| ALERT | VARCHAR | Nome (legacy) |
| NAME | VARCHAR | Nome da vulnerabilidade |
| RISK | INTEGER | 0-3 |
| CONFIDENCE | INTEGER | 0-4 |
| DESCRIPTION | LONGVARCHAR | Descrição |
| URI | VARCHAR | URL |
| PARAM | VARCHAR | Parâmetro |
| ATTACK | LONGVARCHAR | Payload |
| OTHER_INFO | LONGVARCHAR | Info extra |
| SOLUTION | LONGVARCHAR | Solução |
| REFERENCE | LONGVARCHAR | Referências |
| EVIDENCE | LONGVARCHAR | Evidência |
| CWE_ID | INTEGER | CWE |
| WASC_ID | INTEGER | WASC |
| SOURCE_ID | INTEGER | Enum Source |
| METHOD | VARCHAR | HTTP Method |
| INPUT_VECTOR | VARCHAR | Input vector |
| ALERT_TAGS | LONGVARCHAR | JSON tags |
| NODE_NAME | VARCHAR | SiteMap node name |
| SYSTEMIC | BOOLEAN | Alerta sistêmico |
| HISTORY_ID | INTEGER | FK HISTORY |
| SOURCE_HISTORY_ID | INTEGER | History ID origem |

### 4.4 Consulta de Alertas

**Via API (CoreAPI / AlertAPI):**
- `core.view.alerts(baseurl, start, count, riskId)` — paginado
- `core.view.alertsSummary(baseurl)` — contagem por risco
- `core.view.numberOfAlerts(baseurl, riskId)` — total
- `alert.view.alert(id)` — detalhe completo

**Via Model/UI:**
```java
// Todos alertas da sessão
List<Alert> alerts = Model.getSingleton().getDb().getTableAlert().getAlerts(sessionId);

// Filtrados por risco
List<Alert> highAlerts = alerts.stream().filter(a -> a.getRisk() == Alert.RISK_HIGH).toList();

// Por contexto (ExtensionReports.isIncluded)
boolean included = ExtensionReports.isIncluded(reportData, alertNode);
```

### 4.5 Deduplicação
- `Alert.compareTo()` e `equals()` comparam: `pluginId`, `alertRef`, `risk`, `confidence`, `name`, `method`, `uri`/`nodeName`, `param`, `evidence`, `inputVector`, `attack`
- `AlertParam.setMergeRelatedAlerts(true)` — mescla alertas relacionados em relatórios
- `AlertParam.setMaximumAlertInstances(n)` — limite por regra em relatórios

---

## 5. Sites / SiteMap — Organização de Hosts e URLs

### 5.1 Modelo: `SiteMap.java` + `SiteNode.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/model/SiteMap.java:1`

```
SiteMap (raiz)
    └── SiteNode (Host: exemplo.com)
            └── SiteNode (Path: /app)
                    └── SiteNode (Path: /login)
                            └── SiteNode (URL completa com parâmetros)
                                    └── HistoryReference (mensagem HTTP)
```

### 5.2 SiteNode
**Caminho:** `zap/src/main/java/org/parosproxy/paros/model/SiteNode.java:1`

| Campo | Descrição |
|-------|-----------|
| `historyReference` | Link para `HistoryReference` (mensagem HTTP) |
| `nodeName` | Nome do nó (path segment ou URL completa) |
| `hierarchicNodeName` | Nome hierárquico (ex: `https://exemplo.com/app/login?param=1`) |
| `includedInScope` / `excludedFromScope` | Flags de scope (contextos) |
| `children` | Sub-nós (TreeNode) |

### 5.3 Operações Principais
```java
// Adicionar caminho (Spider, Proxy, Scanner)
SiteNode sn = siteMap.addPath(historyRef, httpMessage);

// Buscar nó
SiteNode sn = siteMap.findNode(uri, method, postData);

// Nós em scope
List<SiteNode> inScope = session.getNodesInScopeFromSiteTree();
List<SiteNode> topInScope = session.getTopNodesInScopeFromSiteTree();

// Por contexto
List<SiteNode> inContext = session.getNodesInContextFromSiteTree(context);
```

### 5.4 Scope (Em Escopo)
Definido por `Context`:
- `Context.addIncludeInContextRegex(regex)` — URLs incluídas
- `Context.addExcludeFromContextRegex(regex)` — URLs excluídas
- `Context.setInScope(true)` — contexto ativo para scope
- `Session.isInScope(url)` → verifica todos contextos em scope

---

## 6. Histórico — Mensagens HTTP

### 6.1 HistoryReference
**Caminho:** `zap/src/main/java/org/parosproxy/paros/model/HistoryReference.java:1`

| Campo | Descrição |
|-------|-----------|
| `historyId` | PK único |
| `historyType` | PROXIED=1, ZAP_USER=2, SPIDER=3, SCANNER=4, etc. |
| `uri` | URL da requisição |
| `method` | HTTP Method |
| `statusCode` | Response status |
| `requestHeader/Body` | Referência ao BD (lazy load) |
| `responseHeader/Body` | Referência ao BD (lazy load) |
| `tags` | Tags associadas |
| `alerts` | Alertas vinculados (lazy load via `loadAlerts()`) |

### 6.2 Tipos de Histórico (`HistoryReference.TYPE_*`)
| Constante | Valor | Origem |
|-----------|-------|--------|
| `TYPE_PROXIED` | 1 | Proxy interceptado |
| `TYPE_ZAP_USER` | 2 | Manual Request Editor |
| `TYPE_SPIDER` | 3 | Spider tradicional |
| `TYPE_SCANNER` | 4 | Active Scan |
| `TYPE_SPIDER_AJAX` | 5 | Ajax Spider |
| `TYPE_BRUTE_FORCE` | 6 | Forced Browse |
| `TYPE_CLIENT_SPIDER` | 7 | Client-side spider |

### 6.3 Persistência: `TableHistory.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/db/TableHistory.java:1`

Armazena em BLOBs (request/response headers + body) + metadados indexados.

### 6.4 API: `CoreAPI.java`
- `core.view.message(id)` — mensagem completa (req/resp)
- `core.view.messages(baseurl, start, count)` — paginado
- `core.view.messagesById(ids)` — por IDs
- `core.view.numberOfMessages(baseurl)` — contagem
- `core.other.messageHar(id)` — HAR de uma mensagem
- `core.other.messagesHar(baseurl, start, count)` — HAR múltiplo

---

## 7. Resumo de APIs para Integração CyberTrace

| Funcionalidade | Endpoint API | Parâmetros Principais |
|----------------|--------------|----------------------|
| **Iniciar Spider** | `spider.action.scan` | `url`, `contextName`, `userName`, `recurse`, `subtreeOnly` |
| **Status Spider** | `spider.view.status` | `scanId` |
| **Resultados Spider** | `spider.view.results` | `scanId` |
| **Iniciar Active Scan** | `ascan.action.scan` | `url`, `recurse`, `inScopeOnly`, `scanPolicyName`, `contextName`, `userName` |
| **Status Active Scan** | `ascan.view.status` | `scanId` |
| **Resultados Active Scan** | `ascan.view.results` | `scanId` |
| **Passive Scan** | `pscan.action.scan` | `url`, `recurse`, `inScopeOnly`, `scanPolicyName` |
| **Alertas (todos)** | `core.view.alerts` | `baseurl`, `start`, `count`, `riskId` |
| **Resumo Alertas** | `core.view.alertsSummary` | `baseurl` |
| **Contagem Alertas** | `core.view.numberOfAlerts` | `baseurl`, `riskId` |
| **Sites** | `core.view.sites` | — |
| **URLs de site** | `core.view.urls` | `baseurl` |
| **Mensagens** | `core.view.messages` | `baseurl`, `start`, `count` |
| **Sessão (nova)** | `core.action.newSession` | `name`, `overwrite` |
| **Sessão (salvar)** | `core.action.saveSession` | `name`, `overwrite` |
| **Relatório HTML** | `core.other.htmlreport` | — |
| **Relatório JSON** | `core.other.jsonreport` | — |
| **Relatório XML** | `core.other.xmlreport` | — |
| **Relatório MD** | `core.other.mdreport` | — |

---

## 8. Referências de Código

| Funcionalidade | Arquivo | Linha/Classe |
|----------------|---------|--------------|
| Spider Extension | `ExtensionSpider2.java` | 60 |
| Spider Scan | `SpiderScan.java` | - |
| Spider Thread | `SpiderThread.java` | - |
| Spider Parsers | `parser/SpiderParser.java` | interface |
| Passive Scan Extension | `ExtensionPassiveScan.java` | 39 |
| Passive Controller | `PassiveController.java` | - |
| Passive Scanner | `PluginPassiveScanner.java` | - |
| Active Scan Extension | `ExtensionActiveScan.java` | 65 |
| Active Scan Controller | `ActiveScanController.java` | - |
| Active Scan | `ActiveScan.java` | - |
| Scanner Core | `Scanner.java` | - |
| Host Process | `HostProcess.java` | - |
| Variants | `Variant*.java` | - |
| Alert Model | `Alert.java` | 95 |
| Alert Persistence | `RecordAlert.java` / `TableAlert.java` | - |
| SiteMap | `SiteMap.java` | - |
| SiteNode | `SiteNode.java` | - |
| HistoryReference | `HistoryReference.java` | - |
| TableHistory | `TableHistory.java` | - |
| Scan Policy | `ScanPolicy.java` / `PolicyManager.java` | - |