# CyberTrace — Auditoria Técnica: Mapeamento da Interface Atual

## 1. Estrutura Principal da UI (Modo Desktop)

### 1.1 Janela Principal: `MainFrame.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/view/MainFrame.java:1`

```
MainFrame (JFrame)
├── MainMenuBar (JMenuBar)
├── MainToolbarPanel (JToolBar)
├── WorkbenchPanel (JSplitPane hierarchy)
│   ├── SELECT Area (Left) — TabbedPanel2
│   │   ├── Sites Tree (SiteMapPanel)
│   │   ├── Scripts Console
│   │   ├── Contexts Tree
│   │   └── Outros painéis SELECT
│   ├── WORK Area (Center/Top-Right) — TabbedPanel2
│   │   ├── Request Panel (HttpPanel)
│   │   ├── Response Panel (HttpPanel)
│   │   ├── Break Points
│   │   ├── Script Console
│   │   └── Fuzz Panel
│   └── STATUS Area (Bottom) — TabbedPanel2
│       ├── History Panel (LogPanel)
│       ├── Alerts Panel (AlertPanel)
│       ├── Spider Panel (SpiderPanel)
│       ├── Active Scan Panel (ActiveScanPanel)
│       ├── WebSocket Panel
│       └── Outros painéis STATUS
├── MainFooterPanel (Status bar)
│   ├── Connection status
│   ├── Mode indicator (Safe/Protected/Standard/Attack)
│   ├── Heap memory
│   ├── Active scan count
│   └── Spider count
└── MainPopupMenu (Context menus)
```

### 1.2 WorkbenchPanel — Layouts Disponíveis
**Caminho:** `zap/src/main/java/org/parosproxy/paros/view/WorkbenchPanel.java:86`

| Layout | ID | Descrição |
|--------|----|-----------|
| `EXPAND_SELECT` | 0 | SELECT expande (left), WORK + STATUS à direita (split vertical) |
| `EXPAND_STATUS` | 1 | **Default** — STATUS expande (bottom), SELECT + WORK acima (split horizontal) |
| `FULL` | 2 | Todas as abas em um único TabbedPanel (full screen) |

`ResponsePanelPosition`: `TABS_SIDE_BY_SIDE` (default), `PANEL_ABOVE`, `PANELS_SIDE_BY_SIDE`, `TAB_SIDE_BY_SIDE`

### 1.3 Painéis Principais (AbstractPanel)

| Painel | Classe | Package | Tipo | Descrição |
|--------|--------|---------|------|-----------|
| Sites | `SiteMapPanel` | `org.parosproxy.paros.view` | SELECT | Árvore de sites + Contextos |
| History | `LogPanel` (via `ExtensionHistory`) | `org.parosproxy.paros.extension.history` | STATUS | Lista de mensagens HTTP |
| Alerts | `AlertPanel` (via `ExtensionAlert`) | `org.zaproxy.zap.extension.alert` | STATUS | Árvore de alertas |
| Spider | `SpiderPanel` | `org.zaproxy.addon.spider` | STATUS | Progresso e resultados do spider |
| Active Scan | `ActiveScanPanel` | `org.zaproxy.zap.extension.ascan` | STATUS | Progresso e resultados do active scan |
| Request | `HttpPanel` (Request) | `org.zaproxy.zap.extension.httppanel` | WORK | Visualização/edição de request |
| Response | `HttpPanel` (Response) | `org.zaproxy.zap.extension.httppanel` | WORK | Visualização de response |
| Break | `BreakPanel` | `org.zaproxy.zap.extension.brk` | WORK | Breakpoints |
| Fuzz | `FuzzPanel` | `org.zaproxy.zap.extension.fuzz` | WORK | Fuzzer |
| WebSocket | `WebSocketPanel` | `org.zaproxy.zap.extension.websocket` | STATUS | WebSocket messages |

---

## 2. Menus Principais: `MainMenuBar.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/view/MainMenuBar.java:1`

```
File
├── New Session (Ctrl+N)
├── Open Session... (Ctrl+O)
├── Save Session (Ctrl+S)
├── Persist Session
├── Snapshot Session...
├── Properties...
├── Context
│   ├── New Context...
│   ├── Import Context...
│   ├── Export Context...
│   └── [Context List]
├── Export
│   ├── URLs in Context...
│   ├── URLs in Scope...
│   └── Messages (HAR)...
├── Generate Report
│   ├── HTML Report...
│   ├── JSON Report...
│   ├── XML Report...
│   └── Markdown Report...
├── Recent Sessions
└── Exit

Edit
├── Undo/Redo
├── Find... (Ctrl+F)
├── Find Next (F3)
├── Resend Request...
├── Options... (Ctrl+Alt+O)

View
├── Toolbars
├── Layout
│   ├── Expand Select
│   ├── Expand Status
│   └── Full Layout
├── Response Panel Position
│   ├── Tabs Side by Side
│   ├── Panel Above
│   ├── Panels Side by Side
│   └── Tab Side by Side
├── Show Tabs Names
├── Show Hidden Tabs
├── Pin/Unpin Tabs
└── Font Size

Analyse
├── Scan Policy Manager... (Ctrl+P)
├── Active Scan
│   ├── Scan All in Scope
│   ├── Scan Node...
│   └── Custom Scan... (Alt+A)
├── Spider
│   ├── Scan All in Scope
│   ├── Scan Node...
│   └── Custom Scan... (Alt+S)
├── Passive Scan
│   ├── Enable All Scanners
│   └── Disable All Scanners
├── OpenAPI
│   └── Import OpenAPI Definition...
├── GraphQL
│   └── Import GraphQL Schema...
├── Forced Browse
│   └── Start Forced Browse...

Tools
├── Options... (already in Edit)
├── Active Scan Custom... (Alt+A)
├── Spider Custom... (Alt+S)
├── Fuzzer...
├── Scripts Console...
├── Encoding/Decoding...
├── Regex Tester...
├── Compare...
├── Reveal...
├── Generate Anti-CSRF Test Form
├── Invoke WebSocket...
├── HUD
└── [Extension-specific tools]

Help
├── Getting Started
├── Check for Updates
├── Report Issue...
├── Support Information...
├── About ZAP
└── [Online Menu items from add-on]
```

---

## 3. Toolbar Principal: `MainToolbarPanel.java`
**Caminho:** `zap/src/main/java/org/zaproxy/zap/view/MainToolbarPanel.java:1`

```
[New Session] [Open Session] [Save Session] | 
[Mode: Safe/Protected/Standard/Attack] |
[Start Active Scan] [Pause] [Stop] |
[Start Spider] [Pause] [Stop] |
[Break] [Break All] |
[HUD Toggle] |
[Options] [Help]
```

---

## 4. Painel de Sites: `SiteMapPanel.java` (Detalhado)
**Caminho:** `zap/src/main/java/org/parosproxy/paros/view/SiteMapPanel.java:125`

### 4.1 Componentes
```
SiteMapPanel (AbstractPanel)
├── Toolbar (JToolBar)
│   ├── Scope Toggle (ZapToggleButton) — filtra árvore para apenas em scope
│   ├── Create Context
│   ├── Import Context
│   ├── Export Context
│   └── [Filter Button - disabled]
├── ContextsSitesPanel (JSplitPane horizontal)
│   ├── Left: Context Tree (JTree) — Contextos da sessão
│   │   ├── Root: "Context List"
│   │   └── Nós: Target(Context) — double-click abre Context Dialog
│   └── Right: Site Tree (JTree) — SiteMap hierárquico
│       ├── Root: "Sites"
│       ├── Host nodes (ex: exemplo.com)
│       │   ├── Path nodes (/app, /api)
│       │   └── URL nodes (com parâmetros)
│       └── Seleção → exibe Request/Response no WORK area
└── Popup Menus
    ├── SitesCustomPopupMenu (clique direito na Site Tree)
    │   ├── Active Scan / Spider / Passive Scan / Forced Browse
    │   ├── Add to Context / Remove from Context
    │   ├── Exclude from Proxy / Scan / Spider
    │   ├── Flag as Context / Technology
    │   ├── Copy URL / Open in Browser
    │   ├── Delete / Purge
    │   └── [Extension popups]
    └── ContextsCustomPopupMenu (clique direito na Context Tree)
        ├── New Context / Delete Context
        ├── Import / Export Context
        └── Context Properties
```

### 4.2 Integração com Modelo
- `SiteMapPanel.getTreeSite()` retorna `JTree` com model `SiteMap` (extends `DefaultTreeModel`)
- `SiteMap` é obtido via `Model.getSingleton().getSession().getSiteTree()`
- Seleção de nó → `View.getSingleton().displayMessage(HttpMessage)` → popula Request/Response panels
- `SiteMapListener` notifica seleção de nós

---

## 5. Painel de Alertas: `AlertPanel` (via ExtensionAlert)
**Localização:** `zap-extensions/addOns/alert/...` (core extension)

### 5.1 Estrutura
```
AlertPanel (AbstractPanel)
├── Toolbar
│   ├── Link with Sites Selection (toggle)
│   ├── Delete Selected Alert
│   ├── Delete All Alerts
│   ├── Filter by Risk (All/High/Medium/Low/Info)
│   └── Filter by Confidence
├── Alert Tree (JTree) — AlertNode hierarchy
│   ├── Root: "Alerts"
│   ├── Alert Type Nodes (grouped by name/plugin)
│   │   └── Instance Nodes (individual occurrences)
│   └── Seleção → mostra detalhes no WORK area (Request/Response com evidence highlight)
└── Popup Menu
    ├── Edit Alert
    ├── Delete Alert
    ├── Open URL in Browser
    ├── Add to Context
    ├── Exclude from Proxy/Scan/Spider
    └── [Extension items]
```

### 5.2 Modelo de Dados
- `AlertNode` (extends `DefaultMutableTreeNode`) — agrupa por `Alert` (name/pluginId)
- `Alert` instances como filhos
- `ExtensionAlert.getTreeModel()` retorna `DefaultTreeModel`
- Filtros aplicados via `AlertFilter` no model

---

## 6. Painéis de Scan: Spider e Active Scan

### 6.1 SpiderPanel
**Caminho:** `zap-extensions/addOns/spider/src/main/java/org/zaproxy/addon/spider/SpiderPanel.java`

```
SpiderPanel (AbstractPanel)
├── Toolbar
│   ├── Start Spider (Custom Scan Dialog)
│   ├── Stop All
│   ├── Pause/Resume All
│   ├── Remove Finished
│   └── Clear All
├── Table (JTable) — SpiderTableModel
│   ├── Columns: Scan Name, Status, Progress, URLs Found, Time, Context
│   └── Seleção → detalhes no painel inferior
├── Detail Panel (Tabbed)
│   ├── Request/Response da mensagem selecionada
│   ├── Spider Messages (URLs encontradas)
│   └── Statistics
└── Popup Menu (por scan)
    ├── Stop / Pause / Resume
    ├── Remove
    ├── View Results
    └── Export URLs
```

### 6.2 ActiveScanPanel
**Caminho:** `zap/src/main/java/org/zaproxy/zap/extension/ascan/ActiveScanPanel.java`

```
ActiveScanPanel (AbstractPanel)
├── Toolbar
│   ├── Start Scan (Custom Scan Dialog)
│   ├── Stop All
│   ├── Pause/Resume All
│   ├── Remove Finished
│   └── Clear All
├── Table (JTable) — ActiveScanTableModel
│   ├── Columns: Scan Name, Status, Progress, Hosts, Alerts (High/Med/Low/Info), Time
│   └── Seleção → detalhes no painel inferior
├── Detail Panel (Tabbed)
│   ├── Scan Progress (tree de hosts/urls sendo testados)
│   ├── Alerts Found (agrupados por risco)
│   ├── Log
│   └── Statistics
└── Popup Menu (por scan)
    ├── Stop / Pause / Resume
    ├── Remove
    ├── View Results
    ├── Open in Browser
    └── Generate Report
```

---

## 7. Diálogos Principais

| Diálogo | Classe | Trigger |
|---------|--------|---------|
| Options | `OptionsDialog` | Edit → Options / Toolbar |
| Session | `SessionDialog` | Double-click Context / File → Properties |
| Context Create | `ContextCreateDialog` | Sites toolbar / Menu File → Context |
| Custom Scan (Active) | `CustomScanDialog` | Analyse → Active Scan → Custom / Toolbar |
| Custom Scan (Spider) | `SpiderDialog` | Analyse → Spider → Custom / Toolbar |
| Policy Manager | `PolicyManagerDialog` | Analyse → Scan Policy Manager |
| Policy Editor | `PolicyDialog` | Policy Manager → New/Edit |
| Find | `FindDialog` | Edit → Find |
| Manual Request | `ManualRequestEditorDialog` | Tools / Right-click → Resend |
| Report | `ReportDialog` | File → Generate Report / Toolbar |
| Alert Add/Edit | `AlertAddDialog` / `AlertEditDialog` | Alerts panel |

---

## 8. Personalização para CyberTrace

### 8.1 Sidebar Alvo (Nova UI)
```
Sidebar (Azul #111827)
├── CyberTrace (Logo/Brand)
├── Proteção Ativa ───────────── [Status do proxy, HUD, modo]
├── Painel Principal ─────────── [Dashboard com 4 KPIs]
├── Analisar Site ────────────── [Nova Análise: URL + Botão Iniciar]
├── Sites ────────────────────── [Lista de sites analisados]
├── Vulnerabilidades ─────────── [Lista consolidada de alertas]
├── Histórico ────────────────── [Mensagens HTTP recentes]
├── Relatórios ───────────────── [Gerar/visualizar relatórios]
└── Configurações ────────────── [OptionsDialog simplificado]
```

### 8.2 Mapeamento de Componentes Existentes → Nova UI

| Nova Seção | Componente ZAP Atual | Reutilização |
|------------|---------------------|--------------|
| **Painel Principal (KPIs)** | `ExtensionStats` + `Model.getSession().getSiteTree()` + `TableAlert` | Consultar contadores via API/Model |
| **Analisar Site** | `CustomScanDialog` (Active) + `SpiderDialog` | Unificar em fluxo único: URL → Tipo → Iniciar |
| **Sites** | `SiteMapPanel.getTreeSite()` + `SiteMap.getRoot()` | Filtrar hosts únicos (top-level nodes) |
| **Vulnerabilidades** | `AlertPanel` + `ExtensionAlert` + `TableAlert` | Query unificada com filtros risco/confiança |
| **Histórico** | `LogPanel` / `ExtensionHistory` / `TableHistory` | Mesma base, UI simplificada |
| **Relatórios** | `ReportDialog` / `ExtensionReports` / `Template` | Mesmos templates, nova UI de seleção |
| **Configurações** | `OptionsDialog` | Subset: Proxy, API, Scan Policy, Reports |

### 8.3 Riscos de Remoção/Ocultação

| Elemento Atual | Risco se Removido | Mitigação |
|----------------|-------------------|-----------|
| **Menu Analyse** | Perde acesso a Scan Policy Manager, Custom Scans, Forced Browse | Mover para "Ferramentas Avançadas" ou manter acessível via API |
| **Menu Tools** | Fuzzer, Scripts, Encoding, Compare, Reveal, WebSocket | Manter em seção avançada |
| **Menu View → Layout** | Controle de layout do Workbench | Não aplicável (nova UI não usa Workbench) |
| **Breakpoints Panel** | Debug de requests | Manter acessível via seção avançada |
| **Scripts Console** | Execução de scripts | Manter acessível via seção avançada |
| **Context Menu (Site Tree)** | Add to Context, Exclude, Flag Tech | Essencial para configurar scope — manter funcional via API/nova UI |
| **Alert Tags** | Marcação manual de alertas | Preservar via API |
| **Session Management (File menu)** | New/Open/Save/Snapshot Session | Preservar — essencial para persistência |

### 8.4 Componentes que NÃO Devem Ser Removidos (Dependências Críticas)

```java
// Extensões core que outras dependem:
ExtensionAlert        // Spider, ActiveScan, PassiveScan, Reports dependem
ExtensionHistory      // Sites tree, Reports, Export dependem
ExtensionScript       // Scan rules customizadas, auth scripts
ExtensionUserManagement // Auth, Forced User
ExtensionAPI          // Toda automação externa
ExtensionReports      // Geração de relatórios
ExtensionActiveScan   // Motor de active scan
ExtensionPassiveScan  // Motor de passive scan
ExtensionSpider2      // Motor de spider
ExtensionSessionManagement // Session handling
```

---

## 9. Referências de Código

| Componente | Arquivo | Linha |
|------------|---------|-------|
| MainFrame | `MainFrame.java` | 1 |
| MainMenuBar | `MainMenuBar.java` | 1 |
| MainToolbarPanel | `MainToolbarPanel.java` | 1 |
| WorkbenchPanel | `WorkbenchPanel.java` | 86 |
| SiteMapPanel | `SiteMapPanel.java` | 125 |
| ContextsSitesPanel | `ContextsSitesPanel.java` | - |
| LogPanel (History) | `ExtensionHistory.java` | - |
| AlertPanel | `ExtensionAlert.java` | - |
| SpiderPanel | `SpiderPanel.java` | - |
| ActiveScanPanel | `ActiveScanPanel.java` | - |
| HttpPanel | `HttpPanelManager.java` | - |
| OptionsDialog | `OptionsDialog.java` | - |
| SessionDialog | `SessionDialog.java` | - |
| CustomScanDialog | `CustomScanDialog.java` | - |
| SpiderDialog | `SpiderDialog.java` | - |
| PolicyManagerDialog | `PolicyManagerDialog.java` | - |
| ReportDialog | `ReportDialog.java` | - |