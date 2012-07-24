/**
 * 
 */
package org.openmarkov.io.elvira;

import static org.junit.Assert.*;

import java.io.FileNotFoundException;
import java.net.URL;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;

/** @author marias */
public class Cromosomopatia2Test {

	private ProbNet probNet;
	
	@Before
	/** Create a ElviraScanner and opens a file for tests */
	public void setUp() {
		try {
			URL url = this.getClass().getClassLoader().getResource("RedCromosomopatia2.elv");
			probNet = ElviraParser.getUniqueInstance().loadProbNet(url.getFile()).getProbNet();
		} catch (FileNotFoundException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		} catch (ParserException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
	}
	
	@Test
	public void test() throws ProbNodeNotFoundException {
		Variable diagnostico = probNet.getVariable("Diagnostico");
		assertNotNull(diagnostico);
	}

}
