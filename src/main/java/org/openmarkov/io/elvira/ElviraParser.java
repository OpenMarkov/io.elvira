package openmarkov.io.networks.elvira2;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import openmarkov.exceptions.ConstraintViolationException;
import openmarkov.exceptions.NotEnoughMemoryException;
import openmarkov.exceptions.ParserException;
import openmarkov.exceptions.ProbNodeNotFoundException;
import openmarkov.io.networks.Reader;
import openmarkov.networks.NodeType;
import openmarkov.networks.ProbNet;
import openmarkov.networks.ProbNode;
import openmarkov.networks.State;
import openmarkov.networks.UtilityCombinationFunction;
import openmarkov.networks.Variable;
import openmarkov.networks.VariableType;
import openmarkov.networks.constraints.CEConstraint;
import openmarkov.networks.constraints.compound.BNConstraint;
import openmarkov.networks.constraints.compound.IDConstraint;
import openmarkov.networks.potentials.Potential;
import openmarkov.networks.potentials.PotentialRole;
import openmarkov.networks.potentials.TablePotential;
import openmarkov.networks.potentials.canonical.ICIModel;
import openmarkov.networks.potentials.canonical.ICIPotential;
import openmarkov.networks.potentials.canonical.MaxPotential;
import openmarkov.networks.potentials.canonical.MinPotential;
import openmarkov.networks.potentials.operations.DiscretePotentialOperations;


/** Reads a probabilistic network in Elvira format and builds a 
 *  <code>ProbNet</code> */
public class ElviraParser implements Reader {

	// Attributes
	private static ElviraParser parser = null;
	
	private ProbNet probNet;
	
	private ElviraScanner scanner;
	
	private String fileName;
	
	/** Store in this variable all the ICIPotentials. */
	private ArrayList<ICIPotential> iciPotentials;
	
	/** Store in this variable all the sub-potentials corresponding to 
	 *  ICIPotentials. The key = <code>String</code> is the 
	 *  <code>name-of-relation</code>.<p>
	 *  When the process of reading potentials finishes the 
	 *  <code>iciPotentials</code> are traversed to read all the sub-potentials
	 *  <code>name-of-relation</code>s and this variable is used to locate its 
	 *  sub-potentials. */
	private HashMap<String, TablePotential> subPotentials;

	private boolean continuousVariable;
	
	// Constructor
	/** @param scanner. <code>ElviraScanner</code>  */
	private ElviraParser(ElviraScanner scanner) {
		this.scanner = scanner;
		// Only for canonical models
		iciPotentials = new ArrayList<ICIPotential>();
		subPotentials = new HashMap<String, TablePotential>();
		fileName = null;
	}

	// Methods
	/** @precondition fullFileName is correct 
	 * @param fullFileName. <code>String</code>
	 * @return Unique instance of <code>ElviraParser</code> */
	public static ElviraParser getUniqueInstance() 
			throws FileNotFoundException {
		// Without worrying about whether there is a parser, it creates a new 
		// one (slight modification of singleton pattern).
		parser = new ElviraParser(ElviraScanner.getUniqueInstance());
		return parser;
	}
	
	@Override
	public ProbNet loadProbNet(String fileName) throws IOException, 
			ParserException, NotEnoughMemoryException, 
			ProbNodeNotFoundException, ConstraintViolationException {
		this.fileName = fileName;
		scanner.initializeScanner(fileName);
		// Load probNet
		probNet = new ProbNet();
		getConstraints();
		ElviraToken token = getGeneralInfo();
		
		token = getNodes(token);
		if (token.getReservedWord() == ReservedWord.LINK) {
			token = getLinks(token);
		}
		getPotentials(token);
		
		addSubPotentials(); // Only for canonical models

		return probNet;
	}
	
	/** Reads the probNet type, creates the right compound constraint and
	 *  associate that constraint to <code>probNet</code> 
	 * @throws ParserException 
	 * @throws IOException */
	private void getConstraints() throws IOException, ParserException {
		ElviraToken token = scanner.getNextToken();
		if (token.getTokenType() != TokenType.RESERVED) {
			throw new ParserException("No probNet type.");
		}
		if (token.getReservedWord() == ReservedWord.BNET) {
			/*probNet.getPNESupport().addConstraint(
					(PNConstraint)BNConstraint.getUniqueInstance(), true);
			probNet.properties.put("BayesNet", probNet);
			probNet.properties.put("Name", token.getStringValue1());*/
			probNet.setNetworkTypeConstraint(
					BNConstraint.getUniqueInstance());
			probNet.setName(token.getStringValue1());
		} else if (token.getReservedWord() == ReservedWord.IDIAGRAM) {
			/*probNet.getPNESupport().addConstraint(
					(PNConstraint)IDConstraint.getUniqueInstance(), true);
			probNet.properties.put("InfluenceDiagram", probNet);
			probNet.properties.put("Name", token.getStringValue1());*/
			probNet.setNetworkTypeConstraint(
					IDConstraint.getUniqueInstance());
			probNet.setName(token.getStringValue1());
		} else if (token.getReservedWord() == ReservedWord.IDIAGRAMSV) {
			/*probNet.getPNESupport().addConstraint(
					(PNConstraint)IDConstraint.getUniqueInstance(), true);
			probNet.properties.put("InfluenceDiagramSV", probNet);
			probNet.properties.put("Name", token.getStringValue1());*/
			probNet.setNetworkTypeConstraint(
					IDConstraint.getUniqueInstance());
			probNet.setName(token.getStringValue1());
		} else {
			throw new ParserException("ProbNet type not recognized.");
		}
	}

	/** Gets some general information of the probNet and puts it in 
	 *  <code>probNet.properties</code>
	 * @return Next token corresponding to a node (end of general information).
	 *  <code>ElviraToken</code> 
	 * @throws ParserException */
	private ElviraToken getGeneralInfo() throws IOException, ParserException {
		
		ElviraToken token = scanner.getNextToken();
		ReservedWord reservedWord = token.getReservedWord(); 
		while (token.getReservedWord() != ReservedWord.NODE) {
			if (reservedWord == ReservedWord.KIND_OF_NODE) {
				probNet.additionalProperties.put("KindOfGraph", token.getStringValue1());
			} else if (reservedWord == ReservedWord.VISUALPRECISION) {
				probNet.additionalProperties.put("VisualPrecision", 
						Double.toString(token.getDoubleValue()));
			} else if (reservedWord == ReservedWord.VERSION) {
				probNet.additionalProperties.put(
						"Version", Double.toString(token.getDoubleValue()));
			} else if (reservedWord == ReservedWord.DEFAULT) {
				State states []= new State[token.getStringListValue().length];
				int i = 0;
				for (String value:token.getStringListValue()){
					states[i] = new State(value);
					i++;
				}
				probNet.setDefaultStates(states);
			} else if (reservedWord == ReservedWord.KIND_OF_GRAPH) {
				probNet.additionalProperties.put("KindOfGraph", token.getStringValue1());
			} else if (reservedWord == ReservedWord.TITLE) {
				probNet.additionalProperties.put("TitleNet", token.getStringValue1());
			} else if (reservedWord == ReservedWord.WHENCHANGED) {
				probNet.additionalProperties.put("WhenChanged", token.getStringValue1());
			} else if (reservedWord == ReservedWord.WHOCHANGED) {
				probNet.additionalProperties.put("WhoChanged", token.getStringValue1());
			}
			token = scanner.getNextToken();
			reservedWord = token.getReservedWord();
		}
		return token;
	}

	/** Reads nodes (variables)
	 * @param token. <code>ElviraToken</code> 
	 * @throws ParserException
	 * @throws IOException 
	 * @throws ConstraintViolationException */
	private ElviraToken getNodes(ElviraToken token) 
			throws IOException, ParserException, ConstraintViolationException {
		do {
			token = getNode(token);
		} while ((token.getReservedWord() != ReservedWord.LINK)  && 
				(token.getReservedWord() != ReservedWord.RELATION));
		return token;
	}

	/** @param token. <code>ElviraToken</code>
	 * @return token. <code>ElviraToken</code> 
	 * @throws ParserException 
	 * @throws IOException 
	 * @throws ConstraintViolationException */
	private ElviraToken getNode(ElviraToken token) 
			throws IOException, ParserException, ConstraintViolationException {
		ProbNode probNode = null;
		String variableName = token.getStringValue1();
		NodeType nodeType = NodeType.CHANCE;
		Variable variable = null;
		HashMap<String, String> infoNode = new HashMap<String, String>();
		do {
			token = scanner.getNextToken();
			ReservedWord reservedWord = token.getReservedWord();
			if (reservedWord == ReservedWord.KIND_OF_NODE) {
				token = scanner.getNextToken();
				reservedWord = token.getReservedWord();
				if (reservedWord == ReservedWord.CHANCE) {
					nodeType = NodeType.CHANCE;
				} else if (reservedWord == ReservedWord.DECISION) {
					nodeType = NodeType.DECISION;
				} else {
					nodeType = NodeType.UTILITY;
				}
			} else if (reservedWord == ReservedWord.TYPE_OF_VARIABLE) {
				token = scanner.getNextToken(); // FINITE_STATES or CONTINUOUS
				if (token.isReservedWord()) {
					if (token.getReservedWord() == ReservedWord.CONTINUOUS) {
						continuousVariable = true;
						nodeType = NodeType.UTILITY;
					} else {
						continuousVariable = false;
					}
				}
			} else if (reservedWord == ReservedWord.POSX) {
				infoNode.put("CoordinateX", 
						Integer.toString(token.getIntegerValue()));
				//probNet.getPr
			} else if (reservedWord == ReservedWord.POSY) {
				infoNode.put("CoordinateY", 
						Integer.toString(token.getIntegerValue()));
			} else if (reservedWord == ReservedWord.PRECISION) {
				infoNode.put("Precision", 
						new Double(token.getIntegerValue()).toString());
			} else if (reservedWord == ReservedWord.MIN) {
				infoNode.put("Min", Double.toString(token.getDoubleValue()));
			} else if (reservedWord == ReservedWord.MAX) {
				infoNode.put("Max", Double.toString(token.getDoubleValue()));
			} else if (reservedWord == ReservedWord.RELEVANCE) {
				infoNode.put("Relevance",
						Double.toString(token.getDoubleValue()));
			} else if (reservedWord == ReservedWord.PURPOSE) {
				infoNode.put("Purpose", token.getStringValue1());
			} else if (reservedWord == ReservedWord.STATES) {
				String[] reverseOrderStatesNames = token.getStringListValue();
				int numStates = reverseOrderStatesNames.length;
				State[] statesNames = new State[numStates];
				for (int i = 0; i < numStates; i++) {
					statesNames[i] = new State(
							reverseOrderStatesNames[numStates - i - 1]);
				}
								
				variable = new Variable(variableName, statesNames);
				probNode =	probNet.addVariable(variable, nodeType);
				//probNode.properties = infoNode;
				
			} else if (reservedWord == ReservedWord.COMMENT) {
				infoNode.put("Comment", token.getStringValue1());
			}
		} while ((token.getReservedWord() != ReservedWord.NODE) && 
				(token.getReservedWord() != ReservedWord.LINK) && 
				(token.getReservedWord() != ReservedWord.RELATION));
		if (variable == null) {
			if (continuousVariable) {
				Double min = Double.parseDouble(infoNode.get("Min"));
				Double max = Double.parseDouble(infoNode.get("Max"));
				Double precision = 
					Double.parseDouble(infoNode.get("Precision"));
				if ((min == null) || (max == null) || (precision == null)) {
					throw new ParserException("Missing information in "
							+ "definition of continuos variable " + variableName
							+ " in line " +	scanner.lineno());
				}
				variable = 
					new	Variable(variableName, true, min, max, true, precision);
				
				String lowerVariableName = variableName.toLowerCase();
				if (lowerVariableName.contains("cost")) {
					nodeType = NodeType.COST;
					if (probNet.getNumNodes(NodeType.EFFECTIVENESS) > 0) {
						probNet.setNetworkTypeConstraint(
								CEConstraint.getUniqueInstance());
					}
				} else if (lowerVariableName.contains("effectiveness")) {
					nodeType = NodeType.EFFECTIVENESS;
					if (probNet.getNumNodes(NodeType.COST) > 0) {
						probNet.setNetworkTypeConstraint(
								CEConstraint.getUniqueInstance());
					}
				}
				
				probNode =	probNet.addVariable(variable, nodeType);
				//probNode.properties = infoNode;
				
			} else { // default states
				State[] statesNames = probNet.getDefaultStates();
				//infoNode.put("NodeStates", statesNames);
				variable = new Variable(variableName, statesNames);
				probNode =	probNet.addVariable(variable, nodeType);
				//probNode.properties = infoNode;
				//changed by  mpalacios
				//los estados ya los contiene la variable
			}
		}
		probNode.getNode().setCoordinateX(Integer.parseInt(infoNode.get("CoordinateX")));
		probNode.getNode().setCoordinateY(Integer.parseInt(infoNode.get("CoordinateY")));
		
		if (infoNode.get("Comment") != null)
			probNode.setComment((String)infoNode.get("Comment"));
		if (infoNode.get("Purpose") != null)
			probNode.setPurpose((String)infoNode.get("Purpose"));
		if (infoNode.get("Relevance") != null)
			probNode.setRelevance(
					Double.parseDouble(infoNode.get("Relevance")));
		if (infoNode.get("Min") != null)
			probNode.additionalProperties.put("Min",infoNode.get("Min"));
		if (infoNode.get("Max") != null)
			probNode.additionalProperties.put("Max",infoNode.get("Max"));
		if (infoNode.get("Precision") != null)
			probNode.additionalProperties.put("Precision",infoNode.get("Precision"));
		
		
		
		
		
		
		return token;
	}

	/** Reads and creates links between variables.
	 * @param token. <code>ElviraToken</code>
	 * @return token. <code>ElviraToken</code> 
	 * @throws IOException 
	 * @throws ParserException 
	 * @throws ProbNodeNotFoundException */
	private ElviraToken getLinks(ElviraToken token) 
			throws IOException, ParserException, ProbNodeNotFoundException {
		do {
			String variable1Name = token.getStringValue1();
			String variable2Name = token.getStringValue2();
			ProbNode probNode1 = probNet.getProbNode(variable1Name);
			ProbNode probNode2 = probNet.getProbNode(variable2Name);
			if ((probNode1 == null) || (probNode2 == null)) {
				String msg = new String("");
				if (probNode1 == null) {
					msg = msg + "Variable " + variable1Name + 
					        " does not exists on probNet";
				}
				if (probNode2 == null) {
					if (probNode1 == null) {
						msg = msg + " and v";
					} else {
						msg = msg + "V";
					}
					msg = msg + "ariable " + variable2Name + 
					        " does not exists on probNet";
				}
				msg = msg + " adding link: " + variable1Name + "->" + 
						variable2Name + " at line" + scanner.lineno();
				throw new ParserException(msg);
			}
			probNet.getGraph().addLink(
					probNode1.getNode(), probNode2.getNode(), true);
			token = scanner.getNextToken();
		} while (token.getReservedWord() == ReservedWord.LINK);
		return token;
	}

	/** Reads potentials information and create potentials.
	 * @param token. <code>ElviraToken</code>
	 * @return token. <code>ElviraToken</code> 
	 * @throws ParserException 
	 * @throws IOException 
	 * @throws NotEnoughMemoryException 
	 * @throws ProbNodeNotFoundException */
	private void getPotentials(ElviraToken token) 
			throws NotEnoughMemoryException, IOException, ParserException, 
					ProbNodeNotFoundException {
		do {
			// Gets relation variables
			String[] variablesListNames = token.getStringListValue();
			ArrayList<Variable> variables = new ArrayList<Variable>();
			for (String variableName : variablesListNames) {
				variables.add(probNet.getVariable(variableName));
			}
			Potential potential = getPotential(variables);
			if (potential != null) { // null->sub-potential of a canonical model
				probNet.addPotential(potential);
			}
			token = scanner.getNextToken();
		} while (token.getReservedWord() != ReservedWord.RIGHTB);
	}

	/** Reads and create one potential 
 	 * @param variables. <code>ArrayList</code> of <code>Variable</code>
	 * @return potential. <code>Potential</code> 
	 * @throws ParserException 
	 * @throws IOException 
	 * @throws NotEnoughMemoryException */
	private Potential getPotential(ArrayList<Variable> variables) 
			throws IOException, ParserException, NotEnoughMemoryException {
		boolean isUtilityPotential = false;
		Variable utilityVariable = null;
		if (variables.get(0).getVariableType() == VariableType.NUMERIC) {
			isUtilityPotential = true;
			utilityVariable = variables.get(0); 
		}
		Potential potential = null;
		HashMap<String, Object> properties = new HashMap<String, Object>();
		ElviraToken token = scanner.getNextToken();
		ReservedWord reservedWord = token.getReservedWord();
		do {
			if (reservedWord == ReservedWord.COMMENT) {
				properties.put("comment", token.getStringValue1());
			} else if (reservedWord == ReservedWord.KIND_OF_RELATION) {
				properties.put("kindrelation", token.getStringValue1());
			} else if (reservedWord == ReservedWord.ACTIVE) {
				properties.put("active", token.getBooleanValue());
			} else if (reservedWord == ReservedWord.NAME) {
				properties.put("name", token.getStringValue1());
			} else if (reservedWord == ReservedWord.DETERMINISTIC) {
				properties.put("deterministic", token.getBooleanValue());
			} else if (reservedWord == ReservedWord.HENRIONVSDIEZ) {
				properties.put("henrionVSdiez", token.getStringValue1());
			} else if (reservedWord == ReservedWord.NAME_OF_RELATION) {
				properties.put("nameOfRelation", token.getStringValue1());
			} else if (reservedWord == ReservedWord.FUNCTION) {//Canonical model
				token = scanner.getNextToken(); // Type of canonical model
				reservedWord = token.getReservedWord();
				ICIModel model;
				if (reservedWord == ReservedWord.OR) {
					model = ICIModel.OR;
					potential = new MaxPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				} else if (reservedWord == ReservedWord.CAUSAL_MAX) {
					model = ICIModel.CAUSAL_MAX;
					potential = new MaxPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				} else if (reservedWord == ReservedWord.GENERALIZED_MAX) {
					model = ICIModel.GENERAL_MAX;
					potential = new MaxPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				} else if (reservedWord == ReservedWord.AND) {
					model = ICIModel.AND;
					potential = new MinPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				} else if (reservedWord == ReservedWord.CAUSAL_MIN) {
					model = ICIModel.CAUSAL_MIN;
					potential = new MinPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				} else if (reservedWord == ReservedWord.PRODUCT) {
					ProbNode probNode = probNet.getProbNode(variables.get(0));
					probNode.setUtilityCombinationFunction(
							UtilityCombinationFunction.PRODUCT);
				} else if (reservedWord == ReservedWord.SUM) {
					ProbNode probNode = probNet.getProbNode(variables.get(0));
					probNode.setUtilityCombinationFunction(
							UtilityCombinationFunction.SUM);
				} else {
					model = ICIModel.GENERAL_MIN;
					potential = new MinPotential(model, variables, 
							PotentialRole.CONDITIONAL_PROBABILITY);
				}
				if (reservedWord != ReservedWord.PRODUCT && 
						reservedWord != ReservedWord.SUM){
					potential.properties = properties;
					properties.put("Relations", token.getStringListValue());
					iciPotentials.add((ICIPotential)potential);
				}
			} else if ((reservedWord == ReservedWord.TABLE) || 
					(reservedWord == ReservedWord.GENERALIZED_TABLE)) {
				PotentialRole role = PotentialRole.CONDITIONAL_PROBABILITY;
				if (isUtilityPotential) {
					variables.remove(utilityVariable);
					role = PotentialRole.UTILITY;
				}
				variables = elvira2OpenMarkovVariables(variables);
				TablePotential tablePotential = 
					new TablePotential(variables, role);
				tablePotential.values = token.getDoublesTableValue();
				tablePotential = elvira2OpenMarkovPotential(tablePotential);
				if (isUtilityPotential) {
					tablePotential.setUtilityVariable(utilityVariable);
				}
				tablePotential.properties = properties;
				// If it is part of a canonical model adds it to the last
				// ICIPotential
				String nameOfRelation = (String)
					tablePotential.properties.get("nameOfRelation");
				potential = tablePotential;
				if (nameOfRelation != null) {// Canonical model sub-potential
					// Add a sub-potential only if there is no other previously
					// with the same name.
					// This is impossible to happen if the writer is well done.
					if (subPotentials.get(nameOfRelation) == null) {
						subPotentials.put(nameOfRelation, tablePotential);
					}
					potential = null; // Do not add yet this potential
				}
			}
			token = scanner.getNextToken();
			reservedWord = token.getReservedWord();
		} while (token.getReservedWord() != ReservedWord.RIGHTB);
		return potential;
	}
	
	/** This method is used to translate elvira potentials to openmarkov potentials.
	 * @return A <code>TablePotential</code> with the same variables but
	 * in OpenMarkov order: First the conditioned variable and the first 
	 * configuration equals to (no, no...no), increasing first the left-most 
	 * variable: Conf. 0 = (no, no...no) -> Conf. 1 = (yes, no...no), etc. 
	 * @param elviraPotential A <code>TablePotential</code>
	 * @throws <code>NotEnoughtMemoryException</code> */
	static TablePotential elvira2OpenMarkovPotential(
			TablePotential elviraPotential) throws NotEnoughMemoryException {
		ArrayList<Variable> elviraVariables = elviraPotential.getVariables();
		ArrayList<Variable> auxVariables = 
			elvira2OpenMarkovVariables(elviraVariables);
		
		// Invert potential values
		double[] table = elviraPotential.values;
		double aux;
		int sizePotential = table.length, halfPotential = sizePotential / 2;
		for (int i = 0; i < halfPotential; i++) {
			aux = table[i];
			table[i] = table[sizePotential - i - 1];
			table[sizePotential - i - 1] = aux;
		}

	    // Creation of openmarkov potential reordering configurations
	    TablePotential openMarkovPotential = DiscretePotentialOperations.reorder(
			elviraPotential, auxVariables);
		return openMarkovPotential;
	}
	
	/** This method is used to translate ICI elvira potentials to ICI openmarkov 
	 *  potentials.
	 * @return A <code>ICIPotential</code> with the same variables but
	 *  in OpenMarkov order: First the conditioned variable 
	 * @param elviraPotential A <code>ICIPotential</code>
	 * @throws <code>NotEnoughtMemoryException</code> */
	static ICIPotential elvira2ICIOpenMarkovPotential(
			ICIPotential elviraPotential) throws NotEnoughMemoryException {
		ArrayList<Variable> elviraVariables = elviraPotential.getVariables();
		ArrayList<Variable> auxVariables = new ArrayList<Variable>();
		int numVariables = elviraVariables.size();
		
		// Change variables order. Conditioned variable is the last one.
		for (int i = numVariables - 1; i >= 0; i--) {
			auxVariables.add(elviraVariables.get(i));
		}
		
		ICIModel model = elviraPotential.getModel();
		
	    // Creation of ICI OpenMarkov potential
		ICIPotential openMarkovPotential = null;
		if ((model == ICIModel.OR) || (model == ICIModel.CAUSAL_MAX) || 
				(model == ICIModel.GENERAL_MAX)) {
			openMarkovPotential = new MaxPotential(model, auxVariables, 
					PotentialRole.CONDITIONAL_PROBABILITY);
		} else {
			openMarkovPotential = new MinPotential(model, auxVariables, 
					PotentialRole.CONDITIONAL_PROBABILITY);
		}
	    openMarkovPotential.properties = elviraPotential.properties;
		return openMarkovPotential;
	}
	
	static ArrayList<Variable> elvira2OpenMarkovVariables(
			ArrayList<Variable> elviraVariables) {
		int numVariables = elviraVariables.size();	
		ArrayList<Variable> auxVariables = new ArrayList<Variable>();
		// Change variables order. Conditioned variable is the last one.
		for (int i = numVariables - 1; i >= 0; i--) {
			auxVariables.add(elviraVariables.get(i));
		}
		return auxVariables;
	}

	/** Adds the sub-potentials stored in <code>subPotentials</code> to 
	 *  <code>ICIPotentials</code>.
	 * @throws ParserException if remains one or more sub-potential or there are
	 *  some missing relation. */
	private void addSubPotentials() throws ParserException {
		for (ICIPotential potential : iciPotentials) {
			String[] relations = 
				(String[])potential.properties.get("Relations");
			for (String relation : relations) {
				TablePotential subPotential = subPotentials.get(relation);
				if (subPotential == null) {
					throw new ParserException("Sub-potential " + relation + 
							" does not exist.");
				} else {
					potential.addSubPotential(subPotential);
					subPotentials.remove(relation);
				}
			}
		}
		if (subPotentials.size() > 0) {
			throw new ParserException("There are " + subPotentials.size() + 
					" sub-potentials not linked no an ICIPotential");
		}
	}
	
	public String toString() {
		String parser = new String();
		if (fileName != null) {
			parser = parser + "File: " + fileName;
		} else {
			parser = parser + "No file";
		}
		return parser;
	}

}
