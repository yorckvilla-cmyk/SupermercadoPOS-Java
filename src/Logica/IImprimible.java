package Logica;

/**
 * Contrato polimórfico para toda entidad que pueda representarse
 * en texto plano monoespaciado para vista previa o exportación .txt.
 */
public interface IImprimible {

    String generarFormatoTexto();
}
