# Locadora de Filmes

Sistema desktop de locadora de filmes em **Java + Swing**, feito para a disciplina de Programação III. Cadastra filmes e clientes, aluga com carrinho, registra devoluções com multa por atraso e gera relatórios.

![Tela de locação](docs/tela-locacao.png)

## Funcionalidades

- **Filmes:** cadastro e catálogo com busca e filtros por gênero e categoria.
- **Clientes:** cadastro com validação de CPF e plano de assinatura.
- **Locação:** carrinho com vários filmes, bloqueio por classificação indicativa (idade do cliente) e por pendências, descontos de plano e promoção "leve 3, pague 2".
- **Devolução:** cálculo de atraso e multa conforme a categoria do filme e o plano do cliente.
- **Relatórios** e comprovantes.
- **Persistência** em arquivos (pasta `dados/`, criada ao rodar).

## Regras por categoria

| Categoria | Diária | Prazo | Multa por dia |
|---|---|---|---|
| Lançamento | R$ 8,00 | 2 dias | R$ 6,00 |
| Catálogo | R$ 5,00 | 3 dias | R$ 3,00 |
| Infantil | R$ 4,00 | 3 dias | R$ 2,50 |
| Clássico | R$ 3,50 (metade a partir do 3º dia) | 5 dias | R$ 2,00 |

## Conceitos de orientação a objetos

- **Herança e polimorfismo:** `Midia` é abstrata. `FilmeLancamento`, `FilmeCatalogo`, `FilmeInfantil` e `FilmeClassico` implementam cada uma o seu preço, prazo e multa.
- **Interfaces:** `Calculavel` (valor e multa) e `Promocao` (novas promoções sem mexer na locação).
- **Exceções próprias:** `ClienteBloqueadoException`, `FilmeIndisponivelException` e `ClassificacaoIndevidaException`, todas derivadas de `LocadoraException`.
- **Camadas:** `modelo`, `servico` (regras), `dao` (arquivos), `ui` (telas Swing), `util` e `excecao`.

## Como rodar

Requer JDK 17 ou mais novo.

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out locadora.Main
```
