package org.openmarkov.io.elvira;

import java.io.FileNotFoundException;
import java.net.URL;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.model.network.ProbNet;

public class ElviraReaderTest {
	
	private ElviraParser elviraParser;
	
	@Before
	/** Creates a small ProbNet */
	public void setUp() throws FileNotFoundException {
		elviraParser = new ElviraParser();
	}
	
	@Test
	public void testAlarm() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("alarm.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(37, probNet.getNumNodes());
		Assert.assertEquals(46, probNet.getGraph().getLinks().size());
	}

	@Test
	public void testApples() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("apples.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(8, probNet.getNumNodes());
		Assert.assertEquals(9, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testAzar() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("azar.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(7, probNet.getNumNodes());
		Assert.assertEquals(9, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testBarley() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("Barley.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(48, probNet.getNumNodes());
		Assert.assertEquals(84, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testBoblo() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("boblo.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(23, probNet.getNumNodes());
		Assert.assertEquals(24, probNet.getGraph().getLinks().size());
	}	

	@Test
	public void testBoerlage92() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("boerlage92.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(23, probNet.getNumNodes());
		Assert.assertEquals(36, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testCancer() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("cancer.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(5, probNet.getNumNodes());
		Assert.assertEquals(5, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testCarStarts() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("car-starts.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(18, probNet.getNumNodes());
		Assert.assertEquals(17, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testDiabetes() throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("Diabetes.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(413, probNet.getNumNodes());
		Assert.assertEquals(602, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testDogProblem () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("dog-problem.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(5, probNet.getNumNodes());
		Assert.assertEquals(4, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testElimbel2 () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("elimbel2.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(10, probNet.getNumNodes());
		Assert.assertEquals(10, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testHailfinder () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("hailfinder.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(56, probNet.getNumNodes());
		Assert.assertEquals(66, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testHeadache () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("headache.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(12, probNet.getNumNodes());
		Assert.assertEquals(11, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testInfUrinarias () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("inf-unirarias.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(12, probNet.getNumNodes());
		Assert.assertEquals(20, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testInsurance () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("insurance.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(27, probNet.getNumNodes());
		Assert.assertEquals(52, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testJavier1 () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("javier1.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(8, probNet.getNumNodes());
		Assert.assertEquals(9, probNet.getGraph().getLinks().size());
	}	
	
	@Test
	public void testJensenDI () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("jensendi.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(8, probNet.getNumNodes());
		Assert.assertEquals(10, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testLink () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("Link.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(724, probNet.getNumNodes());
		Assert.assertEquals(1125, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testMediastinoBasico3 () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("mediastino-basico-3.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(15, probNet.getNumNodes());
		Assert.assertEquals(28, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testMildew () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("Mildew.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(35, probNet.getNumNodes());
		Assert.assertEquals(46, probNet.getGraph().getLinks().size());
	}
	
	@Test
	public void testOil () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("oil.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(6, probNet.getNumNodes());
		Assert.assertEquals(6, probNet.getGraph().getLinks().size());
	}		
	
	@Test
	public void testPigs () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("Pigs.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(441, probNet.getNumNodes());
		Assert.assertEquals(592, probNet.getGraph().getLinks().size());
	}
	
	
	@Test
	public void testProstanetE () throws ParserException {
		URL url=this.getClass().getClassLoader().getResource("prostanetE.elv");
		ProbNet probNet = elviraParser.loadProbNet(url.getFile()).getProbNet();
		Assert.assertNotNull(probNet);
		Assert.assertEquals(47, probNet.getNumNodes());
		Assert.assertEquals(81, probNet.getGraph().getLinks().size());
	}	
}
