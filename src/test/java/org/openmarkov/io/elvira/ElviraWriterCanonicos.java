package org.openmarkov.io.elvira;

import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.NodeNotFoundException;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.State;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.core.model.network.potential.PotentialRole;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.core.model.network.potential.canonical.MaxPotential;

public class ElviraWriterCanonicos {

	// Attributes
	private ProbNet miniICI;
	
	private static String testFile = "ejemplo_Tatman_y_Shachter.elv";
	
	private String testFilesPath;
	
	// Methods
	@Before
	/** Creates a small ProbNet */
	public void setUp() {
		//probNet small					
		//Variables
		String y = new String("Y");
		String x1 = new String("X1");
		String x2 = new String("X2");
		
		//finite States variables
		Variable variableY = new Variable(y,4);
		Variable variableX1 = new Variable(x1,3);
		Variable variableX2 = new Variable(x2,2);
				
		//additional properties
		String relevance = new String("Relevance");
		String value = new String("7.0");
			
		variableY.setAdditionalProperty(relevance,value);
		variableX1.setAdditionalProperty(relevance,value);
		variableX2.setAdditionalProperty(relevance,value);
		
		State severe = new State("severe");
		State moderate = new State("moderate");
		State mild = new State("mild");
		State increased = new State("increased");
		State normal = new State("normal");
		State decreased = new State("decreased");
		State absent = new State("absent");
		State present = new State("present");

		//Setting variable states for Y
		State [] statesY = {severe, moderate, mild, absent};
		variableY.setStates(statesY);
		//Setting variable states for X1
		State [] statesX1 = {increased, normal, decreased};
		variableX1.setStates(statesX1); 
		//Setting variable states for X2
		State [] statesX2 = {absent, present};
		variableX2.setStates(statesX2); 
		
		// Create MaxPotential
		// Variables
		ArrayList<Variable> maxPotentialVariables = new ArrayList<Variable>();
		maxPotentialVariables.add(variableY);
		maxPotentialVariables.add(variableX1);
		maxPotentialVariables.add(variableX2);
		MaxPotential generalizedMax = new MaxPotential(maxPotentialVariables);
		// Add noisy parameters
		// SubPotential YX1
		double [] tableYX1 = {0.67, 0.24, 0.08, 0.01, 1.0, 0.0, 0.0, 0.0, 0.09, 0.18, 0.32, 0.41};
		// SubPotential YX2
		double [] tableYX2 = {1.0, 0.0, 0.0, 0.0, 0.49, 0.15, 0.27, 0.09};
		// Leaky parameters
		double [] residual = {1.0, 0.0, 0.0, 0.0};
		
		generalizedMax.setNoisyParameters(variableX1, tableYX1);
		generalizedMax.setNoisyParameters(variableX2, tableYX2);
		generalizedMax.setLeakyParameters(residual);
		
		// TODO Continuar
		
		miniICI = new ProbNet();
		
		NodeType nodeType = NodeType.CHANCE;
		
		miniICI.addVariable(variableY, nodeType);
		miniICI.addVariable(variableX1, nodeType);
		miniICI.addVariable(variableX2, nodeType);
		
		//Links throws NodeNotFoundException
		try {
			miniICI.addLink(variableY, variableX1, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link A->B.");
		}
		try {
			miniICI.addLink(variableY, variableX2, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link A->C.");
		}
		try {
			miniICI.addLink(variableX1, variableX2, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link B->C.");
		}

		URL url = this.getClass().getClassLoader().getResource(testFile);
		testFilesPath = url.getPath();
		testFilesPath = testFilesPath.substring(
				0, testFilesPath.lastIndexOf(File.separatorChar));
	}
	
	
	
	@Test
	public final void testWriteProbNet() {
		
	}

}
