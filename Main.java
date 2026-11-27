import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;

public class Main {
    private static final ArrayList<Conta> listaDeContas = new ArrayList<>();
    private static final ArrayList<Cliente> listaDeClientes = new ArrayList<>();
    private static final NumberFormat FORMATO_MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private static final String TITULO = "Banco Tio Patinhas";
    private static boolean sistemaAtivo = true;

    private static void configurarInterface() {
        UIManager.put("OptionPane.messageFont", UIManager.getFont("Label.font").deriveFont(15f));
        UIManager.put("OptionPane.buttonFont", UIManager.getFont("Button.font").deriveFont(14f));
        UIManager.put("OptionPane.minimumSize", new java.awt.Dimension(360, 150));
    }

    private static int escolher(String titulo, String mensagem, String... opcoes) {
        return JOptionPane.showOptionDialog(null, mensagem, titulo,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opcoes, opcoes.length == 0 ? null : opcoes[0]);
    }

    private static int escolherDaLista(String titulo, String mensagem, String[] opcoes) {
        Object selecionada = JOptionPane.showInputDialog(null, mensagem, titulo,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (selecionada == null) return -1;
        for (int i = 0; i < opcoes.length; i++) {
            if (opcoes[i].equals(selecionada)) return i;
        }
        return -1;
    }

    private static boolean confirmarSaida() {
        int resposta = JOptionPane.showConfirmDialog(null,
                "Deseja realmente sair do sistema?", TITULO,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }

    private static void informar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    private static void avisar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.WARNING_MESSAGE);
    }

    private static void mostrarTextoLongo(String titulo, String conteudo) {
        JTextArea texto = new JTextArea(conteudo, 18, 64);
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(UIManager.getFont("TextArea.font").deriveFont(14f));
        texto.setCaretPosition(0);
        texto.getAccessibleContext().setAccessibleName(titulo);
        JOptionPane.showMessageDialog(null, new JScrollPane(texto), titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static String pedirTexto(String mensagem) {
        while (true) {
            String valor = JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.QUESTION_MESSAGE);
            if (valor == null) return null;
            valor = valor.trim();
            if (!valor.isEmpty()) return valor;
            avisar("Este campo é obrigatório. Preencha-o para continuar.");
        }
    }

    private static Integer pedirInteiro(String mensagem) {
        while (true) {
            String valor = JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.QUESTION_MESSAGE);
            if (valor == null) return null;
            try {
                int numero = Integer.parseInt(valor.trim());
                if (numero >= 0) return numero;
                avisar("Digite um número igual ou maior que zero.");
            } catch (NumberFormatException e) {
                avisar("Digite um número inteiro válido.");
            }
        }
    }

    private static Double pedirValor(String mensagem) {
        while (true) {
            String valor = JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.QUESTION_MESSAGE);
            if (valor == null) return null;
            try {
                String normalizado = valor.trim().replace("R$", "").replace(" ", "");
                if (normalizado.contains(",")) normalizado = normalizado.replace(".", "").replace(',', '.');
                double numero = Double.parseDouble(normalizado);
                if (Double.isFinite(numero) && numero > 0) return numero;
            } catch (NumberFormatException ignored) {
                // A mensagem abaixo orienta a pessoa a corrigir o valor.
            }
            avisar("Digite um valor maior que zero. Exemplos: 125,50 ou 125.50.");
        }
    }

    private static String descreverConta(Conta conta) {
        String tipo = conta instanceof ContaCorrente ? "Conta corrente" : "Conta poupança";
        return tipo + " | Nº " + conta.getNumero() + " | " + conta.getCliente().getNome()
                + " | Saldo: " + FORMATO_MOEDA.format(conta.getSaldo());
    }

    private static void pararTodosInvestimentos() {
        for (Conta conta : listaDeContas) {
            if (conta instanceof ContaPoupanca) ((ContaPoupanca) conta).pararInvestimentos();
        }
    }

    private static void criarNovaConta() {
        String nome = pedirTexto("Qual é o nome do cliente?");
        if (nome == null) return;

        int tipoCliente = escolher("Novo cliente", "Selecione o tipo de cliente:",
                "Pessoa física", "Pessoa jurídica", "Cancelar");
        if (tipoCliente < 0 || tipoCliente == 2) return;

        String documento = pedirTexto(tipoCliente == 0 ? "Digite o CPF:" : "Digite o CNPJ:");
        if (documento == null) return;
        Cliente novoCliente = tipoCliente == 0
                ? new PessoaFisica(nome, documento)
                : new PessoaJuridica(nome, documento);

        Integer pix = pedirInteiro("Digite a chave Pix (somente números):");
        if (pix == null) return;

        int tipoConta = escolher("Nova conta", "Selecione o tipo de conta:",
                "Conta corrente", "Conta poupança", "Cancelar");
        if (tipoConta < 0 || tipoConta == 2) return;

        Agencia agencia = new Agencia(1984);
        Conta novaConta = tipoConta == 0
                ? new ContaCorrente(pix, novoCliente, agencia)
                : new ContaPoupanca(pix, novoCliente, agencia);
        listaDeClientes.add(novoCliente);
        listaDeContas.add(novaConta);
        JOptionPane.showMessageDialog(null,
                "Conta criada com sucesso!\n\nNúmero: " + novaConta.getNumero()
                        + "\nAgência: " + agencia.getNumero()
                        + "\nSaldo inicial: " + FORMATO_MOEDA.format(novaConta.getSaldo()),
                TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    private static Conta selecionarConta() {
        if (listaDeContas.isEmpty()) {
            informar("Ainda não há contas cadastradas. Crie uma conta para começar.");
            return null;
        }
        String[] opcoes = new String[listaDeContas.size()];
        for (int i = 0; i < listaDeContas.size(); i++) opcoes[i] = descreverConta(listaDeContas.get(i));
        int indice = escolherDaLista("Acessar conta", "Selecione a conta que deseja acessar:", opcoes);
        return indice >= 0 && indice < listaDeContas.size() ? listaDeContas.get(indice) : null;
    }

    private static void listarClientes() {
        if (listaDeClientes.isEmpty()) {
            informar("Ainda não há clientes cadastrados.");
            return;
        }
        StringBuilder texto = new StringBuilder("CLIENTES CADASTRADOS\n\n");
        for (int i = 0; i < listaDeClientes.size(); i++) {
            Cliente cliente = listaDeClientes.get(i);
            texto.append(i + 1).append(". ").append(cliente.getNome())
                    .append(" | Código: ").append(cliente.getNumero()).append('\n');
            if (cliente instanceof PessoaFisica) {
                texto.append("   CPF: ").append(((PessoaFisica) cliente).getCpf()).append('\n');
            } else if (cliente instanceof PessoaJuridica) {
                texto.append("   CNPJ: ").append(((PessoaJuridica) cliente).getCnpj()).append('\n');
            }
            for (Conta conta : listaDeContas) {
                if (conta.getCliente() == cliente) {
                    texto.append("   Conta ").append(conta.getNumero()).append(" — ")
                            .append(FORMATO_MOEDA.format(conta.getSaldo())).append('\n');
                }
            }
            texto.append('\n');
        }
        mostrarTextoLongo("Clientes cadastrados", texto.toString());
    }

    private static void mostrarSaldo(Conta conta) {
        JOptionPane.showMessageDialog(null,
                "Conta nº " + conta.getNumero() + "\nTitular: " + conta.getCliente().getNome()
                        + "\nSaldo disponível: " + FORMATO_MOEDA.format(conta.getSaldo()),
                "Saldo da conta", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void sacar(Conta conta) {
        Double valor = pedirValor("Quanto deseja sacar? (R$)");
        if (valor == null) return;
        if (conta.sacar(valor)) mostrarSaldo(conta);
        else avisar("Saque não realizado. Confira o valor e o saldo disponível.");
    }

    private static void depositar(Conta conta) {
        Double valor = pedirValor("Quanto deseja depositar? (R$)");
        if (valor == null) return;
        if (conta.depositar(valor)) mostrarSaldo(conta);
        else avisar("Depósito não realizado. Confira o valor informado.");
    }

    private static void fazerRecarga(Conta conta) {
        int opcao = escolher("Recarga de celular", "Escolha como deseja fazer a recarga:",
                "Recarga padrão · R$ 20,00", "Informar outro valor", "Cancelar");
        if (opcao == 0) {
            if (conta.recarga()) mostrarSaldo(conta);
            else avisar("Saldo insuficiente para realizar a recarga.");
        } else if (opcao == 1) {
            Double valor = pedirValor("Qual o valor da recarga? (R$)");
            if (valor == null) return;
            if (conta.recarga(valor)) mostrarSaldo(conta);
            else avisar("Recarga não realizada. Confira o valor e o saldo disponível.");
        }
    }

    private static void transferir(Conta origem) {
        ArrayList<Conta> destinos = new ArrayList<>();
        for (Conta conta : listaDeContas) if (conta != origem) destinos.add(conta);
        if (destinos.isEmpty()) {
            informar("É necessário ter outra conta cadastrada para fazer uma transferência.");
            return;
        }
        String[] opcoes = new String[destinos.size()];
        for (int i = 0; i < destinos.size(); i++) opcoes[i] = descreverConta(destinos.get(i));
        int indice = escolherDaLista("Transferência", "Selecione a conta de destino:", opcoes);
        if (indice < 0 || indice >= destinos.size()) return;
        Double valor = pedirValor("Qual o valor da transferência? (R$)");
        if (valor == null) return;
        Conta destino = destinos.get(indice);
        if (origem.transferir(destino, valor)) {
            informar("Transferência concluída com sucesso.\n\n"
                    + "Valor: " + FORMATO_MOEDA.format(valor) + "\n"
                    + "Origem: conta nº " + origem.getNumero() + "\n"
                    + "Destino: conta nº " + destino.getNumero());
        } else {
            avisar("Transferência não realizada. Confira o valor e o saldo disponível.");
        }
    }

    private static void mostrarExtrato(Conta conta) {
        mostrarTextoLongo("Extrato da conta " + conta.getNumero(), conta.gerarExtrato());
    }

    private static void menuConta(Conta conta) {
        while (true) {
            String[] opcoes = conta instanceof ContaPoupanca
                    ? new String[]{"Sacar", "Depositar", "Consultar saldo", "Fazer recarga",
                        "Fazer transferência", "Ver extrato", "Investimentos", "Voltar ao início", "Sair do sistema"}
                    : new String[]{"Sacar", "Depositar", "Consultar saldo", "Fazer recarga",
                        "Fazer transferência", "Ver extrato", "Voltar ao início", "Sair do sistema"};
            String mensagem = "Olá, " + conta.getCliente().getNome() + "!\n"
                    + "Conta nº " + conta.getNumero() + " · Saldo: " + FORMATO_MOEDA.format(conta.getSaldo())
                    + "\n\nO que deseja fazer?";
            int escolha = escolherDaLista("Banco Tio Patinhas · Sua conta", mensagem, opcoes);
            if (escolha < 0) return;
            switch (escolha) {
                case 0: sacar(conta); break;
                case 1: depositar(conta); break;
                case 2: mostrarSaldo(conta); break;
                case 3: fazerRecarga(conta); break;
                case 4: transferir(conta); break;
                case 5: mostrarExtrato(conta); break;
                case 6:
                    if (conta instanceof ContaPoupanca) {
                        int acao = escolher("Investimentos", "O que deseja fazer com os investimentos?",
                                "Iniciar investimentos", "Parar investimentos", "Voltar");
                        if (acao == 0) {
                            ((ContaPoupanca) conta).iniciarInvestimentos();
                            informar("Investimentos iniciados.");
                        } else if (acao == 1) {
                            ((ContaPoupanca) conta).pararInvestimentos();
                            informar("Investimentos pausados.");
                        }
                    } else return;
                    break;
                case 7:
                    if (conta instanceof ContaPoupanca) return;
                    if (confirmarSaida()) {
                        pararTodosInvestimentos();
                        sistemaAtivo = false;
                    }
                    return;
                case 8:
                    if (confirmarSaida()) {
                        pararTodosInvestimentos();
                        sistemaAtivo = false;
                    }
                    return;
                default: return;
            }
        }
    }

    public static void main(String[] args) {
        configurarInterface();
        while (sistemaAtivo) {
            int escolha = escolher(TITULO,
                    "Bem-vindo ao Banco Tio Patinhas!\n\nO que deseja fazer?",
                    "Criar nova conta", "Acessar conta", "Ver clientes", "Sair");
            switch (escolha) {
                case 0: criarNovaConta(); break;
                case 1:
                    Conta conta = selecionarConta();
                    if (conta != null) menuConta(conta);
                    break;
                case 2: listarClientes(); break;
                case 3:
                    if (confirmarSaida()) sistemaAtivo = false;
                    break;
                default: sistemaAtivo = false;
            }
        }
        pararTodosInvestimentos();
        informar("Obrigado por usar o Banco Tio Patinhas. Até logo!");
    }
}
