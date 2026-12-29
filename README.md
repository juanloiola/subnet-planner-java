# Subnet Planner (Java)

[![CI](https://github.com/juanloiola/subnet-planner-java/actions/workflows/ci.yml/badge.svg)](https://github.com/juanloiola/subnet-planner-java/actions/workflows/ci.yml)

> Projeto de estudo de redes, construído para praticar endereçamento IPv4 e
> Java puro (sem framework). Não é uma ferramenta profissional de planejamento
> de rede.

Calculadora de sub-rede IPv4: dado um endereço em notação CIDR, mostra
máscara, endereço de rede, broadcast, primeiro e último host utilizável e o
total de hosts. É a conta que aparece em prova de redes e no dia a dia de
suporte/infra ao conferir se um IP está na rede certa.

## Como executar

Requer JDK 11+.

```bash
javac -d out src/*.java
java -cp out Main 192.168.1.0/24
java -cp out Main 10.0.0.5/8
```

Saída esperada para `192.168.1.0/24`:

```text
Endereço informado : 192.168.1.0/24
Máscara            : 255.255.255.0
Endereço de rede   : 192.168.1.0
Broadcast          : 192.168.1.255
Primeiro host      : 192.168.1.1
Último host        : 192.168.1.254
Hosts utilizáveis  : 254
```

Para `10.0.0.5/8`, a rede é `10.0.0.0`, a máscara `255.0.0.0`, o broadcast
`10.255.255.255` e são 16.777.214 hosts utilizáveis — repare que o endereço
informado não precisa ser o endereço de rede; o programa calcula a rede a
partir dele.

## Casos especiais

- **/31** — enlace ponto a ponto (RFC 3021): não há endereço de rede nem de
  broadcast reservados; os 2 endereços são utilizáveis.
- **/32** — um único host: rede, broadcast, primeiro e último host são o
  próprio endereço.
- Entrada inválida (octeto maior que 255, prefixo fora de 0–32, formato sem
  `/`) é rejeitada com mensagem clara, sem stack trace.

## Estrutura

- `src/Subnet.java` — modelo e cálculo: parsing/validação do CIDR, máscara,
  rede (IP AND máscara), broadcast e faixa de hosts
- `src/Main.java` — interface de linha de comando

## O que pratiquei

- Endereçamento IPv4/CIDR: máscara, rede, broadcast e hosts utilizáveis
- Operações bit a bit (`<<`, `>>`, `&`, `|`, `~`) tratando o IP como número
  de 32 bits em `long`, para não sofrer com o sinal do `int`
- Validação de entrada com mensagens de erro claras
- Separação entre regra de cálculo (`Subnet`) e interface (`Main`)

## Próximos passos

- [ ] Testes com JUnit para /24, /30, /31, /32 e entradas inválidas
- [ ] Dividir uma rede em N sub-redes (subnetting)
- [ ] Suporte a IPv6
