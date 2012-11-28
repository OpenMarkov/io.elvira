package org.openmarkov.io.elvira;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.NodeNotFoundException;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.exception.WriterException;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.State;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.core.model.network.potential.PotentialRole;
import org.openmarkov.core.model.network.potential.TablePotential;

/** @author marias
 * @vesion 1.0 */
public class ElviraWriterTest {

	// Attributes
	private ProbNet small;
	
	private String tatmanTestFile = "ejemplo_Tatman_y_Shachter.elv";
	private String smallTestFile = "small.elv";
	
	private String rootPath = "";
	
	// Methods
	@Before
	/** Creates a small ProbNet */
	public void setUp() throws IOException {
		//probNet small					
		//Variables
		String a = new String("A");
		String b = new String("B");
		String c = new String("C");
		
		//finite States variables
		Variable variableA = new Variable(a,2);
		Variable variableB = new Variable(b,2);
		Variable variableC = new Variable(c,2);
			
				
		//additional properties
		String relevance = new String("Relevance");
		String value = new String("7.0");
			
		variableA.setAdditionalProperty(relevance,value);
		variableB.setAdditionalProperty(relevance,value);
		variableC.setAdditionalProperty(relevance,value);
		
		//Setting variable states
		State absent = new State("ausente");
		State present = new State("presente");
		State [] states= {absent, present};
		
		variableA.setStates(states);
		variableB.setStates(states);
		variableC.setStates(states); 
		
		//Potentials
		//PotentialType type = PotentialType.TABLE;
		PotentialRole role = PotentialRole.CONDITIONAL_PROBABILITY;
		
		//Potential A
		double [] tableA ={0.2, 0.8};
		
		ArrayList<Variable> variablesA = new ArrayList<Variable>();
		variablesA.add(variableA);
		
		TablePotential potentialvaluesA = new TablePotential(variablesA,role, tableA);
		
		
		//Potential BA
		double [] tableBA ={0.7, 0.3, 0.9, 0.1};
		
		ArrayList<Variable> variablesBA = new ArrayList<Variable>();;
		variablesBA.add(variableB);
		variablesBA.add(variableA);
		
		
		TablePotential potentialvaluesBA = new TablePotential(variablesBA,role,tableBA);
		
		//potencial CAB
		double [] tableCAB ={0.15, 0.29, 0.84, 0.98, 0.85, 0.71, 0.16, 0.02};
		
		ArrayList<Variable> variablesCAB = new ArrayList<Variable>();
		variablesCAB.add(variableC);
		variablesCAB.add(variableA);
		variablesCAB.add(variableB);
		
		
		//notEnoughMemoryException 
		TablePotential potentialvaluesCAB = new TablePotential(variablesCAB,role,tableCAB);
		
		small = new ProbNet();
		
		NodeType nodeType = NodeType.CHANCE;
		
		small.addVariable(variableA, nodeType);
		small.addVariable(variableB, nodeType);
		small.addVariable(variableC, nodeType);
		
		//Links throws NodeNotFoundException
		try {
			small.addLink(variableA, variableB, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link A->B.");
		}
		try {
			small.addLink(variableA, variableC, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link A->C.");
		}
		try {
			small.addLink(variableB, variableC, true);
		} catch (NodeNotFoundException e) {
			fail("Can not create small network adding link B->C.");
		}

		small.addPotential((Potential)potentialvaluesA);
		small.addPotential((Potential)potentialvaluesBA);
		small.addPotential((Potential)potentialvaluesCAB);

		tatmanTestFile = getClass().getClassLoader().getResource(tatmanTestFile).getFile();
		
		URL url = this.getClass().getClassLoader().getResource("trivial3jensen.elv");
		rootPath = url.getPath();
		File file = new File(rootPath);
		String absolutePath = file.getAbsolutePath();
		String name = file.getName();
		rootPath = absolutePath.substring(0, absolutePath.length() - name.length());

		smallTestFile = rootPath + smallTestFile;	
	}
	
	@Test
	public void testBNTwoNodes() {
		try {
			new ElviraWriter().writeProbNet(smallTestFile, small);
		} catch (WriterException e) {
			System.err.println(e.getMessage());
			fail("Exception writing network: " + smallTestFile);
		}
		ProbNet readNetwork = null;
		try {
			readNetwork = new ElviraParser ().
					loadProbNet(smallTestFile).getProbNet();
		} catch (FileNotFoundException e) {
			System.err.println(e.getMessage());
			fail("Not exists file: " + smallTestFile);
		} catch (ParserException e) {
			System.err.println(e.getMessage());
			fail("Parser error in file: " + smallTestFile);
		}
		assertTrue(sameProbNets(small, readNetwork));
	}

	/** Compares <code>probNet1</code> and <code>probNet2</code>
	 * @param probNet1. <code>ProbNet</code>
	 * @param probNet2. <code>ProbNet</code>
	 * @return boolean */
	private boolean sameProbNets(ProbNet probNet1, ProbNet probNet2) {
		return (sameVariables(probNet1, probNet2) && 
				sameLinks(probNet1, probNet2) && 
				samePotentials(probNet1, probNet2));
	}

	/** 
	 * @param probNet1. <code>ProbNet</code>
	 * @param probNet2. <code>ProbNet</code>
	 * @return boolean */
	private boolean sameVariables(ProbNet probNet1, ProbNet probNet2) {
	    List<Variable> probNet2Variables = probNet2.getVariables();
		int numVariables2 = probNet2.getNumNodes();
		boolean equals = numVariables2 == probNet1.getVariables().size();
		int i = 0;
		while (equals && i<numVariables2) {
			Variable variable2 = probNet2Variables.get(i++);
			String variable2Name = variable2.getName();
			try {
				Variable variable1 = probNet1.getVariable(variable2Name);
				equals &= variable1.getNumStates() == variable2.getNumStates();
				if (equals) {
					State[] states1 = variable1.getStates();
					State[] states2 = variable2.getStates();
					equals &= states1.length == states2.length;
					int j = 0;
					while (equals && j < states1.length) {
						equals &= states1[j].getName().contentEquals(states2[j++].getName());
					}
				}
			} catch (ProbNodeNotFoundException e) {
				equals = false;
			}
		}
		return equals;
	}

	/**
	 * @param probNet1. <code>ProbNet</code>
	 * @param probNet2. <code>ProbNet</code>
	 * @return boolean */
	private boolean sameLinks(ProbNet probNet1, ProbNet probNet2) {
		ArrayList<Link> links1 = probNet1.getGraph().getLinks();
		ArrayList<Link> links2 = probNet1.getGraph().getLinks();
		HashMap<Variable, ArrayList<Variable>> hashDirectedLinks = 
				new HashMap<Variable, ArrayList<Variable>>();
		HashMap<Variable, ArrayList<Variable>> hashUndirectedLinks = 
				new HashMap<Variable, ArrayList<Variable>>();
		for(Link link : links1) { // Create two hashMaps with a list of variables the links
			Variable variable1 = ((ProbNode)link.getNode1().getObject()).getVariable();
			Variable variable2 = ((ProbNode)link.getNode2().getObject()).getVariable();
			if (link.isDirected()) {
				ArrayList<Variable> arrayVariable1 = hashDirectedLinks.get(variable1); 
				if (arrayVariable1 == null) {
					arrayVariable1 = new ArrayList<Variable>();
					hashDirectedLinks.put(variable1, arrayVariable1);
				}
				arrayVariable1.add(variable2);
			} else { // Store two times the undirected links because variable1--variable2 is equal
				// to variable2--variable1 and it is not possible to know a priori if the link will
				// have the first or the second format
				ArrayList<Variable> arrayVariable1 = hashUndirectedLinks.get(variable1); 
				if (arrayVariable1 == null) {
					arrayVariable1 = new ArrayList<Variable>();
					hashUndirectedLinks.put(variable1, arrayVariable1);
				}
				arrayVariable1.add(variable2);
				ArrayList<Variable> arrayVariable2 = hashUndirectedLinks.get(variable2); 
				if (arrayVariable2 == null) {
					arrayVariable2 = new ArrayList<Variable>();
					hashUndirectedLinks.put(variable2, arrayVariable1);
				}
				arrayVariable1.add(variable1);
			}
		}
		
		// For each link, looks in the created structures and removes the information stored 
		// for that link. If it does not exist the links are not equals 
		boolean equals = true; // A priori both probNets contain the same set of links
		for(Link link : links2) {
			Variable variable1 = null;
			Variable variable2 = null;
			try {
				variable1 = probNet1.getVariable(
						((ProbNode)link.getNode1().getObject()).getVariable().getName());
				variable2 = probNet1.getVariable(
						((ProbNode)link.getNode2().getObject()).getVariable().getName());
				if (link.isDirected()) {
					ArrayList<Variable> arrayVariable1 = hashDirectedLinks.get(variable1);
					equals &=  !((arrayVariable1 == null) || !arrayVariable1.contains(variable2));
					if (equals) {
						arrayVariable1.remove(variable2);
						if (arrayVariable1.size() == 0) {
							hashDirectedLinks.remove(variable1);
						}
					}
				} else {
					ArrayList<Variable> arrayVariable1 = hashUndirectedLinks.get(variable1);
					equals &=  !((arrayVariable1 == null) || !arrayVariable1.contains(variable2));
					if (equals) {
						arrayVariable1.remove(variable2);
						if (arrayVariable1.size() == 0) {
							hashUndirectedLinks.remove(variable1);
						}
						ArrayList<Variable> arrayVariable2 = hashUndirectedLinks.get(variable2);
						equals &=  !((arrayVariable2 == null) || !arrayVariable2.contains(variable1));
						if (equals) {
							arrayVariable2.remove(variable1);
							if (arrayVariable2.size() == 0) {
								hashUndirectedLinks.remove(variable2);
							}
						}
					}
				}
			} catch (ProbNodeNotFoundException e) {
				equals = false;
			}
		}
		
		// If no exceptions were thrown and both structures are empty, 
		// they contained, when they were created, the same links
		equals &= hashDirectedLinks.isEmpty() && hashUndirectedLinks.isEmpty();
		return equals;
	}

	/**
	 * @param probNet1. <code>ProbNet</code>
	 * @param probNet2. <code>ProbNet</code>
	 * @return boolean */
	private boolean samePotentials(ProbNet probNet1, ProbNet probNet2) {
	    List<Potential> potentials1 = probNet1.getPotentials();
	    List<Potential> potentials2 = probNet2.getPotentials();
		int numPotentials1 = potentials1.size();
		boolean equals = true;
		for (int i = 0; (i < numPotentials1 && equals); i++) {
			Potential potential1 = potentials1.get(i);
			List<Variable> potential1Variables = potential1.getVariables();
			int numVariables1 = potential1Variables.size();
			int numPotentials2 = potentials2.size();
			boolean equalPotential = false;
			for (int j = 0; (j < numPotentials2 && !equalPotential); j++) {
				Potential potential2 = potentials1.get(j);
				if ((potential1.getClass() == potential2.getClass()) && 
						(potential1.getPotentialRole() == potential2.getPotentialRole()) &&
						(potential1.getPotentialType() == potential2.getPotentialType()) &&
						((potential1.isUtility() == potential2.isUtility() == false) ||
						((potential1.isUtility() == potential2.isUtility() == true) && 
						(potential1.getUtilityVariable() == potential2.getUtilityVariable())))) {
				    List<Variable> potential2Variables = potential2.getVariables();
					try {
						potential2Variables = 
							getEquivalentVariableList(probNet2, potential2.getVariables());
						int numVariables2 = potential2Variables.size();
						if ((numVariables1 == numVariables2) && 
								potential1Variables.containsAll(potential2Variables)) {
							if (potential1.getClass() == TablePotential.class) {
								double[] values1 = ((TablePotential)potential1).values;
								double[] values2 = ((TablePotential)potential2).values;
								if (values1.length == values2.length) {
									int k;
									for (k = 0; k < values1.length && values1[k] == values2[k]; 
											k++);
									equalPotential = (k == values1.length); 
								}
							}
						}
					} catch (ProbNodeNotFoundException e) {
						equals = false; // There is at least one different variable
					}
				}
			}
			equals &= equalPotential;
		}
		return equals;
	}
	
	/**
	 * @param probNet. <code>ProbNet</code>
	 * @param variable. <code>Variable</code>
	 * @return The variable of <code>probNet</code> with the same name of <code>variable</code>
	 * @throws ProbNodeNotFoundException when the variable with the same name does not exist in
	 *  <code>probNet</code> */
	private Variable getEquivalentVariable(ProbNet probNet, Variable variable) 
			throws ProbNodeNotFoundException {
		return probNet.getVariable(variable.getName());
	}
	
    /**
     * @param probNet. <code>ProbNet</code>
     * @param variables. <code>ArrayList</code> of <code>Variable</code>
     * @return <code>ArrayList</code> of <code>Variable</code>
     * @throws ProbNodeNotFoundException
     */
    private List<Variable> getEquivalentVariableList (ProbNet probNet, List<Variable> variables)
        throws ProbNodeNotFoundException
    {
        List<Variable> equivalent = new ArrayList<Variable> (variables.size ());
        for (Variable variable : variables)
        {
            equivalent.add (getEquivalentVariable (probNet, variable));
        }
        return equivalent;
    }

}
