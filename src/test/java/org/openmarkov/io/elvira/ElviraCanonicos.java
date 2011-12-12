/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/


package org.openmarkov.io.elvira;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.exception.ConstraintViolationException;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.core.model.network.potential.canonical.ICIFamily;
import org.openmarkov.core.model.network.potential.canonical.ICIModelType;
import org.openmarkov.core.model.network.potential.canonical.ICIPotential;
import org.openmarkov.core.model.network.potential.canonical.MinMaxPotential;

/** @author marias
 * @vesion 1.0 */
public class ElviraCanonicos {

	// Constants
	double maxError = 1E-5;
	
	// Attributes
	/*private final String[] cataratasVariables = {"agudeza_vis_sin_catar", 
			"camara_estrecha", "ojo_hundido", "miopia_magna", "pupila_estrecha",
			"pseudoexfoliacion", "tipo_catarata", "ojo_vitrectomizado",
			"mala_colaboracion", "retinopatia_diabetica", "retinopatia_nd",
			"maculopatias", "neuropatias", "ambliopia", "opacidades_corneales",
			"distrofia_corneal_fuchs", "av_complic", "incision_anormal",
			"endoftalmitis", "edema_corneal", "edema_macular_cistoide",
			"mecha_vitrea", "ruptura_caps_post", "agudeza_visual_pre",
			"av_post", "fvnd_pre_catar", "otros_trast_fv", "fvnd_pre",
			"otros_trast_fvnd_complic", "fvnd_post", "av_contral", 
			"fvnd_contral", "fvnd_global_pre", "fvnd_global_post", 
			"despr_retina", "Fibrosis_C_Ant", "sinequias_post", 
			"sublux_cristalino", "despr_coroideo", "deslu_complic",
			"deslu_pre_no_catar", "deslu_contral", "D", "deslu_pre",
			"deslu_post", "fv_global_post", "fv_global_pre", "catarata_contral",
			"deslu_global_pre", "deslu_global_post"}; */
	
	@Before
	public void setUp() throws Exception {
	}

	@Test public void testLoadElviraOr() throws Exception {
        String testFile = "puerta-or.elv";
		URL url = this.getClass().getClassLoader().getResource(testFile);
        ProbNet probNet = 
        	ElviraParser.getUniqueInstance().loadProbNet(url.getFile());

        // Test probNet
        assertNotNull(probNet);
        ArrayList<Variable> variables = probNet.getVariables();
        assertEquals(3, variables.size());
        Variable A = probNet.getVariable("A");
        Variable B = probNet.getVariable("B");
        Variable C = probNet.getVariable("C");
        assertNotNull(A);
        assertNotNull(B);
        assertNotNull(C);
        
        // Test canonical potential
        ProbNode probNodeC = probNet.getProbNode(C);
        ArrayList<Potential> potentials = probNodeC.getPotentials();
        assertEquals(1, potentials.size());
        ICIPotential potential = (ICIPotential)potentials.get(0);
        ICIFamily family = potential.getFamily();
        ICIModelType model = potential.getModelType();
        assertEquals(ICIFamily.OR, family);
        assertEquals(ICIModelType.OR, model);
        // Test subPotentials
        ArrayList<TablePotential> subPotentials = potential.getSubPotentials();
        assertEquals(3, subPotentials.size());
        // SubPotential CA
        TablePotential tpCA = subPotentials.get(0);
        ArrayList<Variable> variablesCA = tpCA.getVariables();
        assertEquals(2, variablesCA.size());
        assertEquals(C, variablesCA.get(0));
        assertEquals(A, variablesCA.get(1));
        assertEquals(4, tpCA.values.length);
        assertEquals(1.0, tpCA.values[0], maxError);
        assertEquals(0.2, tpCA.values[2], maxError);
        // SubPotential CB
        TablePotential tpCB = subPotentials.get(1);
        ArrayList<Variable> variablesCB = tpCB.getVariables();
        assertEquals(2, variablesCB.size());
        assertEquals(C, variablesCB.get(0));
        assertEquals(B, variablesCB.get(1));
        assertEquals(4, tpCB.values.length);
        assertEquals(1.0, tpCB.values[0], maxError);
        assertEquals(0.3, tpCB.values[2], maxError);
        // SubPotential C
        TablePotential tpC = subPotentials.get(2);
        ArrayList<Variable> variablesC = tpC.getVariables();
        assertEquals(1, variablesC.size());
        assertEquals(C, variablesC.get(0));
        assertEquals(2, tpC.values.length);
        assertEquals(0.999, tpC.values[0], maxError);
        assertEquals(0.001, tpC.values[1], maxError);
	}

	/** Reads a big probabilistic network with canonical models. 
	 * @throws ParserException 
	 * @throws IOException 
	 * @throws FileNotFoundException 
	 * @throws NotEnoughMemoryException 
	 * @throws ConstraintViolationException 
	 * @throws Exception */
    @Test public void testNaN() throws ProbNodeNotFoundException, 
    		NotEnoughMemoryException, FileNotFoundException, IOException, 
    		ParserException, ConstraintViolationException {
        String testFile = "cataratas-NaN.elv";
		URL url = this.getClass().getClassLoader().getResource(testFile);
        ProbNet probNet = 
        	ElviraParser.getUniqueInstance().loadProbNet(url.getFile());

        // Test a canonical potential
        assertNotNull(probNet); // Test NaN readed
        ProbNode probNodeFPC = probNet.getProbNode("fvnd_pre_catar");
        assertNotNull(probNodeFPC);
        ArrayList<Potential> potentials = probNodeFPC.getPotentials();
        assertNotNull(potentials);
        assertEquals(1, potentials.size());
        MinMaxPotential fpcPotential = (MinMaxPotential)potentials.get(0);
        ArrayList<TablePotential> subPotentials=fpcPotential.getSubPotentials();
        assertEquals(3, subPotentials.size());
	}

    /** Reads a big probabilistic network with canonical models. 
     * @throws Exception */
	@Test public void testCataratas() throws Exception {
        String testFile = "cataratas-escenarios-091123.elv";
		URL url = this.getClass().getClassLoader().getResource(testFile);
        ProbNet probNet = 
        	ElviraParser.getUniqueInstance().loadProbNet(url.getFile());
        // Test a normal probNode potential
        ProbNode probNodeDCF = probNet.getProbNode("av_sin_catar");
        assertEquals(1, probNodeDCF.getPotentials().size());
        ICIPotential iciPotential = 
        	(ICIPotential)probNodeDCF.getPotentials().get(0);
        assertEquals(8, iciPotential.getSubPotentials().size());
	}


}
