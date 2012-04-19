package org.openmarkov.io.elvira;

import static org.junit.Assert.*;

import java.net.URL;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.ProbNet;

public class ElviraNameAndTitle {

	private static String testFile = "BNU2-NasoNet.elv";
	
	private ProbNet probNet;
	
	@Before
	/** Create a ElviraScanner and opens a file for tests */
	public void setUp() throws Exception {
		URL url = this.getClass().getClassLoader().getResource(testFile);
		probNet = ElviraParser.getUniqueInstance().loadProbNet(url.getFile()).getProbNet();
	}
	
	@Test
	public void testTitleAndName() throws ProbNodeNotFoundException {
		assertNotNull(probNet.getVariable("Primary infiltrating tumor on nasopharyngeal anterior wall"));
	}

}