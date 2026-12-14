
    
  
package monopoly;

import monopoly.excepciones.MonopolyException;

public interface Comando {
    void analizarComando(String comando) throws MonopolyException;
}

