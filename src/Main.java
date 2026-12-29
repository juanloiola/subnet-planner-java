/**
 * Calculadora de sub-rede IPv4 em linha de comando.
 *
 * Uso:
 *   java -cp out Main 192.168.1.0/24
 *   java -cp out Main 10.0.0.5/8
 * Sem argumento, mostra exemplos de uso.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java -cp out Main <IP/prefixo>");
            System.out.println("Ex.: java -cp out Main 192.168.1.0/24");
            return;
        }

        Subnet subnet;
        try {
            subnet = Subnet.fromCidr(args[0]);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
            return;
        }

        System.out.println("Endereço informado : "
                + subnet.getEnderecoInformado() + "/" + subnet.getPrefixo());
        System.out.println("Máscara            : " + subnet.getMascara());
        System.out.println("Endereço de rede   : " + subnet.getRede());
        System.out.println("Broadcast          : " + subnet.getBroadcast());
        System.out.println("Primeiro host      : " + subnet.getPrimeiroHost());
        System.out.println("Último host        : " + subnet.getUltimoHost());
        System.out.println("Hosts utilizáveis  : "
                + subnet.getHostsUtilizaveis());

        if (subnet.getPrefixo() == 31) {
            System.out.println("Obs.: /31 é enlace ponto a ponto (RFC 3021);"
                    + " os 2 endereços são utilizáveis.");
        } else if (subnet.getPrefixo() == 32) {
            System.out.println("Obs.: /32 representa um único host.");
        }
    }
}
