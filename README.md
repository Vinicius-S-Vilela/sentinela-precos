# 🛡️ Sentinela - Plataforma de Monitoramento de Preços e Alertas

![Angular](https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Telegram API](https://img.shields.io/badge/Telegram_API-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white)

O **Sentinela** é uma aplicação Full-Stack (SaaS) projetada para monitorar preços de produtos em grandes e-commerces (como Amazon e Mercado Livre) e notificar usuários automaticamente via Telegram quando o preço atinge um valor alvo.

---

## ⚠️ Status do Projeto: Descontinuado (Disponível para Estudo)

Este projeto foi **descontinuado** e seu código-fonte foi aberto e disponibilizado para fins de estudo, consulta e uso livre pela comunidade. 

**Motivo da Descontinuação:** 
O encerramento do desenvolvimento ativo ocorreu devido a mudanças estratégicas de prioridades, evolução dos objetivos profissionais e limitação de tempo para manutenção contínua. 

Embora o sistema possua uma arquitetura de alta qualidade, testes bem-sucedidos de segurança e multi-tenancy, a manutenção de crawlers de extração de dados (Web Scraping) contra gigantes do e-commerce exige constante atualização para contornar sistemas de segurança corporativos (como Cloudflare, bloqueios de IP e CAPTCHAs dinâmicos). A evolução natural deste software exigiria a migração para APIs oficiais (como a PA-API da Amazon) ou serviços pagos de proxy, o que foge do escopo atual de tempo e recursos disponíveis. O projeto cumpre de forma excelente seu papel arquitetural e serve como um ótimo material de estudo avançado.

---

## 📖 Descrição Geral e Motivação

Muitos consumidores perdem oportunidades de compra por não conseguirem acompanhar as flutuações diárias de preços. O Sentinela nasceu para automatizar essa vigilância. 

O sistema conta com um **Backend em Java (Spring Boot)** robusto, capaz de gerenciar múltiplos usuários isoladamente (Multi-tenancy), realizar varreduras agendadas e enviar mensagens através de integrações. O **Frontend em Angular** oferece um painel de controle interativo, reativo e seguro para o gerenciamento de links e alertas.

## 🎯 Objetivos do Projeto

* Construir um ecossistema seguro e escalável utilizando JWT.
* Garantir isolamento total de dados entre usuários registrados.
* Criar rotinas automatizadas (Schedulers) para checagem de concorrência.
* Integrar notificações em tempo real usando a API do Telegram.
* Fornecer uma interface rica e amigável para gestão dos alertas.

---

## ✨ Principais Funcionalidades

* **Autenticação e Autorização:** Login e registro protegidos por Spring Security e JWT.
* **Multi-tenancy:** Usuários gerenciam e visualizam exclusivamente os próprios alertas.
* **Web Scraping Resiliente:** Coleta de dados com estratégia de fallback ("Aguardando sincronização") para evitar falhas no banco de dados quando bloqueios de IP ocorrem.
* **Integração com Telegram:** Disparo de notificações via bot (@SentinelaBot) baseado no telegram_chat_id vinculado ao usuário.
* **Dashboard Interativo (Angular):** Modais responsivos, feedback visual de status (Ativo, Pausado, Notificado, Erro) e gestão de CRUD com PrimeNG.
* **Processamento Assíncrono:** Agendador de tarefas (Scheduler) no backend para varredura cíclica sem intervenção manual.

---

## 🏗️ Arquitetura e Tecnologias Utilizadas

O projeto segue uma arquitetura baseada em API RESTful, desacoplando totalmente a interface do usuário das regras de negócio.

### Backend (Java / Spring Boot)
* **Spring Boot 3+ / Java:** Core da aplicação.
* **Spring Security & JWT:** Implementado via OncePerRequestFilter (SecurityFilter) para validar tokens e injetar o usuário no contexto da requisição.
* **Spring Data JPA / Hibernate:** Mapeamento objeto-relacional (ORM).
* **PostgreSQL:** Banco de dados relacional.
* **Integração:** Telegram Bot API para notificações.

### Frontend (Angular / TypeScript)
* **Angular 17+:** Componentes Standalone, injeção de dependências moderna.
* **PrimeNG:** Biblioteca de UI (Tables, Dialogs, Tags, Inputs).
* **Interceptors HTTP:** Injeção automática de tokens Bearer nas requisições.
* **Gestão de Estado/Sincronia:** Uso estratégico de setTimeout e ChangeDetectorRef para garantir fluidez na UI e evitar erros de ciclo de vida (NG0100).

---

## 🗄️ Estrutura do Banco de Dados

O banco de dados (sentineladb) foi modelado garantindo integridade referencial:

1. **users**: Armazena credenciais (login, password), role de acesso e o telegram_chat_id para notificações.
2. **tb_products**: Armazena as informações brutas lidas do e-commerce (url_original, name, current_price, market_place, url_image). Possui chave estrangeira user_id.
3. **tb_price_alerts**: Relaciona o produto a uma regra de negócio, armazenando o target_price, status atual do monitoramento e data de notificação.

---

## 🚀 Como Executar o Projeto Localmente

### Pré-requisitos
* Java 17+
* Node.js 18+ e Angular CLI
* PostgreSQL rodando na porta 5432
* Um Token de Bot do Telegram (obtido via BotFather)

### Configuração do Backend
1. Clone o repositório.
2. Navegue até a pasta do backend: cd backend-sentinela
3. Altere o arquivo src/main/resources/application.properties com suas credenciais do PostgreSQL e do Telegram:

spring.datasource.url=jdbc:postgresql://localhost:5432/sentineladb
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update

telegram.bot.token=SEU_TOKEN_AQUI
api.security.token.secret=SUA_CHAVE_SECRETA_JWT

4. Execute o projeto na sua IDE (Eclipse/IntelliJ) ou via Maven. O backend rodará em http://localhost:8080.

### Configuração do Frontend
1. Navegue até a pasta do frontend: cd frontend-sentinela
2. Instale as dependências executando: npm install
3. Inicie o servidor de desenvolvimento: ng serve
4. Acesse no navegador: http://localhost:4200

---

## 🧠 Desafios e Decisões Arquiteturais

Durante o desenvolvimento, algumas soluções técnicas de alto nível foram implementadas:

1. **Resolvendo o erro NG0100 (Angular):** Ao integrar modais do PrimeNG com chamadas rápidas ao backend, o Angular acusava divergências na detecção de mudanças (ExpressionChangedAfterItHasBeenCheckedError). Isso foi resolvido estruturando as atualizações de variáveis associadas a comandos precisos de this.cd.detectChanges() e setTimeout, sincronizando o DOM com a memória.
2. **Arquitetura Multi-Tenant e DTOs:** O cadastro original dependia do envio do ID do Telegram pelo frontend. A solução implementada relaxou a obrigatoriedade no DTO (CreateAlertDTO) e migrou a responsabilidade do vínculo para o AlertService, que passou a extrair o user_id e o telegram_chat_id diretamente do contexto de segurança do usuário autenticado pelo token JWT, fechando brechas de vulnerabilidade.
3. **Resiliência no Scraping:** Para contornar bloqueios repentinos das lojas virtuais que retornavam null e quebravam inserções no banco, a lógica do CrawlerService foi blindada. Agora, em caso de falha de conexão, o sistema salva o item com um status provisório ("Aguardando sincronização") garantindo a usabilidade do painel e permitindo novas tentativas futuras de forma transparente.

---

## 🗺️ Roadmap (Ideias para Continuação)

Se você deseja fazer um fork e continuar este projeto, aqui estão algumas features arquitetadas que estavam no radar:

* **Integração Lomadee:** Transformar automaticamente os links adicionados em links de afiliados (DeepLinks) antes de salvá-los no banco para viabilizar monetização.
* **Vitrine de Ofertas Top 10:** Criação de um endpoint público GET /products/latest para exibir na Home os últimos descontos encontrados pela base, de forma anônima.
* **Onboarding Dinâmico do Telegram:** Gerar um QR Code ou botão de redirecionamento (t.me/Bot?start) diretamente no dashboard para que o usuário inicie a conversa obrigatória com o bot de maneira mais fluida e intuitiva.

---

## 🤝 Contribuição

Como o projeto está descontinuado, não haverá análise ativa de Pull Requests. Sinta-se à vontade, porém, para realizar um fork, aplicar as melhorias listadas no Roadmap e utilizar o projeto como base para o seu próprio portfólio!

## 📄 Licença

Este projeto é distribuído sob a licença MIT. Você tem permissão total para usar, modificar e distribuir este código-fonte em seus projetos pessoais ou comerciais.
