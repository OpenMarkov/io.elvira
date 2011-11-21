package org.openmarkov.io.elvira;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.WriterException;
import org.openmarkov.core.io.ProbNetWriter;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.Variable;

// TODO Limpiar y documentar esta clase
// TODO Ver si se puede eliminar la clase WriterException
public class ElviraEvidenceWriter implements EvidenceWriter {

	// Attributes
	/**
	 * Attribute that points to the unique instance of this object (singleton
	 * pattern)
	 */
	protected static EvidenceWriter writer = null;
	
	private String evidenceName;

	// Constructor
	/** Private constructor (singleton pattern) */
	private ElviraEvidenceWriter() {
	}

	// Methods
	/**
	 * Singleton pattern.
	 * 
	 * @return <code>Reader</code>
	 */
	public static EvidenceWriter getUniqueInstance() {
		if (writer == null) {
			writer = new ElviraEvidenceWriter();
		}
		return writer;
	}

	// @Override
	/**
	 * @param fileName
	 *            = path + network name + extension.
	 * @param probNet
	 *            . <code>ProbNet</code> <code>String</code>
	 * @throws IOException 
	 * @throws IOException
	 * @throws WriterException 
	 * @throws WriterException 
	 * @throws NotEnoughMemoryException 
	 */
	public void writeEvidenceCase(String fileName, EvidenceCase evidence) 
			throws IOException {
		this.evidenceName = fileName;
		FileWriter writer;
		PrintWriter out;
		writer = new FileWriter(fileName);
		out = new PrintWriter(writer);
		writeEvidencePreamble(out, evidence);
		writeFindings(out, evidence);
		out.println("\n}");
		out.close();
	}

	private void writeEvidencePreamble(PrintWriter out, EvidenceCase evidence) {
		out.println("//	   Evidence case");
		out.println("//	   Elvira format\n");
		out.println("evidence NoName {\n");
		out.println("//	   Evidence adittionalProperties\n");
		out.println("title = " + '"' + "Untitled" + '"' + ";");
		out.println("version = 1.0;\n");
	}

	private void writeFindings(PrintWriter out, EvidenceCase evidence) {
		for (Finding finding : evidence.getFindings()) {
			int stateIndex = finding.getStateIndex();
			Variable variable = finding.getVariable();
			int numStates = variable.getNumStates();
			int elviraEvidenceStateIndex = numStates - stateIndex - 1;
			out.println(finding.getVariable().getName() + " = "
					+ elviraEvidenceStateIndex + ",     // "
					+ variable.getStateName(stateIndex));
		}
	}

}
