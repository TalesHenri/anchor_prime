Portal Demo — Portal de Relacionamento para Pedidos Corporativos de Brindes

Uma aplicação web full-stack para gerenciamento de pedidos corporativos de brindes entre uma empresa cliente e uma empresa fornecedora. O projeto simula um fluxo B2B real, onde um lado cria solicitações e o outro gerencia produção, entrega, status de pagamento, alertas, acesso de usuários e histórico anual.

Este repositório é uma versão sanitizada para portfólio. Nomes de empresas, credenciais, IPs, logos e dados operacionais foram substituídos por informações fictícias de demonstração.

Visão Geral

O Portal Demo foi projetado para um cenário de pequena empresa, onde o fornecedor hospeda o sistema em sua própria máquina e fornece aos clientes um link simples de acesso via navegador.

A interface segue um fluxo semelhante a uma planilha, mas adiciona autenticação, permissões baseadas em funções, cálculos automáticos, alertas, controle de status e arquivamento histórico.

A aplicação pode ser utilizada em navegadores desktop e mobile. Também inclui comportamentos relacionados a PWA para criação de ícone na tela inicial e exibição de badge/alerta quando suportado pelo navegador.

Principais Funcionalidades
Autenticação baseada em e-mail
Fluxo aberto de cadastro de clientes
Perfil administrador do fornecedor para gerenciamento de usuários do lado fornecedor
Controle de acesso baseado em funções
Tabela de pedidos em estilo planilha
Campos manuais e automáticos para controle dos pedidos
Registro automático de data/hora da solicitação e mês solicitado
Cálculo automático do valor total
Fluxo de status dos pedidos
Status de pagamento restrito a usuários do fornecedor
Rastreamento de atualizações com usuário e data/hora
Alertas persistentes para pedidos novos ou alterados
Configuração PWA compatível com dispositivos móveis
Suporte a badge do aplicativo quando disponível no navegador
Scripts para geração de atalhos desktop
Histórico anual para pedidos concluídos e pagos
Hospedagem local com PostgreSQL e RabbitMQ via Docker Compose
Regras de Negócio
Perfil Cliente

Usuários clientes podem:

Criar pedidos
Editar detalhes dos pedidos
Visualizar status dos pedidos
Marcar pedidos como pendentes ou entregues, conforme regras de negócio
Utilizar autocomplete para marcas e itens repetidos
Perfil Fornecedor

Usuários fornecedores podem:

Visualizar todos os pedidos
Atualizar status de produção
Marcar pedidos como pagos
Informar datas de status para rastreabilidade
Receber alertas internos sobre pedidos novos ou alterados
Perfil Administrador do Fornecedor

Administradores do fornecedor podem:

Criar acessos do lado fornecedor
Excluir perfis de usuários
Gerenciar todas as ações do fluxo do fornecedor
Campos do Pedido

O formulário do pedido segue uma estrutura inspirada em planilhas:

Campo	Comportamento
Finalidade	Entrada manual pelo cliente
Solicitante	Preenchido automaticamente pelo usuário logado
Mês solicitado	Preenchido automaticamente
Marca	Entrada manual com autocomplete
Item	Entrada manual com autocomplete
Cor	Entrada manual
Quantidade	Entrada manual
Valor unitário	Entrada manual
Valor total	Calculado automaticamente
Data de entrega	Entrada manual
Status do pedido	Controlado por função
Status de pagamento	Atualização apenas pelo fornecedor
Atualizado por / atualizado em	Preenchido automaticamente após alterações
Stack Tecnológica
Backend
Java 17
Spring Boot
Spring Security
Autenticação JWT
Spring Data JPA
Migrações Flyway
PostgreSQL
RabbitMQ reservado para futuros fluxos de notificação
Frontend
HTML
CSS
JavaScript Vanilla
Manifesto PWA
Service Worker
Browser Notification API
App Badge API quando suportado
Infraestrutura
Docker Compose para PostgreSQL e RabbitMQ
Scripts auxiliares para Windows voltados à inicialização local e criação de atalhos
Estrutura do Projeto
src/main/java/com/portaldemo
  config/          Segurança, dados iniciais de demonstração, configurações compartilhadas
  controller/      Endpoints REST
  dto/             DTOs de requisição/resposta
  model/           Entidades JPA e enums
  repository/      Repositórios Spring Data
  security/        Filtro JWT e serviço de token
  service/         Regras de negócio


src/main/resources
  db/migration/    Migrações Flyway
  static/          Arquivos frontend, assets PWA, ícones e estilos
Credenciais de Demonstração
Administrador do fornecedor

E-mail: admin@fornecedor.demo
Senha: Demo@12345

Usuário cliente de demonstração

E-mail: cliente@demo.local
Senha: Demo@12345

Essas são apenas credenciais de demonstração. Em um ambiente real, devem ser substituídas imediatamente.

Executando Localmente
Requisitos
Java 17 ou superior
Maven
Docker Desktop
Iniciar dependências
docker compose up -d
Executar a aplicação
mvn spring-boot:run

A aplicação estará disponível em:

http://localhost:8080
Build
mvn clean package

Os artefatos gerados são ignorados pelo Git e não devem ser enviados ao repositório.

Acesso em Rede Local

O cenário original de negócio utiliza implantação em rede local. A máquina do fornecedor hospeda o sistema, e as máquinas clientes acessam através do IP da máquina do fornecedor:

http://SEU-IP-LOCAL:8080/

O repositório inclui scripts auxiliares para criação de atalhos desktop nesse fluxo. Para uso público em portfólio, revise e adapte esses scripts ao seu ambiente antes de executá-los.

Observações Mobile/PWA

O aplicativo pode ser adicionado à tela inicial do celular através do navegador. Ele inclui suporte para:

Manifesto PWA
Cache via Service Worker
Notificações do navegador mediante permissão
Indicador badge do aplicativo quando suportado pelo navegador

O suporte varia entre navegadores, especialmente no iOS. Notificações push que funcionam de forma confiável com o aplicativo totalmente fechado exigem HTTPS e uma configuração Web Push em produção.

Observações de Segurança

Esta é uma versão demo/portfólio. Antes de utilizar em produção, considere:

Mover segredos para variáveis de ambiente
Substituir credenciais de demonstração
Forçar HTTPS
Revisar CORS e exposição de rede
Adicionar fluxo de redefinição de senha
Adicionar logs de auditoria para operações críticas
Melhorar infraestrutura de notificações push mobile
Adicionar testes automatizados
Destaques para Portfólio

Este projeto demonstra:

Transformação de um processo de negócio baseado em planilhas em uma aplicação web
Permissões baseadas em funções em um fluxo B2B
Preocupações práticas de implantação local
UX frontend voltada para uso operacional diário
Gerenciamento do ciclo de vida dos dados entre pedidos ativos e histórico
Progressive enhancement para alertas mobile e acesso semelhante a aplicativo
Licença

Este projeto foi publicado como exemplo demo/portfólio. Adicione um arquivo de licença antes de distribuir ou permitir reutilização.
