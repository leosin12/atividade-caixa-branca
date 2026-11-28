package testes;

/**
 * <p><strong>Classe de Teste — Processador de Pedidos (Revisado)</strong></p>
 * <p>Esta classe executa cenários de verificação sobre {@link PrecessadorPedidos},
 * cobrindo cálculo de acréscimos por forma de pagamento (incluindo entrada em minúsculo),
 * processamento de pedidos com desconto VIP e comportamento diante de entradas inválidas.</p>
 *
 * <p>Esse projeto é utilizado para demonstrar:</p>
 * <ul>
 *   <li>Técnicas de revisão estática (caixa branca)</li>
 *   <li>Aplicação de refatoração em código Java</li>
 *   <li>Documentação com Javadoc</li>
 * </ul>
 *
 * <p>Permite validar de forma direta os resultados esperados e observar como a
 * versão revisada trata parâmetros inválidos sem mascarar falhas.</p>
 *
 * @author Leonardo de Sousa Lopes / RA: 251633
 * @version 1.0
 */
public class Teste {

    /**
     * Executa os cenários de teste da classe {@link PrecessadorPedidos}.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        ProcessadorPedidos proc = new ProcessadorPedidos();

        // Cenários de cálculo de acréscimo por forma de pagamento e parcelamento
        System.out.println("PIX (esperado 0.0): " + proc.calcularAcrescimo("PIX", 100.0, 1));
        System.out.println("CREDITO 1x (esperado 3.0): " + proc.calcularAcrescimo("CREDITO", 100.0, 1));
        System.out.println("credito 1x minusculo (esperado 3.0): " + proc.calcularAcrescimo("credito", 100.0, 1));
        System.out.println("CREDITO 3x (esperado 8.0): " + proc.calcularAcrescimo("CREDITO", 100.0, 3));
        System.out.println("credito 3x minusculo (esperado 8.0): " + proc.calcularAcrescimo("credito", 100.0, 3));
        System.out.println("BOLETO (esperado 0.0): " + proc.calcularAcrescimo("BOLETO", 100.0, 1));

        // Cenário de pedido válido com desconto VIP e atualização de ultimoTotal
        boolean ok = proc.processar(new double[]{60.0, 60.0}, "PIX", true, 1);
        System.out.println("Aprovado (esperado true): " + ok);
        System.out.println("Ultimo total (esperado 108.0): " + proc.getUltimoTotal());

        // Cenário com lista de preços nula para verificar o comportamento na versão revisada
        boolean nulo = proc.processar(null, "PIX", false, 1);
        System.out.println("Com precos null -> retorno: " + nulo + " | ultimoTotal: " + proc.getUltimoTotal());
    }
}
