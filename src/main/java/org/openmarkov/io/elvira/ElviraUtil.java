package org.openmarkov.io.elvira;

import java.util.List;

import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;

/** @author marias */
public class ElviraUtil {

	/**  */
	static void swapNameAndTitle(ProbNet probNet) {
		List<ProbNode> probNodes = probNet.getProbNodes();
		for (ProbNode probNode : probNodes) {
			String title = probNode.additionalProperties.get("Title");
			if ((title != null) && (title.length() > 0)) {
				Variable variable = probNode.getVariable();
				String variableName = variable.getName();
				variable.setName(title);
				probNode.additionalProperties.put("Title", variableName);
			}
		}
	}


}
