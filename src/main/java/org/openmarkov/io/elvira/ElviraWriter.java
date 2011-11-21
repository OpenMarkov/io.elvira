package org.openmarkov.io.elvira;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;

import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.WriterException;
import org.openmarkov.core.model.graph.Node;
import org.openmarkov.core.io.ProbNetWriter;
import openmarkov.networks.NodeType;
import openmarkov.networks.ProbNet;
import openmarkov.networks.ProbNode;
import openmarkov.networks.State;
import openmarkov.networks.Variable;
import openmarkov.networks.VariableType;
import openmarkov.networks.constraints.compound.BNConstraint;
import openmarkov.networks.constraints.compound.IDConstraint;
import openmarkov.networks.constraints.compound.NetworkTypeConstraint;
import openmarkov.networks.potentials.Potential;
import openmarkov.networks.potentials.TablePotential;
import openmarkov.networks.potentials.operations.DiscretePotentialOperations;



/** This class writes a <code>ProbNet</code> in elvira format. */
public class ElviraWriter implements Writer {

	// Attributes
	/**
	 * Attribute that points to the unique instance of this object (singleton
	 * pattern)
	 */
	protected static Writer writer = null;

	// Constructor
	/** Private constructor (singleton pattern) */
	private ElviraWriter() {
	}

	// Methods
	/**
	 * Singleton pattern.
	 * 
	 * @return <code>Reader</code>
	 */
	public static Writer getUniqueInstance() {
		if (writer == null) {
			writer = new ElviraWriter();
		}
		return writer;
	}

	// @Override
	/**
	 * @param netName
	 *            = path + network name + extension.
	 * @param probNet
	 *            . <code>ProbNet</code> <code>String</code>
	 * @throws IOException
	 * @throws WriterException 
	 * @throws NotEnoughMemoryException 
	 */
	public void writeProbNet(String netName, ProbNet probNet)
			throws IOException, NotEnoughMemoryException, WriterException {
		if (probNet.additionalProperties.get("hasElviraProperties") == null) {
			generateElviraProperties(probNet);
		}
		FileWriter writer;
		PrintWriter out;
		writer = new FileWriter(netName);
		out = new PrintWriter(writer);
		writeElviraNetwork(out, probNet);
		out.close();
	}

	/**
	 * This method writes the <code>BayesNet</code> in a file
	 * 
	 * @param out
	 *            <code>PrintWriter</code>
	 * @param infoNet
	 *            <code>InfoNet</code>
	 * @throws WriterException
	 * @throws NotEnoughMemoryException
	 */
	private void writeElviraNetwork(PrintWriter out, ProbNet probNet)
			throws WriterException, NotEnoughMemoryException {
		writeElviraPreamble(out, probNet);
		writeElviraNodes(out, probNet);
		writeElviraLinks(out, probNet);
		writeElviraRelations(out, probNet);
	}

	/**
	 * @param out
	 *            <code>PrintWriter</code>
	 * @param infoNet
	 *            <code>InfoNet</code>
	 * @throws WriterException
	 */
	/*private void writeElviraPreamble(PrintWriter out,
			HashMap<String, Object> infoNet) throws WriterException {*/
	private void writeElviraPreamble(PrintWriter out,
				ProbNet probNet) throws WriterException {	
		// preamble comment
		out.println("//	   Network");
		out.println("//	   Elvira format");
		out.println();

		// bnet or influence diagram
		//Object object = infoNet.get("InfluenceDiagram");
		NetworkTypeConstraint networkTypeConstraint = probNet.
		getNetworkTypeConstraint(); 
		
		/*if (object != null) {
			out.print("idiagram ");
		} else {
			object = infoNet.get("BayesNet");
			if (object != null) {
				out.print("bnet ");
			} else {
				throw new WriterException("Network type unknown",
						new Throwable("neither Bayesian or IDiagram networks"));
			}
		}*/
		if (networkTypeConstraint instanceof IDConstraint){
			out.print("idiagram ");
		}else if (networkTypeConstraint instanceof BNConstraint){
				out.print("bnet ");
			} else {
				throw new WriterException("Network type unknown",
						new Throwable("neither Bayesian or IDiagram networks"));
		}
		
		out.print('"');
		
		if (probNet.getName() != null) {
			out.println(probNet.getName() + '"' + " {");
		} else {
			out.println("NoNameNet" + '"' + " {");
		}
		out.println();

		// adittionalProperties bnet comment
		out.println("//		 Network Properties");
		out.println();

		//kindofgraph = "...";
		Object objKindOfGraph = probNet.additionalProperties.get("KindOfGraph");
		
		
		probNet.getGraph().toString();
		if (objKindOfGraph != null) {
			String kindOfGraph = objKindOfGraph.toString();
			out.println("kindofgraph = " + '"' + kindOfGraph + '"' + ';');
		}
		

		// comment = "...";
		String comment = probNet.getComment();
		if (comment != null) {
			out.print("comment = ");
			out.print('"');
			out.print(comment);
			out.print('"');
			out.println(";");
		}

		// author = "...";
		/*String author = (String) infoNet.get("AuthorNet");
		if (author != null) {
			out.print("author = ");
			out.print('"');
			out.print(author);
			out.print('"');
			out.println(";");
		}

		// whochanged = "...";
		String whochanged = (String) infoNet.get("WhoChanged");
		if (whochanged != null) {
			out.print("whochanged = ");
			out.print('"');
			out.print(whochanged);
			out.print('"');
			out.println(";");
		}

		// whenchanged = "...";
		String whenchanged = (String) infoNet.get("WhenChanged");
		if (whenchanged != null) {
			out.print("whenchanged = ");
			out.print('"');
			out.print(whenchanged);
			out.print('"');
			out.println(";");
		}

		// visualprecision = "...";
		Object objVisualPrecision = infoNet.get("VisualPrecision");
		if (objVisualPrecision != null) {
			String visualPrecision = objVisualPrecision.toString();
			out.println("visualprecision = " + '"' + visualPrecision + '"'
					+ ';');
		}

		// version = ...;
		Object objVersion = infoNet.get("Version");
		if (objVersion != null) {
			String version = objVersion.toString();
			out.println("version = " + version + ';');
		}*/

		// node default states
		//Object objDefaultStates = infoNet.get("DefaultNodeStates");
		Object objDefaultStates = probNet.getDefaultStates();
		if (objDefaultStates != null) {
			State[] defaultStates = (State[]) objDefaultStates;
			out.print("default node states = (");
			for (int i = defaultStates.length - 1; i >= 1; i--) {
				out.print('"' + defaultStates[i].getName() + '"' + " , ");
			}
			out.println('"' + defaultStates[0].getName() + '"' + ");");
		}
		out.println();
	}

	/**
	 * @param out
	 *            <code>PrintWriter</code>
	 * @param infoNet
	 *            <code>InfoNet</code>
	 */
	private void writeElviraNodes(PrintWriter out, ProbNet probNet) {
		// write coment
		out.println("// Variables");
		out.println();

		// write nodes
		ArrayList<ProbNode> probNodes = probNet.getProbNodes();
		for (ProbNode probNode : probNodes) {
			if (probNode.getVariable().getName().contains(" ")) {
				out.print("node \"" + probNode.getVariable().getName() + "\"(");
			} else {
				out.print("node " + probNode.getVariable().getName() + "(");
			}

			VariableType variableKind = (VariableType) probNode.getVariable().
			getVariableType();
			
			switch (variableKind) {
			case FINITE_STATES: {
				out.print("finite-states");
				break;
			}
			case NUMERIC: {
				out.print("continuous");
				break;
			}
			case DISCRETIZED: {
				out.print("hybrid");
				break;
			}
			}

			out.println(") {");

			// TODO Sacar esto de AdditionalProperties
/*			// write title
			String title = probNode.title;
			if (title != null) {
				out.print("title = ");
				out.print('"');
				out.print(title);
				out.print('"');
				out.println(';');
			}*/

			// write comment
			//hay dos tipos de comentarios para un nodo (de definición y de 
			//tablas de probabilidad) en OpenMarkov
			String comment = probNode.getComment();
			
			if (comment != null) {
				out.print("comment = ");
				out.print('"');
				out.print(comment);
				out.print('"');
				out.println(';');
			}

			// write kind of node
			NodeType nodeType = probNode.getNodeType();
			String nodeKindName = nodeType.name().toString();
			nodeKindName.toLowerCase();
			out.println("kind-of-node = " + nodeKindName.toLowerCase() + ";");

			// write kind of variable
			variableKind = probNode.getVariable().getVariableType();
			out.print("type-of-variable = ");
			switch (variableKind) {
			case FINITE_STATES: {
				out.print("finite-states");
				break;
			}
			case NUMERIC: {
				out.print("continuous");
				break;
			}
			case DISCRETIZED: {
				out.print("hybrid");
				break;
			}
			}
			out.println(';');

			// write posX
			Integer coordinateX = (int) probNode.getNode().getCoordinateX();
			out.println("pos_x =" + coordinateX.toString() + ";");

			// write posY
			Integer coordinateY = (int) probNode.getNode().getCoordinateY();
			out.println("pos_y =" + coordinateY.toString() + ";");

			// write node relevance
			Double relevance = probNode.getRelevance();
			if ((relevance != null)
					&& (relevance.doubleValue() > Double.MIN_VALUE)) {
				out.println("relevance = " + relevance.toString() + ";");
			}

			// write purpose node
			String purpose = probNode.getPurpose();
			if (purpose != null) {
				out.print("purpose = ");
				out.print('"');
				out.print(purpose);
				out.print('"');
				out.println(';');
			}

			// write number of states
			//TODO revisar el uso de "UseDefaultStates"
			if (variableKind != VariableType.NUMERIC) {
				int numStates = probNode.getVariable().getNumStates();
				boolean defaultStates = false;
				if ((probNode.additionalProperties.get("UseDefaultStates") != null)
						&& Boolean.parseBoolean(probNode.additionalProperties
								.get("UseDefaultStates"))) {
					defaultStates = true;
					out.print("//");
				}
				out.println("num-states = " + numStates + ";");
				if (!defaultStates) { // print states
					State[] reverseOrderStates = 
						probNode.getVariable().getStates();
					
					State[] states = new State[numStates];
					for (int i = 0; i < numStates; i++) {
						states[i] = reverseOrderStates[numStates - i - 1];
					}

					out.print("states = (");
					int numStates_1 = states.length - 1;
					for (int i = 0; i < numStates_1; i++) {
						if (isInteger(states[i].getName())) {
							out.print(states[i].getName() + " ");
						} else {
							out.print('"' + states[i].getName() + '"' + " ");
						}
					}
					if (isInteger(states[numStates_1].getName())) {
						out.println(states[numStates_1].getName() + ");");
					} else {
						out.println('"' + states[numStates_1].getName() + '"' +
								");");
					}
				}
			} else {
				String min = probNode.additionalProperties.get("Min").toString();
				if (min != null) {
					out.println("min = " + min + ";");
				}
				String max = probNode.additionalProperties.get("Max").toString();
				if (max != null) {
					out.println("max = " + max + ";");
				}
				String precision = probNode.additionalProperties.get("Precision")
						.toString();
				if (precision != null) {
					out.println("precision = " + precision + ";");
				}
			}

			// end of node
			out.println('}');
			out.println();
		}

	}

	/**
	 * @param out
	 *            <code>PrintWriter</code>
	 * @param infoNet
	 *            <code>InfoNet</code>
	 */
	private void writeElviraLinks(PrintWriter out, ProbNet probNet) {
		// links comment
		out.println("//		 Links of the associated graph:");
		out.println();

		// links
		ArrayList<ProbNode> probNodes = probNet.getProbNodes();
		for (ProbNode parentProbNode : probNodes) {
			ArrayList<Node> children = parentProbNode.getNode().getChildren();
			for (Node child : children) {
				out.print("link ");
				if (parentProbNode.getVariable().getName().contains(" ")) {
					out.print("\"" + parentProbNode.getVariable().getName()
							+ "\" ");
				} else
					out.print(parentProbNode.getVariable().getName() + " ");
				ProbNode childProbNode = (ProbNode) child.getObject();
				if (childProbNode.getVariable().getName().contains(" ")) {
					out.print("\"" + childProbNode.getVariable().getName()
							+ "\";");
				} else
					out.print(childProbNode.getVariable().getName() + ";");
				out.println();
			}
		}
	}

	/**
	 * @param out
	 *            <code>PrintWriter</code>
	 * @param infoNet
	 *            <code>InfoNet</code>
	 * @throws NotEnoughMemoryException
	 */
	private void writeElviraRelations(PrintWriter out, ProbNet probNet)
			throws NotEnoughMemoryException {
		// relations comment
		out.println("//		Network Relationships:");
		out.println();

		// relations
		ArrayList<Potential> potentials = probNet.getPotentials();
		for (Potential potential : potentials) {
			out.print("relation ");
			// The potentials in OpenMarkov are stored in the opposite in Elvira
			// The same method do the two conversions:
			// Elvira -> OpenMarkov and OpenMarkov -> Elvira
			if (potential.isUtility()) {
				Variable utilityVariable = potential.getUtilityVariable();
				if (utilityVariable != null) {
					if (utilityVariable.getName().contains(" ")) {
						out.print("\"" + utilityVariable.getName() + "\" ");
					} else
						out.print(utilityVariable.getName() + " ");
				}
			}

			ArrayList<Variable> openMarkovVariables = potential.getVariables();
			int numVariables = openMarkovVariables.size();
			for (int i = 0; i < numVariables; i++) {
				if (openMarkovVariables.get(i).getName().contains(" ")) {
					out.print("\"" + openMarkovVariables.get(i).getName() + "\" ");
				} else
					out.print(openMarkovVariables.get(i).getName() + " ");
			}
			out.println('{');

			TablePotential elviraPotential = openMarkov2ElviraPotential((TablePotential) potential);

			HashMap<String, Object> infoPotential = potential.properties;
			if (infoPotential != null) {
				String comment = (String) infoPotential.get("comment");
				if ((comment != null) && (comment.length() > 0)) {
					out.println("comment = " + '"' + comment + '"' + ";");
				}
				String kindOfRelation = (String) infoPotential
						.get("kindrelation");
				if (kindOfRelation != null) {
					out.println("kind-of-relation = " + kindOfRelation + ";");
				}
				String deterministic = infoPotential.get("deterministic")
						.toString();
				if (deterministic != null) {
					out.println("deterministic=" + deterministic + ";");
				}
			}

			// write table
			out.print("values = table(");
			for (int i = 0; i < elviraPotential.values.length; i++) {
				out.print(elviraPotential.values[i]);
				if (i < elviraPotential.values.length - 1) {
					out.print(" ");
				}
				if (((i + 1) % 20) == 0) {
					out.println();
				}
			}
			out.println(" );");
			out.println('}');
			out.println();
		}
		out.println('}');
		out.println();
	}

	/**
	 * Generate a <code>HashMap</code> with the <code>probNet</code> adittionalProperties
	 * to write in a elvira format file.
	 */
	private void generateElviraProperties(ProbNet probNet) {
		HashMap<Object, Object> elviraNetworkProperties = new HashMap<Object, Object>();
		//String[] defaultNodeStates = null;
		elviraNetworkProperties.put("ProbNet", probNet);
		//changed by mpalacios
		/*
		if (probNet.properties != null) { // get the probNet name.
			String name = (String) probNet.properties.get("Name");
			if (name != null) {
				// If it is a file, eliminate the path and the extension
				int endOfName = name.lastIndexOf('.');
				name = name.substring(name.lastIndexOf('/') + 1,
						endOfName == -1 ? name.length() : endOfName);
				elviraNetworkProperties.put("Name", name);
			}
			defaultNodeStates = (String[]) probNet.properties
					.get("DefaultNodeStates");
			if (defaultNodeStates == null) {
				defaultNodeStates = new String[] { "present", "absent" };
			}
			elviraNetworkProperties.put("DefaultNodeStates", defaultNodeStates);
		} else {
			defaultNodeStates = new String[] { "present", "absent" };
			elviraNetworkProperties.put("DefaultNodeStates", defaultNodeStates);
		}
		*/
		elviraNetworkProperties.put("Name", probNet.getName());
		elviraNetworkProperties.put("DefaulNodeStates", probNet.getDefaultStates());
		
		if (probNet.hasConstraint(BNConstraint.class)) {
			elviraNetworkProperties.put("BayesNet", probNet);
		} else if (probNet.hasConstraint(IDConstraint.class)) {
			elviraNetworkProperties.put("InfluenceDiagram", probNet);
		}
		

		// Nodes adittionalProperties
		ArrayList<ProbNode> probNodes = probNet.getProbNodes();
		for (ProbNode probNode : probNodes) {
			// sets the known probNode adittionalProperties
			HashMap<String, String> infoNode = probNode.additionalProperties;
			//Variable fsVariable = (Variable) probNode.getVariable();
			//String[] states = fsVariable.getStates();
			ArrayList<String> statesNames = new ArrayList<String>();
			State[] states = probNode.getVariable().getStates();
			for (int i = 0; i < states.length; i++) {
				statesNames.add(states[i].getName());
			}
			ProbNet.putArrayProperty(infoNode, "NodeStates", statesNames);
			NodeType nodeType = probNode.getNodeType();
			infoNode.put("NodeType", nodeType.toString());
			if (nodeType == NodeType.UTILITY) {
				infoNode.put("TypeOfVariable", VariableType.NUMERIC.toString());
			} else {
				infoNode.put("TypeOfVariable", 
						VariableType.FINITE_STATES.toString());
			}
		}
	}

	/**
	 * @param string
	 *            with an integer or something else.
	 * @return <code>true</code> if <code>string</code> contains an integer.
	 */
	private boolean isInteger(String string) {
		try {
			int integer = Integer.parseInt(string);
			int numDigits = 0;
			do {
				integer = integer / 10;
				numDigits++;
			} while (integer > 0);
			if (numDigits != string.length()) {
				return false;
			}
		} catch (NumberFormatException n) {
			return false;
		}
		return true;
	}

	/**
	 * This method is used to translate openmarkov potentials to elvira potentials.
	 * This method modify <code>elviraPotential</code> table.
	 * 
	 * @return A <code>TablePotential</code> with the same variables but in
	 *         Elvira order: Conditioned variable the last one and the first
	 *         configuration equals to (yes, yes...yes), increasing first the
	 *         right-most variable: Conf. 0 = (yes, yes...yes) -> Conf. 1 =
	 *         (yes, yes...no), etc.
	 * @param openMarkovPotential
	 *            A <code>TablePotential</code>
	 * @throws <code>NotEnoughtMemoryException</code>
	 */
	private static TablePotential openMarkov2ElviraPotential(
			TablePotential openMarkovPotential) throws NotEnoughMemoryException {
		ArrayList<Variable> potentialVariables = openMarkovPotential.getVariables();
		int numVariables = potentialVariables.size();
		ArrayList<Variable> elviraVariables = new ArrayList<Variable>(
				numVariables);
		for (int i = 0; i < numVariables; i++) {
			elviraVariables.add(potentialVariables.get(numVariables - i - 1));
		}

		TablePotential elviraPotential = DiscretePotentialOperations.reorder(
				openMarkovPotential, elviraVariables);

		// Invert potential values
		double[] table = elviraPotential.values;
		double aux;
		int sizePotential = table.length, halfPotential = sizePotential / 2;
		for (int i = 0; i < halfPotential; i++) {
			aux = table[i];
			table[i] = table[sizePotential - i - 1];
			table[sizePotential - i - 1] = aux;
		}

		return elviraPotential;
	}

}
