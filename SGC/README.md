# SGC — Sistema de Gestão Comercial

## Sobre o projeto

O SGC é um sistema desktop desenvolvido em Java para auxiliar no gerenciamento de pequenos estabelecimentos comerciais, permitindo controlar produtos, serviços, estoque, funcionários e vendas.

## Funcionalidades

- Autenticação de usuários.
- Cadastro inicial de administrador.
- Gerenciamento de funcionários e permissões.
- Cadastro e gerenciamento de categorias.
- Cadastro de produtos e serviços.
- Controle de estoque.
- Registro de entradas, saídas e ajustes de estoque.
- Registro de vendas com descontos.
- Baixa automática de estoque durante as vendas.
- Histórico de movimentações de estoque.
- Histórico de vendas.

## Tecnologias utilizadas

- Java
- Java Swing
- MySQL
- JDBC
- MySQL Connector/J
- BlueJ

## Organização do projeto

- `model`: classes que representam os dados do sistema.
- `dao`: acesso e operações com o banco de dados.
- `config`: configuração da conexão com o banco.
- `service`: regras de negócio e validações.
- `view`: telas e interface gráfica.
- `lib`: biblioteca MySQL Connector/J.

## Banco de dados

O sistema utiliza MySQL.

1. Instale e inicie o MySQL Server.
2. Crie o banco de dados executando o arquivo `sgc_db.sql`.
3. Configure as credenciais de conexão no arquivo `config/ConexaoDB.java`.
4. Certifique-se de que o MySQL Connector/J esteja incluído nas bibliotecas do projeto.

O arquivo `sgc_db.sql` contém a estrutura das tabelas e os relacionamentos necessários para o funcionamento do sistema.

## Configuração da conexão

Antes de executar o sistema, abra `config/ConexaoDB.java` e configure:

- Endereço e porta do servidor MySQL.
- Nome do banco de dados.
- Usuário do MySQL.
- Senha do MySQL.

**Importante:** as credenciais devem corresponder à instalação local do MySQL. Não utilize senhas pessoais ou credenciais privadas no repositório público.

## Como executar

1. Abra o projeto no BlueJ.
2. Verifique se o Connector/J está configurado.
3. Confirme se o MySQL Server está ativo.
4. Compile as classes do projeto.
5. Execute a classe `TelaPrincipal`, que inicia o fluxo de autenticação pela tela de login.
6. No primeiro acesso, cadastre o administrador inicial.

## Controle de acesso

O sistema possui dois perfis:

- **ADMIN:** acesso ao gerenciamento de usuários e às funcionalidades operacionais.
- **FUNCIONARIO:** acesso às funcionalidades operacionais, sem acesso ao gerenciamento de usuários.

## Observações

Este projeto foi desenvolvido como atividade acadêmica do curso de Análise e Desenvolvimento de Sistemas.

---

**SGC — Sistema de Gestão Comercial**