# CyberTrace — Índice de Referência de Arquivos, Classes, Métodos, APIs e Add-ons

## 1. Core ZAP — Arquitetura e Inicialização

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| Main Entry Point | `zap/src/main/java/org/zaproxy/zap/ZAP.java` | `main(String[])` | 82 |
| Process Types | `zap/src/main/java/org/zaproxy/zap/ZAP.java` | `enum ProcessType` | 51 |
| Event Bus | `zap/src/main/java/org/zaproxy/zap/ZAP.java` | `getEventBus()` | 164 |
| GUI Bootstrap | `zap/src/main/java/org/zaproxy/zap/GuiBootstrap.java` | `start()` | 79 |
| GUI Init | `zap/src/main/java/org/zaproxy/zap/GuiBootstrap.java` | `init()` | 131 |
| Control+View Init | `zap/src/main/java/org/zaproxy/zap/GuiBootstrap.java` | `initControlAndPostViewInit()` | 228 |
| CLI Bootstrap | `zap/src/main/java/org/zaproxy/zap/CommandLineBootstrap.java` | `start()` | 47 |
| Headless Bootstrap | `zap/src/main/java/org/zaproxy/zap/HeadlessBootstrap.java` | `start()` | - |
| ZapBootstrap Base | `zap/src/main/java/org/zaproxy/zap/ZapBootstrap.java` | `initModel()` | - |

---

## 2. Model — Sessão, SiteMap, Histórico, Contexto

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| Model Singleton | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `getSingleton()` | 220 |
| Model Init | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `init(ControlOverrides)` | 202 |
| Nova Sessão | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `newSession()` | 142 |
| Abrir Sessão | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `openSession(String)` | 151 |
| Salvar Sessão | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `saveSession(String)` | 171 |
| Snapshot Sessão | `zap/src/main/java/org/parosproxy/paros/model/Model.java` | `snapshotSession(String)` | 188 |
| Session Class | `zap/src/main/java/org/parosproxy/paros/model/Session.java` | `Session(Model)` | 181 |
| Session Open | `zap/src/main/java/org/parosproxy/paros/model/Session.java` | `open(String)` | 306 |
| Session Save | `zap/src/main/java/org/parosproxy/paros/model/Session.java` | `save(String)` | 630 |
| Session Snapshot | `zap/src/main/java/org/parosproxy/paros/model/Session.java` | `snapshot(String)` | 707 |
| SiteMap | `zap/src/main/java/org/parosproxy/paros/model/SiteMap.java` | `createTree(Model)` | - |
| SiteNode | `zap/src/main/java/org/parosproxy/paros/model/SiteNode.java` | `addPath(HistoryReference)` | - |
| HistoryReference | `zap/src/main/java/org/parosproxy/paros/model/HistoryReference.java` | `getHttpMessage()` | - |
| Context | `zap/src/main/java/org/zaproxy/zap/model/Context.java` | `Context(Session, int)` | - |
| Context Include/Exclude | `zap/src/main/java/org/zaproxy/zap/model/Context.java` | `addIncludeInContextRegex()` | - |
| Session URLs (Exclude) | `zap/src/main/java/org/parosproxy/paros/model/Session.java` | `setExcludeFromProxyRegexs()` | 1019 |

---

## 3. Control — Orquestração, Menus, Extensões

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| Control Singleton | `zap/src/main/java/org/parosproxy/paros/control/Control.java` | `getSingleton()` | - |
| Control Init | `zap/src/main/java/org/parosproxy/paros/control/Control.java` | `initSingletonWithView()` | - |
| MenuFileControl | `zap/src/main/java/org/parosproxy/paros/control/MenuFileControl.java` | `openSession()` | - |
| ExtensionLoader | `zap/src/main/java/org/zaproxy/zap/control/ExtensionLoader.java` | `getExtension(Class)` | - |
| AddOnLoader | `zap/src/main/java/org/zaproxy/zap/control/AddOnLoader.java` | `getAddOnCollection()` | - |
| ExtensionFactory | `zap/src/main/java/org/zaproxy/zap/control/ExtensionFactory.java` | `getAddOnLoader()` | - |

---

## 4. View — UI Principal, Workbench, Painéis

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| View Singleton | `zap/src/main/java/org/parosproxy/paros/view/View.java` | `getSingleton()` | - |
| MainFrame | `zap/src/main/java/org/parosproxy/paros/view/MainFrame.java` | `MainFrame()` | - |
| MainMenuBar | `zap/src/main/java/org/parosproxy/paros/view/MainMenuBar.java` | `MainMenuBar()` | - |
| MainToolbarPanel | `zap/src/main/java/org/zaproxy/zap/view/MainToolbarPanel.java` | `MainToolbarPanel()` | - |
| WorkbenchPanel | `zap/src/main/java/org/parosproxy/paros/view/WorkbenchPanel.java` | `WorkbenchPanel()` | 419 |
| Workbench Layouts | `zap/src/main/java/org/parosproxy/paros/view/WorkbenchPanel.java` | `enum Layout` | 94 |
| SiteMapPanel | `zap/src/main/java/org/parosproxy/paros/view/SiteMapPanel.java` | `getTreeSite()` | 385 |
| SiteMapPanel Context Tree | `zap/src/main/java/org/parosproxy/paros/view/SiteMapPanel.java` | `getTreeContext()` | 578 |
| ContextsSitesPanel | `zap/src/main/java/org/zaproxy/zap/view/ContextsSitesPanel.java` | `ContextsSitesPanel()` | - |
| LogPanel (History) | `zap/src/main/java/org/parosproxy/paros/extension/history/LogPanel.java` | `LogPanel()` | - |
| HttpPanelManager | `zap/src/main/java/org/zaproxy/zap/view/HttpPanelManager.java` | `HttpPanelManager()` | - |
| OptionsDialog | `zap/src/main/java/org/parosproxy/paros/view/OptionsDialog.java` | `OptionsDialog()` | - |
| SessionDialog | `zap/src/main/java/org/parosproxy/paros/view/SessionDialog.java` | `SessionDialog()` | - |

---

## 5. Spider — Descoberta de URLs

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| ExtensionSpider2 | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/ExtensionSpider2.java` | `ExtensionSpider2()` | 102 |
| SpiderScanController | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderScanController.java` | `startScan()` | - |
| SpiderScan | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderScan.java` | `SpiderScan()` | - |
| SpiderThread | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderThread.java` | `run()` | - |
| SpiderParser (Interface) | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/parser/SpiderParser.java` | `parse()` | - |
| SpiderHtmlParser | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/parser/SpiderHtmlParser.java` | `parse()` | - |
| FetchFilter (Interface) | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/filters/FetchFilter.java` | `accept(URI)` | - |
| HttpPrefixFetchFilter | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/filters/HttpPrefixFetchFilter.java` | `accept(URI)` | - |
| ParseFilter (Interface) | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/filters/ParseFilter.java` | `accept(HttpMessage)` | - |
| SpiderParam | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderParam.java` | `SpiderParam()` | - |
| SpiderAPI | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderAPI.java` | `handleApiAction()` | - |
| SpiderDialog | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderDialog.java` | `SpiderDialog()` | - |

---

## 6. Passive Scan — Análise Passiva

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| ExtensionPassiveScan | `zap/src/main/java/org/zaproxy/zap/extension/pscan/ExtensionPassiveScan.java` | `ExtensionPassiveScan()` | 39 |
| PassiveScanRuleManager | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanRuleManager.java` | `add(PassiveScanner)` | - |
| PassiveController | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveController.java` | `queue(HttpMessage)` | - |
| PassiveScanThread | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanThread.java` | `run()` | - |
| PassiveScanTask | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanTask.java` | `PassiveScanTask()` | - |
| PluginPassiveScanner | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PluginPassiveScanner.java` | `scanHttpResponseReceive()` | - |
| PassiveScanParam | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanParam.java` | `PassiveScanParam()` | - |
| PassiveScanAPI | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanAPI.java` | `handleApiAction()` | - |
| PassiveScanRules (add-on) | `zap-extensions/addOns/pscanrules/src/main/java/org/zaproxy/zap/extension/pscanrules/` | `*ScanRule.java` | - |

---

## 7. Active Scan — Testes Ativos

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| ExtensionActiveScan | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ExtensionActiveScan.java` | `ExtensionActiveScan()` | 123 |
| ActiveScanController | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ActiveScanController.java` | `startScan()` | - |
| ActiveScan | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ActiveScan.java` | `ActiveScan()` | - |
| AttackModeScanner | `zap/src/main/java/org/zaproxy/zap/extension/ascan/AttackModeScanner.java` | `start()` | - |
| Scanner (Core) | `zap/src/main/java/org/parosproxy/paros/core/scanner/Scanner.java` | `scanHost()` | - |
| HostProcess | `zap/src/main/java/org/parosproxy/paros/core/scanner/HostProcess.java` | `processHost()` | - |
| Plugin (Interface) | `zap/src/main/java/org/parosproxy/paros/core/scanner/Plugin.java` | `scan(Scanner, HttpMessage, Parent)` | - |
| Variant (Base) | `zap/src/main/java/org/parosproxy/paros/core/scanner/Variant.java` | `getVariants(HttpMessage)` | - |
| VariantURLQuery | `zap/src/main/java/org/parosproxy/paros/core/scanner/VariantURLQuery.java` | `getVariants()` | - |
| VariantFormQuery | `zap/src/main/java/org/parosproxy/paros/core/scanner/VariantFormQuery.java` | `getVariants()` | - |
| VariantJSONQuery | `zap/src/main/java/org/parosproxy/paros/core/scanner/VariantJSONQuery.java` | `getVariants()` | - |
| ScannerParam | `zap/src/main/java/org/parosproxy/paros/core/scanner/ScannerParam.java` | `ScannerParam()` | - |
| ScanPolicy | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ScanPolicy.java` | `ScanPolicy()` | - |
| PolicyManager | `zap/src/main/java/org/zaproxy/zap/extension/ascan/PolicyManager.java` | `getPolicy(String)` | - |
| ActiveScanAPI | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ActiveScanAPI.java` | `handleApiAction()` | - |
| CustomScanDialog | `zap/src/main/java/org/zaproxy/zap/extension/ascan/CustomScanDialog.java` | `CustomScanDialog()` | - |
| ActiveScanPanel | `zap/src/main/java/org/zaproxy/zap/extension/ascan/ActiveScanPanel.java` | `ActiveScanPanel()` | - |
| ActiveScanRules (add-on) | `zap-extensions/addOns/ascanrules/src/main/java/org/zaproxy/zap/extension/ascanrules/` | `*ScanRule.java` | - |

---

## 8. Alertas e Vulnerabilidades

| Conceito | Caminho do Arquivo | Classe/Método | Linha |
|----------|-------------------|---------------|-------|
| Alert Model | `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java` | `Alert(int pluginId)` | 240 |
| Alert Builder | `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java` | `Builder class` | 1128 |
| Alert Risk/Confidence | `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java` | `RISK_INFO=0, HIGH=3` | 175 |
| Alert Source | `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java` | `enum Source` | 102 |
| Alert equals/compareTo | `zap/src/main/java/org/parosproxy/paros/core/scanner/Alert.java` | `equals()`, `compareTo()` | 449, 535 |
| RecordAlert | `zap/src/main/java/org/parosproxy/paros/db/RecordAlert.java` | `RecordAlert()` | - |
| TableAlert | `zap/src/main/java/org/parosproxy/paros/db/TableAlert.java` | `getAlerts(sessionId)` | - |
| ExtensionAlert | `zap-extensions/addOns/alert/src/main/java/org/zaproxy/zap/extension/alert/ExtensionAlert.java` | `raiseAlert(Alert)` | - |
| AlertAPI | `zap-extensions/addOns/alert/src/main/java/org/zaproxy/zap/extension/alert/AlertAPI.java` | `handleApiAction()` | - |
| AlertPanel | `zap-extensions/addOns/alert/src/main/java/org/zaproxy/zap/extension/alert/AlertPanel.java` | `AlertPanel()` | - |
| AlertParam | `zap-extensions/addOns/alert/src/main/java/org/zaproxy/zap/extension/alert/AlertParam.java` | `setMergeRelatedAlerts()` | - |

---

## 9. API REST — Endpoints Principais

| Funcionalidade | Classe | Prefixo | Endpoints Principais |
|----------------|--------|---------|---------------------|
| Core | `CoreAPI.java` | `core` | `view.sites`, `view.alerts`, `view.messages`, `action.newSession`, `action.saveSession`, `action.shutdown` |
| Spider | `SpiderAPI.java` | `spider` | `action.scan`, `action.stop`, `view.status`, `view.results` |
| Active Scan | `ActiveScanAPI.java` | `ascan` | `action.scan`, `action.stop`, `view.status`, `view.results`, `view.scans` |
| Passive Scan | `PassiveScanAPI.java` | `pscan` | `action.scan`, `action.enableScanner`, `view.recordsToScan` |
| Alerts | `AlertAPI.java` | `alert` | `action.addAlert`, `action.deleteAlert`, `view.alerts`, `view.alertsSummary` |
| Reports | `ReportApi.java` | `reports` | `action.generate`, `view.templates` |
| Context | `ContextAPI.java` | `context` | `action.newContext`, `action.includeInContext`, `view.contexts` |
| Users | `UsersAPI.java` | `users` | `action.addUser`, `view.users` |
| Scripts | `ScriptAPI.java` | `script` | `action.load`, `action.run`, `view.scripts` |

---

## 10. Banco de Dados — Persistência

| Conceito | Caminho do Arquivo | Classe/Tabela |
|----------|-------------------|---------------|
| Database Interface | `zap/src/main/java/org/parosproxy/paros/db/Database.java` | `Database` |
| ParosDatabase (HSQLDB) | `zap/src/main/java/org/parosproxy/paros/db/paros/ParosDatabase.java` | `ParosDatabase` |
| DbSQL (Experimental) | `zap/src/main/java/org/zaproxy/zap/db/sql/DbSQL.java` | `DbSQL` |
| TableAlert | `zap/src/main/java/org/parosproxy/paros/db/TableAlert.java` | `ALERTS` |
| TableHistory | `zap/src/main/java/org/parosproxy/paros/db/TableHistory.java` | `HISTORY` |
| TableContext | `zap/src/main/java/org/parosproxy/paros/db/TableContext.java` | `CONTEXT` |
| TableSession | `zap/src/main/java/org/parosproxy/paros/db/TableSession.java` | `SESSION` |
| TableSessionUrl | `zap/src/main/java/org/parosproxy/paros/db/TableSessionUrl.java` | `SESSION_URL` |
| TableTag | `zap/src/main/java/org/parosproxy/paros/db/TableTag.java` | `TAG` |
| TableStructure | `zap/src/main/java/org/parosproxy/paros/db/TableStructure.java` | `STRUCTURE` |
| RecordAlert | `zap/src/main/java/org/parosproxy/paros/db/RecordAlert.java` | Row mapper |
| RecordHistory | `zap/src/main/java/org/parosproxy/paros/db/RecordHistory.java` | Row mapper |

---

## 11. Relatórios — Geração e Templates

| Conceito | Caminho do Arquivo | Classe/Método |
|----------|-------------------|---------------|
| ExtensionReports | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ExtensionReports.java` | `ExtensionReports()` |
| Template | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/Template.java` | `Template(File yaml)` |
| ReportData | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportData.java` | `ReportData()` |
| ReportParam | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportParam.java` | `ReportParam()` |
| ReportDialog | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportDialog.java` | `ReportDialog()` |
| ReportApi | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportApi.java` | `handleApiAction()` |
| ReportHelper | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportHelper.java` | Thymeleaf helpers |
| ReportMessageResolver | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportMessageResolver.java` | i18n resolver |
| generateReport (HTML) | `ExtensionReports.java:318` | `generateReport(templateName, ...)` |
| generateReport (PDF) | `ExtensionReports.java:451` | Flying Saucer / iText |
| isIncluded Filter | `ExtensionReports.java:202` | `isIncluded(ReportData, AlertNode)` |
| getFilteredAlertTree | `ExtensionReports.java:269` | `getFilteredAlertTree(ReportData)` |

---

## 12. Internacionalização (i18n)

| Conceito | Caminho do Arquivo | Classe/Método |
|----------|-------------------|---------------|
| I18N Core | `zap/src/main/java/org/zaproxy/zap/utils/I18N.java` | `I18N(Locale)` |
| getString | `I18N.java:148` | `getString(String key)` |
| getString Format | `I18N.java:313` | `getString(String key, Object... params)` |
| setLocale | `I18N.java:233` | `setLocale(Locale)` |
| addMessageBundle | `I18N.java:109` | `addMessageBundle(String prefix, ResourceBundle)` |
| Constant.messages | `zap/src/main/java/org/parosproxy/paros/Constant.java` | `public static I18N messages` |
| Messages.properties (Core) | `zap/src/main/resources/org/zaproxy/zap/resources/Messages.properties` | ~3100 chaves |
| Messages_pt_BR (Core) | `zap/src/main/dist/lang/Messages_pt_BR.properties` | Tradução PT-BR |
| Messages_pt_BR (Add-ons) | `zap-extensions/addOns/*/src/main/resources/.../Messages_pt_BR.properties` | Por add-on |

---

## 13. Configuração e Opções

| Conceito | Caminho do Arquivo | Classe |
|----------|-------------------|--------|
| OptionsParam | `zap/src/main/java/org/parosproxy/paros/model/OptionsParam.java` | `OptionsParam` |
| DatabaseParam | `OptionsParam.java` | `getDatabaseParam()` |
| ConnectionParam | `OptionsParam.java` | `getConnectionParam()` |
| ViewParam | `OptionsParam.java` | `getViewParam()` |
| ScannerParam | `zap/src/main/java/org/parosproxy/paros/core/scanner/ScannerParam.java` | `ScannerParam` |
| ApiParam | `OptionsParam.java` | `getApiParam()` |
| PassiveScanParam | `zap/src/main/java/org/zaproxy/zap/extension/pscan/PassiveScanParam.java` | `PassiveScanParam` |
| SpiderParam | `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderParam.java` | `SpiderParam` |
| AlertParam | `zap-extensions/addOns/alert/src/main/java/org/zaproxy/zap/extension/alert/AlertParam.java` | `AlertParam` |
| ReportParam | `zap-extensions/addOns/reports/src/main/java/org/zaproxy/addon/reports/ReportParam.java` | `ReportParam` |

---

## 14. Modos de Operação (Control.Mode)

| Modo | Constante | Descrição | Active Scan | Spider |
|------|-----------|-----------|-------------|--------|
| Safe | `Mode.safe` | Apenas leitura | ❌ Bloqueado | ❌ Bloqueado |
| Protected | `Mode.protect` | Apenas em scope | ✅ Só em scope | ✅ Só em scope |
| Standard | `Mode.standard` | Normal | ✅ | ✅ |
| Attack | `Mode.attack` | Contínuo/agressivo | ✅ + AttackModeScanner | ✅ |

**Verificação em código:**
```java
// ExtensionActiveScan.java:351
switch (Control.getSingleton().getMode()) {
    case safe: throw new InvalidParameterException(...);
    case protect: // validar scope
    case standard: case attack: // OK
}
```

---

## 15. Add-ons Relevantes para CyberTrace

| Add-on | Pasta | Funcionalidade Core |
|--------|-------|---------------------|
| spider | `zap-extensions/addOns/spider/` | Spider tradicional |
| spiderAjax | `zap-extensions/addOns/spiderAjax/` | Ajax Spider |
| ascan | `zap/src/main/java/org/zaproxy/zap/extension/ascan/` | Active Scan (core) |
| ascanrules | `zap-extensions/addOns/ascanrules/` | Regras active scan |
| ascanrulesAlpha/Beta | `zap-extensions/addOns/ascanrulesAlpha/` | Regras alpha/beta |
| pscan | `zap/src/main/java/org/zaproxy/zap/extension/pscan/` | Passive Scan (core) |
| pscanrules | `zap-extensions/addOns/pscanrules/` | Regras passive scan |
| pscanrulesAlpha/Beta | `zap-extensions/addOns/pscanrulesAlpha/` | Regras alpha/beta |
| alert | `zap-extensions/addOns/alert/` | Gestão de alertas |
| reports | `zap-extensions/addOns/reports/` | Geração de relatórios |
| api | `zap/src/main/java/org/zaproxy/zap/extension/api/` | API REST |
| scripts | `zap-extensions/addOns/scripts/` | Scripting (JS, Python, etc.) |
| authentication | `zap-extensions/addOns/authentication/` | Auth (form, script, HTTP) |
| autores | `zap-extensions/addOns/automation/` | Automação (jobs, workflows) |
| openapi | `zap-extensions/addOns/openapi/` | Import OpenAPI/Swagger |
| graphql | `zap-extensions/addOns/graphql/` | Import GraphQL |
| fuzz | `zap-extensions/addOns/fuzz/` | Fuzzing |
| replacer | `zap-extensions/addOns/replacer/` | Regras de substituição |
| retroscan | `zap-extensions/addOns/retest/` | Re-test de alertas |
| coreLang | `zap-extensions/addOns/coreLang/` | Idiomas adicionais |
| commonlib | `zap-extensions/addOns/commonlib/` | Utilitários compartilhados |

---

## 16. Arquivos de Tradução PT-BR (Seleção)

| Add-on | Caminho |
|--------|---------|
| Core | `zap/src/main/dist/lang/Messages_pt_BR.properties` |
| Core | `zap/src/main/dist/lang/Messages_pt_PT.properties` |
| Spider | `zap-extensions/addOns/spider/src/main/resources/org/zaproxy/addon/spider/resources/Messages_pt_BR.properties` |
| Active Scan | `zap-extensions/addOns/ascan/src/main/resources/org/zaproxy/zap/extension/ascan/resources/Messages_pt_BR.properties` |
| Passive Scan | `zap-extensions/addOns/pscan/src/main/resources/org/zaproxy/addon/pscan/resources/Messages_pt_BR.properties` |
| Alert | `zap-extensions/addOns/alert/src/main/resources/org/zaproxy/zap/extension/alert/resources/Messages_pt_BR.properties` |
| Reports | `zap-extensions/addOns/reports/src/main/resources/org/zaproxy/addon/reports/resources/Messages_pt_BR.properties` |
| API | `zap-extensions/addOns/api/src/main/resources/org/zaproxy/zap/extension/api/resources/Messages_pt_BR.properties` |
| PScanRules | `zap-extensions/addOns/pscanrules/src/main/resources/org/zaproxy/zap/extension/pscanrules/resources/Messages_pt_BR.properties` |
| AScanRules | `zap-extensions/addOns/ascanrules/src/main/resources/org/zaproxy/zap/extension/ascanrules/resources/Messages_pt_BR.properties` |

---

## 17. Constantes Importantes (Constant.java)

| Constante | Valor | Uso |
|-----------|-------|-----|
| `PROGRAM_NAME` | `"ZAP"` | Branding |
| `PROGRAM_VERSION` | Carregado do MANIFEST.MF | Versão |
| `FOLDER_SESSION_DEFAULT` | `"session"` | Dir sessões |
| `DBNAME_TEMPLATE` | `"db/zapdb"` | Template BD |
| `MESSAGES_PREFIX` | `"Messages"` | Prefixo i18n |
| `LANG_DIR` | `"lang"` | Dir traduções |
| `OK_FLAG_IMAGE_URL` | `resource/icon/10/072.png` | Icone confiança FP |
| `INFO_FLAG_IMAGE_URL` | `resource/icon/10/073.png` | Icone risco Info |
| `LOW_FLAG_IMAGE_URL` | `resource/icon/10/074.png` | Icone risco Low |
| `MED_FLAG_IMAGE_URL` | `resource/icon/10/076.png` | Icone risco Medium |
| `HIGH_FLAG_IMAGE_URL` | `resource/icon/10/071.png` | Icone risco High |
| `SPIDER_IMAGE_URL` | `resource/icon/10/spider.png` | Icone spider |
| `VERSION_TAG` | `20017000` | Versionamento config |