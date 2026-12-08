# VerificaSenha

Ferramenta em Java 17 para qualquer pessoa descobrir, **de forma privada**, se uma
senha que ela usa já apareceu em vazamentos de dados conhecidos — sem nunca enviar
a senha real pela rede.

## O problema que este projeto ataca

Bilhões de combinações de e-mail e senha já vazaram de empresas ao longo dos anos
(LinkedIn, Adobe, Dropbox, entre muitas outras) e circulam publicamente. Como a
maioria das pessoas reutiliza a mesma senha em vários sites, criminosos pegam essas
listas vazadas e testam as mesmas credenciais em bancos, e-mail e redes sociais —
um ataque chamado **credential stuffing**. É hoje um dos métodos mais usados para
invadir contas, muito mais comum do que ataques técnicos sofisticados.

A defesa mais eficaz contra isso é simples: **nunca reutilizar senha, e saber quando
uma delas já vazou** para trocá-la. Esta ferramenta ajuda exatamente nisso.

## Como funciona (k-anonimato)

O programa usa a API pública e gratuita **Pwned Passwords**, do projeto
[Have I Been Pwned](https://haveibeenpwned.com), criado pelo pesquisador de
segurança Troy Hunt. O protocolo garante privacidade total através de uma técnica
chamada **k-anonimato**:

1. A senha é transformada em hash SHA-1 **localmente**, nesta máquina.
2. Só os **5 primeiros caracteres** do hash são enviados à API.
3. A API devolve todos os sufixos de hash que começam com aquele prefixo
   (tipicamente centenas ou milhares de resultados).
4. A comparação final com o sufixo completo é feita **localmente**.

Resultado: a senha nunca sai da sua máquina, nem mesmo o hash completo dela. É o
mesmo modelo usado pelo Google Chrome e pelo 1Password para avisar sobre senhas
comprometidas.

> SHA-1 é usado aqui só porque é o protocolo que a API pública exige. Para
> **armazenar** senhas com segurança, o algoritmo certo é outro (PBKDF2, bcrypt ou
> Argon2) — veja o projeto [sig-ciberseguranca](https://github.com/0taviosilv4/sig-ciberseguranc)
> para um exemplo disso.

## Funcionalidades

| Modo | O que faz |
|---|---|
| Verificação única (online) | Checa uma senha contra a base real do Have I Been Pwned |
| Verificação única (offline) | Checa contra uma base de demonstração, sem precisar de internet |
| Verificação em lote | Lê um arquivo com várias senhas (uma por linha) e gera um resumo — útil para revisar as senhas de uma família ou pequena equipe |

Em todos os modos, o programa também avalia a **força** da senha (tamanho,
maiúsculas, minúsculas, números, símbolos).

## Como executar

```bash
mvn test                      # roda os testes
mvn package                   # gera o JAR
java -jar target/verificasenha-1.0.0.jar
```

Sem Maven:

```bash
mkdir out && javac -d out $(find src/main -name "*.java")
java -cp out br.verificasenha.Main
```

## Aviso de privacidade e uso responsável

- **Não digite senhas que não são suas.** Esta ferramenta é para você verificar as
  próprias senhas, ou ajudar alguém que pediu sua ajuda diretamente.
- No **modo em lote**, o arquivo de entrada fica com senhas em texto puro no disco
  enquanto você não o apaga. **Apague o arquivo depois de usar.**
- O modo online depende da API pública do Have I Been Pwned; se não houver
  internet, o programa cai automaticamente para o modo offline.
- Encontrar uma senha "não vazada" não é garantia de segurança total — é um
  indicador, não uma certificação.

## Estrutura

```
src/main/java/br/verificasenha/
├── Main.java
├── core/     (HashUtil, VerificadorVazamento, BaseOfflineDemo, ValidadorForca)
└── modelo/   (ResultadoVerificacao)
src/test/java/br/verificasenha/NucleoTest.java
```

## Próximos passos

- Interface web simples (HTML + API local) para quem não gosta de terminal
- Verificação também de e-mails vazados (API HIBP tem esse endpoint também)
- Gerador de senhas fortes e únicas embutido
- Exportar relatório do modo em lote em PDF

## Licença

MIT
