/**
 * Calculadora de sub-rede IPv4 a partir de um endereço em notação CIDR.
 *
 * Projeto de estudo: os endereços são tratados como números de 32 bits
 * (guardados em long para não sofrer com o sinal do int) e as operações
 * são AND/OR com a máscara — o mesmo raciocínio feito à mão no papel.
 */
public class Subnet {
    private final long endereco;   // IP informado, como número de 32 bits
    private final int prefixo;     // bits de rede, de 0 a 32

    private Subnet(long endereco, int prefixo) {
        this.endereco = endereco;
        this.prefixo = prefixo;
    }

    /**
     * Cria a partir de "192.168.1.0/24".
     * Lança IllegalArgumentException com mensagem clara se for inválido.
     */
    public static Subnet fromCidr(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Informe um CIDR, ex.: 192.168.1.0/24");
        }
        String[] partes = texto.trim().split("/", -1);
        if (partes.length != 2) {
            throw new IllegalArgumentException(
                    "Formato inválido: \"" + texto + "\". Use IP/prefixo, ex.: 192.168.1.0/24");
        }
        long endereco = parseIp(partes[0]);
        int prefixo = parsePrefixo(partes[1]);
        return new Subnet(endereco, prefixo);
    }

    private static long parseIp(String texto) {
        String[] octetos = texto.trim().split("\\.", -1);
        if (octetos.length != 4) {
            throw new IllegalArgumentException(
                    "IP inválido: \"" + texto + "\". Esperado 4 octetos, ex.: 192.168.1.0");
        }
        long valor = 0;
        for (String octeto : octetos) {
            int numero;
            try {
                numero = Integer.parseInt(octeto);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Octeto inválido: \"" + octeto + "\" em \"" + texto + "\"");
            }
            if (numero < 0 || numero > 255) {
                throw new IllegalArgumentException(
                        "Octeto fora do intervalo 0-255: " + numero);
            }
            valor = (valor << 8) | numero;
        }
        return valor;
    }

    private static int parsePrefixo(String texto) {
        int prefixo;
        try {
            prefixo = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Prefixo inválido: \"" + texto + "\". Use um número de 0 a 32");
        }
        if (prefixo < 0 || prefixo > 32) {
            throw new IllegalArgumentException(
                    "Prefixo fora do intervalo 0-32: " + prefixo);
        }
        return prefixo;
    }

    /** Máscara como número: /24 -> 11111111.11111111.11111111.00000000 */
    private long mascaraBits() {
        if (prefixo == 0) {
            return 0L;
        }
        return (0xFFFFFFFFL << (32 - prefixo)) & 0xFFFFFFFFL;
    }

    public String getEnderecoInformado() {
        return formatar(endereco);
    }

    public int getPrefixo() {
        return prefixo;
    }

    public String getMascara() {
        return formatar(mascaraBits());
    }

    /** Endereço de rede: IP AND máscara. */
    public String getRede() {
        return formatar(endereco & mascaraBits());
    }

    /** Broadcast: rede OR (bits de host todos em 1). */
    public String getBroadcast() {
        long rede = endereco & mascaraBits();
        return formatar(rede | (~mascaraBits() & 0xFFFFFFFFL));
    }

    /**
     * Primeiro host utilizável. Casos especiais: /31 (enlace ponto a ponto,
     * RFC 3021) usa os dois endereços; /32 é um host único.
     */
    public String getPrimeiroHost() {
        long rede = endereco & mascaraBits();
        if (prefixo >= 31) {
            return formatar(rede);
        }
        return formatar(rede + 1);
    }

    public String getUltimoHost() {
        long rede = endereco & mascaraBits();
        long broadcast = rede | (~mascaraBits() & 0xFFFFFFFFL);
        if (prefixo >= 31) {
            return formatar(broadcast);
        }
        return formatar(broadcast - 1);
    }

    /**
     * Hosts utilizáveis: 2^(32-prefixo) - 2 (sem rede e broadcast).
     * /31 -> 2 (ponto a ponto) e /32 -> 1 (host único).
     */
    public long getHostsUtilizaveis() {
        if (prefixo == 32) {
            return 1;
        }
        if (prefixo == 31) {
            return 2;
        }
        return (1L << (32 - prefixo)) - 2;
    }

    /** Converte o número de 32 bits de volta para "a.b.c.d". */
    private static String formatar(long valor) {
        return ((valor >> 24) & 0xFF) + "."
                + ((valor >> 16) & 0xFF) + "."
                + ((valor >> 8) & 0xFF) + "."
                + (valor & 0xFF);
    }
}
