package revisado;

/**
 * <p><strong>Projeto Processador de Pedidos (Revisado)</strong></p>
 * <p>Esta classe realiza o cálculo de acréscimos financeiros e o processamento
 * de pedidos com base em itens, forma de pagamento, condição VIP e número de
 * parcelas, aplicando validações explícitas e controle consistente de estado.</p>
 *
 * <p>Esse projeto é utilizado para demonstrar:</p>
 * <ul>
 *   <li>Técnicas de revisão estática (caixa branca)</li>
 *   <li>Aplicação de refatoração em código Java</li>
 *   <li>Documentação com Javadoc</li>
 * </ul>
 *
 * <p>Após a refatoração, os métodos desta classe passam a validar entradas
 * explicitamente, substituir valores fixos por constantes nomeadas e reiniciar
 * o estado de aprovação a cada processamento, evitando falhas silenciosas e
 * facilitando os testes.</p>
 *
 * @author Leonardo de Sousa Lopes / RA: 251633
 * @version 1.0
 */
public class ProcessadorPedidos {

    // Guarda o total do último pedido aprovado e se ele foi aprovado
    private double ultimoTotal = 0.0;
    private boolean aprovado = false;

    // Constantes para substituir números mágicos e deixar as regras explícitas
    private static final double ACRESCIMO_PIX = 0.0;
    private static final double TAXA_CREDITO_AVISTA = 0.03;
    private static final double TAXA_CREDITO_PARCELADO = 0.08;
    private static final double LIMITE_VIP = 100.0;
    private static final double DESCONTO_VIP = 0.90;

    /**
     * Calcula o valor extra conforme a forma de pagamento e a quantidade de parcelas.
     *
     * @param pagamento forma de pagamento informada (ex.: {@code "PIX"}, {@code "CREDITO"})
     * @param subtotal  subtotal do pedido (deve ser maior ou igual a zero)
     * @param parcelas  quantidade de parcelas (deve ser maior ou igual a 1)
     * @return o valor do acréscimo calculado sobre {@code subtotal}
     * @throws IllegalArgumentException se {@code subtotal} for negativo, {@code parcelas < 1},
     *                                  {@code pagamento} for nulo ou a forma de pagamento for inválida
     */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("O subtotal nao pode ser negativo.");
        }
        if (parcelas < 1) {
            throw new IllegalArgumentException("A quantidade de parcelas deve ser pelo menos 1.");
        }
        if (pagamento == null) {
            throw new IllegalArgumentException("A forma de pagamento nao pode ser nula.");
        }

        // Padroniza o texto para aceitar variações como "pix" ou "PIX"
        String tipo = pagamento.trim().toUpperCase();

        double acrescimo = 0.0;
        switch (tipo) {
            case "PIX":
                acrescimo = subtotal * ACRESCIMO_PIX;
                break;
            case "CREDITO":
                if (parcelas > 1) {
                    acrescimo = subtotal * TAXA_CREDITO_PARCELADO;
                } else {
                    acrescimo = subtotal * TAXA_CREDITO_AVISTA;
                }
                break;
            default:
                throw new IllegalArgumentException("Forma de pagamento invalida: " + pagamento);
        }
        return acrescimo;
    }

    /**
     * Soma os preços, aplica desconto VIP quando aplicável e calcula o total final do pedido.
     *
     * @param precos    vetor com os preços dos itens do pedido
     * @param pagamento forma de pagamento escolhida
     * @param vip       indica se o cliente possui desconto VIP
     * @param parcelas  quantidade de parcelas do pagamento
     * @return {@code true} se o pedido for aprovado, {@code false} caso contrário
     * @throws NullPointerException     se {@code precos} for nulo
     * @throws IllegalArgumentException se algum preço for negativo ou os parâmetros forem inválidos
     */
    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        if (precos == null) {
            throw new NullPointerException("A lista de precos nao pode ser nula.");
        }

        // Reseta a aprovação a cada novo pedido para não herdar resultado anterior
        aprovado = false;

        double subtotal = 0.0;
        for (int i = 0; i < precos.length; i++) {
            if (precos[i] < 0) {
                throw new IllegalArgumentException("Preco de item nao pode ser negativo.");
            }
            subtotal = subtotal + precos[i];
        }

        // Cliente VIP ganha 10% de desconto (multiplica por 0.90) se subtotal for maior que 100
        if (vip && subtotal > LIMITE_VIP) {
            subtotal = subtotal * DESCONTO_VIP;
        }

        double acrescimo = calcularAcrescimo(pagamento, subtotal, parcelas);
        double total = subtotal + acrescimo;

        if (total >= 0) {
            ultimoTotal = total;
            aprovado = true;
        }

        return aprovado;
    }

    /**
     * Retorna o valor total do último pedido aprovado.
     *
     * @return o último total aprovado
     */
    public double getUltimoTotal() {
        return ultimoTotal;
    }
}