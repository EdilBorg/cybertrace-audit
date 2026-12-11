# CyberTrace — Auditoria Técnica: Arquitetura Geral do OWASP ZAP

## 1. Visão Geral da Arquitetura

O OWASP ZAP é construído sobre uma arquitetura modular baseada no projeto Paros Proxy, organizada em torno de três pilares centrais:

| Pilar | Pacote Principal | Responsabilidade |
|-------|------------------|------------------|
| **Model** | `org.parosproxy.paros.model` | Estado da aplicação, sessões, SiteMap, contextos, histórico |
| **Control** | `org.parosproxy.paros.control` | Orquestração, ciclos de vida, menu, proxy, extensões |
| **View** | `org.parosproxy.paros.view` | Interface gráfica Swing, painéis, árvores, diálogos |

O núcleo ZAP (`org.zaproxy.zap`) estende e moderniza esta base, adicionando:
- Sistema de extensões/add-ons (`org.zaproxy.zap.extension`)
- Event Bus para comunicação assíncrona (`org.zaproxy.zap.eventBus`)
- API REST (`org.zaproxy.zap.extension.api`)
- Gestão de add-ons (`org.zaproxy.zap.control.AddOnLoader`)

---

## 2. Pontos de Entrada e Inicialização

### 2.1 Classe Principal: `ZAP.java`
**Caminho:** `zap/src/main/java/org/zaproxy/zap/ZAP.java:82`

```java
public static void main(String[] args) throws Exception
```

Quatro modos de execução (`ProcessType`):
- **desktop** (GUI Swing) — `GuiBootstrap`
- **daemon** (headless, background) — `DaemonBootstrap`
- **cmdline** (linha de comando, tarefas únicas) — `CommandLineBootstrap`
- **zaas** (ZAP as a Service, WIP)

### 2.2 Bootstrap GUI: `GuiBootstrap.java`
**Caminho:** `zap/src/main/java/org/zaproxy/zap/GuiBootstrap.java:79`

Fluxo de inicialização:
1. `super.start()` → `ZapBootstrap.start()` inicializa `Model` e `Control`
2. Verifica ambiente headless
3. `EventQueue.invokeLater(() -> startImpl())` — inicialização na EDT
4. `initModel()` — carrega opções, abre BD, cria sessão untitled
5. `setupLookAndFeel()` — configura L&F (Nimbus, sistema, ZapLookAndFeel)
6. `View.getSingleton().showSplashScreen()`
7. Thread `ZAP-BootstrapGUI` executa `initControlAndPostViewInit()`:
   - `Control.initSingletonWithView()` — cria `Control`, `View`, `MenuFileControl`, `ExtensionLoader`
   - `view.postInit()` + `mainFrame.setVisible(true)`
   - Carrega sessão via CLI (`-session` ou `-newsession`) ou cria nova
   - `control.runCommandLine()` — executa ações de linha de comando

### 2.3 Bootstrap Headless: `CommandLineBootstrap.java` / `HeadlessBootstrap.java`
Sem `View`, inicializa apenas `Model` + `Control`, executa comandos e encerra.

---

## 3. Comunicação Entre Componentes

### 3.1 Event Bus
**Caminho:** `zap/src/main/java/org/zaproxy/zap/eventBus/`

- `EventBus` (interface) + `SimpleEventBus` (implementação)
- Acesso global: `ZAP.getEventBus()`
- Publica/subscribe assíncrono para desacoplamento
- Usado por: Scanner, Spider, Passive Scan, Alertas, Sessões

### 3.2 Padrão Observer/Listener
- `SessionListener` — notificações de mudança de sessão
- `SessionChangedListener` — `sessionAboutToChange`, `sessionChanged`, `sessionScopeChanged`, `sessionModeChanged`
- `ScannerListener` — progresso de active scan
- `SpiderListener` — progresso de spider
- `SiteMapListener` — seleção de nós no SiteMap

### 3.3 Acesso via Singleton
- `Model.getSingleton()` — estado global
- `Control.getSingleton()` — orquestração
- `View.getSingleton()` — UI (apenas modo desktop)
- `API.getInstance()` — API REST
- `ExtensionLoader` — gerencia ciclo de vida das extensões

---

## 4. Sistema de Extensões e Add-ons

### 4.1 Estrutura
```
zap-extensions/addOns/<addon-name>/
├── src/main/java/...       # Código da extensão
├── src/main/resources/...  # Messages.properties, templates, icons
├── <addon>.gradle.kts      # Configuração Gradle
└── CHANGELOG.md
```

### 4.2 Carregamento: `ExtensionFactory.java` + `AddOnLoader.java`
- `ExtensionFactory.getAddOnLoader()` → `AddOnLoader`
- Add-ons descobertos via `addOns.gradle.kts` + `main-add-ons.yml` / `weekly-add-ons.json`
- Cada add-on define uma classe `Extension*` que estende `ExtensionAdaptor`
- Hook via `ExtensionHook` no método `hook(ExtensionHook)`

### 4.3 Ciclo de Vida da Extensão
1. `init()` — inicialização precoce
2. `hook(ExtensionHook)` — registra: menus, painéis, opções, API, listeners, parsers, scripts
3. `postInit()` — após todas extensões carregadas
4. `sessionAboutToChange()` / `sessionChanged()` — mudança de sessão
5. `destroy()` — encerramento

### 4.4 Dependências
Declaradas em `getDependencies()` retornando `List<Class<? extends Extension>>`
Ex.: `ExtensionActiveScan` depende de `ExtensionAlert` (linha 89)

---

## 5. Gestão de Sessões e Persistência

### 5.1 Modelo: `Session.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/model/Session.java:143`

Estado persistido:
- `sessionId` (timestamp), `sessionName`, `sessionDesc`
- `SiteMap` (árvore de sites/URLs)
- `Contexts` (contextos de análise com include/exclude, tecnologias, auth)
- Regexs de exclusão: proxy, scan, spider
- Dados de contexto customizados via `ContextDataFactory`

### 5.2 Operações (assíncronas via `SessionListener` callback)
| Operação | Método | Descrição |
|----------|--------|-----------|
| Nova | `Model.newSession()` | Cria sessão limpa + contexto default |
| Abrir | `Model.openSession(file)` | Carrega `.session` (HSQLDB + XML) |
| Salvar | `Model.saveSession(file)` | Persiste sessão atual |
| Snapshot | `Model.snapshotSession(file)` | Cópia ponto-a-ponto |
| Descartar | `Model.discardSession()` | Limpa sessão atual |
| Fechar | `Model.closeSession()` | Fecha sem persistir |

### 5.3 Banco de Dados: `ParosDatabase` / `DbSQL`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/db/paros/`

Tabelas principais:
- `TableHistory` — mensagens HTTP (request/response)
- `TableAlert` — alertas/vulnerabilidades
- `TableContext` — dados de contextos
- `TableSession` — metadados de sessão
- `TableSessionUrl` — URLs de exclusão
- `TableTag` — tags de mensagens/alertas
- `TableStructure` — parâmetros estruturais

---

## 6. Configuração e Preferências

### 6.1 `OptionsParam.java`
**Caminho:** `zap/src/main/java/org/parosproxy/paros/model/OptionsParam.java`

Agrega `ParamSet` por funcionalidade:
- `DatabaseParam` — config BD
- `ConnectionParam` — proxy, timeout, user-agent
- `ViewParam` — L&F, fontes, layout, locale
- `ScannerParam` — threads, delay, políticas
- `ApiParam` — API key, porta, host
- Parâmetros de extensões (via `addOptionsParamSet`)

### 6.2 Persistência
- `config.xml` no diretório home do ZAP (`~/.ZAP/`)
- `ZapXmlConfiguration` (extends `XMLConfiguration`)
- Carregado em `Model.init()` linha 203

---

## 7. Internacionalização (i18n)

### 7.1 Sistema: `I18N.java`
**Caminho:** `zap/src/main/java/org/zaproxy/zap/utils/I18N.java:41`

- `ResourceBundle` baseado em `Messages.properties`
- Carregamento dual: filesystem (`lang/`) → fallback JAR (`org.zaproxy.zap.resources.Messages`)
- Suporte a bundles de add-ons via `addMessageBundle(prefix, bundle)`
- Chaves com prefixo: `ascan.name`, `spider.activeActionPrefix`, `alert.label.risk`
- `Constant.messages` — instância global acessível estaticamente

### 7.2 Arquivos de Tradução
- Core: `zap/src/main/dist/lang/Messages_<locale>.properties` (34 idiomas)
- Add-ons: `<addon>/src/main/resources/.../Messages_<locale>.properties`
- Português: `Messages_pt_BR.properties` e `Messages_pt_PT.properties` (core + 90+ add-ons)

---

## 8. Módulos Principais e Responsabilidades

| Módulo | Pacote | Classes-Chave | Responsabilidade |
|--------|--------|---------------|------------------|
| **Proxy** | `org.parosproxy.paros.network` | `HttpSender`, `Proxy`, `HttpMessage` | Intercepta/encaminha HTTP(S) |
| **Spider** | `org.zaproxy.addon.spider` | `ExtensionSpider2`, `SpiderScan`, `SpiderThread` | Descoberta passiva de URLs |
| **Active Scan** | `org.zaproxy.zap.extension.ascan` | `ExtensionActiveScan`, `ActiveScan`, `Scanner` | Testes ativos de vulnerabilidades |
| **Passive Scan** | `org.zaproxy.zap.extension.pscan` | `ExtensionPassiveScan`, `PassiveScanThread`, `PluginPassiveScanner` | Análise passiva de req/resp |
| **Alertas** | `org.parosproxy.paros.core.scanner` | `Alert`, `Plugin`, `AlertThreshold` | Criação, classificação, armazenamento |
| **Sites/SiteMap** | `org.parosproxy.paros.model` | `SiteMap`, `SiteNode`, `HistoryReference` | Árvore hierárquica de URLs descobertas |
| **Histórico** | `org.parosproxy.paros.extension.history` | `ExtensionHistory`, `HistoryReference`, `TableHistory` | Armazenamento/consulta de mensagens HTTP |
| **Relatórios** | `org.zaproxy.addon.reports` | `ExtensionReports`, `Template`, `ReportData` | Geração HTML/PDF/JSON/MD/SARIF |
| **API** | `org.zaproxy.zap.extension.api` | `CoreAPI`, `ActiveScanAPI`, `SpiderAPI`, `API` | REST/JSON para automação |
| **Contexto** | `org.zaproxy.zap.model` | `Context`, `ContextDataFactory` | Escopo, auth, tech, parsers customizados |

---

## 9. Fluxo de Dados Principal

```
[Browser/Cliente] → [Proxy HTTP(S)] → [HttpMessage]
                                    ↓
                    ┌───────────────┴───────────────┐
                    ↓                               ↓
           [Passive Scan]                     [History/ SiteMap]
           (pscanrules)                          (TableHistory)
                    ↓                               ↓
              [Alertas]                        [Sites Tree]
                    ↓                               ↓
           ┌────────┴────────┐                    ↓
           ↓               ↓              [Spider] → [Novas URLs]
      [Active Scan]    [Reports]                ↓
           ↓               ↓              [Active Scan] → [Alertas]
      [Alertas] ────────→ [Reports]
```

---

## 10. Decisões Arquiteturais Relevantes

1. **Singleton Global** — `Model`, `Control`, `View`, `ZAP.eventBus` acessíveis globalmente (facilita integração, dificulta testes isolados)
2. **Extensibilidade via Add-ons** — Funcionalidades core (spider, ascan, pscan) são add-ons; permite versão independente
3. **Separação Model/View/Control** — Herdada do Paros, mas `View` acopla-se a `Model` diretamente (ex.: `SiteMapPanel` usa `Model.getSingleton()`)
4. **Threading** — Swing EDT para UI; scans em threads dedicadas (`SpiderThread`, `HostProcess`); `EventQueue.invokeAndWait` para atualizações de UI a partir de threads de scan
5. **Persistência HSQLDB** — Arquivos locais (`.data`, `.script`, `.properties`, `.lobs`); suporte experimental a `DbSQL` (PostgreSQL, etc.)
6. **Modos de Operação** — `Control.Mode`: `safe`, `protected`, `standard`, `attack` — controlam ações permitidas

---

## 11. Riscos e Pontos de Atenção para CyberTrace

| Risco | Descrição | Mitigação |
|-------|-----------|-----------|
| **Acoplamento View→Model** | Painéis acessam `Model.getSingleton()` diretamente | Criar facade/adapter para nova UI consumir dados |
| **Extensões como dependências** | `ExtensionActiveScan` requer `ExtensionAlert` | Verificar dependências antes de ocultar/remover menus |
| **Estado global mutável** | `Control.Mode`, sessão atual, scopes | Preservar `Model`/`Control` intocados; nova UI apenas consome |
| **i18n distribuído** | Mensagens em core + 90+ add-ons | Usar `Constant.messages.getString(key)` — fallback automático |
| **Threading UI** | Atualizações de scan usam `invokeAndWait`/`invokeLater` | Nova UI deve seguir mesmo padrão (EDT) |

---

## 12. Referências de Código

| Conceito | Arquivo | Linha |
|----------|---------|-------|
| Main entry point | `ZAP.java` | 82 |
| GUI Bootstrap | `GuiBootstrap.java` | 79, 106, 228 |
| Model singleton | `Model.java` | 220 |
| Session lifecycle | `Session.java` | 181, 306, 630, 707 |
| Extension hook | `ExtensionActiveScan.java` | 225 |
| Event Bus | `ZAP.java` | 60, 164 |
| I18N system | `I18N.java` | 82, 148, 233 |
| Database | `ParosDatabase.java` | - |
| Options | `OptionsParam.java` | - |
| Workbench UI | `WorkbenchPanel.java` | 86 |
| Sites tree | `SiteMapPanel.java` | 125 |