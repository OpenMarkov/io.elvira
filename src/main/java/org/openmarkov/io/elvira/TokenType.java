package openmarkov.io.networks.elvira2;

import java.io.Serializable;

/** Types of tokens:
 * <ol>
 * <li>IDENT
 * <li>RESERVED 
 * <li>INTEGER
 * <li>DOUBLE
 * </ol>
 *  @author manuel */
public enum TokenType implements Serializable {
	IDENTIFIER(0),
	RESERVED(1),
    INTEGER(2),
    DOUBLE(3);

	private final int value;

	TokenType(int value) {
		this.value = value;
	}

    public int value() { 
    	return value; 
    }

}
