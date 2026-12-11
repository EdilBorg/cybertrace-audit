# CYBERTRACE — FASE 0: VERIFICAÇÃO TÉCNICA PRÉ-IMPLEMENTAÇÃO

Relatório de verificação técnica do código-fonte OWASP ZAP 2.18.0-SNAPSHOT para implementação do CyberTrace.

---

## 1. ARQUITETURA TÉCNICA CONFIRMADA

| Componente | Detalhes |
|------------|----------|
| **Linguagem/Versão** | Java 17 (confirmado em `zap/zap.gradle.kts:37`) |
| **Build System** | Gradle 8.13 (Kotlin DSL) |
| **Process Types** | `desktop`, `daemon`, `cmdline`, `zaas` (ZAP.java:51-56) |
| **Modo Daemon** | `-daemon` flag (CommandLine.java:87, 397-399) |
| **API REST** | Habilitada por padrão, porta configurável via `-port` |
| **Comunicação** | HTTP/JSON (XML, HTML, JSONP também suportados) |

---

## 2. ENDPOINTS E PARÂMETROS REALMENTE DISPONÍVEIS

### Core API (`/JSON/core/`)
| Endpoint | Tipo | Parâmetros | Status |
|----------|------|------------|--------|
| `view/version/` | GET | — | ✅ Funcionando |
| `view/hosts/` | GET | — | ✅ Funcionando |
| `view/sites/` | GET | — | ✅ Funcionando |
| `view/urls/` | GET | `baseurl` (opcional) | ✅ Funcionando |
| `view/messages/` | GET | `baseurl`, `start`, `count` (opcionais) | ✅ Funcionando |
| `view/mode/` | GET | — | ✅ Disponível |
| `view/sessionLocation/` | GET | — | ✅ Disponível |
| `action/newSession/` | POST | `name`, `overwrite` (opcionais) | ✅ Testado |
| `action/loadSession/` | POST | `name` | ✅ Disponível |
| `action/saveSession/` | POST | `name`, `overwrite` | ✅ Disponível |
| `action/shutdown/` | POST | — | ✅ Disponível |
| `action/setMode/` | POST | `mode` (safe/protected/standard/attack) | ✅ Disponível |
| `action/accessUrl/` | POST | `url`, `followRedirects`, `contextName`, `userName` | ✅ Disponível |

### Context API (`/JSON/context/`)
| Endpoint | Tipo | Parâmetros | Status |
|----------|------|------------|--------|
| `view/contextList/` | GET | — | ✅ Testado |
| `view/context/` | GET | `contextName` | ✅ Disponível |
| `view/includeRegexs/` | GET | `contextName` | ✅ Disponível |
| `view/excludeRegexs/` | GET | `contextName` | ✅ Disponível |
| `action/newContext/` | POST | `contextName` | ✅ Testado (retorna `contextId`) |
| `action/removeContext/` | POST | `contextName` | ✅ Disponível |
| `action/includeInContext/` | POST | `contextName`, `regex` | ✅ Disponível |
| `action/excludeFromContext/` | POST | `contextName`, `regex` | ✅ Disponível |
| `action/setContextInScope/` | POST | `contextName`, `booleanInScope` | ✅ Disponível |

### Alert API (`/JSON/alert/`)
| Endpoint | Tipo | Parâmetros | Status |
|----------|------|------------|--------|
| `view/alerts/` | GET | `baseurl`, `start`, `count`, `riskId`, `contextName`, `falsePositive` | ✅ Funcionando |
| `view/alertsSummary/` | GET | `baseurl` | ✅ Funcionando |
| `view/numberOfAlerts/` | GET | `baseurl`, `riskId` | ✅ Funcionando |
| `view/alert/` | GET | `id` | ✅ Disponível |
| `action/deleteAlert/` | POST | `id` | ✅ Disponível |
| `action/deleteAllAlerts/` | POST | — | ✅ Disponível |
| `action/updateAlert/` | POST | `id`, `name`, `riskId`, `confidenceId`, `description`... | ✅ Disponível |

### Passive Scan API (`/JSON/pscan/`) — **Requer add-on `pscanrules`**
| Endpoint | Tipo | Parâmetros | Status |
|----------|------|------------|--------|
| `view/scanners/` | GET | — | ⚠️ Array vazio sem add-on |
| `view/recordsToScan/` | GET | — | ✅ Disponível |
| `view/scanOnlyInScope/` | GET | — | ✅ Disponível |
| `action/setEnabled/` | POST | `enabled` | ✅ Disponível |
| `action/enableAllScanners/` | POST | — | ✅ Disponível |
| `action/disableAllScanners/` | POST | — | ✅ Disponível |

### Active Scan API (`/JSON/ascan/`) — **Requer add-on `ascanrules`**
| Endpoint | Tipo | Parâmetros | Status |
|----------|------|------------|--------|
| `view/scanPolicyNames/` | GET | — | ✅ Testado (retorna `["Default Policy"]`) |
| `view/scanners/` | GET | `scanPolicyName`, `categoryId` | ⚠️ Array vazio sem add-on |
| `view/status/` | GET | `scanId` | ✅ Disponível |
| `view/scans/` | GET | — | ✅ Disponível |
| `action/scan/` | POST | `url`, `recurse`, `inScopeOnly`, `scanPolicyName`, `method`, `postData`, `contextId` | ✅ Disponível |
| `action/pause/` | POST | `scanId` | ✅ Disponível |
| `action/stop/` | POST | `scanId` | ✅ Disponível |
| `action/removeScan/` | POST | `scanId` | ✅ Disponível |

### Spider API (`/JSON/spider/`) — **Requer add-on `spider`**
| Status | ❌ Não disponível sem add-on |
|--------|------------------------------|

### Reports API (`/OTHER/`) — **Requer add-on `reports`**
| Endpoint | Status |
|----------|--------|
| `htmlreport/`, `jsonreport/`, `xmlreport/`, `mdreport/` | ❌ `no_implementor` sem add-on |

---

## 3. DEPENDÊNCIAS NECESSÁRIAS (ADD-ONS OBRIGATÓRIOS)

| Funcionalidade | Add-on | ID | Status |
|----------------|--------|-----|--------|
| **Core/Proxy** | Network | `network` | ✅ Obrigatório (já incluído) |
| **Telemetria** | Call Home | `callhome` | ✅ Obrigatório (já incluído) |
| **Spider** | Spider | `spider` | ⚠️ Necessário para crawling |
| **Passive Scan Rules** | PScan Rules | `pscanrules` | ⚠️ Necessário para regras de scan passivo |
| **Active Scan Rules** | AScan Rules | `ascanrules` | ⚠️ Necessário para regras de scan ativo |
| **Relatórios** | Reports | `reports` | ⚠️ Necessário para geração de relatórios |
| **Spider AJAX** | Spider Ajax | `spiderAjax` | Opcional (SPAs) |

**Nota**: Os add-ons são arquivos `.zap` que devem ser colocados no diretório `plugin/` do ZAP.

---

## 4. CONFIGURAÇÃO DA API E SEGURANÇA

### Iniciar ZAP em modo daemon com API aberta:
```bash
./zap.sh -daemon -port 8090 -config api.disablekey=true -silent
```

### Parâmetros de configuração da API (OptionsParamApi.java):
| Propriedade | Chave | Padrão | Descrição |
|-------------|-------|--------|-----------|
| Habilitada | `api.enabled` | `true` | Ativa/desativa API |
| UI Habilitada | `api.uienabled` | `true` | Interface web da API |
| Apenas HTTPS | `api.secure` | `false` | Força HTTPS |
| Desabilitar Key | `api.disablekey` | `false` | **Use `true` para desenvolvimento** |
| Preencher Key | `api.autofillkey` | `false` | Preenche key automaticamente |
| JSONP Habilitado | `api.enablejsonp` | `false` | Suporte JSONP |
| Sem Key p/ Safe Ops | `api.nokeyforsafeops` | `false` | Views não precisam de key |
| Endereços Permitidos | `api.addrs` | `127.0.0.1`, `localhost`, `[::1]` | IPs autorizados |

### Autenticação:
- **API Key**: Header `X-ZAP-API-Key` ou parâmetro `apikey`
- **Nonce**: Header `X-ZAP-API-Nonce` ou parâmetro `apinonce` (one-time)
- **Endereços permitidos**: Por padrão apenas localhost — configurável via UI ou API

---

## 5. PROBLEMAS ENCONTRADOS NA AUDITORIA

| Item | Relatório | Problema Real | Correção |
|------|-----------|---------------|----------|
| Spider API | 02-security-engine.md | Não existe no core | Requer add-on `spider` |
| PScan API | 02-security-engine.md | `PassiveScanAPI` marcado `@Deprecated(since="2.16.0", forRemoval=true)` | Usar add-on `pscan` |
| AScan API | 02-security-engine.md | Funciona mas scanners vazios sem `ascanrules` | Instalar add-on |
| Reports | 05-reports-portuguese.md | Endpoints `/OTHER/*report` não existem no core | Requer add-on `reports` |
| API Host/Port | 03-interface-mapping.md | Não há `api.host`/`api.port` — usa `proxy.ip`/`proxy.port` | Configurar via `-port` e `proxy.ip` |
| Java Version | 07-file-reference-index.md | Java 17 confirmado | ✅ Correto |
| Authentication | 03-interface-mapping.md | API Key obrigatória por padrão | Usar `api.disablekey=true` |

---

## 6. ESTRUTURA RECOMENDADA PARA O PROJETO CYBERTRACE

```
cybertrace/
├── cybertrace-core/          # Lógica de negócio, modelos, serviços
│   ├── model/                # Entidades: Site, Vulnerability, Scan, Report
│   ├── service/              # ZapClient, ScanOrchestrator, ReportGenerator
│   └── config/               # CyberTraceConfig, ZapConnectionConfig
├── cybertrace-desktop/       # Aplicação Swing (Java 17)
│   ├── ui/                   # Sidebar, Dashboard, Cards, Dialogs
│   ├── component/            # Componentes reutilizáveis (tabelas, gráficos)
│   └── theme/                # Cores: #111827, #F8FAFC, #5EEAD4, #0F766E
├── cybertrace-zap-runner/    # Wrapper para gerenciar processo ZAP
│   ├── ZAPLauncher           # Inicia/para ZAP daemon
│   ├── ZAPHealthCheck        # Verifica API responsiveness
│   └── AddOnManager          # Instala/verifica add-ons necessários
└── cybertrace-common/        # DTOs, enums, utilitários compartilhados
```

### Tecnologias:
- **Java 17** (compatível com ZAP)
- **Gradle** (multi-module)
- **Swing** + **FlatLaf** (tema moderno)
- **Jackson/Gson** (JSON parsing)
- **OkHttp** (HTTP client para API ZAP)

---

## 7. PLANO DE IMPLEMENTAÇÃO POR ETAPAS

### Etapa 1: Fundação (Semana 1-2)
- [ ] Configurar projeto Gradle multi-module
- [ ] Implementar `ZAPLauncher` com ProcessBuilder
- [ ] Implementar `ZapClient` (OkHttp + JSON)
- [ ] Health check: `GET /JSON/core/view/version/`
- [ ] Testes de integração com ZAP real

### Etapa 2: Core API Wrapper (Semana 2-3)
- [ ] `ContextService`: CRUD de contextos
- [ ] `ScanService`: Spider, Passive, Active Scan
- [ ] `AlertService`: Listagem, filtros, resumo
- [ ] `SessionService`: Nova, carregar, salvar
- [ ] Mapear todos os endpoints confirmados

### Etapa 3: UI - Sidebar + Dashboard (Semana 3-4)
- [ ] Sidebar fixa (#111827) com 7 itens
- [ ] Dashboard: 4 cards (Sites, Vulns, Risco Alto, Análises)
- [ ] Tema: FlatLaf + cores customizadas
- [ ] Responsividade básica

### Etapa 4: Fluxo "Analisar Site" (Semana 4-5)
- [ ] Card "Nova análise de segurança"
- [ ] Campo URL + validação
- [ ] Botão "Iniciar análise" → cria contexto → spider → passive → active
- [ ] Progress bar + status em tempo real (polling `/JSON/ascan/view/status/`)

### Etapa 5: Sites + Vulnerabilidades (Semana 5-6)
- [ ] Tabela de Sites (tree ou flat)
- [ ] Tabela de Vulnerabilidades (filtro por risco, busca)
- [ ] Detalhe de vulnerabilidade (request/response, evidência)

### Etapa 6: Histórico + Relatórios (Semana 6-7)
- [ ] Histórico de scans com status
- [ ] Exportação: HTML, JSON, Markdown (via add-on `reports`)
- [ ] Templates de relatório customizados

### Etapa 7: Configurações + Polish (Semana 7-8)
- [ ] Tela de configurações: ZAP path, porta, API key, add-ons
- [ ] Instalador automático de add-ons necessários
- [ ] Testes E2E, logging, tratamento de erros
- [ ] Empacotamento (jpackage/installer)

---

## 8. TESTES REALIZADOS E RESULTADOS

| Teste | Comando | Resultado |
|-------|---------|-----------|
| Build ZAP | `./gradlew :zap:jar` | ✅ BUILD SUCCESSFUL |
| Build Core Dist | `./gradlew :zap:distCore` | ✅ Gera distribuição funcional |
| Daemon Startup | `-daemon -port 8090 -config api.disablekey=true` | ✅ Inicia em ~12s |
| Core Version | `GET /JSON/core/view/version/` | ✅ `{"version":"2.18.0-SNAPSHOT"}` |
| New Session | `POST /JSON/core/action/newSession/` | ✅ `{"Result":"OK"}` |
| New Context | `POST /JSON/context/action/newContext/` | ✅ Retorna `contextId` |
| Context List | `GET /JSON/context/view/contextList/` | ✅ Lista contextos |
| Alerts List | `GET /JSON/alert/view/alerts/` | ✅ Array vazio (sem scans) |
| Scan Policies | `GET /JSON/ascan/view/scanPolicyNames/` | ✅ `["Default Policy"]` |
| PScanners | `GET /JSON/pscan/view/scanners/` | ⚠️ Array vazio (sem `pscanrules`) |
| AScanners | `GET /JSON/ascan/view/scanners/` | ⚠️ Array vazio (sem `ascanrules`) |
| Reports | `GET /OTHER/htmlreport/` | ❌ `no_implementor` (sem `reports`) |
| Spider | `GET /JSON/spider/view/` | ❌ `no_implementor` (sem `spider`) |

---

## 9. CONCLUSÃO

**Status**: Verificação técnica concluída. Nenhum código-fonte do ZAP foi modificado. A arquitetura pretendida (CyberTrace desktop + ZAP daemon separado via API REST) é **técnica e completamente viável** com a base de código atual do OWASP ZAP 2.18.0-SNAPSHOT.

**Próximos passos**: Aguardando aprovação para iniciar Etapa 1 — Fundação (ZAPLauncher + ZapClient).
