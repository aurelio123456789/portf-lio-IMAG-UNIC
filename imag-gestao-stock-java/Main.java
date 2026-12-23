import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    static final Scanner in = new Scanner(System.in);
    static final Map<String, Produto> stock = new LinkedHashMap<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1-Novo  2-Listar  3-Entrada  4-Saida  0-Sair");
            switch (ler("Opcao: ")) {
                case "1" -> novo();
                case "2" -> stock.values().forEach(System.out::println);
                case "3" -> movimentar(true);
                case "4" -> movimentar(false);
                case "0" -> { return; }
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    static void novo() {
        String codigo = ler("Codigo: ");
        if (stock.containsKey(codigo)) {
            System.out.println("Esse codigo ja existe.");
            return;
        }
        String nome = ler("Nome: ");
        if (ler("Perecivel? (s/n): ").equalsIgnoreCase("s")) {
            stock.put(codigo, new Perecivel(codigo, nome, lerData()));
        } else {
            stock.put(codigo, new Produto(codigo, nome));
        }
        System.out.println("Produto registado.");
    }

    static void movimentar(boolean entrada) {
        Produto p = stock.get(ler("Codigo: "));
        if (p == null) {
            System.out.println("Produto nao encontrado.");
            return;
        }
        int qtd = lerQuantidade();
        if (entrada) {
            p.quantidade += qtd;
        } else if (p.expirado()) {
            System.out.println("Saida bloqueada: produto expirado.");
            return;
        } else if (qtd > p.quantidade) {
            System.out.println("Stock insuficiente.");
            return;
        } else {
            p.quantidade -= qtd;
        }
        System.out.println(p);
    }

    static String ler(String texto) {
        System.out.print(texto);
        return in.nextLine().trim();
    }

    static int lerQuantidade() {
        while (true) {
            try {
                int n = Integer.parseInt(ler("Quantidade: "));
                if (n > 0) return n;
            } catch (NumberFormatException e) {
                // volta a pedir
            }
            System.out.println("Digite um numero inteiro positivo.");
        }
    }

    static LocalDate lerData() {
        while (true) {
            try {
                return LocalDate.parse(ler("Validade (AAAA-MM-DD): "));
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida.");
            }
        }
    }
}

class Produto {
    final String codigo;
    final String nome;
    int quantidade;

    Produto(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    boolean expirado() {
        return false;
    }

    @Override
    public String toString() {
        return codigo + " | " + nome + " | qtd: " + quantidade;
    }
}

class Perecivel extends Produto {
    final LocalDate validade;

    Perecivel(String codigo, String nome, LocalDate validade) {
        super(codigo, nome);
        this.validade = validade;
    }

    @Override
    boolean expirado() {
        return validade.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return super.toString() + " | validade: " + validade + (expirado() ? " (EXPIRADO)" : "");
    }
}
