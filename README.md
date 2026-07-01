# RFMochilas

Plugin de mochilas para servidores Paper 1.21, com tiers, receitas de upgrade e armazenamento dos itens diretamente no item da mochila.

Criado por **sxnifero**  
GitHub: <https://github.com/sxnifero>

## Recursos

- Comando `/mochila` com menu de resgate e receitas.
- Mochila inicial resgatável uma vez por jogador.
- Tiers: Couro, Cobre, Ferro, Ouro, Diamante e Netherita.
- Upgrades por craft e mesa de ferreiro.
- Bloqueio contra colocar mochilas dentro de mochilas e shulker boxes.
- Dados salvos no `PersistentDataContainer` do item.

## Preview

<p align="center">
  <img src="assets/menu-principal.png" alt="Menu principal do RFMochilas" width="420">
  <img src="assets/mochila-aberta.png" alt="Mochila aberta" width="420">
</p>

<p align="center">
  <img src="assets/receita-mochila.png" alt="Receita de mochila" width="420">
  <img src="assets/craft-mochila.png" alt="Craft de mochila" width="420">
</p>

## Requisitos

- Java 21.
- Maven 3.9+.
- Servidor Paper compatível com API 1.21.

O plugin não precisa de banco de dados e não exige plugins externos obrigatórios. A dependência `paper-api` é usada apenas para compilar e já é fornecida pelo servidor em runtime.

## Como compilar

```bash
mvn clean package
```

O arquivo final será gerado em:

```text
target/RFMochilas-1.0.jar
```

## Como instalar

1. Compile o projeto com Maven.
2. Copie `target/RFMochilas-1.0.jar` para a pasta `plugins/` do servidor.
3. Reinicie o servidor.
4. Use `/mochila` dentro do jogo.

## Estrutura

```text
src/main/java/redefenix/mochilas/   Código fonte do plugin
src/main/resources/plugin.yml       Metadata do plugin
pom.xml                             Configuração Maven
```

## Observações técnicas

As mochilas guardam os itens serializados em Base64 dentro do próprio item, usando `PersistentDataContainer`. Isso evita banco de dados, mas significa que perder o item da mochila também perde o conteúdo salvo nela.

## Autor

Desenvolvido por **sxnifero** para portfólio e uso em servidores Paper.

- GitHub: <https://github.com/sxnifero>

## Licença

Defina uma licença antes de publicar o repositório, como MIT ou GPL-3.0, se quiser permitir uso, cópia e modificação por outras pessoas.
