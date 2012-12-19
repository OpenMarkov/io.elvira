package org.openmarkov.io.elvira;

import static org.junit.Assert.*;

import java.io.FileNotFoundException;
import java.net.URL;
import java.util.List;

import org.junit.Test;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.potential.Potential;

/** @author marias */
public class SuperValueTest {

	private ProbNet probNet;
	
	@Test
	public void test1() throws ProbNodeNotFoundException {
		try {
			URL url = this.getClass().getClassLoader().getResource("decision_test.elv");
			probNet = new ElviraParser().loadProbNet(url.getFile()).getProbNet();
		} catch (FileNotFoundException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		} catch (ParserException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
		ProbNode probNode = probNet.getProbNode("Global_utility_U0", NodeType.SV_SUM);
		assertNotNull(probNode);
		List<Potential> potentials = probNode.getPotentials();
		assertEquals(1, potentials.size());
//		Potential potential = potentials.get(0);
		
	}

	@Test
	public void test2() {
		try {
			URL url = this.getClass().getClassLoader().getResource("IDU2-rodilla.elv");
			probNet = new ElviraParser().loadProbNet(url.getFile()).getProbNet();
		} catch (FileNotFoundException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		} catch (ParserException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
		assertNotNull(probNet);
	}


	@Test
	public void test3() {
		try {
			URL url = this.getClass().getClassLoader().getResource("IDU2-rodilla-ce.elv");
			probNet = new ElviraParser().loadProbNet(url.getFile()).getProbNet();
		} catch (FileNotFoundException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		} catch (ParserException e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
		assertNotNull(probNet);
	}
}


