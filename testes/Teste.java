package testes;

public class Teste {
    public static void main(String[] args) {
        ProcessadorPedidos proc = new ProcessadorPedidos();

        System.out.println("PIX (esperado 0.0): " + proc.calcularAcrescimo("PIX", 100.0, 1));
        System.out.println("CREDITO 1x (esperado 3.0): " + proc.calcularAcrescimo("CREDITO", 100.0, 1));
        System.out.println("CREDITO 3x (esperado 8.0): " + proc.calcularAcrescimo("CREDITO", 100.0, 3));
        System.out.println("CREDITO em minusculo 1x (esperado erro de 0.0): " + proc.calcularAcrescimo("credito", 100.0, 1));
        System.out.println("BOLETO (esperado 0.0): " + proc.calcularAcrescimo("BOLETO", 100.0, 1));

        boolean ok = proc.processar(new double[]{60.0, 60.0}, "PIX", true, 1);
        System.out.println("Aprovado (esperado true): " + ok);
        System.out.println("Ultimo total (esperado 108.0): " + proc.getUltimoTotal());

        boolean nulo = proc.processar(null, "PIX", false, 1);
        System.out.println("Com precos null -> retorno: " + nulo + " | ultimoTotal: " + proc.getUltimoTotal());
    }
}
